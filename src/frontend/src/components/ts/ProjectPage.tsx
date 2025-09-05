import { useEffect, useState } from 'react';
import UserComponent from './UserComponent';
import { Project } from '../interfaces';
import { Button, Container, ListGroup, ListGroupItem, Modal } from 'react-bootstrap';
import "../css/ProjectPage.css";
import { BACKEND_URL } from '../constants';
import Loading from './Loading';
import GetUsers from './GetUsers';
import { Form } from 'react-bootstrap';

interface Props {
    projectId: string | null;
}

function ProjectPage(props: Props) {
    const { projectId } = props;
    const companyId = localStorage.getItem('companyId');
    const [userId, setUserId] = useState();
    const [isAdmin, setIsAdmin] = useState(false);
    const [loading, setLoading] = useState(false);
    const [edit, setEdit] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [project, setProject] = useState<Project | null>(null);
    const [editProject, setEditProject] = useState({
        projectCode: "",
        projectName: "",
        projectLead: 0,
        projectApprover: 0,
        description: "",
        due: "",
        members: [] as number[],
        department: "IT",
    });
    const [deleteProject, setDeleteProject] = useState(false);

    useEffect(() => {
        fetch(BACKEND_URL + 'users/me', {
            method: 'GET',
            credentials: 'include', // Include cookies
            headers: {
                'Content-Type': 'application/json',
            },
        })
        .then(response => response.json())
        .then((data: any) => {
            setUserId(data.id);
            setIsAdmin(data.admin);
        })
        .catch(err => {
            console.log(err);
        });
    }, []);

    useEffect(() => {
        setLoading(true);
        setTimeout(() => {
            fetch(BACKEND_URL + companyId + '/projects/' + projectId, {
                method: 'GET',
                credentials: 'include', // Include cookies
                headers: {
                    'Content-Type': 'application/json',
                },
            })
            .then(response => {
                if (!response.ok) {
                    throw new Error(`HTTP error! Status: ${response.status}`);
                }
                return response.json(); // Parse JSON response
            })
            .then((data: Project) => {
                setProject(data); // Set company data
                setEditProject(data);
                setLoading(false);
                setError(null); // Clear any previous errors
            })
            .catch(err => {
                setError(err.message);
                setLoading(false);
            });
        }, 1000);
    }, [projectId]);

    const handleDeleteProject = (e: React.FormEvent) => {
        e.preventDefault();
        fetch(BACKEND_URL + companyId + '/projects/' + projectId, {
            method: 'DELETE',
            credentials: 'include', // Include cookies
            headers: {
                'Content-Type': 'application/json',
            },
        })
        .then(response => response.json())
        .then(data => {
            console.log(data);
            window.location.href = '/dashboard';
        })
        .catch(error => {
            console.error("Error fetching data: ", error);
            window.location.href = '/dashboard';
        });
    }

    const submitEdit = (e: React.FormEvent) => {
        e.preventDefault();
        setLoading(true);
        setTimeout(() => {
            fetch(BACKEND_URL + companyId + '/projects/' + projectId, {
                method: 'PUT',
                credentials: 'include', // Include cookies
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(editProject),
            })
            .then(response => response.json())
            .then(data => {
                console.log(data);
                setLoading(false);
                window.location.reload();
            })
            .catch(error => {
                console.error("Error fetching data: ", error);
                setLoading(false);
            });
        }, 10);
    }

    return (
        <Container className='projectPage'>
            {error && <p style={{ color: 'red' }}>Error: {error}</p>}
            {project ? (
                <>
                <Container className='projectInfo' key={projectId}>
                    <Container style={{borderBottom: "1px solid grey", marginBottom: "1rem"}}>
                        <h3>Project Overview</h3>
                    </Container>
                    <Container>
                        <h4>Project Name</h4>
                        {edit ? <Form.Control type='text' value={editProject.projectName} onChange={(e) => setEditProject({...editProject, projectName: e.target.value})} /> : <p>{project.projectName}</p>}
                    </Container>
                    <Container>
                        <h4>Project Description</h4>
                        {edit ? <Form.Control type='text' value={editProject.description} onChange={(e) => setEditProject({...editProject, description: e.target.value})} /> : <p>{project.description}</p>}
                    </Container>
                    <Container>
                        <h4>Project Lead</h4>
                        {edit && projectId ? (<GetUsers id="projectLead" multiple={false} excludeUsers={[]} value={editProject.projectLead?.toString() ?? ''} returnVal="id" onChange={(selected) => {setEditProject({...editProject, projectLead: parseInt(selected.value), });}}/>) : (project.projectLead != null ? (<UserComponent userId={project.projectLead.toString()} />) : (<span>Unassigned</span>))}
                    </Container>
                    {edit ? <Container>
                        <h4>Team Members</h4>
                        {projectId && <GetUsers id="members" multiple={true} excludeUsers={editProject.projectLead ? [editProject.projectLead] : []} value={editProject.members.map(m => m.toString())} returnVal="id"onChange={(selectedOptions) => {const selectedIds = selectedOptions.map((option: any) => parseInt(option.value));setEditProject({...editProject, members: selectedIds,});}}/>}
                    </Container> : <Container>
                        <h4>Team Members</h4>
                    {project.members.length > 0 ? <ListGroup className='memberList'>
                        {project.members.map((memberId, index) => <ListGroupItem>
                            <UserComponent key={index} userId={memberId.toString()} />
                        </ListGroupItem>)}
                    </ListGroup> : <p>No members available</p>}
                    </Container>}
                </Container>
                <Container className='projectInfo' key={projectId}>
                    <Container style={{borderBottom: "1px solid grey"}}>
                        <h3>Project Settings</h3>
                    </Container>
                    <Container>
                        <h4>Due Date</h4>
                        {edit ? <Form.Control type='date' value={editProject.due} onChange={(e) => setEditProject({...editProject, due: e.target.value})} /> : <p>{project.due}</p>}
                    </Container>
                    <Container>
                        <h4>Project Code</h4>
                        {edit ? <Form.Control type='text' value={editProject.projectCode} onChange={(e) => setEditProject({...editProject, projectCode: e.target.value})} /> : <p>{project.projectCode}</p>}
                    </Container>
                </Container>
                </>
            ) : (
                <p>No company data available</p>
            )}
            {!edit ? <span style={{display: 'flex', gap: '1rem'}}>
                <Button variant='success' onClick={() => window.location.href = '/dashboard'}>Go to Dashboard</Button>
                {(project?.projectLead != null && userId == project.projectLead.toString() || isAdmin) && (
                    <>
                        <Button variant='primary' onClick={() => setEdit(true)}>Update Project</Button>
                        <Button variant='danger' onClick={() => setDeleteProject(true)}>Delete Project</Button>
                    </>
                )}
            </span> : <span style={{display: 'flex', gap: '1rem'}}>
                <Button variant='primary' onClick={(e) => submitEdit(e)}>Submit</Button>
                <Button variant='secondary' onClick={() => setEdit(false)}>Cancel</Button>
            </span>}
            <Loading isLoading={loading} />
            <Modal show={deleteProject} onHide={() => setDeleteProject(false)} centered>
                <Modal.Header closeButton>
                    <Modal.Title>Delete Project</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <p>Are you sure you want to delete this project?</p>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="secondary" onClick={() => setDeleteProject(false)}>Cancel</Button>
                    <Button variant="danger" onClick={(e) => handleDeleteProject(e)}>Delete</Button>
                </Modal.Footer>
            </Modal>
            <Loading isLoading={loading} />
        </Container>
    )
}

export default ProjectPage
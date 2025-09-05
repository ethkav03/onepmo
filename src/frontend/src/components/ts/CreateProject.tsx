import { useState } from 'react';
import GetUsers from './GetUsers';
import { Project }  from '../types';
import "../css/CreateProject.css";
import { Button, Form, Container } from 'react-bootstrap';
import { BACKEND_URL } from '../constants';
import Loading from './Loading';

function CreateProject() {  
    const [newProject, setNewProject] = useState<Project>({
        projectCode: "",
        projectName: "",
        projectLead: 0,
        projectApprover: 0,
        description: "",
        due: "",
        members: [] as number[],
        department: "IT",
    });

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const companyId = localStorage.getItem('companyId');

    const validateFrom = () => {
        if (!newProject.projectName) {
            return "Please enter a project name";
        }
        if (!newProject.projectCode) {
            return "Please enter a project code";
        }
        if (!newProject.description) {
            return "Please enter a description";
        }
        if (!newProject.projectLead) {
            return "Please select a project lead";
        }
        if (!newProject.projectApprover) {
            return "Please select a project approver";
        }
        if (!newProject.due) {
            return "Please select a due date";
        }
        return null;
    }

    const SubmitProject = (e: React.FormEvent) => {
        e.preventDefault();
        setLoading(true);
        setTimeout(() => {
            let response = validateFrom();
            if (response) {
                setError(response);
                setLoading(false);
                return;
            }
            fetch(BACKEND_URL + companyId +'/projects', {
                method: 'POST',
                credentials: 'include', // Include cookies
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(newProject),
            })
            .then(response => {
                if (!response.ok) {
                    throw new Error(`HTTP error! Status: ${response.status}`);
                }
                window.location.href = '/dashboard';
                setLoading(false);
            })
            .catch(err => {
                if (err.message != "True") {
                    setError(err.message);
                }
                setLoading(false);
            });
        }, 1);
    };

    return (
      <Container>
        {error && <p style={{ color: 'red' }}>Error: {error}</p>}
        <h1>Create Project</h1>
        <Form>
            <Container className="form-container">
                <Form.Label>Project Name</Form.Label>
                <Form.Control id="projectName" value={newProject.projectName} onChange={(e) => setNewProject({ ...newProject, projectName: e.target.value })} />
            </Container>
            <Container className="form-container">
                <Form.Label>Project Code</Form.Label>
                <Form.Control id="projectCode" value={newProject.projectCode} onChange={(e) => setNewProject({ ...newProject, projectCode: e.target.value })} />
            </Container>
            <Container className="form-container">
                <Form.Label>Description</Form.Label>
                <Form.Control as="textarea" id="description" value={newProject.description} onChange={(e) => setNewProject({ ...newProject, description: e.target.value })} />    
            </Container>
            <Container className="form-container">
                <Form.Label>Project Lead</Form.Label>
                <GetUsers
                    id="projectLead"
                    multiple={false}
                    value={newProject.projectLead.toString()}
                    excludeUsers={[]}
                    returnVal='id'
                    onChange={(selectedOption: any) => 
                        setNewProject({ ...newProject, projectLead: parseInt(selectedOption.value, 10) })
                    }
                />
            </Container>
            <Container className="form-container">
                <Form.Label>Project Approver</Form.Label>
                <GetUsers
                    id="projectApprover"
                    multiple={false}
                    value={newProject.projectApprover.toString()}
                    excludeUsers={[]}
                    returnVal='id'
                    onChange={(selectedOption: any) => 
                        setNewProject({ ...newProject, projectApprover: parseInt(selectedOption.value, 10) })
                    }
                />
            </Container>
            <Container className="form-container"><Form.Label>Due Date</Form.Label><Form.Control id="due" type='date' value={newProject.due} onChange={(e) => setNewProject({ ...newProject, due: e.target.value })} /></Container>
            <Container className="form-container">
                <Form.Label>Project Members</Form.Label>
                <span>
                <GetUsers
                    id="projectTeam"
                    multiple={true}
                    excludeUsers={[newProject.projectLead, newProject.projectApprover]}
                    value={newProject.members.map(member => member.toString())}
                    returnVal='id'
                    onChange={(selectedOptions: any[]) => {
                        setNewProject({ 
                        ...newProject, 
                        members: selectedOptions.map(option => parseInt(option.value, 10)) 
                        });
                    }}
                />
                </span>
            </Container>
        </Form>
        <Button onClick={(e) => SubmitProject(e)}>Submit</Button>
        <Loading isLoading={loading} />
      </Container>
    )
}

export default CreateProject
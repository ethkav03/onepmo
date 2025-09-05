import { useEffect, useState } from 'react';
import { Project} from '../interfaces';
import { User} from '../types';
import UserComponent from './UserComponent';
import "../css/Projects.css";
import { Button, Card, Container } from 'react-bootstrap';
import { REQUEST_BUFFER, BACKEND_URL } from '../constants';
import Welcome from './Welcome';

function Projects() {
    const [projects, setProjects] = useState([]);
    const [userId, setUserId] = useState('');
    const [companyId, setCompanyId] = useState<string | null>(localStorage.getItem('companyId'));
    let count = 0;

    // Function to handle the GET request
    useEffect(() => {
        fetch(`${BACKEND_URL}users/me`, {
            method: 'GET',
            credentials: 'include',
        })
        .then(res => res.json())
        .then((user: User) => {
            const userId = user.id?.toString();
            if (userId) {
                setUserId(userId);
            }
            const id = user.companyId?.toString();
            setCompanyId(id);
            localStorage.setItem('companyId', id);
        })
        .catch(err => console.error(err));
    }, []);

    console.log("filtered projects:", projects);

    useEffect(() => {
        if (companyId && count < REQUEST_BUFFER) {
            count++;
            fetch(BACKEND_URL + companyId + '/projects', {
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
            .then((data) => {
                console.log(data);
                setProjects(data.filter((project: Project) => project.members.includes(parseInt(userId, 10)))); // Set company data
            })
            .catch(err => console.error(err));
        }
    }, [projects]);

    if (projects?.length === 0) {
        return (
            <Welcome />
        );
    }

    return (
      <Container className='projects'>
        <h1>Projects</h1>
        <Container>
            {projects?.map((project: any) => (
                <Card style={{ width: '40rem', display: 'flex', flexDirection: 'row', margin: '1rem' }} className='project' key={project.id.toString()} onClick={() => {
                    localStorage.setItem('projectId', project.id.toString());
                    window.location.href = `/project`
                }}>
                    <Card.Body className="info">
                        <Card.Title>Project Name: {project.projectName}</Card.Title>
                        <Card.Text><strong>Description:</strong> {project.description}</Card.Text>
                        <Card.Text><strong>Due:</strong> {project.due}</Card.Text>
                        <Container>
                            <strong>Project Lead:</strong>
                            {project.projectLead 
                                ? <UserComponent userId={project.projectLead.toString()} /> 
                                : <span>Unassigned</span>}
                        </Container>
                    </Card.Body>
                    <Button variant='light'>View</Button>
                </Card>
            ))}
        </Container>
      </Container>
    )
}



export default Projects
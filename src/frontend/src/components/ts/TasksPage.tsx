import "../css/TasksPage.css";
import KanbanBoard from './KanbanBoard';
import { Container } from 'react-bootstrap';

function TasksPage() {
    const projectId = localStorage.getItem('projectId');

    return (
        <Container>
            <h2>Tasks</h2>
            {projectId && <KanbanBoard projectId={projectId?.toString()} />}
        </Container>
    );
}

export default TasksPage
import {useDraggable} from '@dnd-kit/core';
import { DisplayTask, Id } from '../types';
import "../css/TaskComponent.css";
import UserComponent from './UserComponent';
import { Button, Card, Container } from 'react-bootstrap';

interface Props {
  id: Id;
  task: DisplayTask;
  viewTask: (task: DisplayTask) => void;
  deleteTask: (task: DisplayTask) => void;
}

export function TaskComponent(props: Props) {
  const { id, task, viewTask, deleteTask } = props;
  const {attributes, listeners, setNodeRef, transform} = useDraggable({
    id: props.id
  });
  const style = transform ? {
    transform: `translate3d(${transform.x}px, ${transform.y}px, 0)`,
  } : undefined;

  
  return (
    <Card className="task" ref={setNodeRef} style={style} {...listeners} {...attributes}>
      <Card.Title>Task Name: {task.taskHeader}</Card.Title>
      <Card.Body className="task-body">
        <Card.Text>Status: {task.status.toString()}</Card.Text>
        <Container>
          <Card.Text>Assigned To:</Card.Text>
          {task.assignedTo.map((user) => (
            <UserComponent key={user} userId={user.toString()} />
          ))}
        </Container>
        <Container style={{display: 'flex', gap: '1rem', justifyContent: 'center'}}>
        <Button onClick={() => viewTask(task)}>View Task</Button>
        <Button onClick={() => deleteTask(task)}>Delete Task</Button>
        </Container>
      </Card.Body>
    </Card>
  );
}
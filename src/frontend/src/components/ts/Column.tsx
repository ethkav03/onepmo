import React from 'react';
import {useDroppable} from '@dnd-kit/core';
import { DisplayTask, Id } from '../types';
import { TaskComponent } from './TaskComponent';
import { Container } from 'react-bootstrap';
import "../css/Column.css";

interface Props {
  id: string;
  tasks: DisplayTask[];
  viewTask: (task: DisplayTask) => void;
  deleteTask: (task: DisplayTask) => void
}

export function Column(props: Props) {
  const { id, tasks, viewTask, deleteTask } = props;
  const {isOver, setNodeRef} = useDroppable({
    id: props.id,
  });
  const style = {
    color: isOver ? 'green' : undefined,
  };
  
  
  return (
    <Container className="column" ref={setNodeRef} style={style}>
      <Container className="column-header">
        <h2 className="column-title">{id}</h2>
        <p className='column-count'>{tasks.length}</p>
      </Container>
      <Container className='column-content'>
        {tasks.map((task) => (
          <TaskComponent key={task.id} id={task.id.toString()} task={task} viewTask={viewTask} deleteTask={deleteTask} />
        ))}
      </Container>
    </Container>
  );
}
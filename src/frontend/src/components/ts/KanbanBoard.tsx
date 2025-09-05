import React, { act, useEffect, useState} from 'react';
import {DndContext, PointerSensor, useSensors, useSensor} from '@dnd-kit/core';
import "../css/KanbanBoard.css";
import { Column } from './Column';
import GetUsers from './GetUsers';
import { Id, Status, Task, DisplayTask } from '../types';
import { Button, Container, Form, ListGroup, ListGroupItem } from 'react-bootstrap';
import { Modal } from 'react-bootstrap';
import { REQUEST_BUFFER, BACKEND_URL } from '../constants';
import Loading from './Loading';
import UserComponent from './UserComponent';

type Props = {
  projectId: string
}

interface Comment {
  id: Id,
  content: string
}

function KanbanBoard(props: Props) {
  let count = 0;
  const { projectId } = props;
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const [editedTask, setEditedTask] = useState<Id | null>(null);
  const [tasks, setTasks] = useState<DisplayTask[]>([])
  const [comments, setComments] = useState([])
  const [newComment, setNewComment] = useState('');
  const [editComment, setEditComment] = useState(
    {
      id: '',
      content: ''
    }
  );
  const [editedComment, setEditedComment] = useState('');
  const [selected, setSelected] = useState('');

  const sensors = useSensors(
    useSensor(PointerSensor, {
      activationConstraint: {
        distance: 3
      }
    })
  );

  useEffect(() => {
    setLoading(true);
    setTimeout(() => {
      if (count < REQUEST_BUFFER) {
        fetch(BACKEND_URL + `projects/${projectId}/tasks`, {
          method: 'GET',
          credentials: 'include', // Include cookies
          headers: {
              'Content-Type': 'application/json',
          }
        })
        .then(response => response.json())
        .then(data => {
          if (data.length > 0) {
            setTasks(data);
          }
          setLoading(false);
        })
        .catch(error => {
          console.error(error);
          setLoading(false);
        });
      }
      count++;
    }, 1000);
  } , []);

  useEffect(() => {
      if (selected) {
        fetch(BACKEND_URL + `tasks/${selected}/comments`, {
          method: 'GET',
          credentials: 'include', // Include cookies
          headers: {
              'Content-Type': 'application/json',
          }
        })
        .then(response => response.json())
        .then(data => {
          if (data.length > 0) {
            console.log(data);
            setComments(data);
          }
        })
        .catch(error => {
          console.error(error);
        });
      }
  }, [selected]);
  
  const [newTask, setNewTask] = useState<Task>({
    taskHeader: "",
    taskDescription: "",
    due: "",
    status: Status.NEW,
    assignedTo: []
  });

  const [updatedTask, setUpdatedTask] = useState<DisplayTask>({
    id: 0,
    taskHeader: "",
    taskDescription: "",
    due: "",
    status: Status.NEW,
    assignedTo: []
  });

  const [show, setShow] = useState(false);

  const handleClose = () => setShow(false);
  const handleShow = () => setShow(true);

  function handleDragEnd(event: any) {
    const { over, active } = event;
  
    // Exit if the task is not dropped over any column
    if (!over) return;
  
    // Create a mapping from the column id (which are in lowercase) to the new Status format.
    const statusMapping: { [key: string]: Status } = {
      new: Status.NEW,
      blocked: Status.BLOCKED,
      active: Status.ACTIVE,
      review: Status.REVIEW,
      closed: Status.CLOSED,
    };
  
    // Get the new status based on the column id
    const newStatus = statusMapping[over.id];
    if (!newStatus) return; // Exit if there is no matching status
  
    // Update the task's status based on the drag event
    setTasks((prevTasks) =>
      prevTasks.map((task) =>
        task.id.toString() === active.id ? { ...task, status: newStatus } : task
      )
    );

    setEditedTask(active.id);
    let updatedTask = tasks.find((task) => task.id.toString() === active.id) as DisplayTask
    moveTask(updatedTask, newStatus);
  };

  const validateNewFrom = () => {
    if (newTask.taskHeader === "") {
      return "Please enter a task name.";
    }
    if (newTask.taskDescription === "") {
      return "Please enter a task description.";
    }
    if (newTask.due === "") {
      return "Please enter a due date.";
    }
    if (newTask.assignedTo.length === 0) {
      return "Please select at least one assignee.";
    }
    return null;
  }

  const createTask = (e: React.FormEvent) => {
    setLoading(true);
    e.preventDefault();
    let response = validateNewFrom();
    if (response) {
        setError(response);
        setLoading(false);
        return;
    }
    fetch(BACKEND_URL + `projects/${projectId}/tasks`, {
      method: 'POST',
      credentials: 'include', // Include cookies
      headers: {
          'Content-Type': 'application/json',
      },
      body: JSON.stringify(newTask), 
    })
    .then(response => {
        if (!response.ok) {
            throw new Error(`HTTP error! Status: ${response.status}`);
        }
        window.location.reload();
    })
    .catch(err => {
      setError(err.message);
    });
  };

  const moveTask = (task: DisplayTask, newStatus: Status) => {
    fetch(BACKEND_URL + `projects/${projectId}/tasks/${task.id}`, {
      method: 'PUT',
      credentials: 'include', // Include cookies
      headers: {
          'Content-Type': 'application/json',
      },
      body: JSON.stringify(
        {
          taskHeader: task.taskHeader,
          taskDescription: task.taskDescription,
          due: task.due,
          status: newStatus,
          assignedTo: task.assignedTo
        }
      ),
    })
    .catch(err => {
      setError(err.message);
    });
  }

  const validateEditForm = () => {
    if (updatedTask.taskHeader === "") {
      return "Please enter a task name.";
    }
    if (updatedTask.taskDescription === "") {
      return "Please enter a task description.";
    }
    if (updatedTask.due === "") {
      return "Please enter a due date.";
    }
    if (updatedTask.assignedTo.length === 0) {
      return "Please select at least one assignee.";
    }
    return null;
  }

  const updateTask = (task: DisplayTask, newStatus: Status) => {
    setLoading(true);
    setTimeout(() => {
      let response = validateEditForm();
      if (response) {
          setError(response);
          setLoading(false);
          return;
      }
      fetch(BACKEND_URL + `projects/${projectId}/tasks/${task.id}`, {
        method: 'PUT',
        credentials: 'include', // Include cookies
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(
          {
            taskHeader: task.taskHeader,
            taskDescription: task.taskDescription,
            due: task.due,
            status: newStatus,
            assignedTo: task.assignedTo
          }
        ),
      })
      .then(() => window.location.reload())
      .catch(err => {
        setError(err.message);
      });
    })
  };

  const deleteTask = (task: DisplayTask) => {
    fetch(BACKEND_URL + `projects/${projectId}/tasks/${task.id}`, {
      method: 'DELETE',
      credentials: 'include', // Include cookies
      headers: {
          'Content-Type': 'application/json',
      },
    })
    .then(response => {
        if (!response.ok) {
            throw new Error(`HTTP error! Status: ${response.status}`);
        }
        window.location.reload();
    })
    .catch(err => {
      setError(err.message);
    });
  };

  const [showViewTask, setShowViewTask] = useState(false);
  const handleCloseViewTask = () => setShowViewTask(false);
  const handleShowViewTask = () => setShowViewTask(true);

  const handleTaskClick = (task: DisplayTask) => {
    setUpdatedTask(task);
    setSelected(task.id.toString());
    handleShowViewTask();
  };

  const submitComment = (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setTimeout(() => {
      fetch(BACKEND_URL + `tasks/${selected}/comments`, {
        method: 'POST',
        credentials: 'include', // Include cookies
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          content: newComment
        })
      })
      .then(response => {
        console.log(response);
        setLoading(false);
        window.location.reload();
      })
      .catch(error => {
        console.error(error);
        setLoading(false);
      });
    })
  }

  const deleteComment = (selectedComment: string) => {
    fetch(BACKEND_URL + `tasks/${selected}/comments/${selectedComment}`, {
      method: 'DELETE',
      credentials: 'include', // Include cookies
      headers: {
          'Content-Type': 'application/json',
      },
    })
    .then(response => {
        if (!response.ok) {
            throw new Error(`HTTP error! Status: ${response.status}`);
        }
        window.location.reload();
    })
    .catch(err => {
      setError(err.message);
    })
  }

  const updateComment = (selectedComment: string) => {
    setLoading(true);
    setTimeout(() => {
      fetch(BACKEND_URL + `tasks/${selected}/comments/${selectedComment}`, {
        method: 'PUT',
        credentials: 'include', // Include cookies
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          content: editedComment
        }),
      })
      .then(response => {
          if (!response.ok) {
              throw new Error(`HTTP error! Status: ${response.status}`);
          }
          setLoading(false);
          window.location.reload();
      })
      .catch(err => {
        setError(err.message);
        setLoading(false);
      })
    }, 10)
  }

  return (
    <Container style={{display: 'flex', flexDirection: 'column', gap: '1rem', justifyContent: 'center', alignItems: 'center'}}>
      <Button className='close-modal' onClick={() => handleShow()}>Create Task</Button>
      <DndContext sensors={sensors} onDragEnd={handleDragEnd}>
        <Container className="columns">
          <Column key="new" id="new" tasks={tasks.filter((task) => task.status === Status.NEW)} viewTask={handleTaskClick} deleteTask={deleteTask} />
          <Column key="blocked" id="blocked" tasks={tasks.filter((task) => task.status === Status.BLOCKED)} viewTask={handleTaskClick} deleteTask={deleteTask} />
          <Column key="active" id="active" tasks={tasks.filter((task) => task.status === Status.ACTIVE)} viewTask={handleTaskClick} deleteTask={deleteTask} />
          <Column key="review" id="review" tasks={tasks.filter((task) => task.status === Status.REVIEW)} viewTask={handleTaskClick} deleteTask={deleteTask} />
          <Column key="closed" id="closed" tasks={tasks.filter((task) => task.status === Status.CLOSED)} viewTask={handleTaskClick} deleteTask={deleteTask} />
        </Container>
      </DndContext>
      <Modal show={show}>
        <h2>Create Task</h2>
        <Button className='modal-button' variant="secondary" onClick={handleClose}>Close</Button>
        {error && <p>{error}</p>}
        <Form className='task-form'>
          {error && <p style={{ color: 'red' }}>{error}</p>}
            <Container className='form-container'>
              <Form.Label>Title</Form.Label>
              <Form.Control value={newTask.taskHeader} onChange={(e) => setNewTask({ ...newTask, taskHeader: e.target.value })} />
            </Container>
            <Container className='form-container'>
              <Form.Label>Description</Form.Label>
              <Form.Control as="textarea" value={newTask.taskDescription} onChange={(e) => setNewTask({ ...newTask, taskDescription: e.target.value })} />
            </Container>
            <Container className='form-container'>
              <Form.Label>Due Date</Form.Label>
              <Form.Control type="date" value={newTask.due} onChange={(e) => setNewTask({ ...newTask, due: e.target.value })} />
            </Container>
            <Container className='form-container'>
              <Form.Label>Assignee</Form.Label>
              <GetUsers
                id="AssignedTo"
                multiple={true}
                excludeUsers={[]} 
                value={newTask.assignedTo}
                returnVal="id"
                projectId={projectId}
                projectOnly={true}
                onChange={(selectedOptions: any) => {
                  const selectedValues = selectedOptions.map((option: any) => option.value);
                  setNewTask(prev => ({ ...prev, assignedTo: selectedValues }));
                }}
              />

            </Container>
          <Button type="submit" onClick={(e) => createTask(e)}>Submit</Button>
        </Form>
      </Modal>
      {showViewTask && <Modal show={showViewTask}>
        <Container style={{borderRadius: '1rem', padding: '1rem', backgroundColor: 'white', width: '70vw', height: '90vh', transform: 'translateX(-25%)'}}>
          <Button className='modal-button' variant="secondary" onClick={handleCloseViewTask}>Close</Button>
          {error && <p>{error}</p>}
          <Container style={{display: 'grid', gridTemplateColumns: '1fr 1fr'}}>
            <Form className='task-form'>
        <Container className='form-container'>
              <Form.Label>Title</Form.Label>
              <Form.Control value={updatedTask.taskHeader} onChange={(e) => setUpdatedTask({ ...updatedTask, taskHeader: e.target.value })} />
            </Container>
            <Container className='form-container'>
              <Form.Label>Description</Form.Label>
              <Form.Control as="textarea" value={updatedTask.taskDescription} onChange={(e) => setUpdatedTask({ ...updatedTask, taskDescription: e.target.value })} />
            </Container>
            <Container className='form-container'>
              <Form.Label>Status</Form.Label>
              <Form.Select
                value={updatedTask.status}
                onChange={(e) =>
                  setUpdatedTask({ ...updatedTask, status: e.target.value as Status })
                }
              >
                <option value={Status.NEW}>New</option>
                <option value={Status.BLOCKED}>Blocked</option>
                <option value={Status.ACTIVE}>Active</option>
                <option value={Status.REVIEW}>Review</option>
                <option value={Status.CLOSED}>Closed</option>
              </Form.Select>
            </Container>
            <Container className='form-container'>
              <Form.Label>Due Date</Form.Label>
              <Form.Control type="date" value={updatedTask.due} onChange={(e) => setUpdatedTask({ ...updatedTask, due: e.target.value })} />
            </Container>
            <Container className='form-container'>
              <Form.Label>Assigned To</Form.Label>
              <span>
              <GetUsers
                id="AssignedTo"
                multiple={true}
                excludeUsers={[]} 
                value={updatedTask.assignedTo}
                returnVal="id"
                projectId={projectId}
                projectOnly={true}
                onChange={(selectedOptions: any) => {
                  const selectedValues = selectedOptions.map((option: any) => option.value);
                  setUpdatedTask(prev => ({ ...prev, assignedTo: selectedValues }));
                }}
              />

              <p>Hold CTRL to select multiple users</p>
              </span>
            </Container>
            <Button type="submit" onClick={() => updateTask(updatedTask, updatedTask.status)}>Submit</Button>
            </Form>
            <Container>
          <h3>Comments</h3>
          <ListGroup style={{height: '350px', overflowY: 'scroll'}}>
          {comments.map((comment: any, index: number) => (
            <ListGroupItem key={index}>
              <p>{comment.created.split('T')[0]} {comment.created.split('T')[1].split(':')[0]}:{comment.created.split('T')[1].split(':')[1]}</p>
              {editComment.id !== comment.id
              ?
              <Container style={{display: 'flex', gap: '1rem'}}>
              <p>{comment.content}</p>
              <Button className='btn-primary' onClick={() => {
                setEditedComment(comment.content);
                setEditComment(comment);
              }}>Edit</Button>
              <Button className='btn-danger' onClick={() => deleteComment(comment.id)}>Delete</Button>
              </Container>
              :
              <Container style={{display: 'flex', gap: '1rem'}}>
              <input type="text" value={editedComment} onChange={(e) => setEditedComment(e.target.value)} />
              <Button className='btn-primary' onClick={() => updateComment(comment.id)}>Submit</Button>
              <Button className='btn-secondary' onClick={() => setEditComment({id: '', content: ''})}>Cancel</Button>
              </Container>}
              <UserComponent userId={comment.userId} />
            </ListGroupItem>
          ))}
          </ListGroup>
          <Container>
            <Form>
              <Form.Control value={newComment} placeholder='Add a comment...' onChange={(e) => setNewComment(e.target.value)} />
              <Button style={{margin: '0.5rem'}} type="submit" onClick={submitComment}>Submit</Button>
            </Form>
          </Container>
            </Container>
          </Container>
        </Container>
      </Modal>}
      <Loading isLoading={loading} />
    </Container>
  );
}

export default KanbanBoard;
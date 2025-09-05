import { useState, useEffect } from 'react';
import { Card, Button, Modal } from 'react-bootstrap';
import "../css/ViewTranscripts.css";
import UploadTranscript from './UploadTranscript';
import { BACKEND_URL } from '../constants';
import Loading from './Loading';

interface Transcript {
    id: string;
    date: string;
    title: string;
    content: string;
}

interface ActionItem {
    task: string;
    owner: string;
    dueDate: string;
}

function ViewTranscripts() {
    const projectId = localStorage.getItem('projectId');
    const [selectedTranscript, setSelectedTranscript] = useState<Transcript>();
    const [editMode, setEditMode] = useState(false);
    const [uploadTranscript, setUploadTranscript] = useState(false);
    const [transcripts, setTranscripts] = useState<any>([]);
    const [loading, setLoading] = useState(false);
    const [newTitle, setNewTitle] = useState(selectedTranscript?.title);

    useEffect(() => {
        setLoading(true);
        setTimeout(() => {
          fetch(BACKEND_URL + 'projects/' + projectId + '/transcripts', {
            method: 'GET',
            credentials: 'include', // Include cookies
            headers: {
                'Content-Type': 'application/json',
            },
        })
          .then(response => response.json())
          .then(data => {
            setTranscripts(data);
            setLoading(false);
          })
          .catch(error => {
            console.error("Error fetching data: ", error);
            setLoading(false);
          });
        }, 10)
    }, []);

    const deleteTranscript = (id: string) => {
        fetch(BACKEND_URL + 'projects/' + projectId + '/transcripts/' + id, {
            method: 'DELETE',
            credentials: 'include', // Include cookies
            headers: {
                'Content-Type': 'application/json',
            },
        })
        .then(response => response.json())
        .then(data => {
            console.log(data);
            window.location.reload();
        })
        .catch(error => {
            console.error("Error fetching data: ", error);
        });
    }

    const updateTranscript = (id: string) => {
        fetch(BACKEND_URL + 'projects/' + projectId + '/transcripts/' + id, {
            method: 'PUT',
            credentials: 'include', // Include cookies
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                title: newTitle,
                content: selectedTranscript?.content
            })
        })
        .then(response => response.json())
        .then(data => {
            console.log(data);
            window.location.reload();
        })
        .catch(error => {
            console.error("Error fetching data: ", error);
        });
    }

    const datetimeSort = (a: any, b: any) => {
        const dateA = new Date(a.date);
        const dateB = new Date(b.date);
        return dateB.getTime() - dateA.getTime();
    }

    return (
        <div style={{height: '90vh'}}>
        <Button style={{ margin: '1rem' }} variant="secondary" onClick={() => window.location.href = '/projects'}>Back</Button>
        <h1 style={{ margin: '1rem' }}>Meeting Transcripts</h1> 
        <div style={{ display: 'flex', gap: '1rem', height: '60vh', margin: '1rem' }}>
            <div className='transcripts'>
                {transcripts.sort(datetimeSort).map((transcript: Transcript, index: number) => (
                    <Card key={index} style={{ width: '22rem' }}>
                    <Card.Body>
                      <Card.Title>{transcript.title}</Card.Title>
                      <Card.Text>
                        Topics Discussed: - {JSON.parse(transcript?.content).topicsDiscussed?.join(' - ').slice(0, 160)}...
                      </Card.Text>
                      <Button variant="primary" onClick={() => {
                        setSelectedTranscript(transcript);
                        setNewTitle(transcript.title);
                      }}>View Transcript</Button>
                    </Card.Body>
                  </Card>
                ))}
            </div>
            <div className="view-transcript">
                <Button style={{ marginBottom: '1rem' }} variant="primary" onClick={() => setUploadTranscript(true)}>Upload Transcript</Button>
                {selectedTranscript && <Card style={{ width: '54rem', overflowY: 'scroll', height: '55vh' }}>
                    <Card.Body>
                      {!editMode ? <Card.Title>{selectedTranscript?.title}</Card.Title> : <span style={{ display: 'flex', gap: "1rem" }}>
                        <input type="text" value={newTitle} onChange={(e) => setNewTitle(e.target.value)} />
                        <Button className='btn btn-primary' onClick={() => updateTranscript(selectedTranscript?.id)}>Submit</Button>
                        <Button className='btn btn-secondary' onClick={() => setEditMode(false)}>Cancel</Button>
                      </span>}
                      
                      {!editMode && <div style={{ display: 'flex', gap: "2rem" }}>
                        <Button className='btn btn-primary' onClick={() => setEditMode(true)}>Edit Transcript</Button>
                        <Button className='btn btn-danger' onClick={() => deleteTranscript(selectedTranscript?.id)}>Delete Transcript</Button>
                      </div>}
                      <Card.Text>
                        {selectedTranscript?.date?.split('T')[1].slice(0, 5)} {selectedTranscript?.date?.split('T')[0].split('-')[2]}/{selectedTranscript?.date?.split('T')[0].split('-')[1]}/{selectedTranscript?.date?.split('T')[0].split('-')[0]}
                      </Card.Text>
                      <Card.Text>
                        <strong>Topics Discussed:</strong>
                      </Card.Text>
                      <ul>
                      {JSON.parse(selectedTranscript.content).topicsDiscussed.map((topic: string) => (
                        <li>{topic}</li>
                      ))}
                      </ul>
                      <Card.Text>
                      <strong>Decisions Made:</strong>
                      </Card.Text>
                      <ul>
                      {JSON.parse(selectedTranscript.content).decisionsMade.map((topic: string) => (
                        <li>{topic}</li>
                      ))}
                      </ul>
                      <Card.Text>
                      <strong>Action Items:</strong>
                      </Card.Text>
                      <ul>
                      {JSON.parse(selectedTranscript.content).actionItems.map((actionItem: ActionItem) => (
                        <li><ul>
                          <strong>Task:</strong> {actionItem.task} <br />
                          <strong>Owner:</strong> {actionItem.owner} <br />
                          <strong>Due Date:</strong> {actionItem.dueDate} <br />
                        </ul></li>
                      ))}
                      </ul>
                    </Card.Body>
                </Card>}
            </div>
            <Modal show={uploadTranscript} onHide={() => setUploadTranscript(false)} style={{marginTop: '6rem'}}>
                <Modal.Header closeButton>
                    <Modal.Title>Upload Transcript</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <UploadTranscript />
                </Modal.Body>
            </Modal>
            <Loading isLoading={loading} />
        </div>
      </div>
    )
}

export default ViewTranscripts
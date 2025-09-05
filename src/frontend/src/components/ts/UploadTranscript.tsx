import React, { useState } from 'react';
import { Button, Card, Form } from 'react-bootstrap';
import { BACKEND_URL } from '../constants';
import Loading from './Loading';

function UploadTranscript() {
    const projectId = localStorage.getItem('projectId');
    const [file, setFile] = useState<File | null>(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    const validateFrom = () => {
      if (!file) {
          return "Please select a file";
      }
      let fileType = file.name.split('.').pop();
      if (fileType !== 'txt') {
          return "Please select a .txt file";
      }
      return null;
    }

    const uploadTranscript = (e: React.FormEvent) => {
        e.preventDefault();
        setLoading(true);
        setTimeout(() => {
            let response = validateFrom();
            if (response) {
                setError(response);
                setLoading(false);
                return;
            }
            if (file) {
                const formData = new FormData();
                formData.append('file', file);
                formData.append('title', file.name);
                fetch(BACKEND_URL + 'projects/' + projectId + '/transcripts', {
                    method: 'POST',
                    credentials: 'include', // Include cookies
                    headers: {
                        'Accept': 'application/json', // Removed Content-Type
                    },
                    body: formData,
                })
                .then(response => {
                    setLoading(false);
                    // window.location.reload();
                    return response.json();
                })
                .catch(error => {
                    console.error(error);
                    setLoading(false);
                });
                
            }
        }, 10);
    };

    return (
        <div>
            <Card>
                <Card.Body>
                    <Form.Group controlId="formFile" className="mb-3">
                        {error && <p style={{ color: 'red' }}>{error}</p>}
                        <Form.Label>Default file input example</Form.Label>
                        <Form.Control
                            type="file"
                            onChange={(e: React.ChangeEvent<HTMLInputElement>) => {
                                if (e.target.files && e.target.files.length > 0) {
                                    setFile(e.target.files[0]);
                                }
                            }}
                        />
                        <Button style={{ marginTop: '1rem' }} onClick={(e: React.FormEvent) => uploadTranscript(e)} variant="primary" type="submit">
                            Submit
                        </Button>
                    </Form.Group>
                </Card.Body>
            </Card>
            <Loading isLoading={loading} />
        </div>
    );
}

export default UploadTranscript;

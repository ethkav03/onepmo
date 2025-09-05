import React, { useState } from 'react';
import { Button, Container, Form } from 'react-bootstrap';
import { BACKEND_URL } from '../constants';
import Loading from './Loading';

function Company() {
    const [companyName, setCompanyName] = useState('');
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    const validateFrom = () => {
        if (!companyName) {
            return "Please enter a company name";
        }
        return null;
    }

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault();
        setLoading(true);
        setTimeout(() => {
            let response = validateFrom();
            if (response) {
                setError(response);
                setLoading(false);
                return;
            }
            fetch(BACKEND_URL + 'company', {
                method: 'POST',
                credentials: 'include', // Include cookies
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ name: companyName }),
            })
            .then(response => {
                if (!response.ok) {
                    throw new Error(`HTTP error! Status: ${response.status}`);
                }
                window.location.href = '/dashboard';
                setLoading(false);
            })
            .catch(err => {
                console.log(err);
                setLoading(false);
            });
        }, 1000);
    };

  return (
    <Container>
        <Container>
            <h1>Create a Company</h1>
            <Form>
                <Form.Group className="mb-3" controlId="formBasicEmail">
                    {error && <p style={{ color: 'red' }}>{error}</p>}
                    <Form.Label>Company Name</Form.Label>
                    <Form.Control type="text" placeholder="Enter company name" value={companyName} onChange={(e) => setCompanyName(e.target.value)} />
                </Form.Group>
                <Button variant="primary" type="submit" onClick={handleSubmit}>Submit</Button>
            </Form>
        </Container>
        <Loading isLoading={loading} />
    </Container>
  )
}

export default Company
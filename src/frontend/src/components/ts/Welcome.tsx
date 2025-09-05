import React from 'react'
import { Button, Container } from 'react-bootstrap'

function Welcome() {
  return (
    <Container style={{display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', height: '80vh'}}>
        <img style={{width: '20rem'}} src="./onepmologo.png" />
        <h1>Welcome to OnePMO!</h1>
        <p>OnePMO is a project management tool that allows you to create and manage projects, tasks, and team members.</p>
        <span style={{display: 'flex', gap: '1rem'}}>
        <Button onClick={() => window.location.href = '/create-project'}>Create Project</Button>
        <Button className='btn-secondary' onClick={() => window.location.href = '/dashboard'}>View Projects</Button>
        </span>
    </Container>
  )
}

export default Welcome
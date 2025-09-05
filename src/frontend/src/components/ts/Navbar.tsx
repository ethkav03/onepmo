import Container from 'react-bootstrap/Container';
import Nav from 'react-bootstrap/Nav';
import Navbar from 'react-bootstrap/Navbar';
import "../css/Navbar.css";
import { BACKEND_URL } from '../constants';
import { useEffect, useState } from 'react';



function NavbarComponent() {
  const path = window.location.pathname;
  const [admin, setAdmin] = useState(false);

  useEffect(() => {
    fetch(BACKEND_URL + 'users/me', {
      method: "GET",
      credentials: "include",
      headers: {
        "Content-Type": "application/json",
      },
    })
    .then(response => response.json())
    .then(data => {
      setAdmin(data.admin);
    })
    .catch(error => {
      console.error("Error fetching data: ", error);
    });
  }, []);

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('companyId');
    localStorage.removeItem('projectId');
    localStorage.removeItem('userId');
    fetch(BACKEND_URL + 'logout', {
      method: 'POST',
      credentials: 'include',
      headers: {
        'Content-Type': 'application/json',
      },
    })
    .then(response => {
      if (!response.ok) {
        throw new Error(`HTTP error! Status: ${response.status}`);
      }
      window.location.href = '/';
    })
    .catch(err => {
      console.log(err);
    });
  }

  return (
    <Navbar bg="dark" data-bs-theme="dark" className='navbar'>
      <Container>
        <Navbar.Brand><img src="https://i.ibb.co/cXMNngdn/onepmologo.png" /></Navbar.Brand>
        <Nav className="me-auto">
        {path != "/company" && <><Nav.Link href='/dashboard'>Home</Nav.Link>
          {path == "meetings/schedule" && <Nav.Link href='/project/meetings'>Back</Nav.Link>}
          {path.includes("dashboard") && <Nav.Link href='/create-project'>Create Project</Nav.Link>}
          {admin &&path.includes("dashboard") && <Nav.Link href='/dashboard/members'>Manage Members</Nav.Link>}
          {path.includes("project") && <Nav.Link href='/project'>Project</Nav.Link>}
          {path.includes("project") && <Nav.Link href='/project/tasks'>Tasks</Nav.Link>}
          {path.includes("project") && <Nav.Link href='/project/meetings'>Meetings</Nav.Link>}
          {path.includes("project") && <Nav.Link href='/project/meetings/transcripts'>Transcripts</Nav.Link>}
          <Nav.Link href='/draft-email'>Create Email</Nav.Link></>}
          <Nav.Link href='/' onClick={logout}>Logout</Nav.Link>
        </Nav>
      </Container>
    </Navbar>
  );
}

export default NavbarComponent;

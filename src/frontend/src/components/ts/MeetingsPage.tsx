import React, { useEffect, useState } from 'react';
import Modal from 'react-modal';
import GetUsers from './GetUsers';
import { Meeting } from '../types';
import { Button, Form, Container } from 'react-bootstrap';
import { BACKEND_URL } from '../constants';
import Loading from './Loading';

interface User {
  id: number | string;
  firstName: string;
  lastName: string;
  email: string;
  picture: string;
  companyId: number | string;
  departmentNames: string[];
  admin: boolean
}

function MeetingsPage() {
  const [date, setDate] = useState("");
  const [start, setStart] = useState("");
  const [end, setEnd] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [modalIsOpen, setIsOpen] = useState(false);
  const [user, setUser] = useState<User | null>(null);
  const [newMeeting, setNewMeeting] = useState<Meeting>({
    title: "",
    description: "",
    location: "Google Meet",
    start: "",
    end: "",
    timeZone: "Europe/Dublin",
    attendees: [],
  });


  useEffect(() => {
    setLoading(true);
    setTimeout(() => {
      fetch(`${BACKEND_URL}users/me`, {
        method: 'GET',
        credentials: 'include',
      })
      .then(response => response.json())
      .then((data: User) => {
        setUser(data);
        setLoading(false);
      })
      .catch(err => {
        setError("Failed to fetch user: " + err.message);
        setLoading(false);
      });
    }, 1000);
  }, []); 

 
  const GOOGLE_CALENDAR_URL = user?.email
    ? `https://calendar.google.com/calendar/embed?height=600&wkst=2&showPrint=0&showTz=0&showCalendars=0&showTabs=0&showTitle=0&mode=WEEK&hl=en_GB&src=${
        user.email.split("@")[0]
      }%40${
        user.email.split("@")[1]
      }&color=%23039BE5`
    : null;

    const validateFrom = () => {
      if (!date) {
          return "Please select a date";
      }
      if (!start) {
          return "Please select a start time";
      }
      if (!end) {
          return "Please select an end time";
      }
      if (start >= end) {
          return "Start time must be before end time";
      }
      if (!newMeeting.title) {
          return "Please enter a title";
      }
      if (!newMeeting.description) {
          return "Please enter a description";
      }
      return null;
    }
 
    function handleSubmit(e: React.FormEvent) {
      e.preventDefault();
    
      setLoading(true);
      setTimeout(() => {
        let response = validateFrom();
        if (response) {
          setError(response);
          setLoading(false);
          return;
        }
    
        const attendeesWithCreator = Array.from(new Set([
          ...newMeeting.attendees,
          ...(user?.email ? [user.email] : [])
        ]));
        

    
        fetch(`${BACKEND_URL}calendar/meeting`, {
          method: 'POST',
          credentials: 'include',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({
            ...newMeeting,
            attendees: attendeesWithCreator,
          }),
        })
        .then(response => {
          if (!response.ok) {
            throw new Error(`HTTP error! Status: ${response.status}`);
          }
          window.location.href = '/project/meetings';
        })
        .catch(err => {
          setError("Meeting scheduling failed: " + err.message);
          setLoading(false);
        });
      }, 10);
    }
    

  function openModal() {
    setIsOpen(true);
  }

  function closeModal() {
    setIsOpen(false);
  }

    return (
      <Container>
          <h3>Meetings</h3>
          <Button onClick={openModal}>Schedule Meeting</Button>
          <br />
          {loading ? <p>Loading...</p> : GOOGLE_CALENDAR_URL ? <iframe src={GOOGLE_CALENDAR_URL} width="800" height="450" scrolling="no" /> : <p>Calendar not available</p> } {/* Fall back for when the users is waiting to be fetched */}
          <Modal
        isOpen={modalIsOpen}
        onRequestClose={closeModal}
        style={{
          content: {
            top: '50%',
            width: '50%',
            height: '80%',
            left: '50%',
            right: 'auto',
            bottom: 'auto',
            marginRight: '-50%',
            transform: 'translate(-50%, -50%)',
          },
        }}
      >
        <h2>Schedule Meeting</h2>
        <Container style={{ display: 'flex', gap: '1rem' }}>
          <Button variant="secondary" onClick={closeModal}>Close</Button>
          <Button onClick={() => {window.location.href = 'meetings/schedule'}}>Help me schedule a meeting</Button>
        </Container>
        <Form>
          {error && <p style={{ color: 'red' }}>{error}</p>}
          <Form.Group><Form.Label>Title</Form.Label>
          <Form.Control type='text' id='title' value={newMeeting.title} onChange={(e) => setNewMeeting({ ...newMeeting, title: e.target.value })} /></Form.Group>
          <Form.Group><Form.Label>Description</Form.Label>
          <Form.Control as="textarea" id='description' value={newMeeting.description} onChange={(e) => setNewMeeting({ ...newMeeting, description: e.target.value })} /></Form.Group>
          <Form.Group><Form.Label>Date</Form.Label>
            <Form.Control id='date' type='date' value={date} onChange={(e) => {
                const newDate = e.target.value;
                setDate(newDate);
                setNewMeeting((prevMeeting) => ({
                  ...prevMeeting,
                  start: start ? `${newDate}T${start}:00+00:00` : "",
                  end: end ? `${newDate}T${end}:00+00:00` : ""
                }));
              }}
          /></Form.Group>
          <Form.Group>
            <Form.Label>Start Time</Form.Label>
              <Form.Control type='time' id='startTime' value={start} onChange={(e) => {
                const newStart = e.target.value;
                setStart(newStart);
                setNewMeeting((prevMeeting) => ({
                  ...prevMeeting,
                  start: date ? `${date}T${newStart}:00+00:00` : ""
                }));
              }}
            />
            <Form.Label>End Time</Form.Label>
            <Form.Control type='time' id='endTime' value={end} onChange={(e) => {
                  const newEnd = e.target.value;
                  setEnd(newEnd);
                  setNewMeeting((prevMeeting) => ({
                    ...prevMeeting,
                    end: date ? `${date}T${newEnd}:00+00:00` : ""
                  }));
              }}
            />
          </Form.Group>
          <Form.Group><Form.Label>Attendees</Form.Label>
          <span>
          <GetUsers
              id="attendees"
              multiple={true}
              excludeUsers={user ? [user.id as number] : []}
              returnVal="email"
              value={newMeeting.attendees.map(member => member.toString())}
              onChange={(selectedOptions) => {
                setNewMeeting((prevMeeting) => ({
                  ...prevMeeting,
                  attendees: selectedOptions.map((option: any) => option.value.toString())
                }));
              }}
          />
          </span>
          </Form.Group>
          <Button onClick={handleSubmit}>Submit</Button>
        </Form>
      </Modal>
      <Loading isLoading={loading} />
      </Container>
    )
}

export default MeetingsPage
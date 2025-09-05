import React, { useEffect, useState } from 'react';
import GetUsers from './GetUsers';
import "../css/ScheduleMeeting.css";
import { Button, Form, Container } from 'react-bootstrap';
import { BACKEND_URL } from '../constants';
import Loading from './Loading';
import { User} from '../types';

function ScheduleMeetings() {
  const [selected, setSelected] = useState({
    "date": "",
    "index": ""
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [meetingDetails, setMeetingDetails] = useState({
    "attendees": [] as string[],
    "startDate": "",
    "endDate": "",
    "startTime": "09:00",
    "endTime": "17:00",
    "duration": 0,
    "includeWeekends": false,
    "creatorEmail": ""
  })

  console.log(meetingDetails);
  const [creatorEmail, setCreatorEmail] = useState('');
  const [creatorId, setCreatorId] = useState<number | null>(null);
  const [returnMeetings, setReturnMeetings] = useState([]);
  const [meeting, setMeeting] = useState({
    "attendees": [] as string[],
    "title": "",
    "description": "",
    "location": "Google Meet",
    "timeZone": "Europe/Dublin",
    "start": "",
    "end": "",
  });

  useEffect(() => {
    fetch(`${BACKEND_URL}users/me`, {
        method: 'GET',
        credentials: 'include',
    })
    .then(res => res.json())
    .then((user: User) => {
      const email = user.email;
      const id = user.id;
      if (email && id !== undefined) {
          setCreatorEmail(email);
          setCreatorId(id); // <-- SET ID HERE
      } else {
          setError("User email or ID not found");
      }
  })
  .catch(err => setError("Failed to fetch user info: " + err.message));
}, []);


  const validateFrom = () => {
    if (!meeting.title) {
        return "Please enter a title";
    }
    if (!meeting.description) {
        return "Please enter a description";
    }
    if (!meetingDetails.startDate) {
        return "Please select a start date";
    }
    if (!meetingDetails.endDate) {
        return "Please select an end date";
    }
    if (meetingDetails.startDate > meetingDetails.endDate) {
        return "Start date must be before end date";
    }
    if (!meetingDetails.duration) {
        return "Please select a duration";
    }
    if (meetingDetails.attendees.length < 1) {
      return "Please select at least one attendees";
    }
    return null;
  }

  const suggestMeetings = (e: React.FormEvent) => {
    setLoading(true);
    e.preventDefault();
    setTimeout(() => {
      let response = validateFrom();
      if (response) {
          setError(response);
          setLoading(false);
          return;
      }

      const updatedMeetingDetails = {
        ...meetingDetails,
        creatorEmail: creatorEmail,
      };

      fetch(BACKEND_URL + 'calendar/meeting/suggest', {
        method: 'POST',
        credentials: 'include', // Include cookies
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(updatedMeetingDetails),
      })
      .then(response => response.json())
      .then(data => {
        setReturnMeetings(data);
        setLoading(false);
      })
      .catch(error => {
        console.error(error);
        setLoading(false);
      });
    }, 10);
  }

  const scheduleMeeting = (e: React.FormEvent) => {
    e.preventDefault(); 
    fetch(BACKEND_URL + 'calendar/meeting', {
      method: 'POST',
      credentials: 'include', // Include cookies
      headers: {
          'Content-Type': 'application/json',
      },
      body: JSON.stringify(meeting),
    })
    .then(response => {
      if (!response.ok) {
          throw new Error(`HTTP error! Status: ${response.status}`);
      }
      window.location.href = '/project/meetings';
    })
    .catch(error => {
      console.error(error);
    });
  }

  return (
    <Container style={{display: "flex", padding: "10px"}}>
        <Container className="scheduleMeetings" style={{width: "40%", margin: "10px", padding: "10px"}} >
        <Button variant='secondary' onClick={() => window.location.href = '/project/meetings'}>Back</Button>
        <h2 style={{textAlign: "left"}}>Schedule Meeting</h2>
        <Form>
          {error && <p style={{color: "red"}}>{error}</p>}
        <Form.Group><Form.Label>Meeting Title</Form.Label>
          <Form.Control id='title' type='text' value={meeting.title} onChange={(e) => {
            setMeeting((prevMeeting) => ({
              ...prevMeeting,
              title: e.target.value
            }));
          }} />
        </Form.Group>
        <Form.Group><Form.Label>Meeting Description</Form.Label>
          <Form.Control id='description' type='text' value={meeting.description} onChange={(e) => {
            setMeeting((prevMeeting) => ({
              ...prevMeeting,
              description: e.target.value
            }));
          }} />
        </Form.Group>
        <Form.Group><Form.Label>Start Date</Form.Label>
          <Form.Control id='startDate' type='date' value={meetingDetails.startDate} onChange={(e) => {
               setMeetingDetails((prev) => ({
                ...prev,
                startDate: e.target.value
               }))
          }} />
          </Form.Group>
          <Form.Group>        
            <Form.Label>End Date</Form.Label>
            <Form.Control id='endDate' type='date' value={meetingDetails.endDate} onChange={(e) => {
            setMeetingDetails((prev) => ({
              ...prev,
              endDate: e.target.value
            }))     
          }} />
          </Form.Group>
        {/* <Form.Group className="times">
          <Form.Label>Start Time</Form.Label>
          <Form.Control id='startTime' type='time' value={meetingDetails.startTime} onChange={(e) => {
            setMeetingDetails((prev) => ({
              ...prev,
              startTime: e.target.value
            }))
          }} />
          <Form.Label>End Time</Form.Label>
          <Form.Control id='endTime' type='time' value={meetingDetails.endTime} onChange={(e) => {
            setMeetingDetails((prev) => ({
              ...prev,
              endTime: e.target.value
            }))
          }} />
        </Form.Group> */}
        <Form.Group className="duration">
          <Form.Label>Duration: {meetingDetails.duration} minutes</Form.Label>
          <Form.Range
              min={15}
              max={120}
              step={15}
              value={meetingDetails.duration}
              onChange={(e) => {
                setMeetingDetails((prevMeeting) => ({
                  ...prevMeeting,
                  duration: parseInt(e.target.value)
                }));
              }}
         />
      </Form.Group>
          <Form.Group className="attendees">
          <Form.Label>Attendees</Form.Label>
          <br />
          <span>
          <GetUsers
              id="attendees"
              multiple={true}
              excludeUsers={creatorId !== null ? [creatorId] : []}
              returnVal="email"
              value={meetingDetails.attendees}
              onChange={(selectedOptions: any) => {
                  const selectedValues = selectedOptions
                    ? selectedOptions.map((option: any) => option.value)
                    : [];
                  setMeetingDetails((prevMeeting) => ({
                    ...prevMeeting,
                    attendees: selectedValues,
                  }));
              }}
          />
          </span>
        </Form.Group>
        <Form.Group className="includeWeekends">
            <Form.Label>Include Weekends</Form.Label>
            <Form.Check
              type="checkbox"
              id="includeWeekends"
              checked={meetingDetails.includeWeekends}
              onChange={(e) => {
                const checked = (e.target as HTMLInputElement).checked;
                setMeetingDetails(prev => ({
                  ...prev,
                  includeWeekends: checked
                }));
              }}
            />
          </Form.Group>
          <Button style={{marginTop: "10px"}} onClick={(e) => suggestMeetings(e)}>Submit</Button>
        </Form>
        </Container>
        <Container>
        {returnMeetings.length > 0 && <Container className="meetingOptions">
          <h2 style={{textAlign: "center"}}>Meeting Options</h2>
          <Container className="dates">
          {returnMeetings.map((date: any, index) => (
            <Container className='date' key={index}>
              <h3>{date.date}</h3>
              <Container className='slots'>
                {date.slots.sort((a: any, b: any) =>
                  a.startTime.localeCompare(b.startTime)
                ).map((slot: any, index: any) => (
                  <Container className={date.date == selected.date && index.toString() == selected.index ? 'selectedSlot' : 'slot'} key={index} onClick={() => {
                    setMeeting({
                      ...meeting,
                      start: date.date + "T" + slot.startTime + ":00",
                      end: date.date + "T" + slot.endTime + ":00",
                      attendees: slot.availableEmails
                    });
                    setSelected({
                      "date": date.date,
                      "index": index
                    });
                  }}>
                    <Container style={{display: "flex"}}>
                      <h4>{slot.startTime}</h4>
                      <h4>-</h4>
                      <h4>{slot.endTime}</h4>
                    </Container>
                    {/* <Container className='available'>
                    {slot.availableEmails.length > 0 && <Container>
                      <h5>Available</h5>
                      {slot.availableEmails.map((user: any, index: any) => (
                        <p key={index}>{user}</p>
                      ))}
                    </Container>}
                    </Container> */}
                    <Container className='unavailable'>
                    {slot.unavailableEmails.length > 0 && <Container>
                      <h5>Unavailable</h5>
                      {slot.unavailableEmails.map((user: any, index: any) => (
                        <p key={index}>{user}</p>
                    ))}
                    </Container>}
                    </Container>
                  </Container>
                ))}
              </Container>
            </Container>
          ), [])}
          </Container>
          <Button onClick={(e) => scheduleMeeting(e)}>Schedule Meeting</Button>
        </Container>}
        </Container>
        <Loading isLoading={loading} />
    </Container>
  )
}

export default ScheduleMeetings
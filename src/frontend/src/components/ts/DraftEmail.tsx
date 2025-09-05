import { useState } from 'react';
import Markdown from 'markdown-to-jsx'
import { Button, Form } from 'react-bootstrap';
import "../css/DraftEmail.css";

interface Response {
    choices: any[];
    created: number;
    id: string;
    model: string;
    object: string;
    provider: string;
    
}

function DraftEmail() {
    const API_KEY = process.env.REACT_APP_OPENROUTER_API_KEY;
    const [prompt, setPrompt] = useState('');
    const [email, setEmail] = useState('');
    const [isLoading, setIsLoading] = useState(false);
    const [error, setError] = useState('');

    const validateFrom = () => {
      if (!prompt) {
          return "Please enter a prompt";
      }
      return null;
    }

    const handleSubmit = () => {
        setIsLoading(true);
        setTimeout(() => {
          let response = validateFrom();
          if (response) {
              setError(response);
              setIsLoading(false);
              return;
          }
          fetch("https://openrouter.ai/api/v1/chat/completions", {
            method: "POST",
            headers: {
              "Authorization": "Bearer " + API_KEY,
              "Content-Type": "application/json"
            },
            body: JSON.stringify({
              "model": "mistralai/mistral-small-3.1-24b-instruct:free",
              "messages": [
                {
                  "role": "user",
                  "content": [
                    {
                      "type": "text",
                      "text": "Generate a short email draft for the following: " + prompt + "\n There will be no further changes to the email. The subject should be the first line and the last line should be the kind regards."
                    },
                  ]
                }
              ]
            })
          })
          .then(response => {
              if (!response.ok) {
                  throw new Error(`HTTP error! Status: ${response.status}`);
              }
              return response.json(); // Parse JSON response
          })
          .then((data: Response) => {
              console.log(data);
              setEmail(data.choices[0].message.content); // Set company data
              setIsLoading(false);
          })
          .catch(err => {
              console.error(err);
              setIsLoading(false);
          });
        }, 1000);
    }

  return (
    <div className='draftEmail'>
        {isLoading ? <p>Loading...</p> : <div className="prompt">
            <h2>Create Email</h2>
            <Form>
              <Form.Group className="mb-3" controlId="exampleForm.ControlTextarea1">
                {error && <p className="error">{error}</p>}
                <Form.Control as="textarea" placeholder='Enter some text describing what the email should be about...' rows={14} onChange={(e) => setPrompt(e.target.value)} />
              </Form.Group>
              <Button variant="primary" onClick={handleSubmit}>Submit</Button>
            </Form>
        </div>}
        {email && <div>
            <h2>Generated Email</h2>
            <div className='generatedEmail'>
                <Markdown>{email.replace(/\[(.*?)\]/g, function(match, p1) {
                  // Wrap the captured text (p1) in a span with the "highlight" class
                  return '<span class="highlight">[' + p1 + ']</span>';
                })}</Markdown>
            </div>   
        </div>}
    </div>
  )
}

export default DraftEmail
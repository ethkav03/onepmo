import { useState, useEffect } from "react";


function TestConnection() {
    const [greeting, setGreeting] = useState<String | null>(null);
    const [loading, setLoading] = useState(false); 

    useEffect(() => {
      setLoading(true);
  
      fetch('api/greeting')
          .then(response => {
              if (!response.ok) {
                  throw new Error('Network response was not ok');
              }
              return response.text();  
          })
          .then(data => {
              setGreeting(data);
              setLoading(false);
          })
          .catch(error => {
              console.error("Error fetching data: ", error);
              setLoading(false);
          });
  }, []);
  
    
      if (loading) {
        return <p>Loading...</p>;
      }

    return (
        <div className="App">
            <h1>Testing</h1>
            <h2>{greeting ? greeting : "Loading..."}</h2> {}
        </div>
    );
}

export default TestConnection
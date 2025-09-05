// import { error } from 'console';
import React, { useState, useEffect } from 'react'

// interface Greeting {
//     message: string;
// }

function Hello() {
    const [greeting, setGreeting] = useState([]);
    const [loading, setLoading] = useState(false); 

    // useEffect(() => {
    //     fetch("http://localhost:8080/api/greeting")
    //         .then(response => {
    //             if (!response.ok) {
    //                 throw new Error('Network response was not ok');
    //             }
    //             return response.json(); 
    //         })
    //         .then((data: Greeting) => {  
    //             setGreeting(data);  
    //         })
    //         .catch(error => {
    //             console.error("Error fetching data: ", error);
    //         });
    // }, []);

    useEffect(() => {
        setLoading(true);
    
        fetch('http://localhost:8080/api/greeting')
          .then(response => response.json())
          .then(data => {
            setGreeting(data);
            setLoading(false);
          })
          .catch(error => {
            console.error("Error fetching data" , error);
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

export default Hello;

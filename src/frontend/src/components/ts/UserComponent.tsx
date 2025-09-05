import { useEffect, useState } from 'react';
import { User } from '../types';
import { BACKEND_URL } from '../constants';

interface Props {
    userId: string;
}

function UserComponent(props: Props) {
    const { userId } = props;

    const [user, setUser] = useState<any>();
    const [loading, setLoading] = useState(false);

    useEffect(() => {
        if (user === undefined) {
            setLoading(true);
            fetch(BACKEND_URL + "users/id/" + userId, {
                method: "GET",
                credentials: "include",
                headers: {
                    "Content-Type": "application/json",
                },
            })
            .then(response => response.json())
            .then(data => {
                setUser(data);
                setLoading(false);
            })
            .catch(err => {
                console.log(err);
                setLoading(false);
            });
        }
    })

    if (loading) {
        return <p>Loading...</p>;
    }
    
    return (
        <div>
            {user ? (
                <div>
                    {/* <img src={user.picture} alt={user.firstName} /> */}
                    <p>{user.lastName}, {user.firstName}</p>
                </div>
            ) : (
                <p>User not available</p>
            )}
        </div>
    )
}

export default UserComponent
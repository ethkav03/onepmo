import { useEffect, useState } from "react";
import { User } from "../types";
import { Container} from "react-bootstrap";
import { BACKEND_URL } from "../constants";
import Select from 'react-select';

interface Props {
    id: string;
    multiple: boolean;
    excludeUsers: number[];
    value: string | string[];
    onChange: (e: any) => void;
    returnVal: string;
    projectId?: string; 
    projectOnly?: boolean;
}


export function GetUsersNew(props: Props): JSX.Element {
    const { id, multiple, excludeUsers, value, onChange, returnVal, projectId, projectOnly } = props;
    const [users, setUsers] = useState<User[]>([]);
    const [isLoading, setIsLoading] = useState<boolean>(false);

    useEffect(() => {
        setIsLoading(true);
        let fetchUrl = "";

        if (projectOnly && projectId) {
            fetchUrl = `${BACKEND_URL}${localStorage.getItem("companyId")}/projects/${projectId}/users`;
        } else {
            fetchUrl = `${BACKEND_URL}company/${localStorage.getItem("companyId")}/users`;
        }

        fetch(fetchUrl, {
            method: "GET",
            credentials: "include",
            headers: { "Content-Type": "application/json" },
        })
        .then(response => response.json())
        .then(data => {
            setUsers(data.filter((user: User) => !excludeUsers.includes(user.id)));
            setIsLoading(false);
        })
        .catch(error => {
            console.error("Error fetching users: ", error);
            setIsLoading(false);
        });
    }, [excludeUsers]);

    if (isLoading) {
        return <Container>Loading users...</Container>;
    }

    const options = users.map(user => ({
        value: returnVal === "id" ? user.id.toString() : user.email,
        label: `${user.firstName} ${user.lastName}`
    }));

    return (
       <Select
  id={id}
  isMulti={multiple}
  options={options}
  value={
    multiple
      ? options.filter(option => (props.value as string[]).includes(option.value))
      : options.find(option => option.value === (props.value as string)) || null
  }
  onChange={(selectedOption) => props.onChange(selectedOption)}
  placeholder="Select users..."
/>

      
    );
}

export default GetUsersNew;

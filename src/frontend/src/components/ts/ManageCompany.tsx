import React, { useEffect, useState } from 'react';
import { User }  from '../types';
import { BACKEND_URL } from '../constants';
import { Button } from 'react-bootstrap';
import Loading from './Loading';

interface Props {
  companyId: String | null;
}

const ManageCompany: React.FC<Props> = (props) => {
  const { companyId } = props;
  const [currentUsers, setCurrentUsers] = useState<User[]>([]);
  const [departments, setDepartments] = useState([]);
  const [selected, setSelected] = useState('');
  const [editDepartment, setEditDepartment] = useState('');
  const [newDepName, setNewDepName] = useState('');
  const [newDepartment, setNewDepartment] = useState('');
  const [removeList, setRemoveList] = useState<User[]>([]);
  const [addList, setAddList] = useState<User[]>([]);
  const [searchTerm, setSearchTerm] = useState('');
  const [searchResults, setSearchResults] = useState<User[]>([]);
  const [loading, setLoading] = useState(false);
  const [view, setView] = useState('admins');

  useEffect(() => {
    // Ensure companyId is valid before fetching
    if (!companyId) {
      console.error('Company ID is missing or invalid.');
      return;
    }

    fetch(BACKEND_URL + `company/${companyId}/users`, {
      method: 'GET',
      credentials: 'include',
    })
      .then(async response => {
        if (!response.ok) {
          const errorText = await response.text();
          console.error("Error response from server:", errorText);
          throw new Error(`Failed to fetch users: ${response.status} ${response.statusText}`);
        }
        return response.json();
      })
      .then(data => {
        console.log("Fetched users:", data);
        if (Array.isArray(data)) {
          setCurrentUsers(data);
        } else {
          console.error("Unexpected data format:", data);
          setCurrentUsers([]); // Set to an empty array to avoid errors
        }
      })
      .catch(err => {
        console.error("Failed to fetch company users:", err);
      });
  }, [companyId]);

  useEffect(() => {
    fetch(BACKEND_URL + companyId + "/departments", {
      method: 'GET',
      credentials: 'include',
    })
    .then(res => res.json())
    .then(data => setDepartments(data))
    .catch(err => console.error('Search error', err))
  })

  useEffect(() => {
    // Begin fetching once the search term is at least 2 characters long
    if (searchTerm.length > 1) {
        fetch( BACKEND_URL + `users/search?query=${encodeURIComponent(searchTerm)}`, {
          method: 'GET',
          credentials: 'include',
        })
        .then(res => res.json())
        .then(data => setSearchResults(data))
        .catch(err => console.error('Search error', err));
    } else {
      setSearchResults([]);
    }
  }, [searchTerm]);

  const handleRemove = (user: User) => {
    // Append the user to the remove list
    setRemoveList(prev => [...prev, user]);
    // Remove the user from current users
    setCurrentUsers(prev => prev.filter(u => u.id !== user.id));
  };

  const undoRemove = (user: User) => {
    // Remove the user from the remove list
    setRemoveList(prev => prev.filter(u => u.id !== user.id));
    // Add the user back to current users
    setCurrentUsers(prev => [...prev, user]);
  };

  const addUser = (user: User) => {
    // Check if the user is already in the add list to avoid duplicates
    if (!addList.find(u => u.id === user.id)) {
      // Append the user to the add list
      setAddList(prev => [...prev, user]);
    }
  };

  const removeFromAddList = (user: User) => {
    setAddList(prev => prev.filter(u => u.id !== user.id));
  };

  const createDepartment = () => {
    setLoading(true);
    setTimeout(() => {
      fetch(BACKEND_URL + companyId + "/departments", {
        method: "POST",
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(newDepartment),
      })
      .then(res => {
        console.log(res);
        setLoading(false);
      })
      .catch(err => {
        console.log(err);
        setLoading(false);
      })
    })
  }

  const submitEditDepartment = (id: string | number) => {
    setLoading(true);
    setTimeout(() => {
      fetch(BACKEND_URL + companyId + "/departments/" + id, {
        method: "PUT",
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(newDepName),
      })
      .then(res => {
        console.log(res);
        setEditDepartment('');
        setLoading(false);
      })
      .catch(err => {
        console.log(err);
        setLoading(false);
      })
    })
  }

  const handleSubmit = () => {
    setLoading(true);
    setTimeout(() => {
      const initialIds = currentUsers.map(u => u.id);
      const removedIds = removeList.map(u => u.id);
      const addedIds = addList.map(u => u.id);

      // Keep ids that are not in removedIds 
      // Use a set to avoid duplicates from addedIds
      const finalIds = Array.from(new Set([
        ...initialIds.filter(id => !removedIds.includes(id)),
        ...addedIds,
      ]));

      fetch( BACKEND_URL + `company/${companyId}/members`, {
        method: 'PUT',
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(finalIds),
      })
      .then(res => {
        if (!res.ok) throw new Error('Failed to update members');
        setLoading(false);
        window.location.reload();
      })
      .catch(err => {
        console.error(err);
        setLoading(false);
      });
    }, 10)
  };

  const addDepartment = (e: React.FormEvent, userId: string, department: any) => {
    e.preventDefault();
    setLoading(true);
  
    const user = currentUsers.find(u => u.id.toString() === userId);
    const existingDepartmentNames = user?.departmentNames || [];
  
    const updatedDepartmentNames = [...existingDepartmentNames, department.name];
  
    fetch(BACKEND_URL + "users/" + userId + "/department", {
      method: "PUT",
      credentials: "include",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(updatedDepartmentNames),
    })
    .then(res => {
      if (!res.ok) throw new Error('Failed to update department');
      setCurrentUsers(prevUsers => 
        prevUsers.map(user => {
          if (user.id.toString() === userId) {
            return {
              ...user,
              departmentNames: updatedDepartmentNames,
            };
          }
          return user;
        })
      );
      setLoading(false);
    })
    .catch(err => {
      console.error(err);
      setLoading(false);
    });
  }

  const removeDepartment = (department: any) => {
    fetch(BACKEND_URL + department.companyId + "/departments/" + department.id, {
      method: "DELETE",
      credentials: "include"
    })
    .then(res => console.log(res))
    .catch(err => console.error(err))
  }

  const toggleAdmin = (user: User) => {
    setLoading(true);
    setTimeout(() => {
      fetch(BACKEND_URL + "company/" + companyId + "/admin", {
        method: "PUT",
        credentials: "include",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          userId: user.id,
          bool: !user.admin
        })
      })
      .then(res => {
        console.log(res);
        window.location.reload();
        setLoading(false);
      })
      .catch(err => {
        console.error(err)
        setLoading(false);
      })
    }, 10)
  }

  const removeDepartmentFromUser = (e: React.MouseEvent, userId: string, depName: string) => {
    e.preventDefault();
    setLoading(true);
  
    const user = currentUsers.find(u => u.id.toString() === userId);
    const existingDepartmentNames = user?.departmentNames || [];
  
    const updatedDepartmentNames = existingDepartmentNames.filter(name => name !== depName);
  
    fetch(BACKEND_URL + "users/" + userId + "/department", {
      method: "PUT",
      credentials: "include",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(updatedDepartmentNames),
    })
    .then(res => {
      if (!res.ok) throw new Error('Failed to update department list');
      setCurrentUsers(prevUsers => 
        prevUsers.map(user => {
          if (user.id.toString() === userId) {
            return {
              ...user,
              departmentNames: updatedDepartmentNames,
            };
          }
          return user;
        })
      );
      setLoading(false);
    })
    .catch(err => {
      console.error(err);
      setLoading(false);
    });
  }

  const fullName = (user: User) => `${user.firstName} ${user.lastName}`;
  
  if (!companyId) {
    return <div className="container my-4"><h2>Error: Company ID is missing. Please try again.</h2></div>;
  }

  return (
    <div style={{height: "90vh", padding: "1rem"}}>
    <div>
      <h1>Manage Company</h1>
      <Button style={{borderRadius: '0'}} className={view === 'admins' ? "btn-success" : "btn-secondary"} onClick={() => setView('admins')}>Administrators</Button>
      <Button style={{borderRadius: '0'}} className={view === 'departments' ? "btn-success" : "btn-secondary"} onClick={() => setView('departments')}>Departments</Button>
      <Button style={{borderRadius: '0'}} className={view === 'members' ? "btn-success" : "btn-secondary"} onClick={() => setView('members')}>Members</Button>
      <Button style={{borderRadius: '0'}} className={view === 'users' ? "btn-success" : "btn-secondary"} onClick={() => setView('users')}>Users</Button>
    </div>
    <div style={{border: "2px solid green", height: "70vh"}}>
    {view === 'members' && <div className="container my-4">
      <h2>Manage Company Members</h2>
      <div className="row" style={{overflowY: "scroll"}}>

        {/* Current members list  */}
        <div className="col-md-4">
          <h5>Current Members</h5>
          <ul className="list-group" style={{overflowY: "scroll", height: "50vh"}}>
            {currentUsers.map(user => (
              <li key={user.id} className="list-group-item d-flex justify-content-between align-items-center">
                <span>{fullName(user)} {user.email}</span>
                <button className="btn btn-sm btn-danger" onClick={() => handleRemove(user)}>Remove</button>
              </li>
            ))}
          </ul>
        </div>

        {/* Remove members list  */}
        <div className="col-md-4">
          <h5>Removed Users</h5>
          <ul className="list-group" style={{overflowY: "scroll", height: "50vh"}}>
            {removeList.map(user => (
              <li key={user.id} className="list-group-item d-flex justify-content-between align-items-center">
                <span>
                  <p>{fullName(user)} {user.admin && '(Admin)'}</p>
                  <p>{user.email}</p>
                </span>
                <button className="btn btn-sm btn-secondary" onClick={() => undoRemove(user)}>Undo</button>
              </li>
            ))}
          </ul>
        </div>

        {/* Add members list */}
        <div className="col-md-4" style={{height: "55vh", overflowY: "scroll"}}>
          <h5>Add Users</h5>
          <input
            type="text"
            className="form-control mb-2"
            placeholder="Search by email..."
            value={searchTerm}
            onChange={e => setSearchTerm(e.target.value)}
          />
          {searchResults.length > 0 && (
            <ul className="list-group mb-2" style={{overflowY: "scroll"}}>
              {searchResults.map(user => (
                <li key={user.id} className="list-group-item d-flex justify-content-between align-items-center">
                  <span>{fullName(user)} ({user.email})</span>
                  <button className="btn btn-sm btn-primary" onClick={() => addUser(user)}>Add</button>
                </li>
              ))}
            </ul>
          )}
          <h6>Users to Add</h6>
          <ul className="list-group" style={{overflowY: "scroll"}}>
            {addList.map(user => (
              <li key={user.id} className="list-group-item d-flex justify-content-between align-items-center">
                <span>{fullName(user)} ({user.email})</span>
                <button className="btn btn-sm btn-danger" onClick={() => removeFromAddList(user)}>Remove</button>
              </li>
            ))}
          </ul>
        </div>
      </div>
    </div>}
    {view === 'departments' && <div className="container my-4">
      <h2>Manage Company Departments</h2>
      <div className="row">

        {/* Current members list  */}
        <div className="col-md-6">
          <h5>Current Departments</h5>
          <ul className="list-group" style={{overflowY: "scroll", height: "50vh"}}>
            {departments?.map((department: any) => (
              <li key={department.id} className="list-group-item d-flex justify-content-between align-items-center">
                
                {editDepartment == department.id ? <input value={newDepName} onChange={(e) => setNewDepName(e.target.value)} /> : <span>{department.name}</span>}
                {
                editDepartment == department.id
                ? <span style={{display: "flex", gap: "1rem"}}>
                  <button className="btn btn-sm btn-primary" onClick={() => submitEditDepartment(department.id)}>Submit</button>
                  <button className="btn btn-sm btn-secondary" onClick={() => setEditDepartment('')}>Cancel</button>
                </span>
                : <span style={{display: "flex", gap: "1rem"}}>
                    <button className="btn btn-sm btn-primary" onClick={() => {
                      setNewDepName(department.name);
                      setEditDepartment(department.id);
                    }}>Edit</button>
                    <button className="btn btn-sm btn-danger" onClick={() => removeDepartment(department)}>Remove</button>
                  </span>}
              </li>
            ))}
          </ul>
        </div>

        {/* Add departments list */}
        <div className="col-md-6">
          <h5>Create Departments</h5>
          <input
            type="text"
            className="form-control mb-2"
            placeholder="Department name..."
            value={newDepartment}
            onChange={e => setNewDepartment(e.target.value)}
          />
          <button className='btn btn-sm btn-primary' onClick={createDepartment}>Submit</button>
        </div>
      </div>
    </div>}
    {view === 'admins' && <div className="container my-4">
      <h2>Manage Company Administrators</h2>
      <div className="row">
        {/* Current admins list  */}
        <div className="col-md-6">
          <h5>Current Administrators</h5>
          <ul className="list-group" style={{overflowY: "scroll", height: "50vh"}}>
            {currentUsers?.filter(user => user.admin).map((user: any) => (
              <li key={user.id} className="list-group-item d-flex justify-content-between align-items-center">
                <span>{fullName(user)} ({user.email})</span>
                <button className="btn btn-sm btn-danger" onClick={() => toggleAdmin(user)}>Remove</button>
              </li>
            ))}
          </ul>
        </div>
        <div className="col-md-6">
          <h5>Non-Administrators</h5>
          <ul className="list-group" style={{overflowY: "scroll", height: "50vh"}}>
            {currentUsers?.filter(user => !user.admin).map((user: any) => (
              <li key={user.id} className="list-group-item d-flex justify-content-between align-items-center">
                <span>{fullName(user)} ({user.email})</span>
                <button className="btn btn-sm btn-success" onClick={() => toggleAdmin(user)}>Add</button>
              </li>
            ))}
          </ul>
        </div>
      </div>

    {/* Add admins list */}
    </div>}
    {view === 'users' && <div className="container my-4">
      <h2>Manage User Departments</h2>
      <div className="row" style={{display: "flex", gap: "1rem"}}>
        <div>
          <h5>Select Member</h5>
          <select value={selected} onChange={(e) => setSelected(e.target.value)} className="list-group-item d-flex justify-content-between align-items-center">
            <option value=""></option>
            {currentUsers.map((user) => (
              <option key={user.id} value={user.id} className="list-group-item d-flex justify-content-between align-items-center">
                {fullName(user)}
              </option>
            ))}
          </select>
        </div>
        <div style={{display: "flex", gap: "1rem"}}>
          <div style={{width: "50%"}}>
            <h5>Current Departments</h5>
            <ul className="list-group" style={{ overflowY: "scroll", height: "50vh" }}>
              {currentUsers.find(user => user.id.toString() === selected)?.departmentNames?.map((depName: string, index: number) => (
                <li key={index} className="list-group-item d-flex justify-content-between align-items-center">
                  <span>{depName}</span>
                  <Button 
                    className="btn btn-sm btn-danger" onClick={(e) => removeDepartmentFromUser(e, selected, depName)}>Remove
                  </Button>
                </li>
              ))}
            </ul>
          </div>
          <div style={{width: "50%"}}>
            <h5>Add Departments</h5>
            <ul className="list-group" style={{overflowY: "scroll", height: "50vh"}}>
              {departments
                .filter((department: any) => {
                  const user = currentUsers.find(u => u.id.toString() === selected);
                  const userDepartmentNames = user?.departmentNames || [];
                  return !userDepartmentNames.includes(department.name);
                })
                .map((department: any) => (
                  <li key={department.id} className="list-group-item d-flex justify-content-between align-items-center">
                    <span style={{display: "flex", justifyContent: "space-between", width: "100%"}}>
                      {department.name}
                      <Button className='btn btn-sm btn-primary' onClick={(e) => addDepartment(e, selected, department)}>Add</Button>
                    </span>
                  </li>
                ))}
            </ul>
          </div>
        </div>
      </div>
    </div>}
    </div>
    <div className="mt-4" style={{position: "fixed", bottom: "2rem", left: "2rem"}}>
        <button className="btn btn-success" onClick={handleSubmit}>
          Save Changes
        </button>
      </div>
    <Loading isLoading={loading} />
    </div>
  );
};

export default ManageCompany;

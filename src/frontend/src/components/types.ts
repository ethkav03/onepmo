export type Id = string | number;

export type Column = {
  id: Id;
  title: string;
};

export type Task = {
  taskHeader: string;
  taskDescription: string;
  due: string;
  status: Status;
  assignedTo: string[];
}

export type DisplayTask = {
  id: Id;
  taskHeader: string;
  taskDescription: string;
  due: string;
  status: Status;
  assignedTo: string[];
}

export type User = {
  id: number;
  firstName: string ;
  lastName: string ;
  email: string ;
  picture: string ;
  departmentNames: string[] ;
  companyId: Number ;
  admin: Boolean ;
}

export type Project = {
  projectCode: string ,
  projectName: string ,
  projectLead: number,
  projectApprover: number,
  description: string ,
  due: string,
  members: number[],
  department: string,
}

export type Meeting = {
  title: string,
  description: string,
  location: string,
  start: string,
  end: string,
  timeZone: string,
  attendees: string[],
}

export enum Status {
  NEW = "NEW",
  BLOCKED = "BLOCKED",
  ACTIVE = "ACTIVE",
  REVIEW = "REVIEW",
  CLOSED = "CLOSED",
}

import { Task } from "./types";


export interface Company {
  id: number;
  name: string;
  departmentNames: string[];
  projectIds: number[];
  members: string[];
}

export interface Project {
  id: number;
  projectCode: string;
  projectName: string;
  projectLead: number;
  projectApprover: number;
  description: string;
  createdById: number;
  due: string;
  members: number[];
  department: string;
  companyId: number;
  created: string;
  meetingTranscripts: string[];
  tasks: Task[];
  isApproved: boolean;
}
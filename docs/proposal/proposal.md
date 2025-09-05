# School of Computing &mdash; Year 4 Project Proposal Form

## SECTION A

|                     |                   |
|---------------------|-------------------|
|Project Title:       | Project Management Office            |
|Student 1 Name:      | Ethan Kavanagh            |
|Student 1 ID:        | 21344873            |
|Student 2 Name:      | Jamie Kavanagh            |
|Student 2 ID:        | 21403382            |
|Project Supervisor:  | Paul M. Clark            |

## SECTION B

### Introduction

The aim of this project is to develop a Project Management suite, designed to enhance the management of project life cycles while making the process easier and more convenient. This project will provide users with an integrated set of tools that simplify and automate routine tasks. This will allow them to focus on the core objectives as opposed to the time consuming overheads.

### Outline

The PMO suite will serve as a centralised hub for managing projects from creation to completion. Key features will include:

- **Task Management**
- **Email Automation**
- **Meeting Scheduling**
- **Progress Tracking**
- **AI Integration**

### Background

This project idea comes from experience during our work placement, where interactions between project managers and multiple employees revealed the problems they faced by wasting countless hours on mundane and tedious tasks. The day to day tasks such as drafting emails, scheduling meetings, and updating project status are quite tedious and time-consuming. These tasks divert their attention away from focusing on the project itself.

Our goal is to address these areas of frustration by developing a solution that not only centralises project management but also leverages AI to automate repetitive tasks. Doing this will allow team members to dedicate more focus to the project which will enhance their productivity.

### Achievements


#### Functions


- **Create and assign tasks**: Users can create tasks, assign them to specific team members, and track their status.
- **Assign priority to tasks**: Users can prioritise tasks (e.g., high, medium, low) to indicate importance and deadlines.
- **Track task progress**: Users will have access to a dashboard that shows task progress, including pending, in-progress, and completed tasks.
- **Manage deadlines**: The system will allow users to set deadlines for tasks, with reminders and notifications when deadlines are approaching or missed.
- **Schedule meetings**: Users will be able to schedule meetings based on availability, integrating with email systems (Gmail) to automatically create and send calendar invites.
- **Generate meeting minutes**: AI agents will summarise Zoom calls, providing concise overviews of key points, tasks, and decisions made in meeting.
- **Meeting Preparation**: Generate a summary of the latest actions (updates on completed/ongoing tasks) on the project, and a summary of the previous meeting, and display them for the project team for the next meeting.
- **AI assistance for drafting emails**: An AI-powered assistant that drafts emails based on the user’s writing style, reducing time spent on communication.
- **Task Items Generation**: Create draft task items based on meeting minutes/email feed.
- **Collaborative features**: Users will be able to comment on tasks and communicate directly by integrating with a chat platform (Slack). Users will have the option to mute Slack activity from directly inside the PMO


#### Users


- **Project Managers**: Will use the system to assign and track tasks, schedule meetings, and oversee team productivity.
- **Team Members**: Will receive assigned tasks, update their status, communicate with project managers, and manage their daily workload.
- **Executives/Stakeholders**: Will use reporting features to get high-level summaries of project progress, including key deliverables and timelines.
- **AI Agents**: The agents will automate administrative tasks such as email drafting, meeting scheduling, and summarising communications, overall reducing the manual workload for users.


### Justification

This project management suite will be useful for individuals and teams working in enterprise environments with a multitude of assigned tasks. Specifically, it will provide benefits in the following areas:

- **Enterprise Teams**: It will help streamline task management in large organisations where multiple team members are assigned different tasks across various projects. Project managers can easily track progress, assign priorities, and ensure deadlines are met.
- **Task Overload**: For teams or individuals overwhelmed by numerous tasks, the suite will help prioritise work, improve productivity, and reduce the burden of manual task tracking.
- **Remote Collaboration**: With built-in support for meeting scheduling, email summarization, and Zoom call summaries, it will improve communication and collaboration for remote or hybrid teams.
- **Automation**: AI-powered agents will automate repetitive tasks such as email drafting, meeting scheduling, and task summarisation. This will save time and allow users to focus on higher-value work.
- **Reporting and Accountability**: Executives and stakeholders will find the app useful for viewing progress of a project through latest updates, summaries and status of individual tasks.

By reducing the manual workload, improving task visibility, and fostering better communication, the management suite will be a valuable tool for enterprises looking to boost efficiency and performance.

### Programming language(s)

- Java (Backend)
- Typescript (Frontend)
- SQL (Database)
- Python (LM's)


### Programming tools / Tech stack

- **Javac**: Java Compiler
- **Spring Boot**: Backend
- **React**: Frontend
- **Maven/Gradle**: CI/CD Tool
- **PostgreSQL**: Database
- **AWS**: Hosting Server
- **Google Calendar API**: Import user calendar and schedule meetings
- **Google Meets API**: Import meeting transcripts
- **Gmail API**: Import user emails
- **Discord/Slack API**: Implement chat function
- **Postman**: API Testing tool
- **Axe Devtools**: UI Testing tool

### Learning Challenges

- Java
- Typescript
- SpringBoot
- Language Models (hugging face, ChatGPT, Google Palm, cohere, anthropic claude)
- IntelliJ IDEA
- APIs

### Breakdown of work

#### Ethan

- OAuth 2.0 Set Up
- Fine-tuning Language Models
- Object Class Design
- Database setup
- Basic PMO Functions
- Calendar, Email Integration
- Integrating chat platform 
- Frontend Design

#### Jamie

- Fine-tuning Language Models
- Email Drafting Function
- Email Scanning and Anonymisation
- Frontend/backend Communication
- Basic PMO Functions
- LM Agents
- Setting up LM Microservices
- Frontend Design

### High-level Architecture Diagram
<p align="center">
  <img src="./res/OnePMO_Architecture_Diagram.png">
</p>
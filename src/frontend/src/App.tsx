
import { BrowserRouter, Routes, Route } from "react-router-dom";
import CreateProject from './components/ts/CreateProject';
import ProjectPage from './components/ts/ProjectPage';
import Login from "./components/ts/Login";
import AppNavbar from './components/ts/Navbar';
import TasksPage from './components/ts/TasksPage';
import Dashboard from "./api/dashboard";
import MeetingsPage from "./components/ts/MeetingsPage";
import ScheduleMeetings from "./components/ts/ScheduleMeetings";
import ViewTranscripts from "./components/ts/ViewTranscripts";
import ManageCompany from "./components/ts/ManageCompany";
import "./App.css";
import DraftEmail from "./components/ts/DraftEmail";
import Company from "./components/ts/Company";

function App() {
    return (
      <div className="app">
        <BrowserRouter>
          {window.location.pathname !== "/" && <AppNavbar />}
          <Routes>
            <Route index element={<Login />} />
            <Route path="/dashboard" element={<Dashboard />} />
            <Route path="/company" element={<Company />} />
            <Route path="/create-project" element={<CreateProject />} />
            <Route path="/project" element={<ProjectPage projectId={localStorage.getItem('projectId')} />} />
            <Route path="/project/tasks" element={<TasksPage />} />
            <Route path="/project/meetings" element={<MeetingsPage />} />
            <Route path="/project/meetings/schedule" element={<ScheduleMeetings />} />
            <Route path="/draft-email" element={<DraftEmail />} />
            <Route path="/project/meetings/transcripts" element={<ViewTranscripts />} />
            <Route path="/dashboard/members" element={<ManageCompany companyId={localStorage.getItem('companyId')}/>} />
          </Routes>
        </BrowserRouter>
      </div>
    )
}

export default App;


import { useState } from 'react';
import Sidebar from '../components/layout/Sidebar';
import SyllabusPage from './SyllabusPage';
import ProjectsPage from './ProjectsPage';
import ResumePage from './ResumePage';
import PracticePage from './PracticePage';
import DashboardPage from './DashboardPage';
import LiveInterviewRoom from '../components/interview/LiveInterviewRoom';

const PAGES = {
  syllabus:  <SyllabusPage />,
  projects:  <ProjectsPage />,
  resume:    <ResumePage />,
  practice:  <PracticePage />,
  interview: <LiveInterviewRoom />,
  dashboard: <DashboardPage />,
};

export default function CareerBridgeDashboard() {
  const [activePage, setActivePage] = useState('syllabus');

  return (
    <div className="flex min-h-screen bg-slate-950">
      <Sidebar activePage={activePage} onNavigate={setActivePage} />
      <main className="flex-1 p-8 overflow-auto">
        {PAGES[activePage]}
      </main>
    </div>
  );
}

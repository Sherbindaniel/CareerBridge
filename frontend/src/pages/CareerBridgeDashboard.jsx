import { useState } from 'react';
import Sidebar from '../components/layout/Sidebar';
import SyllabusPage from './SyllabusPage';
import ProjectsPage from './ProjectsPage';
import ResumePage from './ResumePage';
import PracticePage from './PracticePage';
import DashboardPage from './DashboardPage';
import AptitudeCoachPage from './AptitudeCoachPage';
import LiveInterviewRoom from '../components/interview/LiveInterviewRoom';

const PAGES = {
  syllabus:  <SyllabusPage />,
  projects:  <ProjectsPage />,
  resume:    <ResumePage />,
  practice:  <PracticePage />,
  interview: <LiveInterviewRoom />,
  aptitude:  <AptitudeCoachPage />,
  dashboard: <DashboardPage />,
};

export default function CareerBridgeDashboard() {
  const [activePage, setActivePage] = useState('syllabus');

  return (
    <div className="flex min-h-screen bg-slate-950">
      <Sidebar activePage={activePage} onNavigate={setActivePage} />
      <main className="flex-1 overflow-y-auto p-8 w-full">
        <div className="max-w-7xl mx-auto">
          {PAGES[activePage]}
        </div>
      </main>
    </div>
  );
}

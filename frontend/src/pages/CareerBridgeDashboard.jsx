import { useState } from 'react';
import Sidebar from '../components/layout/Sidebar';
import SyllabusPage from './SyllabusPage';
import ProjectsPage from './ProjectsPage';
import ResumePage from './ResumePage';
import PracticePage from './PracticePage';
import DashboardPage from './DashboardPage';
import AptitudeCoachPage from './AptitudeCoachPage';
import LiveInterviewRoom from '../components/interview/LiveInterviewRoom';

export default function CareerBridgeDashboard() {
  const [activePage, setActivePage] = useState('syllabus');

  const PAGES = {
    syllabus:  <SyllabusPage />,
    projects:  <ProjectsPage />,
    resume:    <ResumePage onNavigate={setActivePage} />,
    practice:  <PracticePage />,
    interview: <LiveInterviewRoom onNavigate={setActivePage} />,
    aptitude:  <AptitudeCoachPage onNavigate={setActivePage} />,
    dashboard: <DashboardPage />,
  };

  return (
    <div className="flex min-h-screen bg-slate-950">
      <Sidebar activePage={activePage} onNavigate={setActivePage} />
      <main className="flex-1 overflow-y-auto">
        <div className="max-w-6xl mx-auto w-full p-8">
          {PAGES[activePage]}
        </div>
      </main>
    </div>
  );
}
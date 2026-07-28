import { useState } from 'react';
import Sidebar from '../components/layout/Sidebar';
import LiveInterviewRoom from '../components/interview/LiveInterviewRoom';

function SyllabusStage() {
  const [dragging, setDragging] = useState(false);
  const [file, setFile] = useState(null);

  const handleDrop = (e) => {
    e.preventDefault();
    setDragging(false);
    const dropped = e.dataTransfer.files[0];
    if (dropped?.type === 'application/pdf') setFile(dropped);
  };

  return (
    <div className="max-w-xl">
      <h2 className="text-2xl font-bold text-white mb-2">Stage 1: Syllabus Analysis</h2>
      <p className="text-slate-400 mb-6">Upload your college syllabus PDF. Agent 1 will extract placement topics and generate your study roadmap.</p>
      <div
        onDragOver={(e) => { e.preventDefault(); setDragging(true); }}
        onDragLeave={() => setDragging(false)}
        onDrop={handleDrop}
        className={`border-2 border-dashed rounded-2xl p-12 text-center transition-all cursor-pointer
          ${dragging ? 'border-indigo-400 bg-indigo-900/20' : 'border-slate-600 hover:border-slate-500'}`}
      >
        {file ? (
          <div>
            <div className="text-4xl mb-3">📄</div>
            <p className="text-green-400 font-semibold">{file.name}</p>
            <p className="text-slate-400 text-sm mt-1">Ready to analyze</p>
          </div>
        ) : (
          <div>
            <div className="text-4xl mb-3">📂</div>
            <p className="text-slate-300 font-medium">Drag & drop your syllabus PDF here</p>
            <p className="text-slate-500 text-sm mt-2">or click to browse</p>
          </div>
        )}
      </div>
      {file && (
        <button className="mt-4 w-full py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl transition-all">
          🚀 Analyze Syllabus
        </button>
      )}
    </div>
  );
}

function PlaceholderStage({ title, description, emoji }) {
  return (
    <div className="max-w-xl">
      <h2 className="text-2xl font-bold text-white mb-2">{title}</h2>
      <p className="text-slate-400 mb-6">{description}</p>
      <div className="bg-slate-800 rounded-2xl border border-slate-700 p-12 text-center">
        <div className="text-5xl mb-4">{emoji}</div>
        <p className="text-slate-400">Complete previous stages to unlock this step.</p>
      </div>
    </div>
  );
}

const STAGE_CONTENT = {
  1: <SyllabusStage />,
  2: <PlaceholderStage title="Stage 2: Project Building" description="Agent 2 will suggest real-world projects based on your tech stack." emoji="🛠️" />,
  3: <PlaceholderStage title="Stage 3: Resume Prep" description="Agent 3 will review your resume and generate ATS score + suggestions." emoji="📄" />,
  4: null, // LiveInterviewRoom rendered separately
};

export default function CareerBridgeDashboard() {
  const [activeStep, setActiveStep] = useState(1);

  return (
    <div className="flex min-h-screen bg-slate-950">
      <Sidebar activeStep={activeStep} onStepClick={setActiveStep} />
      <main className="flex-1 p-8 overflow-auto">
        {activeStep === 4
          ? <LiveInterviewRoom />
          : STAGE_CONTENT[activeStep]
        }
      </main>
    </div>
  );
}

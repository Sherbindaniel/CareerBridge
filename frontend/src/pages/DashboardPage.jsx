import { useState, useEffect } from 'react';
import { useStudent } from '../context/StudentContext';
import { getDashboard } from '../api';

const ScoreRing = ({ score, label, color }) => (
  <div className="flex flex-col items-center gap-2">
    <div className={`relative w-20 h-20 rounded-full flex items-center justify-center border-4 ${color}`}>
      <span className="text-xl font-bold text-white">{score ?? '—'}</span>
    </div>
    <span className="text-xs text-slate-400 text-center">{label}</span>
  </div>
);

const DEMO_DASHBOARD = {
  student: { name: 'Arun Kumar', targetRole: 'Backend Developer', college: 'Anna University' },
  resume: { currentVersion: 2, atsScore: 78 },
  projects: [{ title: 'Online Examination System', status: 'Completed' }, { title: 'Team Task Manager', status: 'In Progress' }],
  latestInterview: { overallScore: 85, grammarScore: 88, technicalScore: 82, startedAt: new Date().toISOString() },
  confidence: { confidence: 76, eyeContact: 68, emotion: 'Slightly Nervous' },
  progress: { syllabusAnalyzed: true, projectsAdded: true, resumeUploaded: true, practiceCompleted: true, interviewCompleted: false },
};

export default function DashboardPage() {
  const { student } = useStudent();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetch = async () => {
      try {
        const res = await getDashboard(student?.studentId || 'demo');
        setData(res.data.data);
      } catch {
        setData(DEMO_DASHBOARD);
      } finally {
        setLoading(false);
      }
    };
    fetch();
  }, [student]);

  if (loading) return (
    <div className="flex items-center justify-center h-64">
      <div className="text-slate-400 animate-pulse">Loading dashboard...</div>
    </div>
  );

  const progress = data?.progress || {};
  const steps = [
    { key: 'syllabusAnalyzed', label: 'Syllabus Analyzed' },
    { key: 'projectsAdded', label: 'Projects Added' },
    { key: 'resumeUploaded', label: 'Resume Uploaded' },
    { key: 'practiceCompleted', label: 'Practice Done' },
    { key: 'interviewCompleted', label: 'Interview Done' },
  ];
  const completedCount = steps.filter(s => progress[s.key]).length;

  return (
    <div className="max-w-3xl flex flex-col gap-6">
      <div>
        <h2 className="text-2xl font-bold text-white">Performance Dashboard</h2>
        <p className="text-slate-400 mt-1">Your complete placement readiness report across all 6 agents.</p>
      </div>

      {/* Student Info */}
      <div className="bg-slate-900 rounded-2xl border border-slate-700 p-5 flex items-center gap-4">
        <div className="w-14 h-14 rounded-full bg-indigo-600 flex items-center justify-center text-2xl">
          {data?.student?.name?.[0] || '👤'}
        </div>
        <div>
          <p className="text-white font-semibold text-lg">{data?.student?.name}</p>
          <p className="text-slate-400 text-sm">{data?.student?.targetRole} · {data?.student?.college}</p>
        </div>
        <div className="ml-auto text-right">
          <p className="text-indigo-400 font-bold text-2xl">{completedCount}/{steps.length}</p>
          <p className="text-slate-500 text-xs">Stages Complete</p>
        </div>
      </div>

      {/* Progress Tracker */}
      <div className="bg-slate-900 rounded-2xl border border-slate-700 p-5">
        <h3 className="text-sm font-semibold text-slate-400 uppercase tracking-wider mb-4">Journey Progress</h3>
        <div className="flex items-center gap-1">
          {steps.map((step, i) => (
            <div key={step.key} className="flex items-center flex-1">
              <div className="flex flex-col items-center flex-1">
                <div className={`w-8 h-8 rounded-full flex items-center justify-center text-sm font-bold transition-all
                  ${progress[step.key] ? 'bg-green-500 text-white' : 'bg-slate-700 text-slate-400'}`}>
                  {progress[step.key] ? '✓' : i + 1}
                </div>
                <span className="text-xs text-slate-500 mt-1 text-center leading-tight">{step.label}</span>
              </div>
              {i < steps.length - 1 && (
                <div className={`h-0.5 flex-1 mb-5 ${progress[step.key] ? 'bg-green-500' : 'bg-slate-700'}`} />
              )}
            </div>
          ))}
        </div>
      </div>

      {/* Score Cards */}
      <div className="grid grid-cols-2 gap-4">
        {/* Interview Scores */}
        <div className="bg-slate-900 rounded-2xl border border-slate-700 p-5">
          <h3 className="text-sm font-semibold text-slate-400 uppercase tracking-wider mb-4">Agent 5 — Interview</h3>
          <div className="flex justify-around">
            <ScoreRing score={data?.latestInterview?.overallScore} label="Overall" color="border-indigo-500" />
            <ScoreRing score={data?.latestInterview?.technicalScore} label="Technical" color="border-blue-500" />
            <ScoreRing score={data?.latestInterview?.grammarScore} label="Grammar" color="border-purple-500" />
          </div>
        </div>

        {/* Confidence Scores */}
        <div className="bg-slate-900 rounded-2xl border border-slate-700 p-5">
          <h3 className="text-sm font-semibold text-slate-400 uppercase tracking-wider mb-4">Agent 6 — Confidence</h3>
          <div className="flex justify-around">
            <ScoreRing score={data?.confidence?.confidence} label="Confidence" color="border-green-500" />
            <ScoreRing score={data?.confidence?.eyeContact} label="Eye Contact" color="border-teal-500" />
            <div className="flex flex-col items-center gap-2">
              <div className="w-20 h-20 rounded-full bg-slate-800 border-4 border-yellow-500 flex items-center justify-center text-center px-1">
                <span className="text-xs text-yellow-400 font-medium leading-tight">{data?.confidence?.emotion}</span>
              </div>
              <span className="text-xs text-slate-400">Emotion</span>
            </div>
          </div>
        </div>
      </div>

      {/* Resume + Projects */}
      <div className="grid grid-cols-2 gap-4">
        <div className="bg-slate-900 rounded-2xl border border-slate-700 p-5">
          <h3 className="text-sm font-semibold text-slate-400 uppercase tracking-wider mb-3">Agent 3 — Resume</h3>
          <div className="flex items-center gap-4">
            <div className="text-4xl font-bold text-indigo-400">{data?.resume?.atsScore ?? '—'}</div>
            <div>
              <p className="text-white text-sm font-medium">ATS Score</p>
              <p className="text-slate-500 text-xs">Version {data?.resume?.currentVersion}</p>
            </div>
          </div>
        </div>
        <div className="bg-slate-900 rounded-2xl border border-slate-700 p-5">
          <h3 className="text-sm font-semibold text-slate-400 uppercase tracking-wider mb-3">Agent 2 — Projects</h3>
          <div className="flex flex-col gap-2">
            {data?.projects?.map((p, i) => (
              <div key={i} className="flex items-center justify-between text-sm">
                <span className="text-slate-300 truncate">{p.title}</span>
                <span className={`text-xs ml-2 flex-shrink-0 ${p.status === 'Completed' ? 'text-green-400' : 'text-yellow-400'}`}>
                  {p.status}
                </span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}

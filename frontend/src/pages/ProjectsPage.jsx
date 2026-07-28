import { useState } from 'react';
import { useStudent } from '../context/StudentContext';
import { suggestProjects } from '../api';

const DIFFICULTY_COLOR = {
  Easy: 'text-green-400 bg-green-400/10 border-green-700',
  Medium: 'text-yellow-400 bg-yellow-400/10 border-yellow-700',
  Hard: 'text-red-400 bg-red-400/10 border-red-700',
};
const STATUS_COLOR = {
  Planned: 'text-slate-400',
  'In Progress': 'text-yellow-400',
  Completed: 'text-green-400',
};

const DEMO_PROJECTS = [
  {
    projectId: '1', title: 'Online Examination System',
    description: 'Secure online exam platform with role-based access control, timer, and auto-grading.',
    difficulty: 'Medium', techStack: ['Spring Boot', 'React', 'PostgreSQL', 'JWT'], status: 'Planned', github: '',
  },
  {
    projectId: '2', title: 'Team Task Manager',
    description: 'Collaborative task management with real-time updates, assignments, and progress tracking.',
    difficulty: 'Medium', techStack: ['Spring Boot', 'React', 'WebSocket', 'PostgreSQL'], status: 'Planned', github: '',
  },
  {
    projectId: '3', title: 'Anonymous Course Feedback System',
    description: 'Anonymous feedback platform for students to rate courses with sentiment analysis.',
    difficulty: 'Easy', techStack: ['Spring Boot', 'React', 'PostgreSQL'], status: 'Planned', github: '',
  },
];

export default function ProjectsPage() {
  const { student } = useStudent();
  const [projects, setProjects] = useState([]);
  const [loading, setLoading] = useState(false);
  const [statuses, setStatuses] = useState({});

  const handleSuggest = async () => {
    setLoading(true);
    try {
      const res = await suggestProjects(student?.studentId || 'demo');
      setProjects(res.data.data.projects);
    } catch {
      setProjects(DEMO_PROJECTS);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-2xl flex flex-col gap-6">
      <div>
        <h2 className="text-2xl font-bold text-white">Agent 2 — Project Mentor</h2>
        <p className="text-slate-400 mt-1">Get AI-suggested real-world projects tailored to your tech stack and target role.</p>
      </div>

      {projects.length === 0 ? (
        <div className="bg-slate-900 rounded-2xl border border-slate-700 p-12 text-center">
          <div className="text-5xl mb-4">🛠️</div>
          <p className="text-slate-300 font-medium mb-2">No projects yet</p>
          <p className="text-slate-500 text-sm mb-6">Click below to get AI-powered project suggestions based on your profile.</p>
          <button onClick={handleSuggest} disabled={loading}
            className="px-6 py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl transition-all disabled:opacity-50">
            {loading ? '🤖 Generating...' : '✨ Suggest Projects'}
          </button>
        </div>
      ) : (
        <>
          <div className="flex flex-col gap-4">
            {projects.map((p) => (
              <div key={p.projectId} className="bg-slate-900 rounded-2xl border border-slate-700 p-5 flex flex-col gap-3">
                <div className="flex items-start justify-between gap-3">
                  <div>
                    <h3 className="text-white font-semibold">{p.title}</h3>
                    <p className="text-slate-400 text-sm mt-1">{p.description}</p>
                  </div>
                  <span className={`text-xs font-semibold px-2 py-1 rounded-full border flex-shrink-0 ${DIFFICULTY_COLOR[p.difficulty]}`}>
                    {p.difficulty}
                  </span>
                </div>
                <div className="flex flex-wrap gap-2">
                  {p.techStack.map(t => (
                    <span key={t} className="bg-slate-800 text-slate-300 text-xs px-2 py-1 rounded-md border border-slate-600">{t}</span>
                  ))}
                </div>
                <div className="flex items-center justify-between">
                  <select
                    value={statuses[p.projectId] || p.status}
                    onChange={e => setStatuses({ ...statuses, [p.projectId]: e.target.value })}
                    className="bg-slate-800 border border-slate-600 rounded-lg px-3 py-1.5 text-sm focus:outline-none focus:border-indigo-500 text-white"
                  >
                    {['Planned', 'In Progress', 'Completed'].map(s => <option key={s}>{s}</option>)}
                  </select>
                  <span className={`text-xs font-medium ${STATUS_COLOR[statuses[p.projectId] || p.status]}`}>
                    ● {statuses[p.projectId] || p.status}
                  </span>
                </div>
              </div>
            ))}
          </div>
          <button onClick={handleSuggest} disabled={loading}
            className="py-2.5 border border-indigo-600 text-indigo-400 hover:bg-indigo-900/30 font-medium rounded-xl transition-all text-sm disabled:opacity-50">
            {loading ? 'Regenerating...' : '🔄 Regenerate Suggestions'}
          </button>
        </>
      )}
    </div>
  );
}

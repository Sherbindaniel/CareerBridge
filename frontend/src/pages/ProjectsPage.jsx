import { useState, useEffect } from 'react';
import { useStudent } from '../context/StudentContext';
import { suggestProjects, getProjects } from '../api';

const DIFFICULTY_COLOR = {
  Easy: 'text-green-400 bg-green-400/10 border-green-700',
  BEGINNER: 'text-green-400 bg-green-400/10 border-green-700',
  Medium: 'text-yellow-400 bg-yellow-400/10 border-yellow-700',
  INTERMEDIATE: 'text-yellow-400 bg-yellow-400/10 border-yellow-700',
  Hard: 'text-red-400 bg-red-400/10 border-red-700',
  ADVANCED: 'text-red-400 bg-red-400/10 border-red-700',
};

const STATUS_COLOR = {
  Planned: 'text-slate-400',
  'In Progress': 'text-yellow-400',
  Completed: 'text-green-400',
};

export default function ProjectsPage() {
  const { student } = useStudent();
  const [projects, setProjects] = useState([]);
  const [mentorSummary, setMentorSummary] = useState('');
  const [loading, setLoading] = useState(false);
  const [fetchingExisting, setFetchingExisting] = useState(true);
  const [error, setError] = useState(null);
  const [statuses, setStatuses] = useState({});

  useEffect(() => {
    const loadSavedProjects = async () => {
      if (!student?.studentId) {
        setFetchingExisting(false);
        return;
      }
      try {
        const res = await getProjects(student.studentId);
        const list = res.data?.data || res.data;
        if (Array.isArray(list) && list.length > 0) {
          const normalized = list.map((p, idx) => ({
            projectId: p.id || p.projectId || String(idx + 1),
            title: p.title || p.projectName || 'Portfolio Project',
            description: p.description || p.problemStatement || '',
            difficulty: p.difficulty || 'Medium',
            techStack: typeof p.techStack === 'string' ? JSON.parse(p.techStack) : (p.techStack || []),
            status: p.status || 'Planned'
          }));
          setProjects(normalized);
        }
      } catch (err) {
        console.warn('No existing saved projects found for student:', err);
      } finally {
        setFetchingExisting(false);
      }
    };
    loadSavedProjects();
  }, [student]);

  const handleSuggest = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await suggestProjects(student?.studentId || '');
      const data = res.data?.data || res.data;
      const rawProjects = data.projects || (Array.isArray(data) ? data : []);

      if (data.mentorSummary) {
        setMentorSummary(data.mentorSummary);
      }

      const normalized = rawProjects.map((p, idx) => ({
        projectId: p.id || p.projectId || String(idx + 1),
        title: p.projectName || p.title || 'Portfolio Project ' + (idx + 1),
        description: p.problemStatement || p.description || '',
        difficulty: p.difficulty || 'Medium',
        techStack: p.techStack || p.requiredSkills || ['Java', 'Spring Boot'],
        status: p.status || 'Planned',
        architecture: p.architecture,
        databaseDesign: p.databaseDesign,
        restApis: p.restApis,
        resumeValue: p.resumeValue
      }));

      setProjects(normalized);
    } catch (err) {
      console.error('Project Suggestion Error:', err);
      setError(err.response?.data?.message || 'Failed to generate project suggestions. Make sure backend is running.');
    } finally {
      setLoading(false);
    }
  };

  if (fetchingExisting) {
    return (
      <div className="flex items-center justify-center h-48">
        <div className="text-slate-400 animate-pulse">Loading saved projects...</div>
      </div>
    );
  }

  return (
    <div className="max-w-3xl flex flex-col gap-6">
      <div>
        <h2 className="text-2xl font-bold text-white">Agent 2 — Project & Portfolio Mentor</h2>
        <p className="text-slate-400 mt-1">
          AI generates hands-on software projects tailored specifically to your uploaded syllabus analysis and target role ({student?.targetRole || 'Software Engineer'}).
        </p>
      </div>

      {error && (
        <div className="bg-red-900/30 border border-red-700 text-red-300 p-4 rounded-xl text-sm">
          ⚠️ {error}
        </div>
      )}

      {mentorSummary && (
        <div className="bg-slate-900 rounded-2xl border border-indigo-500/30 p-5 bg-gradient-to-r from-indigo-950/40 to-slate-900">
          <h3 className="text-sm font-semibold text-indigo-400 uppercase tracking-wider mb-2">🤖 Mentor Advice</h3>
          <p className="text-slate-200 text-sm leading-relaxed">{mentorSummary}</p>
        </div>
      )}

      {projects.length === 0 ? (
        <div className="bg-slate-900 rounded-2xl border border-slate-700 p-12 text-center flex flex-col items-center">
          <div className="text-5xl mb-4">🛠️</div>
          <p className="text-slate-300 font-semibold text-lg mb-1">Generate Tailored Portfolio Projects</p>
          <p className="text-slate-400 text-sm max-w-md mb-6">
            Agent 2 will analyze your syllabus topics and target role ({student?.targetRole || 'Developer'}) to design 5 real-world projects with full architecture details.
          </p>
          <button
            onClick={handleSuggest}
            disabled={loading}
            className="px-6 py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl transition-all disabled:opacity-50"
          >
            {loading ? '🤖 Designing Projects with AI...' : '✨ Generate Projects from Syllabus & Profile'}
          </button>
        </div>
      ) : (
        <>
          <div className="flex justify-between items-center">
            <span className="text-slate-400 text-sm">Showing {projects.length} recommended projects</span>
            <button
              onClick={handleSuggest}
              disabled={loading}
              className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white font-medium rounded-xl text-xs transition-all disabled:opacity-50"
            >
              {loading ? 'Regenerating...' : '🔄 Regenerate Project Ideas'}
            </button>
          </div>

          <div className="flex flex-col gap-5">
            {projects.map((p) => (
              <div key={p.projectId} className="bg-slate-900 rounded-2xl border border-slate-700 p-6 flex flex-col gap-4">
                <div className="flex items-start justify-between gap-3">
                  <div>
                    <h3 className="text-white font-bold text-lg">{p.title}</h3>
                    <p className="text-slate-300 text-sm mt-1 leading-relaxed">{p.description}</p>
                  </div>
                  <span className={`text-xs font-bold px-3 py-1 rounded-full border flex-shrink-0 ${DIFFICULTY_COLOR[p.difficulty] || DIFFICULTY_COLOR.Medium}`}>
                    {p.difficulty}
                  </span>
                </div>

                {p.architecture && (
                  <div className="bg-slate-800/60 rounded-xl p-3 text-xs text-slate-300">
                    <span className="text-indigo-400 font-semibold uppercase block mb-1">System Architecture</span>
                    {p.architecture}
                  </div>
                )}

                {/* Tech Stack Tags */}
                {p.techStack && p.techStack.length > 0 && (
                  <div className="flex flex-wrap gap-2">
                    {p.techStack.map((t, idx) => (
                      <span key={idx} className="bg-slate-800 text-indigo-300 text-xs px-2.5 py-1 rounded-md border border-slate-600 font-mono">
                        {t}
                      </span>
                    ))}
                  </div>
                )}

                {p.resumeValue && (
                  <p className="text-xs text-slate-400 italic">
                    ⭐ <span className="text-slate-300 font-medium">Placement Value:</span> {p.resumeValue}
                  </p>
                )}

                <div className="flex items-center justify-between pt-2 border-t border-slate-800">
                  <span className="text-slate-500 text-xs">Status</span>
                  <div className="flex items-center gap-3">
                    <select
                      value={statuses[p.projectId] || p.status}
                      onChange={e => setStatuses({ ...statuses, [p.projectId]: e.target.value })}
                      className="bg-slate-800 border border-slate-600 rounded-lg px-3 py-1 text-xs focus:outline-none focus:border-indigo-500 text-white"
                    >
                      {['Planned', 'In Progress', 'Completed'].map(s => <option key={s}>{s}</option>)}
                    </select>
                    <span className={`text-xs font-semibold ${STATUS_COLOR[statuses[p.projectId] || p.status]}`}>
                      ● {statuses[p.projectId] || p.status}
                    </span>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </>
      )}
    </div>
  );
}

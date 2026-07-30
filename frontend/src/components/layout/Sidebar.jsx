import { useNavigate } from 'react-router-dom';
import { useStudent } from '../../context/StudentContext';

const STAGES = [
  { id: 'syllabus',   label: 'Syllabus Analysis',   icon: '📚', agent: 'Agent 1' },
  { id: 'projects',   label: 'Project Building',     icon: '🛠️', agent: 'Agent 2' },
  { id: 'resume',     label: 'Resume Prep',          icon: '📄', agent: 'Agent 3' },
  { id: 'practice',   label: 'Speaking Practice',    icon: '🎙️', agent: 'Agent 4' },
  { id: 'interview',  label: 'Live Interview',       icon: '🤖', agent: 'Agent 5+6' },
  { id: 'aptitude',   label: 'Practice Hub',         icon: '🧠', agent: 'Agent 7' },
  { id: 'dashboard',  label: 'My Dashboard',         icon: '📊', agent: '' },
];

export default function Sidebar({ activePage, onNavigate }) {
  const { student, logout } = useStudent();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/auth');
  };

  return (
    <aside className="w-64 min-h-screen bg-slate-900 border-r border-slate-800 flex flex-col flex-shrink-0">
      {/* Logo */}
      <div className="p-6 border-b border-slate-800">
        <h1 className="text-xl font-bold text-indigo-400">Campus2Career AI</h1>
        <p className="text-xs text-slate-500 mt-0.5">Placement Ecosystem</p>
      </div>

      {/* Student Info */}
      {student && (
        <div className="px-4 py-3 border-b border-slate-800 flex items-center gap-3">
          <div className="w-8 h-8 rounded-full bg-indigo-700 flex items-center justify-center text-sm font-bold text-white flex-shrink-0">
            {student.name?.[0]?.toUpperCase() || '?'}
          </div>
          <div className="overflow-hidden">
            <p className="text-white text-sm font-medium truncate">{student.name || 'Student'}</p>
            <p className="text-slate-500 text-xs truncate">{student.targetRole}</p>
          </div>
        </div>
      )}

      {/* Navigation */}
      <nav className="flex-1 p-3 flex flex-col gap-1 overflow-y-auto">
        {STAGES.map((stage, index) => {
          const isActive = activePage === stage.id;
          const isDivider = stage.id === 'dashboard';
          return (
            <div key={stage.id}>
              {isDivider && <div className="my-2 border-t border-slate-800" />}
              <button
                onClick={() => onNavigate(stage.id)}
                className={`w-full flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm transition-all text-left
                  ${isActive
                    ? 'bg-indigo-600 text-white'
                    : 'text-slate-400 hover:bg-slate-800 hover:text-slate-200'}`}
              >
                <span className="text-base w-6 text-center">{stage.icon}</span>
                <div className="flex-1 min-w-0">
                  <div className="font-medium truncate">{stage.label}</div>
                  {stage.agent && (
                    <div className={`text-xs ${isActive ? 'text-indigo-200' : 'text-slate-600'}`}>{stage.agent}</div>
                  )}
                </div>
              </button>
            </div>
          );
        })}
      </nav>

      {/* Logout */}
      <div className="p-3 border-t border-slate-800">
        <button onClick={handleLogout}
          className="w-full flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm text-slate-400 hover:bg-red-900/40 hover:text-red-400 transition-all">
          <span className="text-base w-6 text-center">🚪</span>
          <span className="font-medium">Logout</span>
        </button>
      </div>
    </aside>
  );
}

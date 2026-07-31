import { useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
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

function getInitials(name) {
  if (!name) return '?';
  return name.trim().split(/\s+/).map(w => w[0].toUpperCase()).slice(0, 2).join('');
}

export default function Sidebar({ activePage, onNavigate }) {
  const { student, logout } = useStudent();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    toast.success('Logged out successfully');
    navigate('/auth');
  };

  return (
    <aside className="w-64 min-h-screen bg-slate-900 border-r border-slate-800 flex flex-col flex-shrink-0">
      {/* Logo */}
      <div className="p-6 border-b border-slate-800">
        <h1 className="text-xl font-bold text-indigo-400">Campus2Career</h1>
        <p className="text-xs text-slate-500 mt-0.5">Placement Ecosystem</p>
      </div>

      {/* Student Avatar + Info */}
      {student && (
        <div className="px-4 py-4 border-b border-slate-800 flex items-center gap-3">
          {/* Dynamic gradient avatar with initials */}
          <div className="w-10 h-10 rounded-full bg-gradient-to-r from-indigo-500 to-purple-600 flex items-center justify-center font-bold text-white text-sm flex-shrink-0 shadow-lg shadow-indigo-500/20">
            {getInitials(student.name)}
          </div>
          <div className="overflow-hidden">
            <p className="text-white text-sm font-semibold truncate">{student.name || 'Student'}</p>
            {/* Target Role Badge */}
            <span className="text-xs bg-slate-800 border border-slate-700 text-indigo-400 rounded-full px-2 py-0.5 mt-1 inline-block truncate max-w-full">
              {student.targetRole || 'Developer'}
            </span>
          </div>
        </div>
      )}

      {/* Navigation */}
      <nav className="flex-1 p-3 flex flex-col gap-1 overflow-y-auto">
        {STAGES.map((stage) => {
          const isActive = activePage === stage.id;
          const isDivider = stage.id === 'dashboard';
          return (
            <div key={stage.id}>
              {isDivider && <div className="my-2 border-t border-slate-800" />}
              <button
                onClick={() => onNavigate(stage.id)}
                className={`w-full flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm transition-all text-left
                  ${isActive ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:bg-slate-800 hover:text-slate-200'}`}
              >
                <span className="text-xl w-6 text-center">{stage.icon}</span>
                <div className="flex-1 overflow-hidden">
                  <div className="font-semibold truncate">{stage.label}</div>
                  {stage.agent && <div className={`text-[10px] ${isActive ? 'text-indigo-200' : 'text-slate-500'}`}>{stage.agent}</div>}
                </div>
              </button>
            </div>
          );
        })}
      </nav>

      {/* Logout */}
      <div className="p-4 border-t border-slate-800">
        <button
          onClick={handleLogout}
          className="w-full flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm font-semibold text-slate-400 hover:text-red-400 hover:bg-red-400/10 transition-colors"
        >
          <span className="text-lg">🚪</span>
          Logout
        </button>
      </div>
    </aside>
  );
}
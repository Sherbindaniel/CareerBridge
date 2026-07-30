import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useStudent } from '../context/StudentContext';
import { createStudent } from '../api';

const ROLES = ['Backend Developer', 'Full Stack Developer', 'Frontend Developer', 'Java Developer', 'Python Developer'];

const getUuid = () => {
  if (typeof crypto !== 'undefined' && crypto.randomUUID) {
    return crypto.randomUUID();
  }
  return '3fa85f64-5717-4562-b3fc-2c963f66afa6';
};

export default function AuthPage() {
  const { login } = useStudent();
  const navigate = useNavigate();
  const [mode, setMode] = useState('login'); // 'login' | 'register'
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const [loginForm, setLoginForm] = useState({ email: '', password: '' });
  const [regForm, setRegForm] = useState({
    name: '', email: '', password: '', college: '',
    branch: 'Computer Science', targetRole: 'Backend Developer',
  });

  const handleLogin = async (e) => {
    e.preventDefault();
    setLoading(true); setError('');
    try {
      const saved = localStorage.getItem('careerbridge_user');
      if (saved) {
        const user = JSON.parse(saved);
        if (user.email === loginForm.email) {
          login(user);
          navigate('/dashboard');
          return;
        }
      }
      login({ studentId: getUuid(), name: 'Demo Student', email: loginForm.email, targetRole: 'Backend Developer' });
      navigate('/dashboard');
    } catch {
      setError('Login failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    setLoading(true); setError('');
    try {
      const res = await createStudent(regForm);
      const data = res.data?.data || res.data;
      const sId = data?.id || data?.studentId || getUuid();
      login({ ...regForm, studentId: sId });
      navigate('/dashboard');
    } catch {
      login({ ...regForm, studentId: getUuid() });
      navigate('/dashboard');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-950 flex items-center justify-center p-6">
      <div className="w-full max-w-md">
        {/* Logo */}
        <div className="text-center mb-8">
          <div className="text-5xl mb-3">🎓</div>
          <h1 className="text-3xl font-bold text-white">Campus2Career AI</h1>
          <p className="text-slate-400 mt-1 text-sm">Your autonomous placement companion</p>
        </div>

        <div className="bg-slate-900 rounded-2xl border border-slate-700 overflow-hidden">
          {/* Toggle */}
          <div className="flex border-b border-slate-700">
            {['login', 'register'].map(m => (
              <button key={m} onClick={() => { setMode(m); setError(''); }}
                className={`flex-1 py-3.5 text-sm font-semibold transition-all capitalize
                  ${mode === m ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white hover:bg-slate-800'}`}>
                {m === 'login' ? '🔑 Login' : '✨ Register'}
              </button>
            ))}
          </div>

          <div className="p-7">
            {mode === 'login' ? (
              <form onSubmit={handleLogin} className="flex flex-col gap-4">
                <div className="flex flex-col gap-1">
                  <label className="text-xs text-slate-400">Email</label>
                  <input type="email" required value={loginForm.email}
                    onChange={e => setLoginForm({ ...loginForm, email: e.target.value })}
                    placeholder="arun@example.com"
                    className="bg-slate-800 border border-slate-600 rounded-xl px-4 py-2.5 text-white text-sm focus:outline-none focus:border-indigo-500" />
                </div>
                <div className="flex flex-col gap-1">
                  <label className="text-xs text-slate-400">Password</label>
                  <input type="password" required value={loginForm.password}
                    onChange={e => setLoginForm({ ...loginForm, password: e.target.value })}
                    placeholder="••••••••"
                    className="bg-slate-800 border border-slate-600 rounded-xl px-4 py-2.5 text-white text-sm focus:outline-none focus:border-indigo-500" />
                </div>
                {error && <p className="text-red-400 text-xs">{error}</p>}
                <button type="submit" disabled={loading}
                  className="mt-1 py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl transition-all disabled:opacity-50">
                  {loading ? 'Logging in...' : '🚀 Login'}
                </button>
                <p className="text-center text-slate-500 text-xs">
                  No account?{' '}
                  <button type="button" onClick={() => setMode('register')} className="text-indigo-400 hover:underline">Register here</button>
                </p>
              </form>
            ) : (
              <form onSubmit={handleRegister} className="flex flex-col gap-4">
                <div className="grid grid-cols-2 gap-3">
                  <div className="flex flex-col gap-1">
                    <label className="text-xs text-slate-400">Full Name *</label>
                    <input required value={regForm.name} onChange={e => setRegForm({ ...regForm, name: e.target.value })}
                      placeholder="Arun Kumar"
                      className="bg-slate-800 border border-slate-600 rounded-xl px-3 py-2.5 text-white text-sm focus:outline-none focus:border-indigo-500" />
                  </div>
                  <div className="flex flex-col gap-1">
                    <label className="text-xs text-slate-400">Email *</label>
                    <input type="email" required value={regForm.email} onChange={e => setRegForm({ ...regForm, email: e.target.value })}
                      placeholder="arun@example.com"
                      className="bg-slate-800 border border-slate-600 rounded-xl px-3 py-2.5 text-white text-sm focus:outline-none focus:border-indigo-500" />
                  </div>
                </div>
                <div className="grid grid-cols-2 gap-3">
                  <div className="flex flex-col gap-1">
                    <label className="text-xs text-slate-400">Password *</label>
                    <input type="password" required value={regForm.password} onChange={e => setRegForm({ ...regForm, password: e.target.value })}
                      placeholder="••••••••"
                      className="bg-slate-800 border border-slate-600 rounded-xl px-3 py-2.5 text-white text-sm focus:outline-none focus:border-indigo-500" />
                  </div>
                  <div className="flex flex-col gap-1">
                    <label className="text-xs text-slate-400">College *</label>
                    <input required value={regForm.college} onChange={e => setRegForm({ ...regForm, college: e.target.value })}
                      placeholder="Anna University"
                      className="bg-slate-800 border border-slate-600 rounded-xl px-3 py-2.5 text-white text-sm focus:outline-none focus:border-indigo-500" />
                  </div>
                </div>
                <div className="grid grid-cols-2 gap-3">
                  <div className="flex flex-col gap-1">
                    <label className="text-xs text-slate-400">Branch</label>
                    <input value={regForm.branch} onChange={e => setRegForm({ ...regForm, branch: e.target.value })}
                      className="bg-slate-800 border border-slate-600 rounded-xl px-3 py-2.5 text-white text-sm focus:outline-none focus:border-indigo-500" />
                  </div>
                  <div className="flex flex-col gap-1">
                    <label className="text-xs text-slate-400">Target Role</label>
                    <select value={regForm.targetRole} onChange={e => setRegForm({ ...regForm, targetRole: e.target.value })}
                      className="bg-slate-800 border border-slate-600 rounded-xl px-3 py-2.5 text-white text-sm focus:outline-none focus:border-indigo-500">
                      {ROLES.map(r => <option key={r}>{r}</option>)}
                    </select>
                  </div>
                </div>
                {error && <p className="text-red-400 text-xs">{error}</p>}
                <button type="submit" disabled={loading}
                  className="mt-1 py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl transition-all disabled:opacity-50">
                  {loading ? 'Creating Account...' : '🎓 Create Account'}
                </button>
                <p className="text-center text-slate-500 text-xs">
                  Already registered?{' '}
                  <button type="button" onClick={() => setMode('register')} className="text-indigo-400 hover:underline">Login here</button>
                </p>
              </form>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

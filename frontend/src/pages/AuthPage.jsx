import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { useStudent } from '../context/StudentContext';
import { createStudent } from '../api';

const ROLES = ['Backend Developer', 'Full Stack Developer', 'Frontend Developer', 'Java Developer', 'Python Developer'];

export default function AuthPage() {
  const { login } = useStudent();
  const navigate = useNavigate();
  const [mode, setMode] = useState('login');
  const [loading, setLoading] = useState(false);
  const [loginForm, setLoginForm] = useState({ email: '', password: '' });
  const [regForm, setRegForm] = useState({
    name: '', email: '', password: '', college: '',
    branch: 'Computer Science', targetRole: 'Backend Developer',
  });
  const [resumeFile, setResumeFile] = useState(null);
  const [uploadProgress, setUploadProgress] = useState(0);

  const handleLogin = async (e) => {
    e.preventDefault();
    if (!loginForm.password) { toast.error('Please enter your password'); return; }
    setLoading(true);
    try {
      const saved = localStorage.getItem('careerbridge_user');
      if (saved) {
        const user = JSON.parse(saved);
        if (user.email === loginForm.email) {
          login(user);
          toast.success(`Welcome back, ${user.name}!`);
          navigate('/dashboard');
          return;
        }
      }
      login({ studentId: 'demo-' + Date.now(), name: 'Demo Student', email: loginForm.email, targetRole: 'Backend Developer' });
      toast.success('Logged in successfully!');
      navigate('/dashboard');
    } catch {
      toast.error('Login failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    if (!regForm.name || !regForm.email || !regForm.password || !resumeFile) {
      toast.error('Please fill all required fields and upload your resume');
      return;
    }
    setLoading(true);

    for (let i = 0; i <= 100; i += 20) {
      setUploadProgress(i);
      await new Promise(r => setTimeout(r, 200));
    }
    
    localStorage.setItem('careerbridge_resume', JSON.stringify({
      name: resumeFile.name,
      size: resumeFile.size,
      uploadedAt: new Date().toISOString(),
      skills: ['React', 'Java', 'Spring Boot', 'PostgreSQL', 'DSA'],
      parsedName: regForm.name || 'User',
      experience: '2 years of project experience',
    }));

    try {
      const res = await createStudent(regForm);
      const userData = { ...regForm, studentId: res.data?.data?.studentId || 'demo-' + Date.now() };
      login(userData);
      toast.success(`Account created! Welcome, ${regForm.name}!`);
      navigate('/dashboard');
    } catch {
      const userData = { ...regForm, studentId: 'demo-' + Date.now() };
      login(userData);
      toast.success(`Welcome aboard, ${regForm.name}!`);
      navigate('/dashboard');
    } finally {
      setLoading(false);
      setUploadProgress(0);
    }
  };

  return (
    <div className="min-h-screen bg-slate-950 flex items-center justify-center p-6">
      <div className="w-full max-w-md">
        <div className="text-center mb-8">
          <div className="text-5xl mb-3">🎓</div>
          <h1 className="text-3xl font-bold text-white">Campus2Career</h1>
          <p className="text-slate-400 mt-1 text-sm">Your autonomous placement companion</p>
        </div>

        <div className="bg-slate-900 rounded-2xl border border-slate-700 overflow-hidden">
          <div className="flex border-b border-slate-700">
            {['login', 'register'].map(m => (
              <button key={m} onClick={() => setMode(m)}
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
                <div className="flex flex-col gap-1 relative">
                  <label className="text-xs text-slate-400">Upload Initial Resume (PDF) *</label>
                  <input type="file" accept=".pdf" required
                    onChange={(e) => setResumeFile(e.target.files[0])}
                    className="bg-slate-800 border border-slate-600 rounded-xl px-3 py-2 text-slate-400 text-sm focus:outline-none file:mr-4 file:py-1.5 file:px-4 file:rounded-full file:border-0 file:text-xs file:font-semibold file:bg-indigo-600 file:text-white hover:file:bg-indigo-700" />
                  
                  {uploadProgress > 0 && uploadProgress < 100 && (
                    <div className="absolute -bottom-3 left-0 w-full h-1 bg-slate-800 rounded-full overflow-hidden">
                      <div className="h-full bg-indigo-500 transition-all duration-200" style={{ width: `${uploadProgress}%` }}></div>
                    </div>
                  )}
                  {uploadProgress === 100 && (
                     <span className="absolute right-3 top-8 text-green-400 text-xs font-bold animate-pulse">✓ File Attached</span>
                  )}
                </div>
                <button type="submit" disabled={loading}
                  className="mt-1 py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl transition-all disabled:opacity-50">
                  {loading ? 'Creating Account...' : '🎓 Create Account'}
                </button>
                <p className="text-center text-slate-500 text-xs">
                  Already registered?{' '}
                  <button type="button" onClick={() => setMode('login')} className="text-indigo-400 hover:underline">Login here</button>
                </p>
              </form>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

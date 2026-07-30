import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useStudent } from '../context/StudentContext';
import { createStudent } from '../api';

const ROLES = ['Backend Developer', 'Full Stack Developer', 'Frontend Developer', 'Java Developer', 'Python Developer'];

export default function OnboardingPage() {
  const { setStudent } = useStudent();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    name: '', email: '', phone: '', college: '',
    degree: 'B.E.', branch: 'Computer Science',
    graduationYear: 2026, targetRole: 'Backend Developer',
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const res = await createStudent(form);
      setStudent(res.data.data);
      navigate('/dashboard');
    } catch (err) {
      // Demo mode — skip backend
      setStudent({ ...form, studentId: 'demo-student-id' });
      navigate('/dashboard');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-950 flex items-center justify-center p-6">
      <div className="w-full max-w-lg">
        {/* Header */}
        <div className="text-center mb-8">
          <div className="text-5xl mb-3">🎓</div>
          <h1 className="text-3xl font-bold text-white">Campus2Career AI</h1>
          <p className="text-slate-400 mt-2">Your autonomous placement companion</p>
        </div>

        <form onSubmit={handleSubmit} className="bg-slate-900 rounded-2xl border border-slate-700 p-8 flex flex-col gap-4">
          <h2 className="text-lg font-semibold text-white mb-2">Create Your Profile</h2>

          <div className="grid grid-cols-2 gap-4">
            <div className="flex flex-col gap-1">
              <label className="text-xs text-slate-400">Full Name *</label>
              <input name="name" value={form.name} onChange={handleChange} required
                className="bg-slate-800 border border-slate-600 rounded-lg px-3 py-2 text-white text-sm focus:outline-none focus:border-indigo-500"
                placeholder="Arun Kumar" />
            </div>
            <div className="flex flex-col gap-1">
              <label className="text-xs text-slate-400">Email *</label>
              <input name="email" type="email" value={form.email} onChange={handleChange} required
                className="bg-slate-800 border border-slate-600 rounded-lg px-3 py-2 text-white text-sm focus:outline-none focus:border-indigo-500"
                placeholder="arun@example.com" />
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div className="flex flex-col gap-1">
              <label className="text-xs text-slate-400">Phone</label>
              <input name="phone" value={form.phone} onChange={handleChange}
                className="bg-slate-800 border border-slate-600 rounded-lg px-3 py-2 text-white text-sm focus:outline-none focus:border-indigo-500"
                placeholder="9876543210" />
            </div>
            <div className="flex flex-col gap-1">
              <label className="text-xs text-slate-400">College *</label>
              <input name="college" value={form.college} onChange={handleChange} required
                className="bg-slate-800 border border-slate-600 rounded-lg px-3 py-2 text-white text-sm focus:outline-none focus:border-indigo-500"
                placeholder="Anna University" />
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div className="flex flex-col gap-1">
              <label className="text-xs text-slate-400">Branch</label>
              <input name="branch" value={form.branch} onChange={handleChange}
                className="bg-slate-800 border border-slate-600 rounded-lg px-3 py-2 text-white text-sm focus:outline-none focus:border-indigo-500" />
            </div>
            <div className="flex flex-col gap-1">
              <label className="text-xs text-slate-400">Graduation Year</label>
              <input name="graduationYear" type="number" value={form.graduationYear} onChange={handleChange}
                className="bg-slate-800 border border-slate-600 rounded-lg px-3 py-2 text-white text-sm focus:outline-none focus:border-indigo-500" />
            </div>
          </div>

          <div className="flex flex-col gap-1">
            <label className="text-xs text-slate-400">Target Role *</label>
            <select name="targetRole" value={form.targetRole} onChange={handleChange}
              className="bg-slate-800 border border-slate-600 rounded-lg px-3 py-2 text-white text-sm focus:outline-none focus:border-indigo-500">
              {ROLES.map(r => <option key={r}>{r}</option>)}
            </select>
          </div>

          {error && <p className="text-red-400 text-sm">{error}</p>}

          <button type="submit" disabled={loading}
            className="mt-2 py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl transition-all disabled:opacity-50">
            {loading ? 'Creating Profile...' : '🚀 Start My Journey'}
          </button>
        </form>
      </div>
    </div>
  );
}

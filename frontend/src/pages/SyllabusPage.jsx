import { useState } from 'react';
import { useStudent } from '../context/StudentContext';
import { uploadSyllabus } from '../api';

const PRIORITY_COLOR = { HIGH: 'text-red-400 bg-red-400/10', MEDIUM: 'text-yellow-400 bg-yellow-400/10', LOW: 'text-green-400 bg-green-400/10' };

export default function SyllabusPage() {
  const { student } = useStudent();
  const [file, setFile] = useState(null);
  const [dragging, setDragging] = useState(false);
  const [form, setForm] = useState({ semester: 6, cgpa: '' });
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleDrop = (e) => {
    e.preventDefault(); setDragging(false);
    const f = e.dataTransfer.files[0];
    if (f?.type === 'application/pdf') setFile(f);
  };

  const handleAnalyze = async () => {
    if (!file) return;
    setLoading(true);
    try {
      const fd = new FormData();
      fd.append('file', file);
      fd.append('studentId', student?.studentId || 'demo');
      fd.append('semester', form.semester);
      fd.append('cgpa', form.cgpa);
      const res = await uploadSyllabus(fd);
      setResult(res.data.data);
    } catch {
      // Demo fallback
      setResult({
        placementTopics: ['DBMS', 'Operating Systems', 'OOP', 'DSA', 'Computer Networks'],
        studyPlan: [
          { topic: 'DBMS', priority: 'HIGH' },
          { topic: 'DSA', priority: 'HIGH' },
          { topic: 'OOP', priority: 'HIGH' },
          { topic: 'Operating Systems', priority: 'MEDIUM' },
          { topic: 'Computer Networks', priority: 'LOW' },
        ],
      });
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-2xl flex flex-col gap-6">
      <div>
        <h2 className="text-2xl font-bold text-white">Agent 1 — Syllabus Analyzer</h2>
        <p className="text-slate-400 mt-1">Upload your college syllabus PDF to get a personalized placement study roadmap.</p>
      </div>

      {/* Upload */}
      <div
        onDragOver={(e) => { e.preventDefault(); setDragging(true); }}
        onDragLeave={() => setDragging(false)}
        onDrop={handleDrop}
        onClick={() => document.getElementById('syllabus-input').click()}
        className={`border-2 border-dashed rounded-2xl p-10 text-center cursor-pointer transition-all
          ${dragging ? 'border-indigo-400 bg-indigo-900/20' : 'border-slate-600 hover:border-slate-500 hover:bg-slate-800/30'}`}
      >
        <input id="syllabus-input" type="file" accept=".pdf" className="hidden"
          onChange={(e) => setFile(e.target.files[0])} />
        {file ? (
          <>
            <div className="text-4xl mb-2">📄</div>
            <p className="text-green-400 font-semibold">{file.name}</p>
            <p className="text-slate-400 text-sm mt-1">{(file.size / 1024).toFixed(1)} KB</p>
          </>
        ) : (
          <>
            <div className="text-4xl mb-2">📂</div>
            <p className="text-slate-300 font-medium">Drag & drop your syllabus PDF</p>
            <p className="text-slate-500 text-sm mt-1">or click to browse</p>
          </>
        )}
      </div>

      {/* Form */}
      <div className="grid grid-cols-2 gap-4">
        <div className="flex flex-col gap-1">
          <label className="text-xs text-slate-400">Semester</label>
          <input type="number" value={form.semester} onChange={e => setForm({ ...form, semester: e.target.value })}
            className="bg-slate-800 border border-slate-600 rounded-lg px-3 py-2 text-white text-sm focus:outline-none focus:border-indigo-500" />
        </div>
        <div className="flex flex-col gap-1">
          <label className="text-xs text-slate-400">CGPA</label>
          <input type="number" step="0.01" value={form.cgpa} onChange={e => setForm({ ...form, cgpa: e.target.value })}
            placeholder="8.45"
            className="bg-slate-800 border border-slate-600 rounded-lg px-3 py-2 text-white text-sm focus:outline-none focus:border-indigo-500" />
        </div>
      </div>

      <button onClick={handleAnalyze} disabled={!file || loading}
        className="py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl transition-all disabled:opacity-40">
        {loading ? '🔍 Analyzing...' : '🚀 Analyze Syllabus'}
      </button>

      {/* Results */}
      {result && (
        <div className="flex flex-col gap-4">
          <div className="bg-slate-900 rounded-2xl border border-slate-700 p-5">
            <h3 className="text-sm font-semibold text-slate-400 uppercase tracking-wider mb-3">Placement Topics Identified</h3>
            <div className="flex flex-wrap gap-2">
              {result.placementTopics.map(t => (
                <span key={t} className="bg-indigo-900/50 text-indigo-300 border border-indigo-700 px-3 py-1 rounded-full text-sm">{t}</span>
              ))}
            </div>
          </div>
          <div className="bg-slate-900 rounded-2xl border border-slate-700 p-5">
            <h3 className="text-sm font-semibold text-slate-400 uppercase tracking-wider mb-3">Study Roadmap</h3>
            <div className="flex flex-col gap-2">
              {result.studyPlan.map((item, i) => (
                <div key={i} className="flex items-center justify-between bg-slate-800 rounded-lg px-4 py-3">
                  <div className="flex items-center gap-3">
                    <span className="text-slate-500 text-sm w-5">{i + 1}.</span>
                    <span className="text-white text-sm font-medium">{item.topic}</span>
                  </div>
                  <span className={`text-xs font-semibold px-2 py-1 rounded-full ${PRIORITY_COLOR[item.priority]}`}>
                    {item.priority}
                  </span>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

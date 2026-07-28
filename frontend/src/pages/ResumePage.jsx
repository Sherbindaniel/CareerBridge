import { useState } from 'react';
import { useStudent } from '../context/StudentContext';
import { uploadResume, reviewResume, acceptSuggestion } from '../api';

const SEV_COLOR = {
  HIGH: 'border-red-700 bg-red-900/20',
  MEDIUM: 'border-yellow-700 bg-yellow-900/20',
  LOW: 'border-slate-600 bg-slate-800/50',
};
const SEV_BADGE = {
  HIGH: 'text-red-400 bg-red-400/10',
  MEDIUM: 'text-yellow-400 bg-yellow-400/10',
  LOW: 'text-slate-400 bg-slate-700',
};

const DEMO_REVIEW = {
  atsScore: 78,
  strengths: ['Strong backend skills', 'Relevant project experience', 'Good academic record'],
  missingKeywords: ['Docker', 'Redis', 'CI/CD', 'Kubernetes', 'Microservices'],
  suggestions: [
    { suggestionId: '1', category: 'Projects', severity: 'HIGH', message: 'Mention the authentication mechanism (JWT/OAuth) used in your project.', accepted: null },
    { suggestionId: '2', category: 'Skills', severity: 'MEDIUM', message: 'Add Docker and CI/CD tools to your skills section.', accepted: null },
    { suggestionId: '3', category: 'Summary', severity: 'LOW', message: 'Add a professional summary at the top of your resume.', accepted: null },
  ],
};

export default function ResumePage() {
  const { student } = useStudent();
  const [file, setFile] = useState(null);
  const [uploaded, setUploaded] = useState(false);
  const [review, setReview] = useState(null);
  const [suggestions, setSuggestions] = useState([]);
  const [loading, setLoading] = useState(false);

  const handleUpload = async () => {
    if (!file) return;
    setLoading(true);
    try {
      const fd = new FormData();
      fd.append('file', file);
      fd.append('studentId', student?.studentId || 'demo');
      await uploadResume(fd);
      setUploaded(true);
    } catch {
      setUploaded(true); // demo
    } finally {
      setLoading(false);
    }
  };

  const handleReview = async () => {
    setLoading(true);
    try {
      const res = await reviewResume(student?.studentId || 'demo');
      const data = res.data.data;
      setReview(data);
      setSuggestions(data.suggestions);
    } catch {
      setReview(DEMO_REVIEW);
      setSuggestions(DEMO_REVIEW.suggestions);
    } finally {
      setLoading(false);
    }
  };

  const handleAccept = async (id, accepted) => {
    try {
      await acceptSuggestion(id, accepted);
    } catch { /* demo */ }
    setSuggestions(s => s.map(x => x.suggestionId === id ? { ...x, accepted } : x));
  };

  const atsColor = review?.atsScore >= 80 ? 'text-green-400' : review?.atsScore >= 60 ? 'text-yellow-400' : 'text-red-400';

  return (
    <div className="max-w-2xl flex flex-col gap-6">
      <div>
        <h2 className="text-2xl font-bold text-white">Agent 3 — Resume Advisor</h2>
        <p className="text-slate-400 mt-1">Upload your resume to get an ATS score and actionable improvement suggestions.</p>
      </div>

      {/* Upload */}
      <div className="bg-slate-900 rounded-2xl border border-slate-700 p-5 flex flex-col gap-4">
        <h3 className="text-sm font-semibold text-slate-400 uppercase tracking-wider">Upload Resume</h3>
        <div
          onClick={() => document.getElementById('resume-input').click()}
          className="border-2 border-dashed border-slate-600 hover:border-slate-500 rounded-xl p-8 text-center cursor-pointer transition-all">
          <input id="resume-input" type="file" accept=".pdf" className="hidden"
            onChange={e => { setFile(e.target.files[0]); setUploaded(false); setReview(null); }} />
          {file ? (
            <><div className="text-3xl mb-2">📄</div><p className="text-green-400 font-medium">{file.name}</p></>
          ) : (
            <><div className="text-3xl mb-2">📂</div><p className="text-slate-400 text-sm">Click to upload resume PDF</p></>
          )}
        </div>
        <div className="flex gap-3">
          <button onClick={handleUpload} disabled={!file || loading || uploaded}
            className="flex-1 py-2.5 bg-slate-700 hover:bg-slate-600 text-white text-sm font-medium rounded-xl transition-all disabled:opacity-40">
            {uploaded ? '✓ Uploaded' : loading ? 'Uploading...' : '⬆ Upload'}
          </button>
          <button onClick={handleReview} disabled={!uploaded || loading}
            className="flex-1 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold rounded-xl transition-all disabled:opacity-40">
            {loading ? '🔍 Reviewing...' : '🤖 Review with AI'}
          </button>
        </div>
      </div>

      {/* ATS Score */}
      {review && (
        <>
          <div className="bg-slate-900 rounded-2xl border border-slate-700 p-5 flex items-center gap-6">
            <div className="text-center">
              <div className={`text-5xl font-bold ${atsColor}`}>{review.atsScore}</div>
              <div className="text-slate-400 text-xs mt-1">ATS Score</div>
            </div>
            <div className="flex-1">
              <div className="w-full bg-slate-700 rounded-full h-3 mb-3">
                <div className={`h-3 rounded-full transition-all ${review.atsScore >= 80 ? 'bg-green-500' : review.atsScore >= 60 ? 'bg-yellow-500' : 'bg-red-500'}`}
                  style={{ width: `${review.atsScore}%` }} />
              </div>
              <div className="flex flex-wrap gap-1">
                {review.missingKeywords.map(k => (
                  <span key={k} className="text-xs bg-red-900/30 text-red-400 border border-red-800 px-2 py-0.5 rounded-full">+{k}</span>
                ))}
              </div>
            </div>
          </div>

          {/* Strengths */}
          <div className="bg-slate-900 rounded-2xl border border-slate-700 p-5">
            <h3 className="text-sm font-semibold text-green-400 uppercase tracking-wider mb-3">✅ Strengths</h3>
            <ul className="flex flex-col gap-2">
              {review.strengths.map((s, i) => (
                <li key={i} className="text-slate-300 text-sm flex items-center gap-2">
                  <span className="text-green-500">•</span> {s}
                </li>
              ))}
            </ul>
          </div>

          {/* Suggestions */}
          <div className="bg-slate-900 rounded-2xl border border-slate-700 p-5">
            <h3 className="text-sm font-semibold text-slate-400 uppercase tracking-wider mb-3">💡 Suggestions</h3>
            <div className="flex flex-col gap-3">
              {suggestions.map(s => (
                <div key={s.suggestionId} className={`rounded-xl border p-4 ${SEV_COLOR[s.severity]}`}>
                  <div className="flex items-start justify-between gap-3">
                    <div className="flex-1">
                      <div className="flex items-center gap-2 mb-1">
                        <span className={`text-xs font-semibold px-2 py-0.5 rounded-full ${SEV_BADGE[s.severity]}`}>{s.severity}</span>
                        <span className="text-xs text-slate-500">{s.category}</span>
                      </div>
                      <p className="text-slate-300 text-sm">{s.message}</p>
                    </div>
                    {s.accepted === null ? (
                      <div className="flex gap-2 flex-shrink-0">
                        <button onClick={() => handleAccept(s.suggestionId, true)}
                          className="text-xs px-3 py-1.5 bg-green-700 hover:bg-green-600 text-white rounded-lg transition-all">✓</button>
                        <button onClick={() => handleAccept(s.suggestionId, false)}
                          className="text-xs px-3 py-1.5 bg-slate-700 hover:bg-slate-600 text-white rounded-lg transition-all">✗</button>
                      </div>
                    ) : (
                      <span className={`text-xs font-medium flex-shrink-0 ${s.accepted ? 'text-green-400' : 'text-slate-500'}`}>
                        {s.accepted ? '✓ Accepted' : '✗ Rejected'}
                      </span>
                    )}
                  </div>
                </div>
              ))}
            </div>
          </div>
        </>
      )}
    </div>
  );
}

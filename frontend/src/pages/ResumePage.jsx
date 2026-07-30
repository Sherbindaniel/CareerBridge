import { useState, useEffect } from 'react';
import { useStudent } from '../context/StudentContext';
import { uploadResume, reviewResume, getResume, acceptSuggestion } from '../api';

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

export default function ResumePage() {
  const { student } = useStudent();
  const [file, setFile] = useState(null);
  const [uploaded, setUploaded] = useState(false);
  const [review, setReview] = useState(null);
  const [suggestions, setSuggestions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [fetchingSaved, setFetchingSaved] = useState(true);

  useEffect(() => {
    const loadSavedResume = async () => {
      if (!student?.studentId) {
        setFetchingSaved(false);
        return;
      }
      try {
        const res = await getResume(student.studentId);
        const data = res.data?.data || res.data;
        if (data) {
          setUploaded(true);
          if (data.atsScore != null) {
            setReview({
              atsScore: data.atsScore,
              currentVersion: data.currentVersion,
              strengths: data.strengths || [],
              missingKeywords: data.missingKeywords || []
            });
          }
          if (Array.isArray(data.suggestions)) {
            const mapped = data.suggestions.map((s, idx) => ({
              suggestionId: s.id || s.suggestionId || String(idx + 1),
              category: s.category || 'General',
              severity: s.severity || 'MEDIUM',
              message: s.suggestion || s.message || '',
              accepted: s.accepted
            }));
            setSuggestions(mapped);
          }
        }
      } catch (err) {
        console.warn('No existing resume found for student:', err);
      } finally {
        setFetchingSaved(false);
      }
    };
    loadSavedResume();
  }, [student]);

  const handleUpload = async () => {
    if (!file) return;
    setLoading(true);
    setError(null);
    try {
      const fd = new FormData();
      fd.append('file', file);
      if (student?.studentId) {
        fd.append('studentId', student.studentId);
      }
      await uploadResume(fd);
      setUploaded(true);
    } catch (err) {
      console.error('Resume Upload Error:', err);
      setError(err.response?.data?.message || 'Failed to upload resume PDF. Ensure the file is a valid PDF and backend is running.');
    } finally {
      setLoading(false);
    }
  };

  const handleReview = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await reviewResume(student?.studentId || '');
      const data = res.data?.data || res.data;
      setReview(data);

      const mapped = (data.suggestions || []).map((s, idx) => ({
        suggestionId: s.id || s.suggestionId || String(idx + 1),
        category: s.category || 'General',
        severity: s.severity || 'MEDIUM',
        message: s.suggestion || s.message || '',
        accepted: s.accepted
      }));
      setSuggestions(mapped);
    } catch (err) {
      console.error('Resume Review Error:', err);
      setError(err.response?.data?.message || 'Failed to review resume using AI. Make sure you uploaded a resume first.');
    } finally {
      setLoading(false);
    }
  };

  const handleAccept = async (id, accepted) => {
    try {
      await acceptSuggestion(id, accepted);
      setSuggestions(s => s.map(x => x.suggestionId === id ? { ...x, accepted } : x));
    } catch (err) {
      console.error('Failed to update suggestion status:', err);
    }
  };

  if (fetchingSaved) {
    return (
      <div className="flex items-center justify-center h-48">
        <div className="text-slate-400 animate-pulse">Loading resume profile...</div>
      </div>
    );
  }

  const atsColor = review?.atsScore >= 80 ? 'text-green-400' : review?.atsScore >= 60 ? 'text-yellow-400' : 'text-red-400';

  return (
    <div className="max-w-3xl flex flex-col gap-6">
      <div>
        <h2 className="text-2xl font-bold text-white">Agent 3 — Resume Recommendation Advisor</h2>
        <p className="text-slate-400 mt-1">Upload your resume PDF to receive a real ATS score, identify missing keywords, and get AI suggestions.</p>
      </div>

      {error && (
        <div className="bg-red-900/30 border border-red-700 text-red-300 p-4 rounded-xl text-sm">
          ⚠️ {error}
        </div>
      )}

      {/* Upload Zone */}
      <div className="bg-slate-900 rounded-2xl border border-slate-700 p-6 flex flex-col gap-4">
        <h3 className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Step 1: Upload Resume PDF</h3>
        <div
          onClick={() => document.getElementById('resume-input').click()}
          className="border-2 border-dashed border-slate-600 hover:border-slate-500 rounded-xl p-8 text-center cursor-pointer transition-all">
          <input
            id="resume-input"
            type="file"
            accept=".pdf"
            className="hidden"
            onChange={e => {
              if (e.target.files?.[0]) {
                setFile(e.target.files[0]);
                setUploaded(false);
                setReview(null);
                setError(null);
              }
            }}
          />
          {file ? (
            <div>
              <div className="text-4xl mb-2">📄</div>
              <p className="text-green-400 font-semibold">{file.name}</p>
              <p className="text-slate-400 text-xs mt-1">{(file.size / 1024).toFixed(1)} KB</p>
            </div>
          ) : (
            <div>
              <div className="text-4xl mb-2">📂</div>
              <p className="text-slate-300 font-medium">Click to select resume PDF document</p>
              <p className="text-slate-500 text-xs mt-1">Accepts .pdf files up to 10MB</p>
            </div>
          )}
        </div>

        <div className="flex gap-3">
          <button
            onClick={handleUpload}
            disabled={!file || loading || uploaded}
            className="flex-1 py-3 bg-slate-700 hover:bg-slate-600 text-white text-sm font-semibold rounded-xl transition-all disabled:opacity-40"
          >
            {uploaded ? '✓ Resume Uploaded' : loading ? 'Uploading PDF...' : '⬆ Upload Resume'}
          </button>
          <button
            onClick={handleReview}
            disabled={!uploaded || loading}
            className="flex-1 py-3 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold rounded-xl transition-all disabled:opacity-40"
          >
            {loading ? '🤖 AI Analyzing Resume...' : '🤖 Review with Gemini AI'}
          </button>
        </div>
      </div>

      {/* ATS Score & AI Review */}
      {review && (
        <>
          <div className="bg-slate-900 rounded-2xl border border-slate-700 p-6 flex items-center gap-6">
            <div className="text-center">
              <div className={`text-6xl font-bold ${atsColor}`}>{review.atsScore}</div>
              <div className="text-slate-400 text-xs mt-1 font-semibold uppercase tracking-wider">ATS Score</div>
            </div>
            <div className="flex-1">
              <div className="w-full bg-slate-800 rounded-full h-3 mb-3">
                <div
                  className={`h-3 rounded-full transition-all ${review.atsScore >= 80 ? 'bg-green-500' : review.atsScore >= 60 ? 'bg-yellow-500' : 'bg-red-500'}`}
                  style={{ width: `${review.atsScore}%` }}
                />
              </div>
              {review.missingKeywords && review.missingKeywords.length > 0 && (
                <div className="flex flex-wrap gap-1.5">
                  <span className="text-xs text-slate-400 font-medium">Missing Keywords:</span>
                  {review.missingKeywords.map((k, idx) => (
                    <span key={idx} className="text-xs bg-red-900/30 text-red-400 border border-red-800 px-2.5 py-0.5 rounded-full font-mono">
                      +{k}
                    </span>
                  ))}
                </div>
              )}
            </div>
          </div>

          {/* Strengths */}
          {review.strengths && review.strengths.length > 0 && (
            <div className="bg-slate-900 rounded-2xl border border-slate-700 p-5">
              <h3 className="text-sm font-semibold text-green-400 uppercase tracking-wider mb-3">✅ Key Resume Strengths</h3>
              <ul className="flex flex-col gap-2">
                {review.strengths.map((s, i) => (
                  <li key={i} className="text-slate-300 text-sm flex items-start gap-2">
                    <span className="text-green-500 mt-0.5">•</span> {s}
                  </li>
                ))}
              </ul>
            </div>
          )}

          {/* Suggestions */}
          {suggestions && suggestions.length > 0 && (
            <div className="bg-slate-900 rounded-2xl border border-slate-700 p-5">
              <h3 className="text-sm font-semibold text-slate-400 uppercase tracking-wider mb-3">💡 Actionable AI Suggestions</h3>
              <div className="flex flex-col gap-3">
                {suggestions.map(s => (
                  <div key={s.suggestionId} className={`rounded-xl border p-4 ${SEV_COLOR[s.severity || 'MEDIUM']}`}>
                    <div className="flex items-start justify-between gap-3">
                      <div className="flex-1">
                        <div className="flex items-center gap-2 mb-1">
                          <span className={`text-xs font-bold px-2 py-0.5 rounded-full ${SEV_BADGE[s.severity || 'MEDIUM']}`}>{s.severity || 'MEDIUM'}</span>
                          <span className="text-xs text-slate-400 font-medium">{s.category}</span>
                        </div>
                        <p className="text-slate-200 text-sm leading-relaxed">{s.message}</p>
                      </div>
                      {s.accepted === null ? (
                        <div className="flex gap-2 flex-shrink-0">
                          <button
                            onClick={() => handleAccept(s.suggestionId, true)}
                            className="text-xs px-3 py-1.5 bg-green-700 hover:bg-green-600 text-white rounded-lg transition-all font-semibold"
                          >
                            ✓ Accept
                          </button>
                          <button
                            onClick={() => handleAccept(s.suggestionId, false)}
                            className="text-xs px-3 py-1.5 bg-slate-700 hover:bg-slate-600 text-slate-300 rounded-lg transition-all font-semibold"
                          >
                            ✗ Reject
                          </button>
                        </div>
                      ) : (
                        <span className={`text-xs font-semibold flex-shrink-0 ${s.accepted ? 'text-green-400' : 'text-slate-500'}`}>
                          {s.accepted ? '✓ Accepted' : '✗ Rejected'}
                        </span>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}
        </>
      )}
    </div>
  );
}

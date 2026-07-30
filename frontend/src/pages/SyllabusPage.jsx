import { useState, useEffect } from 'react';
import { useStudent } from '../context/StudentContext';
import { uploadSyllabus, getAcademicAnalysis } from '../api';

const IMPORTANCE_STYLE = {
  HIGH: 'text-red-400 bg-red-400/10 border-red-500/30',
  MEDIUM: 'text-yellow-400 bg-yellow-400/10 border-yellow-500/30',
  LOW: 'text-green-400 bg-green-400/10 border-green-500/30',
};

export default function SyllabusPage() {
  const { student } = useStudent();
  const [files, setFiles] = useState([]);
  const [dragging, setDragging] = useState(false);
  const [notes, setNotes] = useState('');
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [fetchingSaved, setFetchingSaved] = useState(true);
  const [error, setError] = useState(null);

  const studentId = student?.studentId || student?.id;

  // Load saved syllabus analysis from PostgreSQL database on mount
  useEffect(() => {
    const loadSaved = async () => {
      if (!studentId) {
        setFetchingSaved(false);
        return;
      }
      try {
        const res = await getAcademicAnalysis(studentId);
        const data = res.data?.data || res.data;
        if (data && (data.subjectPriorities || data.topics)) {
          setResult(data);
        }
      } catch (err) {
        console.warn('No cached syllabus analysis found for student:', err);
      } finally {
        setFetchingSaved(false);
      }
    };
    loadSaved();
  }, [studentId]);

  const handleFilesAdded = (fileList) => {
    const validPdfs = Array.from(fileList).filter(f => f.type === 'application/pdf' || f.name.toLowerCase().endsWith('.pdf'));
    if (validPdfs.length > 0) {
      setFiles(prev => [...prev, ...validPdfs]);
      setError(null);
    } else {
      setError('Please upload PDF files only.');
    }
  };

  const handleDrop = (e) => {
    e.preventDefault();
    setDragging(false);
    if (e.dataTransfer.files?.length) {
      handleFilesAdded(e.dataTransfer.files);
    }
  };

  const removeFile = (index) => {
    setFiles(prev => prev.filter((_, i) => i !== index));
  };

  const handleAnalyze = async () => {
    if (files.length === 0) return;
    setLoading(true);
    setError(null);
    try {
      const fd = new FormData();
      files.forEach(f => fd.append('files', f));
      if (studentId) {
        fd.append('studentId', studentId);
      }
      if (notes.trim()) {
        fd.append('notes', notes.trim());
      }

      const res = await uploadSyllabus(fd);
      const data = res.data?.data || res.data;
      setResult(data);
    } catch (err) {
      console.error('Syllabus Analysis Error:', err);
      setError(err.response?.data?.message || 'Failed to analyze syllabus files. Please make sure backend is running and try again.');
    } finally {
      setLoading(false);
    }
  };

  if (fetchingSaved) {
    return (
      <div className="flex items-center justify-center h-48">
        <div className="text-slate-400 animate-pulse">Loading saved syllabus analysis...</div>
      </div>
    );
  }

  return (
    <div className="max-w-3xl flex flex-col gap-6">
      <div>
        <h2 className="text-2xl font-bold text-white">Agent 1 — Multi-Syllabus Placement Analyzer</h2>
        <p className="text-slate-400 mt-1">Upload your college syllabus PDF files to get an instant analysis of which subjects are most critical for campus placements.</p>
      </div>

      {/* File Upload Zone */}
      <div
        onDragOver={(e) => { e.preventDefault(); setDragging(true); }}
        onDragLeave={() => setDragging(false)}
        onDrop={handleDrop}
        onClick={() => document.getElementById('syllabus-multi-input').click()}
        className={`border-2 border-dashed rounded-2xl p-8 text-center cursor-pointer transition-all
          ${dragging ? 'border-indigo-400 bg-indigo-900/20' : 'border-slate-600 hover:border-slate-500 hover:bg-slate-800/30'}`}
      >
        <input
          id="syllabus-multi-input"
          type="file"
          accept=".pdf"
          multiple
          className="hidden"
          onChange={(e) => e.target.files?.length && handleFilesAdded(e.target.files)}
        />
        <div className="text-4xl mb-2">📂</div>
        <p className="text-slate-200 font-medium">Drag & drop your syllabus PDF files here</p>
        <p className="text-slate-400 text-xs mt-1">Select one or multiple syllabus documents (DBMS, DSA, OS, Web Dev, etc.)</p>
      </div>

      {/* Selected Files List */}
      {files.length > 0 && (
        <div className="bg-slate-900 rounded-xl border border-slate-700 p-4 flex flex-col gap-2">
          <p className="text-xs text-slate-400 font-semibold uppercase tracking-wider">Selected Syllabus Files ({files.length})</p>
          <div className="flex flex-col gap-2">
            {files.map((f, idx) => (
              <div key={idx} className="flex items-center justify-between bg-slate-800 px-3 py-2 rounded-lg text-sm">
                <span className="text-green-400 font-medium truncate">📄 {f.name} <span className="text-slate-400 text-xs">({(f.size / 1024).toFixed(1)} KB)</span></span>
                <button
                  onClick={(e) => { e.stopPropagation(); removeFile(idx); }}
                  className="text-xs text-red-400 hover:text-red-300 font-bold px-2 py-1 bg-red-900/20 rounded"
                >
                  ✕ Remove
                </button>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Context notes */}
      <div className="flex flex-col gap-1">
        <label className="text-xs text-slate-400">Additional Context / Target Role (Optional)</label>
        <input
          type="text"
          value={notes}
          onChange={e => setNotes(e.target.value)}
          placeholder="e.g. Preparing for Product-Based Companies or Backend Java Developer"
          className="bg-slate-800 border border-slate-600 rounded-lg px-3 py-2 text-white text-sm focus:outline-none focus:border-indigo-500"
        />
      </div>

      {error && (
        <div className="bg-red-900/30 border border-red-700 text-red-300 p-4 rounded-xl text-sm">
          ⚠️ {error}
        </div>
      )}

      <button
        onClick={handleAnalyze}
        disabled={files.length === 0 || loading}
        className="py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl transition-all disabled:opacity-40"
      >
        {loading ? '🔍 Analyzing Syllabus Files with AI...' : `🚀 Analyze ${files.length} Syllabus File${files.length > 1 ? 's' : ''}`}
      </button>

      {/* Analysis Results (Saved in DB or newly generated) */}
      {result && (
        <div className="flex flex-col gap-6 mt-2">
          {/* Overall Assessment */}
          {result.overallAssessment && (
            <div className="bg-slate-900 rounded-2xl border border-indigo-500/30 p-5 bg-gradient-to-r from-indigo-950/40 to-slate-900">
              <h3 className="text-sm font-semibold text-indigo-400 uppercase tracking-wider mb-2">💡 Curriculum Placement Assessment</h3>
              <p className="text-slate-200 text-sm leading-relaxed">{result.overallAssessment}</p>
            </div>
          )}

          {/* Subject Placement Priorities */}
          {result.subjectPriorities && result.subjectPriorities.length > 0 && (
            <div className="bg-slate-900 rounded-2xl border border-slate-700 p-5">
              <h3 className="text-sm font-semibold text-slate-400 uppercase tracking-wider mb-4">Subject-wise Placement Importance</h3>
              <div className="flex flex-col gap-3">
                {result.subjectPriorities.map((item, i) => (
                  <div key={i} className="bg-slate-800/80 rounded-xl border border-slate-700 p-4 flex flex-col gap-2">
                    <div className="flex items-center justify-between">
                      <div className="flex items-center gap-2">
                        <span className="text-white font-semibold text-base">{item.subjectName}</span>
                        {item.placementWeightagePercentage && (
                          <span className="text-xs text-indigo-300 bg-indigo-900/50 px-2 py-0.5 rounded-md font-mono">
                            {item.placementWeightagePercentage}% Weightage
                          </span>
                        )}
                      </div>
                      <span className={`text-xs font-bold px-3 py-1 rounded-full border ${IMPORTANCE_STYLE[item.importance] || IMPORTANCE_STYLE.MEDIUM}`}>
                        {item.importance} IMPORTANCE
                      </span>
                    </div>
                    <p className="text-slate-300 text-sm">{item.rationale}</p>
                    {item.keyTopics && item.keyTopics.length > 0 && (
                      <div className="flex flex-wrap gap-1.5 mt-1">
                        {item.keyTopics.map((kt, j) => (
                          <span key={j} className="bg-slate-900 text-slate-400 text-xs px-2.5 py-0.5 rounded-md border border-slate-700">
                            #{kt}
                          </span>
                        ))}
                      </div>
                    )}
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Top Placement Topics */}
          {((result.placementRelevantTopics && result.placementRelevantTopics.length > 0) || (result.topics && result.topics.length > 0)) && (
            <div className="bg-slate-900 rounded-2xl border border-slate-700 p-5">
              <h3 className="text-sm font-semibold text-slate-400 uppercase tracking-wider mb-3">High-Priority Placement Topics</h3>
              <div className="flex flex-wrap gap-2">
                {(result.placementRelevantTopics || result.topics || []).map((t, idx) => {
                  const name = typeof t === 'string' ? t : t.topic;
                  return (
                    <span key={idx} className="bg-indigo-900/40 text-indigo-300 border border-indigo-700/50 px-3 py-1 rounded-full text-xs font-medium">
                      {name}
                    </span>
                  );
                })}
              </div>
            </div>
          )}

          {/* Weekly Study Roadmap */}
          {result.weeklyStudyRoadmap && result.weeklyStudyRoadmap.length > 0 && (
            <div className="bg-slate-900 rounded-2xl border border-slate-700 p-5">
              <h3 className="text-sm font-semibold text-slate-400 uppercase tracking-wider mb-3">Recommended Study Plan</h3>
              <div className="flex flex-col gap-2">
                {result.weeklyStudyRoadmap.map((item, i) => (
                  <div key={i} className="flex flex-col bg-slate-800 rounded-lg p-3 gap-1">
                    <div className="flex items-center justify-between">
                      <span className="text-indigo-400 font-semibold text-xs uppercase">Week {item.week || i + 1}: {item.focus}</span>
                    </div>
                    {item.topicsToCover && (
                      <p className="text-slate-300 text-sm">
                        <span className="text-slate-500 font-medium">Topics:</span> {Array.isArray(item.topicsToCover) ? item.topicsToCover.join(', ') : item.topicsToCover}
                      </p>
                    )}
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );
}

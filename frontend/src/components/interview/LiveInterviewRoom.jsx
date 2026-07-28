import { useState, useRef } from 'react';
import { useStudent } from '../../context/StudentContext';
import ConfidencePanel from '../analytics/ConfidencePanel';
import { startSession, evaluateSession } from '../../api/interviewApi';

const DUMMY_TRANSCRIPT = [
  { role: 'Interviewer', text: 'Tell me about yourself and your experience with Spring Boot.' },
  { role: 'Candidate', text: 'I am a final year CSE student with hands-on experience in Spring Boot and React...' },
  { role: 'Interviewer', text: 'Good. Can you explain how Dependency Injection works in Spring?' },
];

export default function LiveInterviewRoom() {
  const { student, sessionId, setSessionId } = useStudent();
  const [webcamOn, setWebcamOn] = useState(false);
  const [sessionStarted, setSessionStarted] = useState(false);
  const [transcript, setTranscript] = useState(DUMMY_TRANSCRIPT);
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const transcriptEndRef = useRef(null);

  const handleStartInterview = async () => {
    setLoading(true);
    try {
      const res = await startSession({
        studentId: student?.studentId || '00000000-0000-0000-0000-000000000001',
        resumeVersionId: null,
        mode: 'Technical',
      });
      setSessionId(res.data.data.sessionId);
      setSessionStarted(true);
      setWebcamOn(true);
    } catch (e) {
      console.error(e);
      // Allow demo mode without backend
      setSessionStarted(true);
      setWebcamOn(true);
    } finally {
      setLoading(false);
    }
  };

  const handleEndInterview = async () => {
    setLoading(true);
    try {
      if (sessionId) {
        const res = await evaluateSession(sessionId);
        setResult(res.data.data);
      }
    } catch (e) {
      console.error(e);
    } finally {
      setLoading(false);
      setSessionStarted(false);
    }
  };

  return (
    <div className="flex gap-4 h-full">
      {/* Left — Avatar + Transcript */}
      <div className="flex-1 flex flex-col gap-4">

        {/* 3D Avatar Video Placeholder */}
        <div className="relative bg-slate-900 rounded-2xl border border-slate-700 overflow-hidden"
          style={{ aspectRatio: '16/9' }}>
          <div className="absolute inset-0 flex flex-col items-center justify-center gap-3">
            <div className="w-24 h-24 rounded-full bg-indigo-600 flex items-center justify-center text-5xl shadow-lg shadow-indigo-500/30">
              🤖
            </div>
            <p className="text-slate-300 font-semibold text-lg">AI HR Interviewer</p>
            <p className="text-slate-500 text-sm">HeyGen / D-ID Avatar Stream</p>
            {sessionStarted && (
              <span className="bg-green-500 text-white text-xs px-3 py-1 rounded-full animate-pulse">
                Interview in Progress
              </span>
            )}
          </div>
          {/* Decorative gradient */}
          <div className="absolute inset-0 bg-gradient-to-b from-indigo-900/20 to-slate-900/60 pointer-events-none" />
        </div>

        {/* Transcript Box */}
        <div className="flex-1 bg-slate-900 rounded-2xl border border-slate-700 p-4 flex flex-col">
          <h3 className="text-sm font-semibold text-slate-400 mb-3 uppercase tracking-wider">
            Live Transcript
          </h3>
          <div className="flex-1 overflow-y-auto flex flex-col gap-3 max-h-64">
            {transcript.map((msg, i) => (
              <div key={i} className={`flex gap-2 ${msg.role === 'Candidate' ? 'flex-row-reverse' : ''}`}>
                <div className={`w-7 h-7 rounded-full flex items-center justify-center text-xs flex-shrink-0
                  ${msg.role === 'Interviewer' ? 'bg-indigo-600' : 'bg-green-600'}`}>
                  {msg.role === 'Interviewer' ? '🤖' : '👤'}
                </div>
                <div className={`max-w-xs px-3 py-2 rounded-xl text-sm
                  ${msg.role === 'Interviewer'
                    ? 'bg-slate-800 text-slate-200'
                    : 'bg-indigo-900 text-indigo-100'}`}>
                  <span className="block text-xs font-semibold mb-1 opacity-60">{msg.role}</span>
                  {msg.text}
                </div>
              </div>
            ))}
            <div ref={transcriptEndRef} />
          </div>
        </div>

        {/* Controls */}
        <div className="flex gap-3">
          {!sessionStarted ? (
            <button
              onClick={handleStartInterview}
              disabled={loading}
              className="flex-1 py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl transition-all disabled:opacity-50"
            >
              {loading ? 'Starting...' : '🎤 Start Interview'}
            </button>
          ) : (
            <button
              onClick={handleEndInterview}
              disabled={loading}
              className="flex-1 py-3 bg-red-600 hover:bg-red-700 text-white font-semibold rounded-xl transition-all disabled:opacity-50"
            >
              {loading ? 'Evaluating...' : '⏹ End & Evaluate'}
            </button>
          )}
        </div>

        {/* Result Card */}
        {result && (
          <div className="bg-slate-800 rounded-xl border border-green-500/30 p-4">
            <h4 className="text-green-400 font-semibold mb-2">📊 Session Result</h4>
            <div className="grid grid-cols-2 gap-3 text-sm">
              <div className="bg-slate-900 rounded-lg p-3 text-center">
                <div className="text-slate-400 text-xs">Technical Score</div>
                <div className="text-2xl font-bold text-indigo-400 mt-1">{result.technicalScore}</div>
              </div>
              <div className="bg-slate-900 rounded-lg p-3 text-center">
                <div className="text-slate-400 text-xs">Overall Score</div>
                <div className="text-2xl font-bold text-green-400 mt-1">{result.overallScore}</div>
              </div>
            </div>
            <p className="text-slate-300 text-sm mt-3">{result.summary}</p>
          </div>
        )}
      </div>

      {/* Right — Agent 6 Confidence Panel */}
      <div className="w-56 flex flex-col gap-4">
        <div className="bg-slate-900 rounded-2xl border border-slate-700 p-4">
          <h3 className="text-sm font-semibold text-slate-400 mb-3 uppercase tracking-wider">
            Agent 6 — Confidence
          </h3>
          <ConfidencePanel sessionId={sessionId} isActive={webcamOn} />
        </div>
      </div>
    </div>
  );
}

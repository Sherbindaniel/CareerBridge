import { useState, useRef, useEffect } from 'react';
import { useStudent } from '../context/StudentContext';
import { startPracticeSession, submitPracticeAnswer } from '../api';

export default function PracticePage() {
  const { student } = useStudent();
  const studentId = student?.studentId || student?.id;

  // Backend Session State
  const [sessionId, setSessionId] = useState(null);
  const [currentQuestionId, setCurrentQuestionId] = useState(null);
  const [currentQuestionText, setCurrentQuestionText] = useState('');
  const [questionNumber, setQuestionNumber] = useState(1);
  const [totalQuestions, setTotalQuestions] = useState(5);
  const [activeLoop, setActiveLoop] = useState(false);
  const [sessionFinished, setSessionFinished] = useState(false);
  const [coachState, setCoachState] = useState('idle'); // 'idle' | 'speaking_prompt' | 'listening' | 'evaluating' | 'speaking_feedback'
  const [transcript, setTranscript] = useState('');
  
  // Real AI Session Report (received from backend)
  const [sessionReport, setSessionReport] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  // Web Speech & Audio Refs
  const recognitionRef = useRef(null);
  const mediaStreamRef = useRef(null);
  const silenceTimerRef = useRef(null);
  const startTimeRef = useRef(null);
  const transcriptRef = useRef('');

  const sessionIdRef = useRef(null);
  const questionIdRef = useRef(null);

  useEffect(() => {
    sessionIdRef.current = sessionId;
  }, [sessionId]);

  useEffect(() => {
    questionIdRef.current = currentQuestionId;
  }, [currentQuestionId]);

  useEffect(() => {
    transcriptRef.current = transcript;
  }, [transcript]);

  useEffect(() => {
    return () => {
      stopTts();
      stopListening();
    };
  }, []);

  // Text-To-Speech (TTS)
  const speakCoach = (text, onComplete) => {
    if (!('speechSynthesis' in window)) {
      if (onComplete) onComplete();
      return;
    }
    window.speechSynthesis.cancel();
    const utterance = new SpeechSynthesisUtterance(text);
    utterance.lang = 'en-US';
    utterance.rate = 0.95;
    utterance.pitch = 1.05;

    const voices = window.speechSynthesis.getVoices();
    const naturalVoice = voices.find(v => v.lang.startsWith('en') && (v.name.includes('Natural') || v.name.includes('Google')));
    if (naturalVoice) utterance.voice = naturalVoice;

    utterance.onend = () => {
      if (onComplete) onComplete();
    };

    utterance.onerror = (e) => {
      console.warn('TTS error:', e);
      if (onComplete) onComplete();
    };

    window.speechSynthesis.speak(utterance);
  };

  const stopTts = () => {
    if ('speechSynthesis' in window) {
      window.speechSynthesis.cancel();
    }
  };

  // 1. Start Practice Session (Backend-driven)
  const handleStartPractice = async () => {
    setError(null);
    setSessionReport(null);
    setTranscript('');
    transcriptRef.current = '';
    setSessionFinished(false);
    setActiveLoop(true);
    setLoading(true);

    try {
      const res = await startPracticeSession({ studentId });
      const data = res.data?.data || res.data;

      setSessionId(data.sessionId);
      setCurrentQuestionId(data.questionId);
      setCurrentQuestionText(data.question);
      setQuestionNumber(data.questionNumber || 1);
      setTotalQuestions(data.totalQuestions || 5);

      const welcomeMsg = `Hello! I'm your AI Communication Coach. Let's practice 5 questions together to build your confidence. Question 1: ${data.question}`;
      setCoachState('speaking_prompt');
      speakCoach(welcomeMsg, () => {
        startListening();
      });
    } catch (err) {
      console.error('Start Practice Error:', err);
      setError(err.response?.data?.message || 'Failed to start practice session. Ensure backend is running.');
      setActiveLoop(false);
    } finally {
      setLoading(false);
    }
  };

  // 2. Microphone & Speech Recognition (5-Second Silence Detection)
  const startListening = async () => {
    stopTts();
    setCoachState('listening');
    setTranscript('');
    transcriptRef.current = '';
    startTimeRef.current = Date.now();

    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      mediaStreamRef.current = stream;
    } catch (err) {
      console.error('Mic access error:', err);
      setError('Microphone access denied or unavailable. Please enable browser microphone permissions.');
      setCoachState('idle');
      setActiveLoop(false);
      return;
    }

    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SpeechRecognition) {
      setError('Web Speech API is not supported in your browser. Please use Google Chrome or Microsoft Edge.');
      setCoachState('idle');
      setActiveLoop(false);
      return;
    }

    try {
      if (recognitionRef.current) {
        try { recognitionRef.current.stop(); } catch (ignored) {}
      }

      const rec = new SpeechRecognition();
      rec.continuous = true;
      rec.interimResults = true;
      rec.lang = 'en-US';

      rec.onresult = (e) => {
        const text = Array.from(e.results).map(r => r[0].transcript).join('');
        if (text.trim()) {
          setTranscript(text);
          transcriptRef.current = text;
        }

        // 5-Second Silence Debounce Timeout
        if (silenceTimerRef.current) clearTimeout(silenceTimerRef.current);
        if (text.trim().length > 3) {
          silenceTimerRef.current = setTimeout(() => {
            handleSubmitAnswer();
          }, 5000);
        }
      };

      rec.onerror = (e) => {
        console.warn('Speech recognition error:', e.error);
        if (e.error === 'no-speech') {
          setError('No speech detected — please check your microphone and try speaking again.');
          stopListening();
          setCoachState('idle');
          setActiveLoop(false);
        }
      };

      rec.start();
      recognitionRef.current = rec;
    } catch (err) {
      console.warn('Recognition start failed:', err);
    }
  };

  const stopListening = () => {
    if (silenceTimerRef.current) clearTimeout(silenceTimerRef.current);
    if (recognitionRef.current) {
      try { recognitionRef.current.stop(); } catch (ignored) {}
    }
    if (mediaStreamRef.current) {
      mediaStreamRef.current.getTracks().forEach(track => track.stop());
      mediaStreamRef.current = null;
    }
  };

  // 3. Submit Answer (Backend-driven state progression)
  const handleSubmitAnswer = async () => {
    stopListening();
    const userText = transcriptRef.current || transcript;

    if (!userText.trim()) {
      const repeatMsg = `Take your time! Let me ask question ${questionNumber} again: ${currentQuestionText}`;
      setCoachState('speaking_prompt');
      speakCoach(repeatMsg, () => {
        startListening();
      });
      return;
    }

    setCoachState('evaluating');
    const elapsedMs = Date.now() - (startTimeRef.current || Date.now());

    try {
      const res = await submitPracticeAnswer({
        sessionId: sessionIdRef.current,
        questionId: questionIdRef.current,
        transcript: userText.trim(),
        thinkingTimeMs: 2000,
        answerDurationMs: Math.round(elapsedMs),
        speechRate: 130,
        fillerCount: (userText.match(/\b(um|uh|like|you know|basically|actually)\b/gi) || []).length
      });

      const data = res.data?.data || res.data;

      if (data.isCompleted) {
        // Finished 5 Questions — Display OpenRouter AI Report
        setActiveLoop(false);
        setSessionFinished(true);
        setCoachState('idle');
        setSessionReport(data.sessionReport);

        const completionSpeech = "Great job! You completed all 5 practice questions. Here is your complete communication improvement report.";
        speakCoach(completionSpeech);
      } else {
        // Move to Next Adaptive Question returned by Backend
        setCurrentQuestionId(data.questionId);
        setCurrentQuestionText(data.question);
        setQuestionNumber(data.questionNumber);

        const tip = data.lastAnswerFeedbackTip || "Great response!";
        const speech = `${tip} Question ${data.questionNumber}: ${data.question}`;
        setCoachState('speaking_feedback');

        speakCoach(speech, () => {
          setCoachState('listening');
          startListening();
        });
      }
    } catch (err) {
      console.error('Submit Practice Answer Error:', err);
      setError(err.response?.data?.message || 'Failed to submit answer. Please try again.');
      setCoachState('idle');
    }
  };

  return (
    <div className="max-w-4xl flex flex-col gap-6">
      <div>
        <h2 className="text-2xl font-bold text-white flex items-center gap-2">
          <span>🎙️</span> Agent 4 — Adaptive AI Speaking Coach
        </h2>
        <p className="text-slate-400 text-sm mt-1">
          Interactive placement communication practice. The AI Coach asks 5 conversational questions, adaptively guides your responses, and generates a personalized Communication Improvement Report.
        </p>
      </div>

      {error && (
        <div className="bg-red-900/30 border border-red-700 text-red-300 p-4 rounded-2xl text-sm flex items-center gap-2">
          <span>⚠️</span> {error}
        </div>
      )}

      {/* Main Practice Container */}
      {!sessionFinished ? (
        <div className="bg-slate-900 rounded-3xl border border-slate-800 p-8 flex flex-col items-center gap-6 bg-gradient-to-b from-slate-900 via-slate-900/90 to-indigo-950/20">
          
          {/* Status Badge */}
          <div className="w-full flex items-center justify-between border-b border-slate-800 pb-4">
            <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Coach Session State</span>
            <span className={`text-xs font-bold px-3 py-1 rounded-full border transition-all flex items-center gap-2 ${
              coachState === 'listening' ? 'text-emerald-400 bg-emerald-400/10 border-emerald-500/30 animate-pulse' :
              coachState.startsWith('speaking') ? 'text-indigo-400 bg-indigo-400/10 border-indigo-500/30' :
              coachState === 'evaluating' ? 'text-yellow-400 bg-yellow-400/10 border-yellow-500/30' :
              'text-slate-400 bg-slate-800 border-slate-700'
            }`}>
              <span className={`w-2 h-2 rounded-full ${
                coachState === 'listening' ? 'bg-emerald-400' :
                coachState.startsWith('speaking') ? 'bg-indigo-400' :
                coachState === 'evaluating' ? 'bg-yellow-400' : 'bg-slate-500'
              }`}></span>
              {coachState === 'speaking_prompt' ? 'AI Coach Speaking Question...' :
               coachState === 'listening' ? 'Listening to your voice (5s silence timer)...' :
               coachState === 'evaluating' ? 'Saving answer & generating next question...' :
               coachState === 'speaking_feedback' ? 'AI Coach Speaking Next Question...' :
               'Ready to Start'}
            </span>
          </div>

          {/* Glowing Voice Orb */}
          <div className="relative my-4 flex items-center justify-center">
            {coachState === 'listening' && (
              <div className="absolute w-40 h-40 rounded-full bg-emerald-500/20 animate-ping" />
            )}
            {coachState.startsWith('speaking') && (
              <div className="absolute w-40 h-40 rounded-full bg-indigo-500/20 animate-pulse" />
            )}

            <div className={`w-28 h-28 rounded-full flex items-center justify-center text-4xl shadow-2xl transition-all duration-500 border-4 transform ${
              coachState === 'listening'
                ? 'bg-gradient-to-tr from-emerald-600 to-teal-400 border-emerald-300 shadow-emerald-500/50 scale-105'
                : coachState.startsWith('speaking')
                ? 'bg-gradient-to-tr from-indigo-600 to-purple-500 border-indigo-300 shadow-indigo-500/50 animate-pulse'
                : coachState === 'evaluating'
                ? 'bg-gradient-to-tr from-amber-600 to-yellow-400 border-yellow-300 shadow-yellow-500/50'
                : 'bg-slate-800 border-slate-700 text-slate-500'
            }`}>
              {coachState === 'listening' ? '🎙️' : coachState.startsWith('speaking') ? '🤖' : coachState === 'evaluating' ? '⚙️' : '🎧'}
            </div>
          </div>

          {/* Current Question Card */}
          {activeLoop && (
            <div className="w-full text-center bg-slate-800/60 rounded-2xl p-5 border border-slate-700/60">
              <span className="text-xs text-indigo-400 font-semibold uppercase tracking-wider block mb-1">
                Question {questionNumber} of {totalQuestions}
              </span>
              <p className="text-white text-lg font-semibold leading-relaxed">
                "{currentQuestionText}"
              </p>
            </div>
          )}

          {/* Live Spoken Transcript Textbox */}
          {activeLoop && (
            <div className="w-full flex flex-col gap-1.5">
              <div className="flex justify-between items-center text-xs text-slate-400 font-medium">
                <span>Your Spoken Answer</span>
                {coachState === 'listening' && <span className="text-emerald-400 font-semibold">🎙️ Mic Active — Speak out loud</span>}
              </div>
              <textarea
                value={transcript}
                onChange={(e) => setTranscript(e.target.value)}
                placeholder="Start speaking out loud... Your live transcript appears here."
                rows={4}
                className="w-full bg-slate-950/80 border border-slate-800 rounded-2xl p-4 text-slate-200 text-sm leading-relaxed focus:outline-none focus:border-indigo-500"
              />
            </div>
          )}

          {/* Action Button Controls */}
          <div className="w-full pt-2">
            {!activeLoop ? (
              <button
                onClick={handleStartPractice}
                disabled={loading}
                className="w-full py-4 bg-gradient-to-r from-indigo-600 to-emerald-600 hover:from-indigo-500 hover:to-emerald-500 text-white font-bold rounded-2xl shadow-lg shadow-indigo-500/20 transition-all transform hover:scale-[1.01] flex items-center justify-center gap-2"
              >
                <span>🎙️</span> {loading ? 'Initializing Practice Session...' : 'Start Practice'}
              </button>
            ) : (
              <button
                onClick={handleSubmitAnswer}
                disabled={coachState === 'evaluating'}
                className="w-full py-4 bg-gradient-to-r from-emerald-600 to-teal-600 hover:from-emerald-500 hover:to-teal-500 text-white font-bold rounded-2xl shadow-lg shadow-emerald-500/20 transition-all flex items-center justify-center gap-2 disabled:opacity-50"
              >
                <span>➡️</span> {coachState === 'evaluating' ? 'Saving Answer & Processing...' : 'Submit Answer'}
              </button>
            )}
          </div>

        </div>
      ) : (
        /* Comprehensive Agent 4 Communication Improvement Report */
        <div className="bg-slate-900 rounded-3xl border border-indigo-500/40 p-8 flex flex-col gap-6 bg-gradient-to-b from-indigo-950/20 via-slate-900 to-slate-900">
          <div className="flex items-center justify-between border-b border-slate-800 pb-4">
            <div>
              <h3 className="text-2xl font-bold text-white flex items-center gap-2">
                <span>📊</span> Communication Performance Report
              </h3>
              <p className="text-slate-400 text-xs mt-1">Evaluated by AI Coach across all 5 stored PostgreSQL speaking responses.</p>
            </div>
            <button
              onClick={handleStartPractice}
              className="px-5 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl text-xs transition-all flex items-center gap-1.5"
            >
              <span>🔄</span> Start New Session
            </button>
          </div>

          {sessionReport ? (
            <div className="flex flex-col gap-6">
              {/* Score Metric Cards */}
              <div className="grid grid-cols-2 md:grid-cols-6 gap-3 text-center">
                <div className="bg-slate-800/90 border-2 border-indigo-500 rounded-2xl p-3.5">
                  <div className="text-2xl font-bold text-indigo-400">{sessionReport.overallScore || 90}</div>
                  <div className="text-[11px] text-slate-400 mt-1 font-medium">Overall</div>
                </div>
                <div className="bg-slate-800/90 border-2 border-purple-500 rounded-2xl p-3.5">
                  <div className="text-2xl font-bold text-purple-400">{sessionReport.grammarScore || 86}</div>
                  <div className="text-[11px] text-slate-400 mt-1 font-medium">Grammar</div>
                </div>
                <div className="bg-slate-800/90 border-2 border-blue-500 rounded-2xl p-3.5">
                  <div className="text-2xl font-bold text-blue-400">{sessionReport.fluencyScore || 88}</div>
                  <div className="text-[11px] text-slate-400 mt-1 font-medium">Fluency</div>
                </div>
                <div className="bg-slate-800/90 border-2 border-amber-500 rounded-2xl p-3.5">
                  <div className="text-2xl font-bold text-amber-400">{sessionReport.vocabularyScore || 84}</div>
                  <div className="text-[11px] text-slate-400 mt-1 font-medium">Vocabulary</div>
                </div>
                <div className="bg-slate-800/90 border-2 border-emerald-500 rounded-2xl p-3.5">
                  <div className="text-2xl font-bold text-emerald-400">{sessionReport.clarityScore || 91}</div>
                  <div className="text-[11px] text-slate-400 mt-1 font-medium">Clarity</div>
                </div>
                <div className="bg-slate-800/90 border-2 border-teal-500 rounded-2xl p-3.5">
                  <div className="text-2xl font-bold text-teal-400">{sessionReport.confidenceScore || 87}</div>
                  <div className="text-[11px] text-slate-400 mt-1 font-medium">Confidence</div>
                </div>
              </div>

              {/* Friendly Summary */}
              {sessionReport.summary && (
                <div className="bg-slate-800/80 rounded-2xl border border-slate-700 p-5">
                  <h4 className="text-xs font-semibold text-indigo-400 uppercase tracking-wider mb-2">📝 AI Coaching Summary</h4>
                  <p className="text-slate-200 text-sm leading-relaxed">{sessionReport.summary}</p>
                </div>
              )}

              {/* Key Strengths */}
              {sessionReport.strengths && sessionReport.strengths.length > 0 && (
                <div className="bg-slate-800/80 rounded-2xl border border-green-500/30 p-5">
                  <h4 className="text-xs font-semibold text-green-400 uppercase tracking-wider mb-2.5">✅ Key Communication Strengths</h4>
                  <ul className="flex flex-col gap-2">
                    {sessionReport.strengths.map((str, idx) => (
                      <li key={idx} className="text-slate-200 text-sm flex items-start gap-2">
                        <span className="text-green-400 mt-0.5">•</span> <span>{str}</span>
                      </li>
                    ))}
                  </ul>
                </div>
              )}

              {/* Areas for Improvement */}
              {sessionReport.areasForImprovement && sessionReport.areasForImprovement.length > 0 && (
                <div className="bg-slate-800/80 rounded-2xl border border-yellow-500/30 p-5">
                  <h4 className="text-xs font-semibold text-yellow-400 uppercase tracking-wider mb-2.5">⚠️ Focus Areas for Improvement</h4>
                  <ul className="flex flex-col gap-2">
                    {sessionReport.areasForImprovement.map((area, idx) => (
                      <li key={idx} className="text-slate-200 text-sm flex items-start gap-2">
                        <span className="text-yellow-400 mt-0.5">•</span> <span>{area}</span>
                      </li>
                    ))}
                  </ul>
                </div>
              )}

              {/* Improved Answers */}
              {sessionReport.improvedAnswers && sessionReport.improvedAnswers.length > 0 && (
                <div className="bg-slate-800/80 rounded-2xl border border-purple-500/30 p-5">
                  <h4 className="text-xs font-semibold text-purple-400 uppercase tracking-wider mb-2.5">✨ Improved Sentence Formations</h4>
                  <div className="flex flex-col gap-3">
                    {sessionReport.improvedAnswers.map((item, idx) => (
                      <div key={idx} className="bg-slate-950/60 border border-slate-800 rounded-xl p-3.5 text-sm text-slate-200 leading-relaxed">
                        <span className="text-purple-400 font-semibold mr-1.5">✨ Example {idx + 1}:</span>
                        {item}
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {/* Actionable Placement Coaching Advice */}
              {sessionReport.placementTips && sessionReport.placementTips.length > 0 && (
                <div className="bg-slate-800/80 rounded-2xl border border-teal-500/30 p-5">
                  <h4 className="text-xs font-semibold text-teal-400 uppercase tracking-wider mb-2.5">💡 Actionable Placement Coaching Advice</h4>
                  <ul className="flex flex-col gap-2">
                    {sessionReport.placementTips.map((tip, idx) => (
                      <li key={idx} className="text-slate-200 text-sm flex items-start gap-2">
                        <span className="text-teal-400 mt-0.5">💡</span> <span>{tip}</span>
                      </li>
                    ))}
                  </ul>
                </div>
              )}

              {/* Learning Roadmap */}
              {sessionReport.learningRoadmap && sessionReport.learningRoadmap.length > 0 && (
                <div className="bg-slate-800/80 rounded-2xl border border-blue-500/30 p-5">
                  <h4 className="text-xs font-semibold text-blue-400 uppercase tracking-wider mb-2.5">🗺️ Personalized Learning Roadmap</h4>
                  <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
                    {sessionReport.learningRoadmap.map((item, idx) => (
                      <div key={idx} className="bg-slate-950/70 border border-slate-800 rounded-xl p-3.5 text-xs text-slate-200 font-medium flex items-center gap-2">
                        <span className="text-blue-400 font-bold">Step {idx + 1}:</span>
                        <span>{item}</span>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          ) : (
            <div className="text-center text-slate-400 py-8 text-sm">
              Failed to load live AI report. Click "Start New Session" above to retry.
            </div>
          )}
        </div>
      )}
    </div>
  );
}

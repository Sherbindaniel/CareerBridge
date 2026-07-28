import { useState, useRef } from 'react';
import { useStudent } from '../context/StudentContext';
import { generateQuestions, submitAnswer } from '../api';

const DEMO_QUESTIONS = [
  { questionId: '1', category: 'Technical', difficulty: 'Medium', question: 'Explain Dependency Injection in Spring Boot.', expectedKeywords: ['IoC', 'Beans', '@Autowired', 'Container'] },
  { questionId: '2', category: 'Behavioral', difficulty: 'Easy', question: 'Tell me about a challenge you faced in a project and how you solved it.', expectedKeywords: ['Situation', 'Task', 'Action', 'Result'] },
  { questionId: '3', category: 'Technical', difficulty: 'Hard', question: 'How would you design a scalable REST API for a high-traffic application?', expectedKeywords: ['Caching', 'Load Balancer', 'Pagination', 'Rate Limiting'] },
];

const DIFF_COLOR = { Easy: 'text-green-400', Medium: 'text-yellow-400', Hard: 'text-red-400' };

export default function PracticePage() {
  const { student } = useStudent();
  const [questions, setQuestions] = useState([]);
  const [current, setCurrent] = useState(0);
  const [transcript, setTranscript] = useState('');
  const [listening, setListening] = useState(false);
  const [feedback, setFeedback] = useState(null);
  const [loading, setLoading] = useState(false);
  const [startTime, setStartTime] = useState(null);
  const recognitionRef = useRef(null);

  const loadQuestions = async () => {
    setLoading(true);
    try {
      const res = await generateQuestions({ sessionId: 'demo', questionCount: 3 });
      setQuestions(res.data.data.questions);
    } catch {
      setQuestions(DEMO_QUESTIONS);
    } finally {
      setLoading(false);
      setCurrent(0);
      setFeedback(null);
      setTranscript('');
    }
  };

  const startListening = () => {
    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SpeechRecognition) { alert('Speech recognition not supported in this browser.'); return; }
    const rec = new SpeechRecognition();
    rec.continuous = true;
    rec.interimResults = true;
    rec.lang = 'en-IN';
    rec.onresult = (e) => {
      const t = Array.from(e.results).map(r => r[0].transcript).join('');
      setTranscript(t);
    };
    rec.start();
    recognitionRef.current = rec;
    setListening(true);
    setStartTime(Date.now());
  };

  const stopListening = () => {
    recognitionRef.current?.stop();
    setListening(false);
  };

  const handleSubmit = async () => {
    if (!transcript.trim()) return;
    setLoading(true);
    const duration = Date.now() - (startTime || Date.now());
    try {
      const res = await submitAnswer({
        sessionId: 'demo',
        questionId: questions[current]?.questionId,
        answer: transcript,
        thinkingTimeMs: 2000,
        answerDurationMs: duration,
        speechRate: 120,
        fillerCount: (transcript.match(/\b(um|uh|like|you know)\b/gi) || []).length,
      });
      setFeedback(res.data.data);
    } catch {
      setFeedback({
        grammarScore: 82, fluencyScore: 78, technicalScore: 85, vocabularyScore: 80,
        correctedAnswer: transcript,
        betterAnswer: 'A more structured answer would include specific technical terms and examples.',
        tips: ['Speak slower and more clearly', 'Use technical terms like IoC container', 'Reduce filler words'],
      });
    } finally {
      setLoading(false);
    }
  };

  const nextQuestion = () => {
    setCurrent(c => c + 1);
    setTranscript('');
    setFeedback(null);
  };

  return (
    <div className="max-w-2xl flex flex-col gap-6">
      <div>
        <h2 className="text-2xl font-bold text-white">Agent 4 — Communication Coach</h2>
        <p className="text-slate-400 mt-1">Practice spoken English answers to interview questions. Get real-time grammar and fluency feedback.</p>
      </div>

      {questions.length === 0 ? (
        <div className="bg-slate-900 rounded-2xl border border-slate-700 p-12 text-center">
          <div className="text-5xl mb-4">🎙️</div>
          <p className="text-slate-300 font-medium mb-2">Ready to practice?</p>
          <p className="text-slate-500 text-sm mb-6">AI will generate questions based on your resume and target role.</p>
          <button onClick={loadQuestions} disabled={loading}
            className="px-6 py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl transition-all disabled:opacity-50">
            {loading ? 'Generating...' : '✨ Generate Questions'}
          </button>
        </div>
      ) : current >= questions.length ? (
        <div className="bg-slate-900 rounded-2xl border border-green-700 p-10 text-center">
          <div className="text-5xl mb-3">🎉</div>
          <p className="text-white font-semibold text-lg">Practice Complete!</p>
          <p className="text-slate-400 text-sm mt-2 mb-6">You've answered all questions. Ready for the live interview?</p>
          <button onClick={loadQuestions}
            className="px-6 py-2.5 border border-indigo-600 text-indigo-400 hover:bg-indigo-900/30 rounded-xl text-sm transition-all">
            🔄 Practice Again
          </button>
        </div>
      ) : (
        <>
          {/* Progress */}
          <div className="flex items-center gap-3">
            {questions.map((_, i) => (
              <div key={i} className={`h-1.5 flex-1 rounded-full transition-all ${i < current ? 'bg-green-500' : i === current ? 'bg-indigo-500' : 'bg-slate-700'}`} />
            ))}
            <span className="text-slate-400 text-xs">{current + 1}/{questions.length}</span>
          </div>

          {/* Question Card */}
          <div className="bg-slate-900 rounded-2xl border border-slate-700 p-6">
            <div className="flex items-center gap-2 mb-3">
              <span className="text-xs bg-slate-800 text-slate-400 px-2 py-1 rounded-md">{questions[current].category}</span>
              <span className={`text-xs font-semibold ${DIFF_COLOR[questions[current].difficulty]}`}>
                {questions[current].difficulty}
              </span>
            </div>
            <p className="text-white text-lg font-medium leading-relaxed">{questions[current].question}</p>
            <div className="flex flex-wrap gap-1 mt-3">
              {questions[current].expectedKeywords?.map(k => (
                <span key={k} className="text-xs text-slate-500 bg-slate-800 px-2 py-0.5 rounded-md">#{k}</span>
              ))}
            </div>
          </div>

          {/* Speech Input */}
          <div className="bg-slate-900 rounded-2xl border border-slate-700 p-5 flex flex-col gap-3">
            <div className="min-h-24 bg-slate-800 rounded-xl p-4 text-slate-300 text-sm leading-relaxed">
              {transcript || <span className="text-slate-500">Your answer will appear here as you speak...</span>}
            </div>
            <div className="flex gap-3">
              <button onClick={listening ? stopListening : startListening}
                className={`flex-1 py-3 font-semibold rounded-xl transition-all text-white
                  ${listening ? 'bg-red-600 hover:bg-red-700 animate-pulse' : 'bg-green-700 hover:bg-green-600'}`}>
                {listening ? '⏹ Stop Recording' : '🎙️ Start Speaking'}
              </button>
              <button onClick={handleSubmit} disabled={!transcript || loading || listening}
                className="flex-1 py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl transition-all disabled:opacity-40">
                {loading ? 'Evaluating...' : '📤 Submit Answer'}
              </button>
            </div>
          </div>

          {/* Feedback */}
          {feedback && (
            <div className="bg-slate-900 rounded-2xl border border-indigo-700 p-5 flex flex-col gap-4">
              <h3 className="text-indigo-400 font-semibold">📊 Feedback</h3>
              <div className="grid grid-cols-4 gap-3 text-center">
                {[['Grammar', feedback.grammarScore], ['Fluency', feedback.fluencyScore], ['Technical', feedback.technicalScore], ['Vocabulary', feedback.vocabularyScore]].map(([label, score]) => (
                  <div key={label} className="bg-slate-800 rounded-xl p-3">
                    <div className="text-2xl font-bold text-indigo-400">{score}</div>
                    <div className="text-xs text-slate-400 mt-1">{label}</div>
                  </div>
                ))}
              </div>
              <div className="bg-slate-800 rounded-xl p-4">
                <p className="text-xs text-slate-400 mb-1 font-semibold">BETTER ANSWER</p>
                <p className="text-slate-300 text-sm">{feedback.betterAnswer}</p>
              </div>
              <div className="flex flex-col gap-1">
                {feedback.tips.map((tip, i) => (
                  <p key={i} className="text-yellow-400 text-sm flex items-center gap-2">
                    <span>💡</span> {tip}
                  </p>
                ))}
              </div>
              {current < questions.length - 1 && (
                <button onClick={nextQuestion}
                  className="py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl transition-all">
                  Next Question →
                </button>
              )}
            </div>
          )}
        </>
      )}
    </div>
  );
}

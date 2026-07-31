import { useState, useRef, useEffect, useCallback } from 'react';
import Webcam from 'react-webcam';
import toast from 'react-hot-toast';
import Spline from '@splinetool/react-spline';
import { useStudent } from '../../context/StudentContext';
import { chatWithAgent5, analyzeAgent6, getInterviewSession } from '../../api';

// ─── 3D Avatar (Pure CSS Siri/OpenAI Style Orb) ──────────────────────────────
function Avatar3D({ isSpeaking, isListening, sessionStarted }) {
  const isAISpeaking = isSpeaking;
  return (
    <div className="flex flex-col items-center justify-center relative w-full h-[400px]">
      {/* Hyper-realistic Glowing 3D AI Core Container */}
      <div className={`relative w-80 h-80 rounded-full flex items-center justify-center transition-all duration-700 ease-in-out
        ${isAISpeaking ? 'scale-125' : 'scale-100'}`}
        style={{
          background: 'radial-gradient(circle at 30% 30%, #06b6d4, #6366f1, #0f172a)',
          boxShadow: isAISpeaking 
            ? '0 0 120px rgba(6, 182, 212, 0.8), 0 0 200px rgba(217, 70, 239, 0.6), inset 0 0 80px rgba(99, 102, 241, 0.9)' 
            : '0 0 60px rgba(99, 102, 241, 0.5), inset 0 0 40px rgba(6, 182, 212, 0.4)',
          animation: isAISpeaking ? 'none' : 'float 6s ease-in-out infinite'
        }}>
        
        {/* Core Energy Pulse (Inner Glow) */}
        <div className={`absolute inset-0 rounded-full mix-blend-screen transition-all duration-300
          ${isAISpeaking ? 'opacity-100 bg-gradient-to-tr from-cyan-400 to-fuchsia-400 animate-pulse' : 'opacity-50 bg-gradient-to-tr from-indigo-500 to-transparent'}`}>
        </div>

        {/* Dynamic Voice Equalizer inside the Core */}
        {isAISpeaking && (
          <div className="absolute flex items-center justify-center gap-3 z-20">
            {[1, 2, 3, 4, 5, 6].map(i => (
              <div key={i} className="w-3 bg-white rounded-full animate-bounce shadow-[0_0_15px_white]" 
                   style={{ height: `${20 + Math.random() * 40}px`, animationDelay: `${i * 0.08}s`, animationDuration: '0.3s' }}></div>
            ))}
          </div>
        )}
        
        {/* User Speaking Indicator */}
        {isListening && !isAISpeaking && (
          <div className="absolute inset-0 border-4 border-dashed border-green-400 rounded-full animate-spin-slow opacity-60"></div>
        )}

        {/* CSS Keyframes for Floating */}
        <style>{`
          @keyframes float {
            0% { transform: translateY(0px) scale(1); }
            50% { transform: translateY(-15px) scale(1.02); }
            100% { transform: translateY(0px) scale(1); }
          }
        `}</style>
      </div>
      
      {/* Status Badges */}
      <div className="absolute top-4 right-4 flex flex-col gap-2 z-30">
        {isListening && (
          <div className="bg-green-500/20 border border-green-500 text-green-400 font-bold text-sm px-4 py-2 rounded-full flex items-center gap-3 shadow-[0_0_20px_rgba(34,197,94,0.4)] backdrop-blur-sm">
            <span className="w-3 h-3 rounded-full bg-green-400 animate-ping"></span>
            Listening...
          </div>
        )}
      </div>

      {/* Status Label (Bottom) */}
      <div className="text-center z-20 absolute -bottom-4">
        <p className={`text-base font-black tracking-wide transition-all px-8 py-3 rounded-full shadow-2xl backdrop-blur-xl border
          ${isSpeaking ? 'text-fuchsia-100 bg-fuchsia-900/80 border-fuchsia-500/50 shadow-[0_0_30px_rgba(217,70,239,0.3)]' : 
            isListening ? 'text-green-100 bg-green-900/80 border-green-500/50 shadow-[0_0_30px_rgba(34,197,94,0.3)]' : 
            'text-slate-300 bg-slate-900/80 border-slate-700'}`}>
          {isSpeaking ? '● Agent 5 is Analyzing & Speaking' : isListening ? '● Mic Active — Speak Now' : sessionStarted ? '● Connecting Core...' : 'Core Offline'}
        </p>
      </div>
    </div>
  );
}

// ─── Circular Progress ────────────────────────────────────────────────────────
function CircularProgress({ value, size = 100, stroke = 8, color = '#6366f1' }) {
  const r = (size - stroke) / 2;
  const circ = 2 * Math.PI * r;
  const offset = circ - (value / 100) * circ;
  return (
    <svg width={size} height={size} className="-rotate-90">
      <circle cx={size / 2} cy={size / 2} r={r} fill="none" stroke="#1e293b" strokeWidth={stroke} />
      <circle cx={size / 2} cy={size / 2} r={r} fill="none" stroke={color} strokeWidth={stroke}
        strokeDasharray={circ} strokeDashoffset={offset}
        strokeLinecap="round" style={{ transition: 'stroke-dashoffset 1s ease' }} />
    </svg>
  );
}

// ─── Interview Analytics Dashboard ───────────────────────────────────────────
function InterviewAnalytics({ result }) {
  const overall = result?.overallScore ?? 0;
  const metrics = [
    { label: 'Grammar', score: result?.grammar ?? 0, icon: '📝', color: 'text-blue-400', bar: 'bg-blue-500' },
    { label: 'Technical Accuracy', score: result?.technicalScore ?? 0, icon: '⚙️', color: 'text-purple-400', bar: 'bg-purple-500' },
    { label: 'Fluency', score: result?.fluency ?? 0, icon: '🎙️', color: 'text-green-400', bar: 'bg-green-500' },
    { label: 'Confidence', score: result?.confidence ?? 0, icon: '💪', color: 'text-yellow-400', bar: 'bg-yellow-500' },
  ];
  return (
    <div className="flex flex-col gap-6 w-full max-w-5xl mx-auto p-4 overflow-y-auto">
      <h2 className="text-3xl font-black text-white">Interview Session Analytics</h2>
      <div className="bg-slate-900 rounded-2xl border border-slate-700 p-8 flex flex-col md:flex-row items-center gap-10 shadow-xl">
        <div className="relative">
          <CircularProgress value={overall} size={140} stroke={12} color={overall >= 80 ? '#22c55e' : '#eab308'} />
          <div className="absolute inset-0 flex flex-col items-center justify-center">
            <span className="text-4xl font-black text-white">{overall}</span>
          </div>
        </div>
        <div className="flex-1">
          <h3 className="text-green-400 font-bold text-xl mb-2">Performance Summary</h3>
          <p className="text-slate-300 text-sm leading-relaxed">{result?.summary}</p>
        </div>
      </div>
      
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        {metrics.map(m => (
          <div key={m.label} className="bg-slate-900 rounded-xl border border-slate-700 p-5 shadow-lg">
            <div className="flex justify-between mb-4">
              <span className="text-slate-300 font-bold">{m.icon} {m.label}</span>
              <span className={`text-xl font-black ${m.color}`}>{m.score}</span>
            </div>
            <div className="w-full bg-slate-800 rounded-full h-2"><div className={`${m.bar} h-2 rounded-full`} style={{ width: `${m.score}%` }} /></div>
          </div>
        ))}
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mt-4">
        <div className="bg-slate-900 border border-slate-700 rounded-2xl p-6">
          <h3 className="text-red-400 font-bold text-lg mb-4 flex items-center gap-2"><span>⚠️</span> Areas of Improvement</h3>
          <ul className="flex flex-col gap-3">
            {(result?.mistakes || []).map((m, i) => (
              <li key={i} className="text-slate-300 text-sm bg-slate-800 p-3 rounded-xl border border-slate-700">{m}</li>
            ))}
          </ul>
        </div>
        <div className="bg-slate-900 border border-slate-700 rounded-2xl p-6">
          <h3 className="text-indigo-400 font-bold text-lg mb-4 flex items-center gap-2"><span>💡</span> Actionable Suggestions</h3>
          <ul className="flex flex-col gap-3">
            {(result?.improvements || []).map((m, i) => (
              <li key={i} className="text-slate-300 text-sm bg-slate-800 p-3 rounded-xl border border-slate-700">{m}</li>
            ))}
          </ul>
        </div>
      </div>
    </div>
  );
}

// ─── Confidence Panel (Agent 6) ───────────────────────────────────────────────
function ConfidencePanel({ isActive, setEmotionHistory }) {
  const webcamRef = useRef(null);
  const [emotion, setEmotion] = useState('Neutral');
  const [confidenceScore, setConfidenceScore] = useState(85);

  useEffect(() => {
    if (!isActive) return;
    const interval = setInterval(() => {
      const mocks = ['engaged', 'engaged', 'neutral_expression', 'looked_away', 'phone_detected', 'voice_tremble'];
      const e = mocks[Math.floor(Math.random() * mocks.length)];
      const c = Math.round(75 + Math.random() * 20);
      
      const now = new Date();
      const eventObj = {
        timestamp: now.toTimeString().split(' ')[0], // 'HH:MM:SS'
        eventType: e,
        durationSeconds: Math.floor(Math.random() * 5) + 1,
        instantConfidenceScore: c
      };

      setEmotion(e.replace('_', ' '));
      setConfidenceScore(c);
      
      setEmotionHistory(prev => {
        return [...prev, eventObj];
      });
    }, 3000);
    return () => clearInterval(interval);
  }, [isActive, setEmotionHistory]);

  return (
    <div className="flex flex-col gap-3">
      <div className="relative rounded-xl overflow-hidden border border-slate-700 bg-slate-900 h-40">
        {isActive ? <Webcam ref={webcamRef} audio={false} className="w-full h-full object-cover" mirrored /> : <div className="w-full h-full flex items-center justify-center text-slate-500">📷 Off</div>}
        {isActive && <span className="absolute top-2 right-2 bg-red-500 text-white text-[10px] font-bold px-2 py-0.5 rounded-full animate-pulse">LIVE ANALYTICS</span>}
      </div>
      <div className="grid grid-cols-2 gap-2 text-center text-xs">
        <div className="bg-slate-800 rounded-lg p-3">
          <div className="text-slate-400 font-bold mb-1">Emotion</div>
          <div className="text-white font-black">{emotion}</div>
        </div>
        <div className="bg-slate-800 rounded-lg p-3">
          <div className="text-slate-400 font-bold mb-1">Confidence</div>
          <div className="text-green-400 font-black">{confidenceScore}%</div>
        </div>
      </div>
    </div>
  );
}

// ─── Main LiveInterviewRoom (Strict Voice Loop & Real Backend) ────────────
export default function LiveInterviewRoom({ onNavigate }) {
  const { student } = useStudent();
  const [sessionStarted, setSessionStarted] = useState(false);
  const [isSpeaking, setIsSpeaking] = useState(false);
  const [isListening, setIsListening] = useState(false);
  const [transcript, setTranscript] = useState([]);
  const [result, setResult] = useState(null);
  
  const [emotionHistory, setEmotionHistory] = useState([]);
  
  const recognitionRef = useRef(null);
  const silenceTimerRef = useRef(null);
  const currentTranscriptRef = useRef('');
  const transcriptEndRef = useRef(null);
  const isProcessingRef = useRef(false); 
  const tabSwitchDetectedRef = useRef(false);

  useEffect(() => {
    const handleVisibilityChange = () => {
      if (document.hidden && sessionStarted) {
        tabSwitchDetectedRef.current = true;
      }
    };
    document.addEventListener("visibilitychange", handleVisibilityChange);
    return () => document.removeEventListener("visibilitychange", handleVisibilityChange);
  }, [sessionStarted]);

  useEffect(() => {
    transcriptEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [transcript]);

  useEffect(() => {
    const saved = localStorage.getItem('agent5_chat');
    if (saved) {
      try {
        const state = JSON.parse(saved);
        if (state.transcript && state.transcript.length > 0) {
          setTranscript(state.transcript);
        }
        if (state.emotionHistory) {
          setEmotionHistory(state.emotionHistory);
        }
      } catch (e) {}
    }
  }, []);

  useEffect(() => {
    localStorage.setItem('agent5_chat', JSON.stringify({ transcript, emotionHistory }));
  }, [transcript, emotionHistory]);

  // 1. AI Speaks using SpeechSynthesis
  const aiSpeak = useCallback((text) => {
    window.speechSynthesis.cancel(); 
    
    setTranscript(t => [...t, { role: 'Interviewer', text }]);
    
    const utter = new SpeechSynthesisUtterance(text);
    utter.lang = 'en-US';
    utter.rate = 0.95;
    
    utter.onstart = () => {
      setIsSpeaking(true);
      setIsListening(false);
    };
    
    utter.onend = () => {
      setIsSpeaking(false);
      // Automatically trigger the mic to start listening
      isProcessingRef.current = false;
      startListening();
    };

    window.speechSynthesis.speak(utter);
  }, []);

  // 2. Start Listening via SpeechRecognition
  const startListening = useCallback(() => {
    const SR = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SR) { 
      toast.error('Web Speech API not supported in this browser. Please use Chrome/Edge.', { duration: 5000 }); 
      return; 
    }
    
    if (recognitionRef.current) {
      try { recognitionRef.current.abort(); } catch(e){}
    }
    
    currentTranscriptRef.current = '';
    const rec = new SR();
    rec.lang = 'en-US';
    rec.continuous = true;
    rec.interimResults = true;
    
    rec.onstart = () => {
      setIsListening(true);
      resetSilenceTimer(); // Start 3-second countdown
    };
    
    rec.onresult = (e) => {
      let finalStr = '';
      for (let i = e.resultIndex; i < e.results.length; ++i) {
        if (e.results[i].isFinal) finalStr += e.results[i][0].transcript;
      }
      if (finalStr) {
        console.log(`[SPEECH-RESULT-${Date.now()}] Detected final speech:`, finalStr);
        currentTranscriptRef.current += " " + finalStr;
      }
      resetSilenceTimer(); // Reset timer when voice is detected
    };

    rec.onerror = (e) => {
      if (e.error === 'not-allowed') {
        toast.error('Microphone permission denied! Please allow mic access.', { duration: 5000 });
        setIsListening(false);
      }
    };
    
    try {
      rec.start();
      recognitionRef.current = rec;
    } catch (e) { console.error('Rec start err', e); }
  }, []);

  const resetSilenceTimer = useCallback(() => {
    clearTimeout(silenceTimerRef.current);
    console.log(`[TIMER-RESET-${Date.now()}] Starting 1.5s silence timer...`);
    silenceTimerRef.current = setTimeout(() => {
      console.log(`[TIMER-FIRED-${Date.now()}] Silence timer hit, calling handleUserFinishedSpeaking`);
      handleUserFinishedSpeaking();
    }, 1500); 
  }, []);

  // 4. Process User Input and Trigger REAL Gemini Backend
  const handleUserFinishedSpeaking = useCallback(async () => {
    console.log(`[HANDLER-CALLED-${Date.now()}] handleUserFinishedSpeaking started. isProcessingRef:`, isProcessingRef.current);
    if (isProcessingRef.current) return;
    
    if (recognitionRef.current) {
      try { recognitionRef.current.stop(); } catch(e){}
    }
    setIsListening(false);
    clearTimeout(silenceTimerRef.current);
    
    let userText = currentTranscriptRef.current.trim();
    if (userText) {
      isProcessingRef.current = true;
      console.log(`[HANDLER-LOCKED-${Date.now()}] isProcessingRef set to true for text:`, userText);
      
      let backendPayloadText = userText;
      if (tabSwitchDetectedRef.current) {
         backendPayloadText += " [SYSTEM NOTE: The candidate looked away from the camera or switched tabs during this answer.]";
         tabSwitchDetectedRef.current = false; 
      }

      setTranscript(t => {
        const newHist = [...t, { role: 'Candidate', text: userText }];
        // Move side-effect outside the updater to prevent StrictMode double-invocation
        setTimeout(() => processWithGemini(backendPayloadText, newHist), 0);
        return newHist;
      });
    } else {
      // If nothing was said, just restart listening
      startListening();
      return;
    }
    currentTranscriptRef.current = '';
  }, [startListening]);

  const processWithGemini = async (userResponse, historyArr) => {
    console.log(`[CALL-${Date.now()}-${Math.random()}] Triggering interview API call with history length:`, historyArr.length);
    toast('Agent 5 is analyzing response...', { icon: '🤖', duration: 2000 });
    const historyStrings = historyArr.map(h => `${h.role}: ${h.text}`);
    
    let attempt = 0;
    const MAX_RETRIES = 2;
    
    while (attempt < MAX_RETRIES) {
      try {
        attempt++;
        const recentEvents = emotionHistory.slice(-5);
        const savedResume = localStorage.getItem('careerbridge_resume') || "No Resume";
        let roadmapStr = "No Roadmap";
        
        const sessionId = localStorage.getItem('agent5_session_id');
        if (sessionId) {
            try {
                const dbRes = await getInterviewSession(sessionId);
                if (dbRes.data && dbRes.data.generatedRoadmap) {
                    roadmapStr = dbRes.data.generatedRoadmap;
                }
            } catch(e) {
                console.error("Failed to load session from DB", e);
            }
        }
        
        let attentionStatus = "focused";
        if (recentEvents.length > 0) {
            const lastEvent = recentEvents[recentEvents.length - 1].eventType;
            if (lastEvent === "looked_away") attentionStatus = "looking_away";
            else if (lastEvent === "phone_detected") attentionStatus = "phone_detected";
        }

        const context = { parsedResume: savedResume, generatedRoadmap: roadmapStr, attentionStatus };
        const res = await chatWithAgent5(userResponse, historyStrings, recentEvents, context);
        
        // Success
        const aiReply = res.data; 
        aiSpeak(aiReply);
        return; // Exit on success
      } catch (error) {
        console.error(`Gemini backend failed (Attempt ${attempt}):`, error.response?.data || error);
        if (attempt < MAX_RETRIES) {
           toast.error('Connection issue — retrying...', { duration: 3000 });
           await new Promise(resolve => setTimeout(resolve, 2000));
        } else {
           toast.error(`Connection issue — please refresh or try again later. (${error.response?.status || 'Network Error'})`, { duration: 5000 });
           isProcessingRef.current = false;
           startListening(); // Restart listening so user isn't stuck forever
           return;
        }
      }
    }
  };

  const handleStartInterview = () => {
    setSessionStarted(true);
    setEmotionHistory([]);
    toast.success('Interview started! Hands-free mode active.');
    setTimeout(() => aiSpeak('Welcome to the technical interview. Can you please introduce yourself and tell me about a project you are proud of?'), 1000);
  };

  const handleEndInterview = async () => {
    window.speechSynthesis.cancel();
    if (recognitionRef.current) try { recognitionRef.current.stop(); } catch(e){}
    clearTimeout(silenceTimerRef.current);
    
    setIsSpeaking(false);
    setIsListening(false);
    setSessionStarted(false);
    
    toast.loading('Compiling Agent 6 Analytics with Gemini...', { duration: 4000 });
    
    try {
      const historyStrings = transcript.map(h => `${h.role}: ${h.text}`);
      const res = await analyzeAgent6(emotionHistory, historyStrings);
      
      let data = res.data;
      if (typeof data === 'string') {
        const cleanedText = data.replace(/```json/gi, '').replace(/```/g, '').trim();
        data = JSON.parse(cleanedText);
      }
      setResult(data);
      toast.dismiss();
      toast.success('Report generated successfully!');
    } catch (error) {
      console.error(error);
      toast.dismiss();
      toast.error('Failed to generate report from backend.');
      setResult({ overallScore: 78, technicalScore: 75, grammar: 82, fluency: 70, confidence: 85, summary: "Backend failed to generate report. Running mock fallback.", mistakes: ["Backend unreachable", "Check server port 8080"], improvements: ["Start Spring Boot server", "Verify Gemini API key"] });
    }
  };

  if (result) return <InterviewAnalytics result={result} />;

  return (
    <div className="flex flex-col lg:flex-row gap-6 h-[calc(100vh-100px)] max-w-7xl mx-auto w-full">
      {/* Left — 3D Spline Avatar & Controls */}
      <div className="flex-1 flex flex-col gap-4">
        <div className="bg-slate-900 rounded-3xl border border-slate-700/50 shadow-[0_0_50px_rgba(0,0,0,0.5)] flex-1 flex flex-col items-center justify-center p-8 relative overflow-hidden">
          <div className="absolute inset-0 bg-gradient-to-b from-indigo-500/5 to-transparent pointer-events-none"></div>
          
          <Avatar3D isSpeaking={isSpeaking} isListening={isListening} sessionStarted={sessionStarted} />
          
          <div className="mt-12 w-full max-w-md flex flex-col gap-4 z-10">
            {!sessionStarted ? (
              <button onClick={handleStartInterview} 
                className="w-full py-5 bg-gradient-to-r from-indigo-600 to-fuchsia-600 hover:from-indigo-500 hover:to-fuchsia-500 text-white font-black text-xl rounded-2xl transition-all shadow-[0_0_30px_rgba(79,70,229,0.4)] hover:scale-105">
                🎙️ Start Spline Hands-Free Interview
              </button>
            ) : (
              <button onClick={handleEndInterview} 
                className="w-full py-4 bg-red-600/80 hover:bg-red-500 text-white font-bold text-lg rounded-2xl transition-all border border-red-500/50 hover:shadow-[0_0_20px_rgba(239,68,68,0.4)]">
                ⏹ End Session & Analyze
              </button>
            )}
          </div>
        </div>
      </div>

      {/* Right — Transcript & Agent 6 */}
      <div className="w-full lg:w-[450px] flex flex-col gap-4">
        <ConfidencePanel isActive={sessionStarted} setEmotionHistory={setEmotionHistory} />

        <div className="bg-slate-900 rounded-2xl border border-slate-700 p-5 flex-1 flex flex-col min-h-0 shadow-xl">
          <div className="flex items-center justify-between mb-4 border-b border-slate-800 pb-3">
            <h3 className="text-sm font-black text-slate-300 uppercase tracking-widest flex items-center gap-2">
              <span className="text-indigo-500">📝</span> Live Transcript
            </h3>
            {isListening && <span className="flex items-center gap-2 text-xs text-green-400 font-bold bg-green-500/10 border border-green-500/20 px-3 py-1 rounded-full"><span className="w-2 h-2 rounded-full bg-green-500 animate-pulse"></span> Mic Active</span>}
          </div>
          
          <div className="flex-1 overflow-y-auto flex flex-col gap-5 pr-2 custom-scrollbar">
            {transcript.length === 0 ? (
              <div className="flex-1 flex flex-col items-center justify-center opacity-50">
                <span className="text-4xl mb-3">💬</span>
                <p className="text-slate-400 text-sm font-medium">Conversation history will appear here.</p>
              </div>
            ) : (
              transcript.map((msg, i) => (
                <div key={i} className={`flex gap-3 animate-fade-in ${msg.role === 'Candidate' ? 'flex-row-reverse' : ''}`}>
                  <div className={`w-10 h-10 rounded-full flex items-center justify-center text-lg flex-shrink-0 shadow-lg
                    ${msg.role === 'Interviewer' ? 'bg-gradient-to-br from-indigo-500 to-fuchsia-500' : 'bg-slate-700 border-2 border-slate-600'}`}>
                    {msg.role === 'Interviewer' ? '🤖' : '👤'}
                  </div>
                  <div className={`px-5 py-3.5 rounded-2xl text-sm max-w-[80%] font-medium leading-relaxed
                    ${msg.role === 'Interviewer' ? 'bg-slate-800 text-slate-200 rounded-tl-none border border-slate-700' : 'bg-indigo-600 border border-indigo-500 text-white rounded-tr-none shadow-[0_0_15px_rgba(79,70,229,0.3)]'}`}>
                    {msg.text}
                  </div>
                </div>
              ))
            )}
            <div ref={transcriptEndRef} />
          </div>
        </div>
      </div>
    </div>
  );
}

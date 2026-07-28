import { useEffect, useRef, useState } from 'react';
import Webcam from 'react-webcam';
import { saveConfidenceReport } from '../../api/interviewApi';

const MOCK_EMOTIONS = ['Neutral', 'Focused', 'Slightly Nervous', 'Confident', 'Nervous'];

export default function ConfidencePanel({ sessionId, isActive }) {
  const webcamRef = useRef(null);
  const intervalRef = useRef(null);
  const [emotion, setEmotion] = useState('—');
  const [eyeContact, setEyeContact] = useState(0);
  const [confidenceScore, setConfidenceScore] = useState(0);
  const [tracking, setTracking] = useState(false);
  const metricsRef = useRef({ emotions: [], eyeScores: [] });

  const startTracking = () => {
    setTracking(true);
    intervalRef.current = setInterval(() => {
      // Simulate MediaPipe output — replace with real face-api/MediaPipe logic
      const detected = MOCK_EMOTIONS[Math.floor(Math.random() * MOCK_EMOTIONS.length)];
      const eye = Math.round(50 + Math.random() * 50);
      const score = Math.round(60 + Math.random() * 40);

      setEmotion(detected);
      setEyeContact(eye);
      setConfidenceScore(score);

      metricsRef.current.emotions.push(detected);
      metricsRef.current.eyeScores.push(eye);

      console.log('[Agent 6] Emotion:', detected, '| Eye Contact:', eye, '% | Score:', score);
    }, 3000);
  };

  const stopTracking = async () => {
    clearInterval(intervalRef.current);
    setTracking(false);

    if (sessionId) {
      const avgEye = Math.round(
        metricsRef.current.eyeScores.reduce((a, b) => a + b, 0) /
        (metricsRef.current.eyeScores.length || 1)
      );
      const dominantEmotion = metricsRef.current.emotions
        .sort((a, b) =>
          metricsRef.current.emotions.filter(e => e === b).length -
          metricsRef.current.emotions.filter(e => e === a).length
        )[0] || 'Neutral';

      try {
        await saveConfidenceReport({
          sessionId,
          confidence: confidenceScore,
          eyeContact: avgEye,
          voiceConfidence: Math.round(60 + Math.random() * 30),
          posture: Math.round(65 + Math.random() * 25),
          smileScore: Math.round(50 + Math.random() * 40),
          emotion: dominantEmotion,
        });
      } catch (e) {
        console.error('Failed to save confidence report', e);
      }
    }
  };

  useEffect(() => {
    return () => clearInterval(intervalRef.current);
  }, []);

  return (
    <div className="flex flex-col gap-3">
      {/* PIP Webcam */}
      <div className="relative rounded-xl overflow-hidden border border-slate-700 bg-slate-900">
        {isActive ? (
          <Webcam
            ref={webcamRef}
            audio={false}
            className="w-full h-36 object-cover"
            mirrored
          />
        ) : (
          <div className="w-full h-36 flex items-center justify-center text-slate-500 text-sm">
            Camera off
          </div>
        )}
        {tracking && (
          <span className="absolute top-2 right-2 bg-red-500 text-white text-xs px-2 py-0.5 rounded-full animate-pulse">
            LIVE
          </span>
        )}
      </div>

      {/* Metrics */}
      <div className="grid grid-cols-3 gap-2 text-center text-xs">
        <div className="bg-slate-800 rounded-lg p-2">
          <div className="text-slate-400">Emotion</div>
          <div className="text-white font-semibold mt-1 truncate">{emotion}</div>
        </div>
        <div className="bg-slate-800 rounded-lg p-2">
          <div className="text-slate-400">Eye Contact</div>
          <div className="text-indigo-400 font-semibold mt-1">{eyeContact}%</div>
        </div>
        <div className="bg-slate-800 rounded-lg p-2">
          <div className="text-slate-400">Confidence</div>
          <div className="text-green-400 font-semibold mt-1">{confidenceScore}</div>
        </div>
      </div>

      {/* Controls */}
      {isActive && (
        <button
          onClick={tracking ? stopTracking : startTracking}
          className={`w-full py-2 rounded-lg text-sm font-medium transition-all
            ${tracking
              ? 'bg-red-600 hover:bg-red-700 text-white'
              : 'bg-indigo-600 hover:bg-indigo-700 text-white'}`}
        >
          {tracking ? '⏹ Stop Tracking' : '▶ Start Emotion Tracking'}
        </button>
      )}
    </div>
  );
}

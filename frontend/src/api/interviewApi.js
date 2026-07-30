import axios from 'axios';

const api = axios.create({ baseURL: '/api' });

// Agent 5 — Interview
export const startSession = (data) => api.post('/interviews/start', data);
export const evaluateSession = (sessionId) => api.post('/interviews/evaluate', { sessionId });
export const getSession = (sessionId) => api.get(`/interviews/${sessionId}`);

// Agent 6 — Confidence Analytics
export const saveConfidenceReport = (data) => api.post('/analytics/confidence', data);
export const getConfidenceReport = (sessionId) => api.get(`/analytics/${sessionId}`);

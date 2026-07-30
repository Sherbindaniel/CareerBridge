import axios from 'axios';

const api = axios.create({ baseURL: '/api' });

// Students
export const createStudent = (data) => api.post('/students', data);
export const getStudent = (id) => api.get(`/students/${id}`);

// Agent 1 — Syllabus
export const uploadSyllabus = (formData) => api.post('/academic/upload', formData);
export const getAcademicProfile = (studentId) => api.get(`/academic/${studentId}`);
export const getAcademicAnalysis = (studentId) => api.get(`/academic/analysis/${studentId}`);

// Agent 2 — Projects
export const suggestProjects = (studentId) => api.post('/projects/suggest', { studentId });
export const getProjects = (studentId) => api.get(`/projects/${studentId}`);

// Agent 3 — Resume
export const uploadResume = (formData) => api.post('/resumes/upload', formData);
export const reviewResume = (studentId) => api.post('/resumes/review', { studentId });
export const getResume = (studentId) => api.get(`/resumes/${studentId}`);
export const acceptSuggestion = (id, accepted) => api.patch(`/resumes/suggestions/${id}`, { accepted });

// Agent 4 — Practice Engine (Backend-Driven)
export const startPracticeSession = (data) => api.post('/interviews/practice/start', data);
export const submitPracticeAnswer = (data) => api.post('/interviews/practice/submit', data);
export const generateQuestions = (data) => api.post('/interviews/questions', data);
export const submitAnswer = (data) => api.post('/interviews/answer', data);
export const generateNextAdaptiveQuestion = (data) => api.post('/interviews/next-question', data);
export const generateSessionReport = (data) => api.post('/interviews/session-report', data);

// Agent 5 — Interview
export const startSession = (data) => api.post('/interviews/start', data);
export const evaluateSession = (sessionId) => api.post('/interviews/evaluate', { sessionId });
export const getSession = (sessionId) => api.get(`/interviews/${sessionId}`);

// Agent 6 — Confidence
export const saveConfidenceReport = (data) => api.post('/analytics/confidence', data);
export const getConfidenceReport = (sessionId) => api.get(`/analytics/${sessionId}`);

// Dashboard
export const getDashboard = (studentId) => api.get(`/dashboard/${studentId}`);

// Agent 7 — Aptitude & Coding Coach
export const startDiagnostic = (data) => api.post('/aptitude/diagnostic/start', data);
export const submitDiagnostic = (data) => api.post('/aptitude/diagnostic/submit', data);
export const getRoadmap = (studentId) => api.get(`/aptitude/roadmap/${studentId}`);
export const submitCode = (data) => api.post('/aptitude/code/submit', data);

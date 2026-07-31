import axios from 'axios';

const api = axios.create({ baseURL: 'http://localhost:8090/api' });
const api56 = axios.create({ baseURL: 'http://localhost:8090/api' });

// Students
export const createStudent = (data) => api.post('/students', data);
export const getStudent = (id) => api.get(`/students/${id}`);

// Agent 1 - Syllabus
export const uploadSyllabus = (formData) => api.post('/academic/upload', formData);
export const getAcademicProfile = (studentId) => api.get(`/academic/${studentId}`);
export const getAcademicAnalysis = (studentId) => api.get(`/academic/analysis/${studentId}`);

// Agent 2 - Projects
export const suggestProjects = (studentId) => api.post('/projects/suggest', { studentId });
export const getProjects = (studentId) => api.get(`/projects/${studentId}`);

// Agent 3 - Resume
export const uploadResume = (formData) => api.post('/resumes/upload', formData);
export const reviewResume = (studentId) => api.post('/resumes/review', { studentId });
export const optimizeResume = (data) => api56.post('/v1/agent3/optimize', data);
export const getResume = (studentId) => api.get(`/resumes/${studentId}`);
export const acceptSuggestion = (id, accepted) => api.patch(`/resumes/suggestions/${id}`, { accepted });

// Agent 4 - Practice
export const startPracticeSession = (data) => api.post('/interviews/practice/start', data);
export const submitPracticeAnswer = (data) => api.post('/interviews/practice/submit', data);
export const generateQuestions = (data) => api.post('/interviews/questions', data);
export const submitAnswer = (data) => api.post('/interviews/answer', data);
export const generateNextAdaptiveQuestion = (data) => api.post('/interviews/next-question', data);
export const generateSessionReport = (data) => api.post('/interviews/session-report', data);

// Agent 5 - Interview (passes sessionId for multi-agent DB lookup)
export const startSession = (data) => api.post('/interviews/start', data);
export const evaluateSession = (sessionId) => api.post('/interviews/evaluate', { sessionId });
export const getSession = (sessionId) => api.get(`/interviews/${sessionId}`);
export const chatWithAgent5 = (userResponse, interviewHistory, recentEvents, context) =>
  api56.post('/v1/agent5/chat', {
    userResponse,
    interviewHistory,
    recentEvents,
    sessionId: context?.sessionId || null,
    ...context,
  });

// Agent 6 - Confidence
export const saveConfidenceReport = (data) => api.post('/analytics/confidence', data);
export const getConfidenceReport = (sessionId) => api.get(`/analytics/${sessionId}`);
export const analyzeAgent6 = (emotionPoints, transcript) => api56.post('/v1/agent6/analyze', { emotionPoints, transcript });

// Dashboard
export const getDashboard = (studentId) => api.get(`/dashboard/${studentId}`);

// Agent 7 - Aptitude & Coding Coach
export const startDiagnostic = (data) => api56.post('/v1/agent7/diagnostic/aptitude', data);

// Sessions (Central Memory Store)
export const saveInterviewSession = (data) => api56.post('/v1/sessions/save', data);
export const getInterviewSession = (id) => api56.get(`/v1/sessions/${id}`);
// Agent handoff PATCH endpoints
export const patchSessionResume = (id, originalResume, optimizedResume) =>
  api56.patch(`/v1/sessions/${id}/resume`, { originalResume, optimizedResume });
export const patchSessionRoadmap = (id, aptitudeScore, roadmap) =>
  api56.patch(`/v1/sessions/${id}/roadmap`, { aptitudeScore, roadmap });
export const patchSessionFeedback = (id, interviewFeedback) =>
  api56.patch(`/v1/sessions/${id}/feedback`, { interviewFeedback });

export const submitDiagnostic = (data) => api.post('/diagnostics/submit', data);
export const getRoadmap = (studentId) => api.get(`/aptitude/roadmap/${studentId}`);
export const submitCode = (data) => api.post('/aptitude/code/submit', data);
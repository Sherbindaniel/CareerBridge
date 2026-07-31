import { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { getInterviewSession } from '../api';

const StudentContext = createContext(null);

const STORAGE_KEY = 'careerbridge_user';
const SESSION_KEY = 'agent5_session_id';

export function StudentProvider({ children }) {
  const [student, setStudentState] = useState(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [sessionId, setSessionId] = useState(() => localStorage.getItem(SESSION_KEY) || null);
  const [globalSession, setGlobalSession] = useState(null);

  // Fetch session from PostgreSQL DB - callable from any page
  const refreshGlobalSession = useCallback(async (overrideId) => {
    const id = overrideId || sessionId || localStorage.getItem(SESSION_KEY);
    if (!id) return null;
    try {
      const res = await getInterviewSession(id);
      if (res.data) {
        setGlobalSession(res.data);
        return res.data;
      }
    } catch (e) {
      console.error('Global session fetch failed:', e);
    }
    return null;
  }, [sessionId]);

  // Auto-fetch on mount
  useEffect(() => {
    refreshGlobalSession();
  }, [refreshGlobalSession]);

  // Keep localStorage in sync when sessionId changes
  useEffect(() => {
    if (sessionId) {
      localStorage.setItem(SESSION_KEY, sessionId);
      refreshGlobalSession(sessionId);
    }
  }, [sessionId]);

  const login = (userData) => {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(userData));
    setStudentState(userData);
  };

  const logout = () => {
    localStorage.removeItem(STORAGE_KEY);
    localStorage.removeItem(SESSION_KEY);
    setStudentState(null);
    setSessionId(null);
    setGlobalSession(null);
  };

  const setStudent = login;

  return (
    <StudentContext.Provider value={{
      student, setStudent, login, logout,
      sessionId, setSessionId,
      globalSession, setGlobalSession, refreshGlobalSession,
    }}>
      {children}
    </StudentContext.Provider>
  );
}

export function useStudent() {
  return useContext(StudentContext);
}
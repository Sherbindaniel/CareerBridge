import { createContext, useContext, useState } from 'react';

const StudentContext = createContext(null);

const STORAGE_KEY = 'careerbridge_user';

export function StudentProvider({ children }) {
  const [student, setStudentState] = useState(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [sessionId, setSessionId] = useState(null);

  const login = (userData) => {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(userData));
    setStudentState(userData);
  };

  const logout = () => {
    localStorage.removeItem(STORAGE_KEY);
    setStudentState(null);
    setSessionId(null);
  };

  // Keep setStudent as alias for login (backward compat)
  const setStudent = login;

  return (
    <StudentContext.Provider value={{ student, setStudent, login, logout, sessionId, setSessionId }}>
      {children}
    </StudentContext.Provider>
  );
}

export function useStudent() {
  return useContext(StudentContext);
}

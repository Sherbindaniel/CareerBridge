import { createContext, useContext, useState } from 'react';

const StudentContext = createContext(null);

export function StudentProvider({ children }) {
  const [student, setStudent] = useState(null);       // { studentId, name, targetRole, ... }
  const [sessionId, setSessionId] = useState(null);   // active interview session UUID

  return (
    <StudentContext.Provider value={{ student, setStudent, sessionId, setSessionId }}>
      {children}
    </StudentContext.Provider>
  );
}

export function useStudent() {
  return useContext(StudentContext);
}

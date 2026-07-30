import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { StudentProvider, useStudent } from './context/StudentContext';
import AuthPage from './pages/AuthPage';
import CareerBridgeDashboard from './pages/CareerBridgeDashboard';

function ProtectedRoute({ children }) {
  const { student } = useStudent();
  return student ? children : <Navigate to="/auth" replace />;
}

function GuestRoute({ children }) {
  const { student } = useStudent();
  return student ? <Navigate to="/dashboard" replace /> : children;
}

function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<Navigate to="/auth" replace />} />
      <Route path="/auth" element={<GuestRoute><AuthPage /></GuestRoute>} />
      <Route path="/dashboard" element={<ProtectedRoute><CareerBridgeDashboard /></ProtectedRoute>} />
      <Route path="*" element={<Navigate to="/auth" replace />} />
    </Routes>
  );
}

export default function App() {
  return (
    <StudentProvider>
      <BrowserRouter>
        <AppRoutes />
      </BrowserRouter>
    </StudentProvider>
  );
}

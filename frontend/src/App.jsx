import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { Toaster } from 'react-hot-toast';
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
        <Toaster
          position="top-right"
          toastOptions={{
            style: { background: '#1e293b', color: '#f1f5f9', border: '1px solid #334155', fontSize: '14px' },
            success: { iconTheme: { primary: '#22c55e', secondary: '#1e293b' } },
            error: { iconTheme: { primary: '#ef4444', secondary: '#1e293b' } },
            duration: 3000,
          }}
        />
      </BrowserRouter>
    </StudentProvider>
  );
}
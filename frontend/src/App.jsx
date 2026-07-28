import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { StudentProvider, useStudent } from './context/StudentContext';
import OnboardingPage from './pages/OnboardingPage';
import CareerBridgeDashboard from './pages/CareerBridgeDashboard';

function ProtectedRoute({ children }) {
  const { student } = useStudent();
  return student ? children : <Navigate to="/" replace />;
}

function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<OnboardingPage />} />
      <Route path="/dashboard" element={
        <ProtectedRoute>
          <CareerBridgeDashboard />
        </ProtectedRoute>
      } />
      <Route path="*" element={<Navigate to="/" replace />} />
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

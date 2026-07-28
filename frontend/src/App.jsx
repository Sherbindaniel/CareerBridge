import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { StudentProvider } from './context/StudentContext';
import CareerBridgeDashboard from './pages/CareerBridgeDashboard';

export default function App() {
  return (
    <StudentProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<Navigate to="/dashboard" replace />} />
          <Route path="/dashboard" element={<CareerBridgeDashboard />} />
        </Routes>
      </BrowserRouter>
    </StudentProvider>
  );
}

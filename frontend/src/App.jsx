import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from './context/AuthContext.jsx';
import Login from './components/Login.jsx';
import AdminDashboard from './components/AdminDashboard.jsx';
import CustomerDashboard from './components/CustomerDashboard.jsx';
import Navbar from './components/Navbar.jsx';

function Protected({ children, role }) {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  if (role && user.role !== role) return <Navigate to="/" replace />;
  return children;
}

function Home() {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  return user.role === 'SUPER_ADMIN'
    ? <Navigate to="/admin" replace />
    : <Navigate to="/customer" replace />;
}

export default function App() {
  const { user } = useAuth();
  return (
    <>
      {user && <Navbar />}
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/admin" element={<Protected role="SUPER_ADMIN"><AdminDashboard /></Protected>} />
        <Route path="/customer" element={<Protected role="CUSTOMER"><CustomerDashboard /></Protected>} />
        <Route path="/" element={<Home />} />
      </Routes>
    </>
  );
}

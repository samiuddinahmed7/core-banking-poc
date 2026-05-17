import { useAuth } from '../context/AuthContext.jsx';
import { useNavigate } from 'react-router-dom';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  function handleLogout() { logout(); navigate('/login'); }
  return (
    <div className="navbar">
      <h1>Core Banking POC</h1>
      <div>
        <span className="user">{user.fullName} ({user.role})</span>
        <button onClick={handleLogout}>Logout</button>
      </div>
    </div>
  );
}

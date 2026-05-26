import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api from '../../api/axios';
import './Navbar.css';

const Navbar: React.FC = () => {
  const navigate = useNavigate();
  const [user, setUser] = useState<any>(null);

  const BACKEND_URL = 'http://localhost:8081'; // FIXED: was 8080, backend runs on 8081

  useEffect(() => {
    // 1. Instantly load local data
    const savedUser = localStorage.getItem('user');
    if (savedUser) {
      const parsedUser = JSON.parse(savedUser);
      setUser(parsedUser);

      // 2. Silently fetch fresh data in the background
      api.get(`/auth/${parsedUser.id}`)
        .then(response => {
          const freshUser = response.data;
          // Update local storage and React state dynamically
          localStorage.setItem('user', JSON.stringify(freshUser));
          setUser(freshUser);
        })
        .catch(err => {
          console.error("Silent sync failed, using cached data.", err);
        });
    }
  }, []);

  const handleLogout = () => {
    localStorage.removeItem('user');
    navigate('/');
    window.location.reload();
  };

  const getAvatarUrl = () => {
    if (user?.profilePicture) {
      if (user.profilePicture.startsWith('/')) {
        return `${BACKEND_URL}${user.profilePicture}`;
      }
      return user.profilePicture;
    }
    const displayName = user?.bandName || user?.firstName || 'Artist';
    return `https://ui-avatars.com/api/?name=${encodeURIComponent(displayName)}&background=8b0000&color=fff`;
  };

  return (
    <nav className="navbar">
      <div className="nav-left">
        <Link to="/" className="nav-brand">
          <span className="brand-red">Band</span><span className="brand-yellow">Space</span>
        </Link>
      </div>
      
      <ul className="nav-links">
        <li><Link to="/">Home</Link></li>
        <li><Link to="/studios">Studios</Link></li>
        <li><Link to="/bookings">My Bookings</Link></li>
      </ul>

      <div className="nav-auth">
        {user ? (
          <div className="nav-profile-section">
            <Link to="/profile" className="nav-avatar-link">
              <img 
                src={getAvatarUrl()} 
                alt="Profile" 
                className="nav-profile-pic"
                title={user.bandName ? `Band: ${user.bandName}` : `Artist: ${user.firstName}`}
              />
            </Link>
            <button onClick={handleLogout} className="btn-logout-text">Logout</button>
          </div>
        ) : (
          <>
            <Link to="/login" className="btn-outline">Log in</Link>
            <Link to="/signup" className="btn-solid-yellow">Sign up</Link>
          </>
        )}
      </div>
    </nav>
  );
};

export default Navbar;
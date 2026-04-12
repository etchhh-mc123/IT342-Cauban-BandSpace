import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import './Navbar.css';

const Navbar: React.FC = () => {
  const navigate = useNavigate();
  const userString = localStorage.getItem('user');
  const user = userString ? JSON.parse(userString) : null;

  const handleLogout = () => {
    localStorage.removeItem('user');
    navigate('/');
    window.location.reload();
  };

  // Logic to show Band Acronym in the corner capsule
  const getAvatarUrl = () => {
    if (user.profilePicture) return user.profilePicture;
    
    // Priority: Band Name initials, then First Name
    const displayName = user.bandName || user.firstName;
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
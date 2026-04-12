// src/pages/Home.tsx
import React from 'react';
import { Link } from 'react-router-dom';
import Navbar from './components/Navbar'; // Import the dynamic component
import './css/Home.css';

const Home: React.FC = () => {
  return (
    <div className="home-container">
      {/* Dynamic Navbar replaces hardcoded navigation */}
      <Navbar />

      <section className="hero-section">
        <div className="hero-content">
          <h1 className="hero-title">
            <span className="text-red">Secure Your Sound.</span><br />
            <span className="text-black">Book Your Space.</span>
          </h1>
          <p className="hero-subtitle">
            The official centralized reservation platform for CIT-U musicians. 
            Check real-time availability and secure rehearsal studios 
            instantly without the hassle of walk-ins.
          </p>
          <div className="hero-actions">
            <Link to="/studios" className="btn-solid-red">Browse Studios</Link>
            <Link to="/login" className="btn-outline">Login to Account</Link>
          </div>
        </div>
      </section>

      <section className="features-section">
        <div className="features-grid">
          <div className="feature-card">
            <h3 className="feature-title">Premium Gear</h3>
            <p className="feature-description">
              Access to high-quality amps, drum kits, and PA systems maintained by the university administration.
            </p>
          </div>
          <div className="feature-card">
            <h3 className="feature-title">Instant Booking</h3>
            <p className="feature-description">
              View real-time availability and secure your time slot instantly. No more double bookings or wasted trips.
            </p>
          </div>
          <div className="feature-card">
            <h3 className="feature-title">Exclusive Access</h3>
            <p className="feature-description">
              Dedicated exclusively for verified student bands and musicians of Cebu Institute of Technology – University.
            </p>
          </div>
        </div>
      </section>
    </div>
  );
};

export default Home;
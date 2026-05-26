import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { GoogleOAuthProvider } from '@react-oauth/google';
import './index.css'; // ← Global dark theme + Inter font for ALL elements
import './App.css';
import Home from './pages/Home';
import Login from './features/auth/Login';
import Register from './features/auth/Register';
import Studios from './features/studios/Studios';
import Bookings from './features/booking/Bookings';
import Profile from './features/auth/Profile';
import AdminAuth from './features/admin/AdminAuth';
import AdminDashboard from './features/admin/AdminDashboard';
import Verify from './pages/Verify';

const App: React.FC = () => {
  return (
    <GoogleOAuthProvider clientId="84001247520-i0vkn7ogm4ao97s750uqlit890fvl9gk.apps.googleusercontent.com">
      <BrowserRouter>
        <Routes>
          {/* ── Public Musician Routes ── */}
          <Route path="/" element={<Home />} />
          <Route path="/studios" element={<Studios />} />
          <Route path="/bookings" element={<Bookings />} />
          <Route path="/profile" element={<Profile />} />
          <Route path="/login" element={<Login />} />
          <Route path="/signup" element={<Register />} />
          <Route path="/verify" element={<Verify />} />
          <Route path="/home" element={<Navigate to="/" />} />

          {/* ── Admin Routes ── */}
          <Route path="/admin" element={<Navigate to="/admin/auth" />} />
          <Route path="/admin/auth" element={<AdminAuth />} />
          <Route path="/admin/dashboard" element={<AdminDashboard />} />
        </Routes>
      </BrowserRouter>
    </GoogleOAuthProvider>
  );
};

export default App;
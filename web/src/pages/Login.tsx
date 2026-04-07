// src/pages/Login.tsx

import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/axios';
import './css/Login.css';

const Login: React.FC = () => {
    const [creds, setCreds] = useState({ email: '', password: '' });

    const handleLogin = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            const res = await api.post('/login', creds);
            alert(res.data); 
        } catch (err) {
            alert("Login Failed: Check your credentials.");
        }
    };

    return (
        <div className="login-page-wrapper">
            <nav className="navbar">
                <Link to="/" className="nav-brand">
                    <span className="brand-red">Band</span><span className="brand-yellow">Space</span>
                </Link>
                
                <ul className="nav-links">
                    <li><Link to="/">Home</Link></li>
                    <li><a href="/#studios">Studios</a></li>
                    <li><a href="/#bookings">My Bookings</a></li>
                </ul>

                <div className="nav-auth">
                    <Link to="/login" className="btn-outline">Log in</Link>
                    <Link to="/signup" className="btn-solid-yellow">Sign up</Link>
                </div>
            </nav>

            <div className="login-content">
                {/* Visual Logo Placeholder */}
                <div className="login-logo-placeholder">⚙️</div>

                <div className="login-card">
                    <h2 className="login-card-title">Welcome back</h2>
                    <p className="login-card-subtitle">Enter your credentials to access your account</p>

                    <form onSubmit={handleLogin} className="login-form">
                        <div className="input-group">
                            <div className="label-row">
                                <label>CIT-U Email</label>
                            </div>
                            <input 
                                type="email" 
                                placeholder="student@cit.edu" 
                                required 
                                className="login-input"
                                onChange={(e) => setCreds({...creds, email: e.target.value})} 
                            />
                        </div>

                        <div className="input-group">
                            <div className="label-row">
                                <label>Password</label>
                                <Link to="/forgot-password" style={{ color: '#8b0000', fontSize: '0.85rem', fontWeight: '600', textDecoration: 'none' }}>Forgot password?</Link>
                            </div>
                            <input 
                                type="password" 
                                required 
                                className="login-input"
                                onChange={(e) => setCreds({...creds, password: e.target.value})} 
                            />
                        </div>

                        <button type="submit" className="submit-btn">Sign In</button>
                    </form>

                    <div className="card-divider"></div>

                    <p className="signup-text">
                        Don't have an account? <Link to="/signup" className="signup-link">Sign up now</Link>
                    </p>

                    <div className="admin-box">
                        Admin login available <Link to="/admin-login" className="admin-link">here</Link>.
                    </div>
                </div>
            </div>
        </div>
    );
};

export default Login;
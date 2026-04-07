// src/pages/Register.tsx

import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/axios';
import './css/Register.css';

const Register: React.FC = () => {
    const [user, setUser] = useState({ 
        firstName: '', 
        lastName: '', 
        bandName: '',
        email: '', 
        password: '' 
    });

    const handleRegister = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            await api.post('/register', user);
            alert("Registration Successful!");
        } catch (err: any) {
            alert("Error: " + (err.response?.data || "Email already in use"));
        }
    };

    return (
        <div className="register-page-wrapper">
            {/* Top Navigation Bar */}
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
                    <Link to="/login" className="btn-outline" style={{ 
                        backgroundColor: 'transparent', color: '#8b0000', border: '1px solid #8b0000', 
                        padding: '0.6rem 1.5rem', borderRadius: '6px', fontWeight: 600, textDecoration: 'none' 
                    }}>Log in</Link>
                    <Link to="/signup" className="btn-solid-yellow" style={{ 
                        backgroundColor: '#ffb703', color: '#000', border: 'none', 
                        padding: '0.6rem 1.5rem', borderRadius: '6px', fontWeight: 600, textDecoration: 'none' 
                    }}>Sign up</Link>
                </div>
            </nav>

            <div className="register-content">
                {/* University Logo Placeholder */}
                <div className="register-logo-placeholder">⚙️</div>

                <div className="register-card">
                    <h2 className="register-card-title">Create an account</h2>
                    <p className="register-card-subtitle">Join BandSpace to book rehearsal rooms</p>

                    <form onSubmit={handleRegister} className="register-form">
                        <div className="input-row">
                            <div className="input-group">
                                <label>First Name</label>
                                <input 
                                    type="text" 
                                    placeholder="John" 
                                    required 
                                    className="register-input"
                                    onChange={(e) => setUser({...user, firstName: e.target.value})} 
                                />
                            </div>
                            <div className="input-group">
                                <label>Last Name</label>
                                <input 
                                    type="text" 
                                    placeholder="Doe" 
                                    required 
                                    className="register-input"
                                    onChange={(e) => setUser({...user, lastName: e.target.value})} 
                                />
                            </div>
                        </div>

                        <div className="input-group">
                            <label>Band/Group Name (Optional)</label>
                            <input 
                                type="text" 
                                placeholder="The Wildcats" 
                                className="register-input"
                                onChange={(e) => setUser({...user, bandName: e.target.value})} 
                            />
                        </div>

                        <div className="input-group">
                            <label>CIT-U Email</label>
                            <input 
                                type="email" 
                                placeholder="student@cit.edu" 
                                required 
                                className="register-input"
                                onChange={(e) => setUser({...user, email: e.target.value})} 
                            />
                        </div>

                        <div className="input-group">
                            <label>Password</label>
                            <input 
                                type="password" 
                                required 
                                className="register-input"
                                onChange={(e) => setUser({...user, password: e.target.value})} 
                            />
                        </div>

                        <button type="submit" className="submit-btn">Create Account</button>
                    </form>

                    <div className="card-divider"></div>

                    <p className="login-footer-text">
                        Already have an account? <Link to="/login" className="login-footer-link">Log in</Link>
                    </p>
                </div>
            </div>
        </div>
    );
};

export default Register;
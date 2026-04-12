import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api from '../api/axios';
import Navbar from './components/Navbar';
import './css/Register.css';

const Register: React.FC = () => {
    const navigate = useNavigate();
    const [user, setUser] = useState({ 
        firstName: '', lastName: '', bandName: '', email: '', password: '' 
    });

    const handleRegister = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            // FIXED: Path changed from /api/auth/register to /auth/register to avoid double /api/api
            await api.post('/auth/register', user);
            alert("Registration Successful! Please log in.");
            navigate('/login');
        } catch (err: any) {
            const errorMsg = err.response?.data || "Registration failed. Check your connection.";
            alert("Error: " + errorMsg);
        }
    };

    return (
        <div className="register-page-wrapper">
            <Navbar />
            <div className="register-content">
                <div className="register-logo-placeholder">⚙️</div>
                <div className="register-card">
                    <h2 className="register-card-title">Create an account</h2>
                    <form onSubmit={handleRegister} className="register-form">
                        <div className="input-row">
                            <div className="input-group">
                                <label>First Name</label>
                                <input type="text" required onChange={(e) => setUser({...user, firstName: e.target.value})} />
                            </div>
                            <div className="input-group">
                                <label>Last Name</label>
                                <input type="text" required onChange={(e) => setUser({...user, lastName: e.target.value})} />
                            </div>
                        </div>
                        <div className="input-group">
                            <label>Band Name (Optional)</label>
                            <input type="text" onChange={(e) => setUser({...user, bandName: e.target.value})} />
                        </div>
                        <div className="input-group">
                            <label>CIT-U Email</label>
                            <input type="email" required onChange={(e) => setUser({...user, email: e.target.value})} />
                        </div>
                        <div className="input-group">
                            <label>Password</label>
                            <input type="password" required onChange={(e) => setUser({...user, password: e.target.value})} />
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
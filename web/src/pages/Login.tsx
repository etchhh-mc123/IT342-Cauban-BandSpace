import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api from '../api/axios';
import Navbar from './components/Navbar'; // Import the dynamic one
import './css/Login.css';

const Login: React.FC = () => {
    const navigate = useNavigate();
    const [creds, setCreds] = useState({ email: '', password: '' });

    const handleLogin = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            const res = await api.post('/auth/login', creds);
            // Save the FULL user object (including profilePicture)
            localStorage.setItem('user', JSON.stringify(res.data));
            
            alert("Welcome back, " + res.data.firstName);
            navigate('/studios');
            window.location.reload(); 
        } catch (err: any) {
            alert(err.response?.data || "Login Failed.");
        }
    };

    return (
        <div className="login-page-wrapper">
            <Navbar /> {/* DYNAMIC NAVBAR REPLACES HARDCODED ONE */}
            <div className="login-content">
                <div className="login-logo-placeholder">⚙️</div>
                <div className="login-card">
                    <h2 className="login-card-title">Welcome back</h2>
                    <form onSubmit={handleLogin} className="login-form">
                        <div className="input-group">
                            <label>CIT-U Email</label>
                            <input type="email" required onChange={(e) => setCreds({...creds, email: e.target.value})} />
                        </div>
                        <div className="input-group">
                            <label>Password</label>
                            <input type="password" required onChange={(e) => setCreds({...creds, password: e.target.value})} />
                        </div>
                        <button type="submit" className="submit-btn">Sign In</button>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default Login;
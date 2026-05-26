import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useGoogleLogin } from '@react-oauth/google';
import api from '../../api/axios';
import './Register.css';

const Register: React.FC = () => {
    const navigate = useNavigate();
    const [user, setUser] = useState({ 
        firstName: '', lastName: '', bandName: '', email: '', password: '' 
    });
    const [confirmPassword, setConfirmPassword] = useState('');

    const handleRegister = async (e: React.FormEvent) => {
        e.preventDefault();
        if (user.password !== confirmPassword) {
            alert("Passwords do not match. Please try again.");
            return;
        }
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

    const handleGoogleLogin = useGoogleLogin({
        onSuccess: async (tokenResponse) => {
            try {
                // Send Google token to backend
                const res = await api.post('/auth/google', { token: tokenResponse.access_token });
                const userObj = res.data;
                localStorage.setItem('user', JSON.stringify(userObj));
                
                if (userObj.role === 'ROLE_ADMIN') {
                    localStorage.setItem('admin', JSON.stringify(userObj));
                    navigate('/admin/dashboard');
                    return;
                }
                
                alert("Welcome, " + userObj.firstName);
                navigate('/studios');
                window.location.reload();
            } catch (err: any) {
                alert("Google Login Failed.");
            }
        },
        onError: () => {
            alert("Google Login Failed.");
        }
    });

    return (
        <div className="register-page-wrapper">
            <div className="register-auth-wrapper">
                {/* ─── Left Brand Panel ─── */}
                <div className="register-brand">
                    <div className="register-brand-logo">🎸</div>
                    <h1 className="register-brand-title">BandSpace</h1>
                    <p className="register-brand-subtitle">Join the Band</p>
                    <div className="register-brand-divider" />
                    <p className="register-brand-note">
                     Create your musician account and start booking premium rehearsal studios.
                    </p>
                    <Link to="/login" className="register-brand-login">
                        Already a member? Sign in →
                    </Link>
                </div>

                {/* ─── Right Auth Card ─── */}
                <div className="register-content">
                    <h2 className="register-form-heading">Create an account</h2>
                    <p className="register-form-subheading">Fill in the details to get started</p>

                    <form onSubmit={handleRegister} className="register-form">
                        <div className="input-row">
                            <div className="input-group">
                                <label>First Name</label>
                                <input
                                    className="register-input"
                                    type="text"
                                    placeholder="Juan"
                                    required
                                    onChange={(e) => setUser({...user, firstName: e.target.value})}
                                />
                            </div>
                            <div className="input-group">
                                <label>Last Name</label>
                                <input
                                    className="register-input"
                                    type="text"
                                    placeholder="dela Cruz"
                                    required
                                    onChange={(e) => setUser({...user, lastName: e.target.value})}
                                />
                            </div>
                        </div>
                        <div className="input-group">
                            <label>Band Name (Optional)</label>
                            <input
                                className="register-input"
                                type="text"
                                placeholder="e.g. The Wildcats"
                                onChange={(e) => setUser({...user, bandName: e.target.value})}
                            />
                        </div>
                        <div className="input-group">
                            <label>Email</label>
                            <input
                                className="register-input"
                                type="email"
                                placeholder="your@email.com"
                                required
                                onChange={(e) => setUser({...user, email: e.target.value})}
                            />
                        </div>
                        <div className="input-group">
                            <label>Password</label>
                            <input
                                className="register-input"
                                type="password"
                                placeholder="••••••••"
                                required
                                onChange={(e) => setUser({...user, password: e.target.value})}
                            />
                        </div>
                        <div className="input-group">
                            <label>Confirm Password</label>
                            <input
                                className="register-input"
                                type="password"
                                placeholder="••••••••"
                                required
                                onChange={(e) => setConfirmPassword(e.target.value)}
                            />
                        </div>
                        <button type="submit" className="submit-btn">Create Account</button>
                    </form>

                    <div className="google-auth-container">
                        <div className="divider-with-text">
                            <span className="divider-line"></span>
                            <span className="divider-text">OR</span>
                            <span className="divider-line"></span>
                        </div>
                        <button onClick={() => handleGoogleLogin()} className="google-btn">
                            <img src="https://img.icons8.com/color/48/000000/google-logo.png" alt="Google" />
                            Continue with Google
                        </button>
                    </div>

                    <div className="card-divider" />
                    <p className="admin-portal-link-text">
                        Studio Administrator? <Link to="/admin/auth" className="admin-portal-link">Admin Portal →</Link>
                    </p>
                </div>
            </div>
        </div>
    );
};

export default Register;
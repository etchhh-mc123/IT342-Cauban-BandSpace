import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useGoogleLogin } from '@react-oauth/google';
import api from '../../api/axios';
import './Login.css';

const Login: React.FC = () => {
    const navigate = useNavigate();
    const [creds, setCreds] = useState({ email: '', password: '' });

    const handleLogin = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            const res = await api.post('/auth/login', creds);
            const user = res.data;
            // Save the FULL user object (including profilePicture)
            localStorage.setItem('user', JSON.stringify(user));
            
            // Admin users get redirected to the admin dashboard
            if (user.role === 'ROLE_ADMIN') {
                localStorage.setItem('admin', JSON.stringify(user));
                navigate('/admin/dashboard');
                return;
            }
            
            alert("Welcome back, " + user.firstName);
            navigate('/studios');
            window.location.reload(); 
        } catch (err: any) {
            alert(err.response?.data || "Login Failed.");
        }
    };

    const handleGoogleLogin = useGoogleLogin({
        onSuccess: async (tokenResponse) => {
            try {
                // Send Google token to backend
                const res = await api.post('/auth/google', { token: tokenResponse.access_token });
                const user = res.data;
                localStorage.setItem('user', JSON.stringify(user));
                
                if (user.role === 'ROLE_ADMIN') {
                    localStorage.setItem('admin', JSON.stringify(user));
                    navigate('/admin/dashboard');
                    return;
                }
                
                alert("Welcome back, " + user.firstName);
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
        <div className="login-page-wrapper">
            <div className="login-auth-wrapper">
                {/* ─── Left Brand Panel ─── */}
                <div className="login-brand">
                    <div className="login-brand-logo">🎸</div>
                    <h1 className="login-brand-title">BandSpace</h1>
                    <p className="login-brand-subtitle">Musician Portal</p>
                    <div className="login-brand-divider" />
                    <p className="login-brand-note">
                        Your gateway to premium rehearsal studios at CIT-U. Book your slot, rock your sound.
                    </p>
                    <Link to="/signup" className="login-brand-signup">
                        New here? Sign up →
                    </Link>
                </div>

                {/* ─── Right Auth Card ─── */}
                <div className="login-content">
                    <h2 className="login-form-heading">Welcome back</h2>
                    <p className="login-form-subheading">Sign in to your musician account</p>

                    <form onSubmit={handleLogin} className="login-form">
                        <div className="input-group">
                            <label>Email</label>
                            <input
                                className="login-input"
                                type="email"
                                placeholder="your@email.com"
                                required
                                onChange={(e) => setCreds({...creds, email: e.target.value})}
                            />
                        </div>
                        <div className="input-group">
                            <label>Password</label>
                            <input
                                className="login-input"
                                type="password"
                                placeholder="••••••••"
                                required
                                onChange={(e) => setCreds({...creds, password: e.target.value})}
                            />
                        </div>
                        <button type="submit" className="submit-btn">Sign In</button>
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

export default Login;
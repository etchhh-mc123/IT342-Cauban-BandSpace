import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../../api/axios';
import './AdminAuth.css';

const AdminAuth: React.FC = () => {
    const navigate = useNavigate();
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    // Login state
    const [loginCreds, setLoginCreds] = useState({ email: '', password: '' });

    const handleAdminLogin = async (e: React.FormEvent) => {
        e.preventDefault();
        setLoading(true);
        setError('');
        try {
            const res = await api.post('/auth/login', loginCreds);
            const user = res.data;
            if (user.role !== 'ROLE_ADMIN') {
                setError('Access denied. Admin credentials only.');
                setLoading(false);
                return;
            }
            localStorage.setItem('admin', JSON.stringify(user));
            navigate('/admin/dashboard');
        } catch (err: any) {
            setError(err.response?.data || 'Login failed. Please check your credentials.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="admin-auth-page">
            <div className="admin-auth-wrapper">

                {/* Left Branding Panel */}
                <div className="admin-auth-brand">
                    <div className="brand-logo">🎛️</div>
                    <h1 className="brand-title">BandSpace</h1>
                    <p className="brand-subtitle">Admin Control Panel</p>
                    <div className="brand-divider" />
                    <p className="brand-note">
                        Manage studios, view reservations, and control the master booking schedule.
                    </p>
                    <a href="/login" className="back-to-user">← Back to Musician Portal</a>
                </div>

                {/* Right Auth Card */}
                <div className="admin-auth-card">
                    {error && <div className="auth-error-banner">{error}</div>}

                    {/* LOGIN FORM */}
                    <form onSubmit={handleAdminLogin} className="admin-form">
                        <h2 className="form-heading">Welcome back, Admin</h2>
                        <p className="form-subheading">Sign in to manage BandSpace</p>

                        <div className="admin-input-group">
                            <label>Admin Email</label>
                            <input
                                id="admin-login-email"
                                type="email"
                                required
                                placeholder="admin@cit.edu"
                                value={loginCreds.email}
                                onChange={(e) => setLoginCreds({ ...loginCreds, email: e.target.value })}
                            />
                        </div>
                        <div className="admin-input-group">
                            <label>Password</label>
                            <input
                                id="admin-login-password"
                                type="password"
                                required
                                placeholder="••••••••"
                                value={loginCreds.password}
                                onChange={(e) => setLoginCreds({ ...loginCreds, password: e.target.value })}
                            />
                        </div>
                        <button id="admin-login-btn" type="submit" className="admin-submit-btn" disabled={loading}>
                            {loading ? 'Authenticating...' : 'Access Admin Panel'}
                        </button>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default AdminAuth;

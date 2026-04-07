import React, { useState } from 'react';
import api from '../../api/axios';

const Login = () => {
    const [creds, setCreds] = useState({ email: '', password: '' });

    const handleLogin = async (e) => {
        e.preventDefault();
        try {
            const res = await api.post('/login', creds);
            alert(res.data); // "Login successful. Welcome, [Name]!"
        } catch (err) {
            alert("Invalid credentials. Try again.");
        }
    };

    return (
        <div className="auth-container">
            <h2>Musician Login</h2>
            <form onSubmit={handleLogin}>
                <input type="email" placeholder="Email" required 
                    onChange={(e) => setCreds({...creds, email: e.target.value})} />
                <input type="password" placeholder="Password" required 
                    onChange={(e) => setCreds({...creds, password: e.target.value})} />
                <button type="submit" className="login-btn">Login</button>
            </form>
        </div>
    );
};

export default Login;
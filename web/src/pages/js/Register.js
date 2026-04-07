import React, { useState } from 'react';
import api from '../../api/axios';

const Register = () => {
    const [user, setUser] = useState({ name: '', email: '', password: '' });

    const handleRegister = async (e) => {
        e.preventDefault();
        try {
            await api.post('/register', user);
            alert("Registration Successful! Now try logging in.");
        } catch (err) {
            alert("Error: " + (err.response?.data || "Email might already exist"));
        }
    };

    return (
        <div className="auth-container">
            <h2>Join the Band</h2>
            <form onSubmit={handleRegister}>
                <input type="text" placeholder="Full Name" required 
                    onChange={(e) => setUser({...user, name: e.target.value})} />
                <input type="email" placeholder="Email" required 
                    onChange={(e) => setUser({...user, email: e.target.value})} />
                <input type="password" placeholder="Password" required 
                    onChange={(e) => setUser({...user, password: e.target.value})} />
                <button type="submit">Register</button>
            </form>
        </div>
    );
};

export default Register;
import React, { useEffect, useState, useRef } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';

const Verify: React.FC = () => {
    const [searchParams] = useSearchParams();
    const token = searchParams.get('token');
    const navigate = useNavigate();
    const [status, setStatus] = useState<'verifying' | 'success' | 'error'>('verifying');
    const [message, setMessage] = useState('');
    // Prevents React Strict Mode from firing the API call twice in development
    const hasFired = useRef(false);

    useEffect(() => {
        if (!token) {
            setStatus('error');
            setMessage('No verification token provided.');
            return;
        }

        // Guard: if already fired (React Strict Mode mounts twice), skip
        if (hasFired.current) return;
        hasFired.current = true;

        const verifyToken = async () => {
            try {
                const response = await fetch(`http://localhost:8081/api/auth/verify?token=${token}`, {
                    method: 'GET',
                });

                if (response.ok) {
                    setStatus('success');
                    setMessage('Your email has been successfully verified! You can now log in.');
                } else {
                    const errorData = await response.text();
                    setStatus('error');
                    setMessage(errorData || 'Verification failed. The link may have expired.');
                }
            } catch (error) {
                setStatus('error');
                setMessage('Failed to connect to the server.');
            }
        };

        verifyToken();
    }, [token]);

    return (
        <div style={{
            display: 'flex', flexDirection: 'column', alignItems: 'center',
            justifyContent: 'center', height: '100vh', backgroundColor: '#121212', color: '#fff'
        }}>
            <div style={{
                backgroundColor: '#1e1e1e', padding: '40px', borderRadius: '10px',
                textAlign: 'center', maxWidth: '400px', boxShadow: '0 4px 6px rgba(0,0,0,0.3)'
            }}>
                <h1 style={{ color: '#8b0000', marginBottom: '20px' }}>Email Verification</h1>
                
                {status === 'verifying' && <p>Verifying your email, please wait...</p>}
                
                {status === 'success' && (
                    <>
                        <p style={{ color: '#4caf50', marginBottom: '20px' }}>{message}</p>
                        <button 
                            onClick={() => navigate('/')}
                            style={{
                                backgroundColor: '#8b0000', color: 'white', border: 'none',
                                padding: '10px 20px', borderRadius: '5px', cursor: 'pointer',
                                fontWeight: 'bold'
                            }}
                        >
                            Go to Login
                        </button>
                    </>
                )}
                
                {status === 'error' && (
                    <>
                        <p style={{ color: '#f44336', marginBottom: '20px' }}>{message}</p>
                        <button 
                            onClick={() => navigate('/')}
                            style={{
                                backgroundColor: '#333', color: 'white', border: 'none',
                                padding: '10px 20px', borderRadius: '5px', cursor: 'pointer'
                            }}
                        >
                            Return to Home
                        </button>
                    </>
                )}
            </div>
        </div>
    );
};

export default Verify;

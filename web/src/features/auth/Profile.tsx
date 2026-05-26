import React, { useState, useEffect } from 'react';
import Navbar from '../../pages/components/Navbar';
import api from '../../api/axios';
import './Profile.css';

const Profile: React.FC = () => {
  const [user, setUser] = useState<any>(null);
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [bandName, setBandName] = useState('');
  const [picUrl, setPicUrl] = useState('');
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [loading, setLoading] = useState(true);
  const [verifyStatus, setVerifyStatus] = useState<'idle' | 'sending' | 'sent'>('idle');

  const BACKEND_URL = 'http://localhost:8081';

  useEffect(() => {
    const savedUser = localStorage.getItem('user');
    if (savedUser) {
      const parsed = JSON.parse(savedUser);
      setUser(parsed);
      setFirstName(parsed.firstName || '');
      setLastName(parsed.lastName || '');
      setBandName(parsed.bandName || '');
      setPicUrl(parsed.profilePicture || '');
    }
    setLoading(false);
  }, []);

  // Refresh user data from backend to get latest is_verified status
  useEffect(() => {
    if (!user?.id) return;
    api.get(`/auth/${user.id}`).then(res => {
      const fresh = res.data;
      setUser(fresh);
      localStorage.setItem('user', JSON.stringify(fresh));
    }).catch(() => {});
  }, [user?.id]);

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      if (file.size > 1048576) {
        alert("File is too large! Please select an image under 1MB.");
        return;
      }
      setSelectedFile(file);
      const reader = new FileReader();
      reader.onloadend = () => {
        setPicUrl(reader.result as string);
      };
      reader.readAsDataURL(file);
    }
  };

  const handleUpdate = async () => {
    if (!user) return;
    try {
      const textResponse = await api.put(`/auth/profile/${user.id}`, {
        firstName,
        lastName,
        bandName,
        profilePicture: user.profilePicture
      });
      let updatedUser = textResponse.data;
      if (selectedFile) {
        const formData = new FormData();
        formData.append('file', selectedFile);
        const uploadResponse = await api.post(`/auth/${user.id}/upload-photo`, formData, {
          headers: { 'Content-Type': 'multipart/form-data' }
        });
        updatedUser.profilePicture = uploadResponse.data;
      }
      localStorage.setItem('user', JSON.stringify(updatedUser));
      alert("Artist Profile updated successfully!");
      window.location.reload();
    } catch (err: any) {
      const msg = err.response?.data || "Failed to update profile.";
      alert("Error: " + msg);
    }
  };

  const handleSendVerification = async () => {
    if (!user) return;
    setVerifyStatus('sending');
    try {
      await api.post('/auth/resend-verification', { userId: user.id });
      setVerifyStatus('sent');
    } catch (err: any) {
      alert(err.response?.data || "Failed to send verification email.");
      setVerifyStatus('idle');
    }
  };

  if (loading) return <div className="loading-container">Loading your profile...</div>;
  if (!user) return <div className="error-container">Please log in to view this page.</div>;

  const avatarName = bandName || `${firstName} ${lastName}`;
  const displayUrl = picUrl && picUrl.startsWith('/') ? `${BACKEND_URL}${picUrl}` : picUrl;
  const isVerified = user.verified === true || user.isVerified === true;

  return (
    <div className="profile-page">
      <Navbar />
      <div className="profile-container">

        {/* Verification Banner */}
        {!isVerified && (
          <div className="verify-banner">
            <div className="verify-banner-left">
              <span className="verify-icon">⚠️</span>
              <div>
                <p className="verify-banner-title">Email Not Verified</p>
                <p className="verify-banner-sub">Your account is active but your email hasn't been verified yet.</p>
              </div>
            </div>
            <button
              className="verify-banner-btn"
              onClick={handleSendVerification}
              disabled={verifyStatus !== 'idle'}
            >
              {verifyStatus === 'sending' && '⏳ Sending...'}
              {verifyStatus === 'sent' && '✅ Email Sent! Check your inbox'}
              {verifyStatus === 'idle' && '📧 Send Verification Email'}
            </button>
          </div>
        )}

        {isVerified && (
          <div className="verified-banner">
            <span>✅</span>
            <div>
              <p className="verify-banner-title">Account Verified</p>
              <p className="verify-banner-sub">Your email address has been confirmed.</p>
            </div>
          </div>
        )}

        <div className="profile-card">
          <div className="profile-left">
            <div className="profile-img-wrapper">
              <img
                src={displayUrl || `https://ui-avatars.com/api/?name=${encodeURIComponent(avatarName)}&background=8b0000&color=fff&size=256&bold=true`}
                alt="Artist Profile"
                className="profile-main-img"
              />
            </div>
            <div className="upload-section">
              <label htmlFor="file-upload" className="custom-file-upload">Change Photo</label>
              <input id="file-upload" type="file" accept="image/*" onChange={handleFileChange} />
              <p className="helper-text">JPG or PNG. Max 1MB.</p>
            </div>
          </div>
          <div className="profile-right">
            <h1>Artist Settings</h1>
            <div className="input-group">
              <label>Band / Group Name</label>
              <input type="text" value={bandName} placeholder="e.g. The Increments" onChange={(e) => setBandName(e.target.value)} />
            </div>
            <div className="form-row">
              <div className="input-group">
                <label>First Name</label>
                <input type="text" value={firstName} onChange={(e) => setFirstName(e.target.value)} />
              </div>
              <div className="input-group">
                <label>Last Name</label>
                <input type="text" value={lastName} onChange={(e) => setLastName(e.target.value)} />
              </div>
            </div>
            <div className="input-group">
              <label>Email</label>
              <input type="text" value={user.email} disabled className="disabled-input" />
            </div>
            <button className="btn-save-profile" onClick={handleUpdate}>Save Artist Profile</button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Profile;
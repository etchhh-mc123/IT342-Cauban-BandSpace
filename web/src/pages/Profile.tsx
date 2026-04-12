import React, { useState, useEffect } from 'react';
import Navbar from './components/Navbar';
import api from '../api/axios';
import './css/Profile.css';

const Profile: React.FC = () => {
  const [user, setUser] = useState<any>(null);
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [bandName, setBandName] = useState('');
  const [picUrl, setPicUrl] = useState(''); 
  const [loading, setLoading] = useState(true);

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

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      if (file.size > 1048576) { 
        alert("File is too large! Please select an image under 1MB.");
        return;
      }

      const reader = new FileReader();
      reader.onloadend = () => {
        setPicUrl(reader.result as string);
      };
      reader.readAsDataURL(file); // Fixed: Ensures correct Base64 conversion
    }
  };

  const handleUpdate = async () => {
    if (!user) return;
    
    try {
      const response = await api.put(`/auth/profile/${user.id}`, {
        firstName,
        lastName,
        bandName,
        profilePicture: picUrl
      });
      
      localStorage.setItem('user', JSON.stringify(response.data));
      alert("Artist Profile updated successfully!");
      window.location.reload(); 
    } catch (err: any) {
      const msg = err.response?.data || "Failed to update profile.";
      alert("Error: " + msg);
    }
  };

  if (loading) {
    return <div className="loading-container">Loading your profile...</div>;
  }

  if (!user) {
    return <div className="error-container">Please log in to view this page.</div>;
  }

  const avatarName = bandName || `${firstName} ${lastName}`;

  return (
    <div className="profile-page">
      <Navbar />
      <div className="profile-container">
        <div className="profile-card">
          <div className="profile-left">
            <div className="profile-img-wrapper">
              <img 
                src={picUrl || `https://ui-avatars.com/api/?name=${encodeURIComponent(avatarName)}&background=8b0000&color=fff&size=256&bold=true`} 
                alt="Artist Profile" 
                className="profile-main-img" 
              />
            </div>
            
            <div className="upload-section">
              <label htmlFor="file-upload" className="custom-file-upload">
                Change Photo
              </label>
              <input 
                id="file-upload" 
                type="file" 
                accept="image/*" 
                onChange={handleFileChange} 
              />
              <p className="helper-text">JPG or PNG. Max 1MB.</p>
            </div>
          </div>

          <div className="profile-right">
            <h1>Artist Settings</h1>
            
            <div className="input-group">
                <label>Band / Group Name</label>
                <input 
                  type="text" 
                  value={bandName} 
                  placeholder="e.g. The Increments"
                  onChange={(e) => setBandName(e.target.value)} 
                />
            </div>

            <div className="form-row">
              <div className="input-group">
                <label>First Name</label>
                <input 
                  type="text" 
                  value={firstName} 
                  onChange={(e) => setFirstName(e.target.value)} 
                />
              </div>
              <div className="input-group">
                <label>Last Name</label>
                <input 
                  type="text" 
                  value={lastName} 
                  onChange={(e) => setLastName(e.target.value)} 
                />
              </div>
            </div>

            <div className="input-group">
              <label>Email (Verified)</label>
              <input 
                type="text" 
                value={user.email} 
                disabled 
                className="disabled-input" 
              />
            </div>
            
            <button className="btn-save-profile" onClick={handleUpdate}>
              Save Artist Profile
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Profile;
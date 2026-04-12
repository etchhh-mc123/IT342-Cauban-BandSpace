import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/axios';
import Navbar from './components/Navbar'; // Import the dynamic component
import './css/Bookings.css';

interface Booking {
  id: number;
  bookingDate: string;
  startTime: string;
  durationHours: number;
  status: string;
  room: {
    name: string;
  };
}

const Bookings: React.FC = () => {
  const [bookings, setBookings] = useState<Booking[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchMyBookings = async () => {
      try {
        const userString = localStorage.getItem('user');
        if (userString) {
          const user = JSON.parse(userString);
          // Fetching specific bookings for the logged-in user
          const response = await api.get(`/bookings/user/${user.id}`);
          setBookings(response.data);
        }
      } catch (err) {
        console.error("Error fetching bookings:", err);
      } finally {
        setLoading(false);
      }
    };
    fetchMyBookings();
  }, []);

  return (
    <div className="bookings-page">
      {/* Dynamic Navbar replaces hardcoded navigation */}
      <Navbar />

      <header className="bookings-header">
        <h1 className="title-red">My Reservations</h1>
        <p className="subtitle-muted">Manage your upcoming and past rehearsal sessions.</p>
      </header>

      <main className="bookings-container">
        {loading ? (
          <p className="status-text">Retrieving your schedule...</p>
        ) : bookings.length === 0 ? (
          <div className="empty-state">
            <p>You haven't made any bookings yet.</p>
            <Link to="/studios" className="btn-solid-red">Find a Studio</Link>
          </div>
        ) : (
          <table className="bookings-table">
            <thead>
              <tr>
                <th>Studio</th>
                <th>Date</th>
                <th>Time</th>
                <th>Duration</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {bookings.map((b) => (
                <tr key={b.id}>
                  <td className="font-bold">{b.room.name}</td>
                  <td>{b.bookingDate}</td>
                  <td>{b.startTime.substring(0, 5)}</td>
                  <td>{b.durationHours} hr(s)</td>
                  <td>
                    <span className={`status-pill ${b.status.toLowerCase()}`}>
                      {b.status}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </main>
    </div>
  );
};

export default Bookings;
import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { createBooking, BookingRequest } from './bookingApi';
import AdminCalendar from '../admin/AdminCalendar';
import './BookingModal.css';

interface BookingModalProps {
    room: { id: number; name: string; pricePerHour: number };
    onClose: () => void;
}

const BookingModal: React.FC<BookingModalProps> = ({ room, onClose }) => {
    const navigate = useNavigate();
    const [date, setDate] = useState('');
    const [time, setTime] = useState('');
    const [duration, setDuration] = useState(1);
    const [loading, setLoading] = useState(false);
    const [showCalendar, setShowCalendar] = useState(false);

    // Set today as the minimum selectable date
    const today = new Date().toISOString().split('T')[0];

    const handleConfirm = async () => {
        if (!date || !time) return alert("Please select date and time");

        const userString = localStorage.getItem('user');
        if (!userString) {
            alert("You must be logged in to make a booking.");
            navigate('/login');
            return;
        }

        setLoading(true);
        try {
            const user = JSON.parse(userString);

            const request: BookingRequest = {
                user: { id: user.id },
                room: { id: room.id },
                bookingDate: date,
                startTime: `${time}:00`, // Formats for Java LocalTime
                durationHours: duration
            };

            await createBooking(request);
            alert(`✅ Success! ${room.name} is reserved on ${date} at ${time}.`);
            onClose();
            window.location.reload();
        } catch (err: any) {
            alert(err.message);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="modal-overlay" onClick={onClose}>
            <div className={`modal-content ${showCalendar ? 'modal-wide' : ''}`} onClick={e => e.stopPropagation()}>

                {/* Header */}
                <div className="modal-header">
                    <div>
                        <h2>Reserve {room.name}</h2>
                        <p className="modal-price-hint">₱{room.pricePerHour}/hr · Select your preferred slot</p>
                    </div>
                    <button className="modal-close-x" onClick={onClose}>✕</button>
                </div>

                {/* Calendar Toggle */}
                <button
                    className={`calendar-toggle-btn ${showCalendar ? 'active' : ''}`}
                    onClick={() => setShowCalendar(prev => !prev)}
                >
                    {showCalendar ? '📅 Hide Availability Calendar' : '📅 View Slot Availability'}
                </button>

                {/* Embedded Calendar (read-only for musicians) */}
                {showCalendar && (
                    <div className="modal-calendar-wrapper">
                        <AdminCalendar isAdminView={false} preselectedRoomId={room.id} />
                    </div>
                )}

                {/* Booking Form */}
                <div className="modal-form">
                    <div className="input-group">
                        <label>Date</label>
                        <input
                            type="date"
                            min={today}
                            value={date}
                            onChange={(e) => setDate(e.target.value)}
                        />
                    </div>
                    <div className="input-group">
                        <label>Start Time</label>
                        <input
                            type="time"
                            value={time}
                            onChange={(e) => setTime(e.target.value)}
                        />
                    </div>
                    <div className="input-group">
                        <label>Duration (Hours)</label>
                        <input
                            type="number"
                            min="1"
                            max="5"
                            value={duration}
                            onChange={(e) => setDuration(parseInt(e.target.value))}
                        />
                    </div>
                    {date && time && (
                        <div className="booking-summary-preview">
                            <span>📋 Summary:</span> {room.name} · {date} · {time} · {duration}h · ₱{(room.pricePerHour * duration).toLocaleString()}
                        </div>
                    )}
                </div>

                <div className="modal-actions">
                    <button className="btn-cancel" onClick={onClose}>Cancel</button>
                    <button className="btn-confirm" onClick={handleConfirm} disabled={loading}>
                        {loading ? "Processing..." : "Confirm Booking"}
                    </button>
                </div>
            </div>
        </div>
    );
};

export default BookingModal;
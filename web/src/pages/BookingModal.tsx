import React, { useState } from 'react';
import { createBooking, BookingRequest } from '../api/bookingApi'; 
import './css/BookingModal.css'; 

interface BookingModalProps {
    room: { id: number; name: string; pricePerHour: number };
    onClose: () => void;
}

const BookingModal: React.FC<BookingModalProps> = ({ room, onClose }) => {
    const [date, setDate] = useState('');
    const [time, setTime] = useState('');
    const [duration, setDuration] = useState(1);
    const [loading, setLoading] = useState(false);

    const handleConfirm = async () => {
        if (!date || !time) return alert("Please select date and time");

        setLoading(true);
        try {
            const userString = localStorage.getItem('user');
            // Default to ID 1 if testing, but ideally pulls from logged-in session
            const user = userString ? JSON.parse(userString) : { id: 1 };

            const request: BookingRequest = {
                user: { id: user.id },
                room: { id: room.id },
                bookingDate: date,
                startTime: `${time}:00`, // Formats for Java LocalTime
                durationHours: duration
            };

            await createBooking(request);
            alert(`Success! ${room.name} is reserved.`);
            onClose();
            window.location.reload(); // Refresh to show the new booking
        } catch (err: any) {
            alert(err.message);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="modal-overlay">
            <div className="modal-content">
                <h2>Reserve {room.name}</h2>
                <div className="modal-form">
                    <div className="input-group">
                        <label>Date</label>
                        <input type="date" value={date} onChange={(e) => setDate(e.target.value)} />
                    </div>
                    <div className="input-group">
                        <label>Start Time</label>
                        <input type="time" value={time} onChange={(e) => setTime(e.target.value)} />
                    </div>
                    <div className="input-group">
                        <label>Duration (Hours)</label>
                        <input type="number" min="1" max="5" value={duration} onChange={(e) => setDuration(parseInt(e.target.value))} />
                    </div>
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
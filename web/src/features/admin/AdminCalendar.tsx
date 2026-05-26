import React, { useEffect, useState, useCallback } from 'react';
import {
    fetchAllBookings,
    fetchBookingsByRoom,
    fetchAllRooms,
    cancelBookingById,
    BookingDetail,
    Room
} from './adminApi';
import './AdminCalendar.css';

interface AdminCalendarProps {
    isAdminView?: boolean; // true = show all rooms + cancel; false = musician view (read-only)
    preselectedRoomId?: number; // For BookingModal integration
}

const HOURS = Array.from({ length: 14 }, (_, i) => i + 7); // 7am - 8pm

const formatHour = (h: number) => {
    const suffix = h >= 12 ? 'PM' : 'AM';
    const display = h > 12 ? h - 12 : (h === 0 ? 12 : h);
    return `${display}:00 ${suffix}`;
};

const formatTimeString = (timeStr: string) => {
    const parts = timeStr.split(':');
    if (parts.length < 2) return timeStr;
    let h = parseInt(parts[0], 10);
    const m = parts[1];
    const suffix = h >= 12 && h < 24 ? 'PM' : 'AM';
    h = h % 24;
    h = h > 12 ? h - 12 : (h === 0 ? 12 : h);
    return `${h}:${m} ${suffix}`;
};

const computeEndTime = (timeStr: string, durationHours: number) => {
    const parts = timeStr.split(':');
    if (parts.length < 2) return '';
    let h = parseInt(parts[0], 10) + durationHours;
    const m = parts[1];
    const suffix = h >= 12 && h < 24 ? 'PM' : 'AM';
    h = h % 24;
    h = h > 12 ? h - 12 : (h === 0 ? 12 : h);
    return `${h}:${m} ${suffix}`;
};

const getDaysInMonth = (year: number, month: number) => new Date(year, month + 1, 0).getDate();

const getFirstDayOfMonth = (year: number, month: number) => new Date(year, month, 1).getDay();

const STATUS_COLORS: Record<string, string> = {
    CONFIRMED: '#8b0000',
    CANCELLED: '#444444',
    MAINTENANCE: '#4a0000',
};

const AdminCalendar: React.FC<AdminCalendarProps> = ({ isAdminView = true, preselectedRoomId }) => {
    const today = new Date();
    const [year, setYear] = useState(today.getFullYear());
    const [month, setMonth] = useState(today.getMonth());
    const [selectedDay, setSelectedDay] = useState<number | null>(today.getDate());
    const [bookings, setBookings] = useState<BookingDetail[]>([]);
    const [rooms, setRooms] = useState<Room[]>([]);
    const [selectedRoomId, setSelectedRoomId] = useState<number | 'all'>('all');
    const [selectedBooking, setSelectedBooking] = useState<BookingDetail | null>(null);
    const [loading, setLoading] = useState(true);
    const [cancelling, setCancelling] = useState(false);

    const loadData = useCallback(async () => {
        setLoading(true);
        try {
            const roomList = await fetchAllRooms();
            setRooms(roomList);

            // If a room is preselected (musician view), load only that room
            if (preselectedRoomId) {
                setSelectedRoomId(preselectedRoomId);
                const data = await fetchBookingsByRoom(preselectedRoomId);
                setBookings(data);
            } else if (selectedRoomId === 'all') {
                const data = await fetchAllBookings();
                setBookings(data);
            } else {
                const data = await fetchBookingsByRoom(selectedRoomId as number);
                setBookings(data);
            }
        } catch (err) {
            console.error('Failed to load calendar data:', err);
        } finally {
            setLoading(false);
        }
    }, [selectedRoomId, preselectedRoomId]);

    useEffect(() => {
        loadData();
    }, [loadData]);

    const handleRoomFilter = async (roomId: number | 'all') => {
        setSelectedRoomId(roomId);
        setLoading(true);
        try {
            if (roomId === 'all') {
                const data = await fetchAllBookings();
                setBookings(data);
            } else {
                const data = await fetchBookingsByRoom(roomId as number);
                setBookings(data);
            }
        } catch (err) {
            console.error('Failed to filter by room:', err);
        } finally {
            setLoading(false);
        }
    };

    const handleCancelBooking = async (bookingId: number) => {
        if (!window.confirm('Cancel this booking? This cannot be undone.')) return;
        setCancelling(true);
        try {
            await cancelBookingById(bookingId);
            setSelectedBooking(null);
            await loadData();
        } catch (err) {
            alert('Failed to cancel booking.');
        } finally {
            setCancelling(false);
        }
    };

    // Get bookings for the selected day
    const bookingsForSelectedDay = bookings.filter(b => {
        if (!selectedDay) return false;
        const d = new Date(b.bookingDate);
        return (
            d.getFullYear() === year &&
            d.getMonth() === month &&
            d.getDate() === selectedDay &&
            b.status !== 'CANCELLED'
        );
    });

    // Get dates that have active bookings this month (for dot indicators)
    const bookedDates = new Set<number>(
        bookings
            .filter(b => {
                const d = new Date(b.bookingDate);
                return d.getFullYear() === year && d.getMonth() === month && b.status !== 'CANCELLED';
            })
            .map(b => new Date(b.bookingDate).getDate())
    );

    const daysInMonth = getDaysInMonth(year, month);
    const firstDay = getFirstDayOfMonth(year, month);

    const prevMonth = () => {
        if (month === 0) { setYear(y => y - 1); setMonth(11); }
        else setMonth(m => m - 1);
        setSelectedDay(null);
    };

    const nextMonth = () => {
        if (month === 11) { setYear(y => y + 1); setMonth(0); }
        else setMonth(m => m + 1);
        setSelectedDay(null);
    };

    const MONTH_NAMES = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'];

    // Parse "HH:MM:SS" to hour number
    const parseHour = (timeStr: string) => parseInt(timeStr.split(':')[0], 10);

    return (
        <div className="admin-calendar-container">

            {/* ── Header Controls ── */}
            <div className="cal-controls">
                <div className="cal-nav">
                    <button className="cal-nav-btn" onClick={prevMonth}>‹</button>
                    <h2 className="cal-month-title">{MONTH_NAMES[month]} {year}</h2>
                    <button className="cal-nav-btn" onClick={nextMonth}>›</button>
                </div>

                {isAdminView && (
                    <div className="cal-room-filter">
                        <label>Filter by Room:</label>
                        <select
                            value={selectedRoomId}
                            onChange={(e) => handleRoomFilter(e.target.value === 'all' ? 'all' : Number(e.target.value))}
                        >
                            <option value="all">All Rooms</option>
                            {rooms.map(r => (
                                <option key={r.id} value={r.id}>{r.name}</option>
                            ))}
                        </select>
                    </div>
                )}

                {!isAdminView && rooms.length > 0 && (
                    <div className="cal-room-filter">
                        <label>Room:</label>
                        <select
                            value={selectedRoomId}
                            onChange={(e) => handleRoomFilter(Number(e.target.value))}
                        >
                            {rooms.map(r => (
                                <option key={r.id} value={r.id}>{r.name}</option>
                            ))}
                        </select>
                    </div>
                )}
            </div>

            <div className="cal-body">
                {/* ── Monthly Grid ── */}
                <div className="cal-month-grid">
                    {['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'].map(d => (
                        <div key={d} className="cal-day-header">{d}</div>
                    ))}
                    {Array.from({ length: firstDay }).map((_, i) => (
                        <div key={`empty-${i}`} className="cal-day-cell empty" />
                    ))}
                    {Array.from({ length: daysInMonth }, (_, i) => i + 1).map(day => {
                        const isToday = day === today.getDate() && month === today.getMonth() && year === today.getFullYear();
                        const isSelected = day === selectedDay;
                        const hasBookings = bookedDates.has(day);
                        return (
                            <div
                                key={day}
                                className={`cal-day-cell ${isToday ? 'today' : ''} ${isSelected ? 'selected' : ''}`}
                                onClick={() => setSelectedDay(day)}
                            >
                                <span className="cal-day-number">{day}</span>
                                {hasBookings && <span className="cal-booking-dot" />}
                            </div>
                        );
                    })}
                </div>

                {/* ── Day Timeline ── */}
                <div className="cal-timeline">
                    <div className="cal-timeline-header">
                        {selectedDay ? (
                            <h3>{MONTH_NAMES[month]} {selectedDay}, {year}</h3>
                        ) : (
                            <h3>Select a day to view bookings</h3>
                        )}
                        {loading && <span className="cal-loading-badge">Loading...</span>}
                    </div>

                    {selectedDay && (
                        <div className="cal-slots">
                            {HOURS.map(hour => {
                                // Find ALL bookings that occupy this specific hour
                                const occupyingBookings = bookingsForSelectedDay.filter(b => {
                                    const start = parseHour(b.startTime);
                                    return start <= hour && hour < start + b.durationHours;
                                });

                                // Count rooms for conflict detection
                                const roomCounts = occupyingBookings.reduce((acc, b) => {
                                    acc[b.room.id] = (acc[b.room.id] || 0) + 1;
                                    return acc;
                                }, {} as Record<number, number>);

                                // A conflict exists if any room is booked more than once in this hour
                                const hasConflict = Object.values(roomCounts).some(count => count > 1);

                                return (
                                    <div
                                        key={hour}
                                        className={`cal-slot ${occupyingBookings.length > 0 ? 'booked' : 'free'} ${hasConflict ? 'conflict-slot' : ''}`}
                                    >
                                        <span className="cal-slot-time">{formatHour(hour)}</span>
                                        {occupyingBookings.length > 0 ? (
                                            <div className="cal-slot-bookings-container">
                                                {occupyingBookings.map(booking => {
                                                    const isConflict = roomCounts[booking.room.id] > 1;
                                                    const isStart = parseHour(booking.startTime) === hour;

                                                    return (
                                                        <div
                                                            key={booking.id}
                                                            className={`cal-slot-booking ${isConflict ? 'conflict-booking' : ''}`}
                                                            style={{ background: STATUS_COLORS[booking.status] || '#8b0000' }}
                                                            onClick={() => setSelectedBooking(booking)}
                                                        >
                                                            {isConflict && <span className="conflict-alert">⚠️ CONFLICT</span>}
                                                            <span className="slot-room-name">
                                                                {isStart ? `${formatTimeString(booking.startTime)} - ${computeEndTime(booking.startTime, booking.durationHours)}` : '...'} · {booking.room.name}
                                                            </span>
                                                            <span className="slot-user-name">
                                                                {booking.user.bandName || `${booking.user.firstName} ${booking.user.lastName}`}
                                                            </span>
                                                            <span className="slot-duration">
                                                                {booking.durationHours > 1
                                                                    ? `(${isStart ? 'Start' : 'Cont.'} - ${booking.durationHours}h)`
                                                                    : `${booking.durationHours}h`}
                                                            </span>
                                                        </div>
                                                    );
                                                })}
                                            </div>
                                        ) : (
                                            <div className="cal-slot-free-label">Available</div>
                                        )}
                                    </div>
                                );
                            })}
                        </div>
                    )}
                </div>
            </div>

            {/* ── Booking Detail Popup ── */}
            {selectedBooking && (
                <div className="booking-detail-overlay" onClick={() => setSelectedBooking(null)}>
                    <div className="booking-detail-modal" onClick={e => e.stopPropagation()}>
                        <button className="detail-close-btn" onClick={() => setSelectedBooking(null)}>✕</button>
                        <div className="detail-status-badge" style={{ background: STATUS_COLORS[selectedBooking.status] }}>
                            {selectedBooking.status}
                        </div>
                        <h3 className="detail-room-name">{selectedBooking.room.name}</h3>
                        <div className="detail-grid">
                            <div className="detail-item">
                                <span className="detail-label">👤 Booked By</span>
                                <span className="detail-value">
                                    {selectedBooking.user.firstName} {selectedBooking.user.lastName}
                                </span>
                            </div>
                            {selectedBooking.user.bandName && (
                                <div className="detail-item">
                                    <span className="detail-label">🎸 Band</span>
                                    <span className="detail-value">{selectedBooking.user.bandName}</span>
                                </div>
                            )}
                            <div className="detail-item">
                                <span className="detail-label">📧 Email</span>
                                <span className="detail-value">{selectedBooking.user.email}</span>
                            </div>
                            <div className="detail-item">
                                <span className="detail-label">📅 Date</span>
                                <span className="detail-value">{selectedBooking.bookingDate}</span>
                            </div>
                            <div className="detail-item">
                                <span className="detail-label">⏰ Start Time</span>
                                <span className="detail-value">{formatTimeString(selectedBooking.startTime)}</span>
                            </div>
                            <div className="detail-item">
                                <span className="detail-label">⌛ Duration</span>
                                <span className="detail-value">{selectedBooking.durationHours} hour(s)</span>
                            </div>
                            <div className="detail-item">
                                <span className="detail-label">🏁 End Time</span>
                                <span className="detail-value">{computeEndTime(selectedBooking.startTime, selectedBooking.durationHours)}</span>
                            </div>
                            <div className="detail-item">
                                <span className="detail-label">💸 Room Rate</span>
                                <span className="detail-value">₱{selectedBooking.room.pricePerHour}/hr</span>
                            </div>
                        </div>
                        {isAdminView && selectedBooking.status === 'CONFIRMED' && (
                            <button
                                className="detail-cancel-btn"
                                onClick={() => handleCancelBooking(selectedBooking.id)}
                                disabled={cancelling}
                            >
                                {cancelling ? 'Cancelling...' : '🗑 Cancel This Booking'}
                            </button>
                        )}
                    </div>
                </div>
            )}
        </div>
    );
};

export default AdminCalendar;

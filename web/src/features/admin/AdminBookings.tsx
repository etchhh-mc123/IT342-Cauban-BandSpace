import React, { useEffect, useState, useCallback } from 'react';
import { fetchAllBookings, updateBookingStatus, BookingDetail } from './adminApi';
import './AdminBookings.css';

const formatDate = (dateStr: string) => {
    const d = new Date(dateStr);
    return d.toLocaleDateString('en-US', { weekday: 'short', year: 'numeric', month: 'short', day: 'numeric' });
};

const formatTime = (timeStr: string) => {
    const parts = timeStr.split(':');
    if (parts.length < 2) return timeStr;
    let h = parseInt(parts[0], 10);
    const m = parts[1];
    const suffix = h >= 12 ? 'PM' : 'AM';
    h = h > 12 ? h - 12 : h === 0 ? 12 : h;
    return `${h}:${m} ${suffix}`;
};

const computeEndTime = (timeStr: string, durationHours: number) => {
    const parts = timeStr.split(':');
    if (parts.length < 2) return timeStr;
    let h = parseInt(parts[0], 10) + durationHours;
    const m = parts[1];
    const suffix = h >= 12 && h < 24 ? 'PM' : 'AM';
    h = h % 24;
    h = h > 12 ? h - 12 : h === 0 ? 12 : h;
    return `${h}:${m} ${suffix}`;
};

const STATUS_LABELS: Record<string, { label: string; className: string }> = {
    PENDING:   { label: '🕐 Pending',   className: 'status-pending' },
    CONFIRMED: { label: '✅ Confirmed', className: 'status-confirmed' },
    DECLINED:  { label: '❌ Declined',  className: 'status-declined' },
    CANCELLED: { label: '🚫 Cancelled', className: 'status-cancelled' },
};

type FilterType = 'ALL' | 'PENDING' | 'CONFIRMED' | 'DECLINED' | 'CANCELLED';

const AdminBookings: React.FC = () => {
    const [bookings, setBookings] = useState<BookingDetail[]>([]);
    const [loading, setLoading] = useState(true);
    const [filter, setFilter] = useState<FilterType>('PENDING');
    const [selected, setSelected] = useState<BookingDetail | null>(null);
    const [actionLoading, setActionLoading] = useState(false);
    const [declineReason, setDeclineReason] = useState('');
    const [showDeclineInput, setShowDeclineInput] = useState(false);
    const [toast, setToast] = useState<{ message: string; type: 'success' | 'error' } | null>(null);

    const showToast = (message: string, type: 'success' | 'error') => {
        setToast({ message, type });
        setTimeout(() => setToast(null), 3500);
    };

    const loadBookings = useCallback(async () => {
        setLoading(true);
        try {
            const data = await fetchAllBookings();
            // Sort: PENDING first, then by date descending
            data.sort((a, b) => {
                if (a.status === 'PENDING' && b.status !== 'PENDING') return -1;
                if (b.status === 'PENDING' && a.status !== 'PENDING') return 1;
                return new Date(b.bookingDate).getTime() - new Date(a.bookingDate).getTime();
            });
            setBookings(data);
        } catch {
            showToast('Failed to load bookings.', 'error');
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => { loadBookings(); }, [loadBookings]);

    const filtered = filter === 'ALL' ? bookings : bookings.filter(b => b.status === filter);
    const pendingCount = bookings.filter(b => b.status === 'PENDING').length;

    const handleAction = async (status: 'CONFIRMED' | 'DECLINED') => {
        if (!selected) return;
        setActionLoading(true);
        try {
            const reason = status === 'DECLINED' ? declineReason : '';
            const updated = await updateBookingStatus(selected.id, status, reason);
            showToast(
                status === 'CONFIRMED'
                    ? `✅ Booking confirmed! Email sent to ${selected.user.email}`
                    : `❌ Booking declined. Email sent to ${selected.user.email}`,
                'success'
            );
            setDeclineReason('');
            setShowDeclineInput(false);
            setSelected(null);
            await loadBookings();
        } catch {
            showToast('Failed to update booking status.', 'error');
        } finally {
            setActionLoading(false);
        }
    };

    return (
        <div className="ab-container">
            {/* Toast */}
            {toast && (
                <div className={`ab-toast ${toast.type}`}>{toast.message}</div>
            )}

            {/* Left: Booking List */}
            <div className="ab-list-pane">
                <div className="ab-list-header">
                    <div>
                        <h2 className="ab-list-title">Booking Requests</h2>
                        <p className="ab-list-sub">{bookings.length} total · {pendingCount} pending review</p>
                    </div>
                </div>

                {/* Filter Tabs */}
                <div className="ab-filter-tabs">
                    {(['PENDING', 'CONFIRMED', 'DECLINED', 'CANCELLED', 'ALL'] as FilterType[]).map(f => (
                        <button
                            key={f}
                            className={`ab-filter-tab ${filter === f ? 'active' : ''}`}
                            onClick={() => { setFilter(f); setSelected(null); }}
                        >
                            {f === 'PENDING' && pendingCount > 0
                                ? <><span>{f}</span><span className="ab-badge">{pendingCount}</span></>
                                : f
                            }
                        </button>
                    ))}
                </div>

                {/* List */}
                <div className="ab-list">
                    {loading ? (
                        <div className="ab-empty">Loading bookings...</div>
                    ) : filtered.length === 0 ? (
                        <div className="ab-empty">No {filter === 'ALL' ? '' : filter.toLowerCase()} bookings.</div>
                    ) : (
                        filtered.map(b => (
                            <div
                                key={b.id}
                                className={`ab-list-item ${selected?.id === b.id ? 'active' : ''} ${b.status === 'PENDING' ? 'pending-item' : ''}`}
                                onClick={() => { setSelected(b); setShowDeclineInput(false); setDeclineReason(''); }}
                            >
                                <div className="ab-item-top">
                                    <span className="ab-item-room">{b.room.name}</span>
                                    <span className={`ab-status-pill ${STATUS_LABELS[b.status]?.className}`}>
                                        {STATUS_LABELS[b.status]?.label || b.status}
                                    </span>
                                </div>
                                <div className="ab-item-user">
                                    👤 {b.user.bandName || `${b.user.firstName} ${b.user.lastName}`}
                                </div>
                                <div className="ab-item-meta">
                                    📅 {formatDate(b.bookingDate)} · ⏰ {formatTime(b.startTime)} - {computeEndTime(b.startTime, b.durationHours)} · {b.durationHours}h
                                </div>
                            </div>
                        ))
                    )}
                </div>
            </div>

            {/* Right: Detail Panel */}
            <div className="ab-detail-pane">
                {!selected ? (
                    <div className="ab-detail-empty">
                        <div className="ab-detail-empty-icon">📬</div>
                        <p>Select a booking from the list to view details and take action.</p>
                    </div>
                ) : (
                    <div className="ab-detail">
                        {/* Status banner */}
                        <div className={`ab-detail-banner ${STATUS_LABELS[selected.status]?.className}`}>
                            {STATUS_LABELS[selected.status]?.label || selected.status}
                        </div>

                        <h3 className="ab-detail-room">{selected.room.name}</h3>

                        <div className="ab-detail-grid">
                            <div className="ab-detail-item">
                                <span className="ab-detail-label">👤 Booked By</span>
                                <span className="ab-detail-val">{selected.user.firstName} {selected.user.lastName}</span>
                            </div>
                            {selected.user.bandName && (
                                <div className="ab-detail-item">
                                    <span className="ab-detail-label">🎸 Band</span>
                                    <span className="ab-detail-val">{selected.user.bandName}</span>
                                </div>
                            )}
                            <div className="ab-detail-item">
                                <span className="ab-detail-label">📧 Email</span>
                                <span className="ab-detail-val">{selected.user.email}</span>
                            </div>
                            <div className="ab-detail-item">
                                <span className="ab-detail-label">📅 Date</span>
                                <span className="ab-detail-val">{formatDate(selected.bookingDate)}</span>
                            </div>
                            <div className="ab-detail-item">
                                <span className="ab-detail-label">⏰ Start Time</span>
                                <span className="ab-detail-val">{formatTime(selected.startTime)}</span>
                            </div>
                            <div className="ab-detail-item">
                                <span className="ab-detail-label">🏁 End Time</span>
                                <span className="ab-detail-val">{computeEndTime(selected.startTime, selected.durationHours)}</span>
                            </div>
                            <div className="ab-detail-item">
                                <span className="ab-detail-label">⌛ Duration</span>
                                <span className="ab-detail-val">{selected.durationHours} hour(s)</span>
                            </div>
                            <div className="ab-detail-item">
                                <span className="ab-detail-label">💸 Rate</span>
                                <span className="ab-detail-val">₱{selected.room.pricePerHour}/hr</span>
                            </div>
                            <div className="ab-detail-item">
                                <span className="ab-detail-label">💰 Total</span>
                                <span className="ab-detail-val ab-total">
                                    ₱{(selected.room.pricePerHour * selected.durationHours).toLocaleString()}
                                </span>
                            </div>
                        </div>

                        {/* Action buttons — only for PENDING */}
                        {selected.status === 'PENDING' && (
                            <div className="ab-actions">
                                <p className="ab-actions-label">Admin Decision</p>

                                {/* Decline reason input */}
                                {showDeclineInput && (
                                    <div className="ab-reason-block">
                                        <label>Reason for declining (optional)</label>
                                        <textarea
                                            className="ab-reason-input"
                                            placeholder="e.g. Studio unavailable due to maintenance..."
                                            value={declineReason}
                                            onChange={e => setDeclineReason(e.target.value)}
                                            rows={3}
                                        />
                                    </div>
                                )}

                                <div className="ab-action-btns">
                                    <button
                                        className="ab-btn-confirm"
                                        onClick={() => handleAction('CONFIRMED')}
                                        disabled={actionLoading}
                                    >
                                        {actionLoading ? 'Processing...' : '✅ Confirm Booking'}
                                    </button>

                                    {!showDeclineInput ? (
                                        <button
                                            className="ab-btn-decline-trigger"
                                            onClick={() => setShowDeclineInput(true)}
                                            disabled={actionLoading}
                                        >
                                            ❌ Decline
                                        </button>
                                    ) : (
                                        <div className="ab-decline-row">
                                            <button
                                                className="ab-btn-decline"
                                                onClick={() => handleAction('DECLINED')}
                                                disabled={actionLoading}
                                            >
                                                {actionLoading ? 'Processing...' : '❌ Confirm Decline'}
                                            </button>
                                            <button
                                                className="ab-btn-cancel-decline"
                                                onClick={() => { setShowDeclineInput(false); setDeclineReason(''); }}
                                                disabled={actionLoading}
                                            >
                                                Cancel
                                            </button>
                                        </div>
                                    )}
                                </div>

                                <p className="ab-notify-note">
                                    📧 The user will be notified by email of your decision.
                                </p>
                            </div>
                        )}

                        {selected.status !== 'PENDING' && (
                            <div className="ab-already-resolved">
                                This booking has already been {selected.status.toLowerCase()}.
                            </div>
                        )}
                    </div>
                )}
            </div>
        </div>
    );
};

export default AdminBookings;

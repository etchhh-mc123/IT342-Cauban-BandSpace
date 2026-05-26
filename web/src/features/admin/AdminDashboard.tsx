import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import AdminCalendar from './AdminCalendar';
import AdminRoomManager from './AdminRoomManager';
import AdminBookings from './AdminBookings';
import { fetchAllBookings, fetchAllRooms } from './adminApi';
import './AdminDashboard.css';

type ActiveTab = 'bookings' | 'calendar' | 'rooms';

const AdminDashboard: React.FC = () => {
    const navigate = useNavigate();
    const [activeTab, setActiveTab] = useState<ActiveTab>('bookings');
    const [admin, setAdmin] = useState<any>(null);
    const [stats, setStats] = useState({ totalRooms: 0, totalBookings: 0, activeBookings: 0, pendingBookings: 0 });
    const [loadingStats, setLoadingStats] = useState(true);
    const [pendingCount, setPendingCount] = useState(0);

    useEffect(() => {
        // Guard: check admin session
        const savedAdmin = localStorage.getItem('admin');
        if (!savedAdmin) {
            navigate('/admin/auth');
            return;
        }
        const parsed = JSON.parse(savedAdmin);
        if (parsed.role !== 'ROLE_ADMIN') {
            navigate('/admin/auth');
            return;
        }
        setAdmin(parsed);

        // Load dashboard stats
        const loadStats = async () => {
            try {
                const [bookings, rooms] = await Promise.all([fetchAllBookings(), fetchAllRooms()]);
                setStats({
                    totalRooms: rooms.length,
                    totalBookings: bookings.length,
                    activeBookings: bookings.filter(b => b.status === 'CONFIRMED').length,
                    pendingBookings: bookings.filter(b => b.status === 'PENDING').length,
                });
                setPendingCount(bookings.filter(b => b.status === 'PENDING').length);
            } catch (err) {
                console.error('Failed to load stats:', err);
            } finally {
                setLoadingStats(false);
            }
        };
        loadStats();
    }, [navigate]);

    const handleLogout = () => {
        localStorage.removeItem('admin');
        navigate('/admin/auth');
    };

    if (!admin) return null;

    return (
        <div className="admin-dashboard">
            {/* ── Sidebar ── */}
            <aside className="admin-sidebar">
                <div className="sidebar-brand">
                    <span className="sidebar-logo">🎛️</span>
                    <div>
                        <div className="sidebar-app-name">BandSpace</div>
                        <div className="sidebar-role-badge">Admin Panel</div>
                    </div>
                </div>

                <nav className="sidebar-nav">
                    <button
                        id="tab-bookings"
                        className={`sidebar-nav-item ${activeTab === 'bookings' ? 'active' : ''}`}
                        onClick={() => setActiveTab('bookings')}
                    >
                        <span className="nav-icon">📬</span>
                        <span>Bookings</span>
                        {pendingCount > 0 && (
                            <span className="sidebar-pending-badge">{pendingCount}</span>
                        )}
                    </button>
                    <button
                        id="tab-calendar"
                        className={`sidebar-nav-item ${activeTab === 'calendar' ? 'active' : ''}`}
                        onClick={() => setActiveTab('calendar')}
                    >
                        <span className="nav-icon">📅</span>
                        <span>Calendar</span>
                    </button>
                    <button
                        id="tab-rooms"
                        className={`sidebar-nav-item ${activeTab === 'rooms' ? 'active' : ''}`}
                        onClick={() => setActiveTab('rooms')}
                    >
                        <span className="nav-icon">🏠</span>
                        <span>Studio Management</span>
                    </button>
                </nav>

                <div className="sidebar-footer">
                    <div className="admin-profile-info">
                        <div className="admin-avatar">
                            {admin.firstName?.[0]}{admin.lastName?.[0]}
                        </div>
                        <div className="admin-name-block">
                            <div className="admin-full-name">{admin.firstName} {admin.lastName}</div>
                            <div className="admin-email">{admin.email}</div>
                        </div>
                    </div>
                    <button className="sidebar-logout-btn" onClick={handleLogout}>
                        ⏻ Logout
                    </button>
                    <a href="/studios" className="sidebar-musician-link">
                        ← Musician Portal
                    </a>
                </div>
            </aside>

            {/* ── Main Content ── */}
            <main className="admin-main">
                {/* Top Bar */}
                <header className="admin-topbar">
                    <div>
                        <h1 className="admin-page-title">
                            {activeTab === 'bookings' && '📬 Booking Requests'}
                            {activeTab === 'calendar' && '📅 Booking Calendar'}
                            {activeTab === 'rooms' && '🏠 Studio Management'}
                        </h1>
                        <p className="admin-page-subtitle">
                            {activeTab === 'bookings' && 'Review, confirm, or decline incoming booking requests.'}
                            {activeTab === 'calendar' && 'View, filter, and manage all reservations across every studio.'}
                            {activeTab === 'rooms' && 'Add, edit, and manage studio rooms in the system.'}
                        </p>
                    </div>
                </header>

                {/* Stat Cards */}
                <div className="admin-stats-row">
                    <div className="stat-card">
                        <div className="stat-icon">🏠</div>
                        <div className="stat-info">
                            <div className="stat-value">{loadingStats ? '...' : stats.totalRooms}</div>
                            <div className="stat-label">Total Studios</div>
                        </div>
                    </div>
                    <div className="stat-card">
                        <div className="stat-icon">📋</div>
                        <div className="stat-info">
                            <div className="stat-value">{loadingStats ? '...' : stats.totalBookings}</div>
                            <div className="stat-label">Total Bookings</div>
                        </div>
                    </div>
                    <div className="stat-card highlighted">
                        <div className="stat-icon">🕐</div>
                        <div className="stat-info">
                            <div className="stat-value">{loadingStats ? '...' : stats.pendingBookings}</div>
                            <div className="stat-label">Pending Review</div>
                        </div>
                    </div>
                    <div className="stat-card">
                        <div className="stat-icon">✅</div>
                        <div className="stat-info">
                            <div className="stat-value">{loadingStats ? '...' : stats.activeBookings}</div>
                            <div className="stat-label">Confirmed</div>
                        </div>
                    </div>
                    <div className="stat-card">
                        <div className="stat-icon">🚫</div>
                        <div className="stat-info">
                            <div className="stat-value">{loadingStats ? '...' : stats.totalBookings - stats.activeBookings}</div>
                            <div className="stat-label">Cancelled</div>
                        </div>
                    </div>
                </div>

                {/* Tab Content */}
                <div className="admin-content-panel">
                    {activeTab === 'bookings' && <AdminBookings />}
                    {activeTab === 'calendar' && <AdminCalendar isAdminView={true} />}
                    {activeTab === 'rooms' && <AdminRoomManager />}
                </div>
            </main>
        </div>
    );
};

export default AdminDashboard;

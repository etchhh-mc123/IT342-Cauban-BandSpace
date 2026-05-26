import React, { useEffect, useState } from 'react';
import { fetchRooms } from './roomApi';
import Navbar from '../../pages/components/Navbar'; 
import BookingModal from '../booking/BookingModal';
import './Studios.css';

const Studios: React.FC = () => {
    const [rooms, setRooms] = useState<any[]>([]);
    const [searchTerm, setSearchTerm] = useState('');
    const [selectedRoom, setSelectedRoom] = useState<any | null>(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const load = async () => {
            try {
                const data = await fetchRooms();
                setRooms(data);
            } catch (error) {
                console.error("Failed to load studios:", error);
            } finally {
                setLoading(false);
            }
        };
        load();
    }, []);

    // Filter logic for the search bar
    const filteredRooms = rooms.filter(room =>
        room.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
        room.equipmentList.toLowerCase().includes(searchTerm.toLowerCase())
    );

    return (
        <div className="studios-page">
            <Navbar /> 

            <div className="studios-content">
                <header className="studios-header">
                    <div className="header-text">
                        <h1 className="title-red">Rehearsal Studios</h1>
                        <p>Browse available rooms and check their equipment.</p>
                    </div>
                    
                    <div className="search-container">
                        <input 
                            type="text" 
                            placeholder="Search rooms..." 
                            value={searchTerm}
                            onChange={(e) => setSearchTerm(e.target.value)}
                            className="search-input"
                        />
                    </div>
                </header>

                <main className="studios-container">
                    {loading ? (
                        <div className="loading-state">Loading studio catalog...</div>
                    ) : (
                        <div className="studios-grid-v2">
                            {filteredRooms.map(room => (
                                <div key={room.id} className={`studio-card-v2 ${room.status === 'MAINTENANCE' ? 'on-maintenance' : ''}`}>
                                    <div className="card-image-placeholder">
                                        {room.imageUrl ? (
                                            <img
                                                src={`http://localhost:8081${room.imageUrl}`}
                                                alt={room.name}
                                                className="card-room-img"
                                            />
                                        ) : (
                                            <div className="img-placeholder-inner">🎸</div>
                                        )}
                                        {room.status === 'MAINTENANCE' && (
                                            <span className="badge-maintenance">MAINTENANCE</span>
                                        )}
                                    </div>

                                    <div className="card-body">
                                        <div className="card-title-row">
                                            <h3>{room.name}</h3>
                                            <span className="price-tag">₱{room.pricePerHour}/hr</span>
                                        </div>
                                        
                                        <p className="room-desc">{room.description}</p>

                                        <div className="room-specs">
                                            <p><strong>Capacity:</strong> {room.capacity} persons</p>
                                            <p><strong>Gear:</strong> {room.equipmentList}</p>
                                        </div>

                                        {room.status === 'MAINTENANCE' ? (
                                            <button className="btn-unavailable" disabled>Unavailable</button>
                                        ) : (
                                            <button 
                                                className="btn-view-book" 
                                                onClick={() => setSelectedRoom(room)}
                                            >
                                                View & Book
                                            </button>
                                        )}
                                    </div>
                                </div>
                            ))}
                        </div>
                    )}
                </main>
            </div>

            {selectedRoom && (
                <BookingModal 
                    room={selectedRoom} 
                    onClose={() => setSelectedRoom(null)} 
                />
            )}
        </div>
    );
};

export default Studios;
import React, { useEffect, useState, useMemo } from 'react';
import { fetchAllRooms, createRoom, updateRoom, deleteRoom, reorderRooms, uploadRoomImage, removeRoomImage, Room } from './adminApi';
import './AdminRoomManager.css';

const EMPTY_ROOM: Room = {
    name: '',
    description: '',
    equipmentList: '',
    capacity: 0,
    pricePerHour: 0,
    status: 'AVAILABLE',
};

const AdminRoomManager: React.FC = () => {
    const [rooms, setRooms] = useState<Room[]>([]);
    const [loading, setLoading] = useState(true);
    const [modalMode, setModalMode] = useState<'add' | 'edit' | null>(null);
    const [formData, setFormData] = useState<Room>(EMPTY_ROOM);
    const [saving, setSaving] = useState(false);
    const [deleteTarget, setDeleteTarget] = useState<Room | null>(null);
    const [deleting, setDeleting] = useState(false);
    const [imageFile, setImageFile] = useState<File | null>(null);
    const [imagePreview, setImagePreview] = useState<string | null>(null);
    const [removeExistingImage, setRemoveExistingImage] = useState(false);
    const [uploading, setUploading] = useState(false);
    
    type SortType = 'custom' | 'name' | 'date';
    const [sortBy, setSortBy] = useState<SortType>('custom');

    const loadRooms = async () => {
        setLoading(true);
        try {
            const data = await fetchAllRooms();
            setRooms(data);
        } catch (err) {
            console.error('Failed to load rooms:', err);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => { loadRooms(); }, []);

    const sortedRooms = useMemo(() => {
        const list = [...rooms];
        if (sortBy === 'name') {
            return list.sort((a, b) => a.name.localeCompare(b.name));
        } else if (sortBy === 'date') {
            return list.sort((a, b) => {
                const dateA = new Date(a.updatedAt || 0).getTime();
                const dateB = new Date(b.updatedAt || 0).getTime();
                return dateB - dateA; // Newest first
            });
        }
        // custom (displayOrder ASC)
        return list;
    }, [rooms, sortBy]);

    const moveRoom = async (index: number, direction: 'up' | 'down') => {
        if (sortBy !== 'custom') return;
        const newRooms = [...rooms];
        const targetIndex = direction === 'up' ? index - 1 : index + 1;
        
        if (targetIndex < 0 || targetIndex >= newRooms.length) return;

        // Swap
        const temp = newRooms[index];
        newRooms[index] = newRooms[targetIndex];
        newRooms[targetIndex] = temp;

        // Re-assign displayOrder based on array index
        const ordersToSave = newRooms.map((room, idx) => {
            room.displayOrder = idx; // local mutation for instant UI update
            return { id: room.id!, displayOrder: idx };
        });

        setRooms(newRooms); // Optimistic UI update

        try {
            await reorderRooms(ordersToSave);
        } catch (err) {
            console.error('Failed to reorder', err);
            alert('Failed to save custom order.');
            loadRooms(); // Revert
        }
    };

    const openAdd = () => {
        setFormData(EMPTY_ROOM);
        setModalMode('add');
        setRemoveExistingImage(false);
    };

    const openEdit = (room: Room) => {
        setFormData({ ...room });
        setModalMode('edit');
        setImageFile(null);
        setImagePreview(room.imageUrl ? `http://localhost:8081${room.imageUrl}` : null);
        setRemoveExistingImage(false);
    };

    const closeModal = () => {
        setModalMode(null);
        setFormData(EMPTY_ROOM);
        setImageFile(null);
        setImagePreview(null);
        setRemoveExistingImage(false);
    };

    const handleSave = async (e: React.FormEvent) => {
        e.preventDefault();
        setSaving(true);
        try {
            let savedRoom: Room;
            if (modalMode === 'add') {
                savedRoom = await createRoom(formData);
            } else if (modalMode === 'edit' && formData.id != null) {
                savedRoom = await updateRoom(formData.id, formData);
            } else return;

            // Handle image updates
            if (imageFile && savedRoom.id) {
                setUploading(true);
                try {
                    await uploadRoomImage(savedRoom.id, imageFile);
                } catch (imgErr) {
                    console.error('Image upload failed', imgErr);
                } finally {
                    setUploading(false);
                }
            } else if (removeExistingImage && savedRoom.id) {
                setUploading(true);
                try {
                    await removeRoomImage(savedRoom.id);
                } catch (imgErr) {
                    console.error('Image removal failed', imgErr);
                } finally {
                    setUploading(false);
                }
            }

            closeModal();
            await loadRooms();
        } catch (err: any) {
            alert('Save failed: ' + (err.response?.data || err.message));
        } finally {
            setSaving(false);
        }
    };

    const handleToggleMaintenance = async (room: Room) => {
        const newStatus = room.status === 'MAINTENANCE' ? 'AVAILABLE' : 'MAINTENANCE';
        try {
            await updateRoom(room.id!, { status: newStatus });
            await loadRooms();
        } catch (err) {
            alert('Failed to update room status.');
        }
    };

    const handleDelete = async () => {
        if (!deleteTarget?.id) return;
        setDeleting(true);
        try {
            await deleteRoom(deleteTarget.id);
            setDeleteTarget(null);
            await loadRooms();
        } catch (err) {
            alert('Delete failed. Room may have active bookings.');
        } finally {
            setDeleting(false);
        }
    };

    return (
        <div className="room-manager">
            <div className="rm-header">
                <div>
                    <h2 className="rm-title">Room Management</h2>
                    <p className="rm-subtitle">{rooms.length} studio{rooms.length !== 1 ? 's' : ''} in inventory</p>
                </div>
                
                <div className="rm-header-actions">
                    <div className="rm-sort-group">
                        <label>Sort By:</label>
                        <select value={sortBy} onChange={(e) => setSortBy(e.target.value as SortType)}>
                            <option value="custom">Custom Order</option>
                            <option value="name">Name (A-Z)</option>
                            <option value="date">Date Modified</option>
                        </select>
                    </div>
                    <button className="rm-add-btn" onClick={openAdd}>+ Add New Studio</button>
                </div>
            </div>

            {loading ? (
                <div className="rm-loading">Loading rooms...</div>
            ) : (
                <div className="rm-table-wrapper">
                    <table className="rm-table">
                        <thead>
                            <tr>
                                <th>Image</th>
                                <th>Studio</th>
                                <th>Capacity</th>
                                <th>Price/hr</th>
                                <th>Equipment</th>
                                <th>Status</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            {sortedRooms.map((room, index) => (
                                <tr key={room.id} className={room.status === 'MAINTENANCE' ? 'maintenance-row' : ''}>
                                    <td style={{ width: '60px', textAlign: 'center' }}>
                                        {room.imageUrl ? (
                                            <img
                                                src={`http://localhost:8081${room.imageUrl}`}
                                                alt={room.name}
                                                style={{ width: 48, height: 36, objectFit: 'cover', borderRadius: 6, display: 'block', margin: '0 auto' }}
                                            />
                                        ) : (
                                            <span style={{ fontSize: '24px', opacity: 0.3 }}>📷</span>
                                        )}
                                    </td>
                                    <td>
                                        <div className="rm-room-name">{room.name}</div>
                                        <div className="rm-room-desc">{room.description}</div>
                                    </td>
                                    <td className="td-center">{room.capacity} pax</td>
                                    <td className="td-center td-price">₱{room.pricePerHour}</td>
                                    <td>
                                        <div className="rm-gear-list">{room.equipmentList || '—'}</div>
                                    </td>
                                    <td className="td-center">
                                        <span className={`rm-status-badge ${room.status === 'MAINTENANCE' ? 'maintenance' : 'available'}`}>
                                            {room.status}
                                        </span>
                                    </td>
                                    <td>
                                        <div className="rm-action-btns">
                                            {sortBy === 'custom' && (
                                                <div className="rm-order-btns">
                                                    <button 
                                                        className="rm-btn rm-btn-order" 
                                                        onClick={() => moveRoom(index, 'up')}
                                                        disabled={index === 0}
                                                        title="Move Up"
                                                    >⬆️</button>
                                                    <button 
                                                        className="rm-btn rm-btn-order" 
                                                        onClick={() => moveRoom(index, 'down')}
                                                        disabled={index === sortedRooms.length - 1}
                                                        title="Move Down"
                                                    >⬇️</button>
                                                </div>
                                            )}
                                            <div className="rm-edit-btns">
                                                <button
                                                    className="rm-btn rm-btn-edit"
                                                    onClick={() => openEdit(room)}
                                                    title="Edit Room"
                                                >
                                                    ✏️
                                                </button>
                                                <button
                                                    className={`rm-btn ${room.status === 'MAINTENANCE' ? 'rm-btn-restore' : 'rm-btn-maintenance'}`}
                                                    onClick={() => handleToggleMaintenance(room)}
                                                    title={room.status === 'MAINTENANCE' ? 'Set Available' : 'Set Maintenance'}
                                                >
                                                    {room.status === 'MAINTENANCE' ? '✅' : '🔧'}
                                                </button>
                                                <button
                                                    className="rm-btn rm-btn-delete"
                                                    onClick={() => setDeleteTarget(room)}
                                                    title="Delete Room"
                                                >
                                                    🗑
                                                </button>
                                            </div>
                                        </div>
                                    </td>
                                </tr>
                            ))}
                            {rooms.length === 0 && (
                                <tr>
                                    <td colSpan={6} className="rm-empty">No studios found. Add your first studio above.</td>
                                </tr>
                            )}
                        </tbody>
                    </table>
                </div>
            )}

            {/* ── Add / Edit Modal ── */}
            {modalMode && (
                <div className="rm-modal-overlay" onClick={closeModal}>
                    <div className="rm-modal" onClick={e => e.stopPropagation()}>
                        <button className="rm-modal-close" onClick={closeModal}>✕</button>
                        <h2 className="rm-modal-title">
                            {modalMode === 'add' ? '➕ Add New Studio' : `✏️ Edit: ${formData.name}`}
                        </h2>
                        <form onSubmit={handleSave} className="rm-form">
                            <div className="rm-form-grid">
                                <div className="rm-field">
                                    <label>Studio Name *</label>
                                    <input
                                        id="rm-name"
                                        type="text"
                                        required
                                        placeholder="e.g. Studio A"
                                        value={formData.name}
                                        onChange={e => setFormData({ ...formData, name: e.target.value })}
                                    />
                                </div>
                                <div className="rm-field">
                                    <label>Status</label>
                                    <select
                                        id="rm-status"
                                        value={formData.status}
                                        onChange={e => setFormData({ ...formData, status: e.target.value })}
                                    >
                                        <option value="AVAILABLE">AVAILABLE</option>
                                        <option value="MAINTENANCE">MAINTENANCE</option>
                                    </select>
                                </div>
                                <div className="rm-field full-width">
                                    <label>Description</label>
                                    <textarea
                                        id="rm-description"
                                        placeholder="Describe the room's acoustics, atmosphere, rules..."
                                        value={formData.description}
                                        onChange={e => setFormData({ ...formData, description: e.target.value })}
                                        rows={3}
                                    />
                                </div>
                                <div className="rm-field full-width">
                                    <label>Equipment List</label>
                                    <input
                                        id="rm-equipment"
                                        type="text"
                                        placeholder="e.g. Drum kit, Marshall amp, PA system, Condenser mic"
                                        value={formData.equipmentList}
                                        onChange={e => setFormData({ ...formData, equipmentList: e.target.value })}
                                    />
                                </div>
                                <div className="rm-field">
                                    <label>Capacity (persons) *</label>
                                    <input
                                        id="rm-capacity"
                                        type="number"
                                        required
                                        min="1"
                                        placeholder="e.g. 6"
                                        value={formData.capacity || ''}
                                        onChange={e => setFormData({ ...formData, capacity: parseInt(e.target.value) || 0 })}
                                    />
                                </div>
                                <div className="rm-field">
                                    <label>Price Per Hour (₱) *</label>
                                    <input
                                        id="rm-price"
                                        type="number"
                                        required
                                        min="1"
                                        step="0.01"
                                        placeholder="e.g. 350"
                                        value={formData.pricePerHour || ''}
                                        onChange={e => setFormData({ ...formData, pricePerHour: parseFloat(e.target.value) || 0 })}
                                    />
                                </div>
                                <div className="rm-field full-width">
                                    <label>Room Photo</label>
                                    <div className="rm-image-upload-area">
                                        {imagePreview ? (
                                            <img
                                                src={imagePreview}
                                                alt="Preview"
                                                className="rm-image-preview"
                                            />
                                        ) : (
                                            <div className="rm-image-placeholder">
                                                <span>📷</span>
                                                <p>No photo uploaded yet</p>
                                            </div>
                                        )}
                                        <div style={{ display: 'flex', gap: '8px', justifyContent: 'center', marginTop: '12px' }}>
                                            <label className="rm-upload-btn" htmlFor="rm-image-input">
                                                {imagePreview ? '🔄 Change Photo' : '📤 Upload Photo'}
                                            </label>
                                            {imagePreview && (
                                                <button
                                                    type="button"
                                                    className="rm-upload-btn"
                                                    style={{ backgroundColor: '#4a1111', color: '#ffaaaa' }}
                                                    onClick={() => {
                                                        setImageFile(null);
                                                        setImagePreview(null);
                                                        setRemoveExistingImage(true);
                                                    }}
                                                >
                                                    🗑️ Remove Photo
                                                </button>
                                            )}
                                        </div>
                                        <input
                                            id="rm-image-input"
                                            type="file"
                                            accept="image/*"
                                            style={{ display: 'none' }}
                                            onChange={(e) => {
                                                const f = e.target.files?.[0];
                                                if (f) {
                                                    setImageFile(f);
                                                    setImagePreview(URL.createObjectURL(f));
                                                    setRemoveExistingImage(false);
                                                }
                                            }}
                                        />
                                    </div>
                                </div>
                            </div>
                            <div className="rm-form-actions">
                                <button type="button" className="rm-cancel-btn" onClick={closeModal}>Cancel</button>
                                <button type="submit" className="rm-save-btn" disabled={saving || uploading}>
                                    {saving ? 'Saving...' : uploading ? 'Uploading image...' : modalMode === 'add' ? 'Add Studio' : 'Save Changes'}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}

            {/* ── Delete Confirmation ── */}
            {deleteTarget && (
                <div className="rm-modal-overlay" onClick={() => setDeleteTarget(null)}>
                    <div className="rm-delete-modal" onClick={e => e.stopPropagation()}>
                        <div className="delete-icon">⚠️</div>
                        <h3>Delete "{deleteTarget.name}"?</h3>
                        <p>This action is permanent and cannot be undone. All room data will be removed.</p>
                        <div className="delete-actions">
                            <button className="rm-cancel-btn" onClick={() => setDeleteTarget(null)}>Keep Room</button>
                            <button className="rm-delete-confirm-btn" onClick={handleDelete} disabled={deleting}>
                                {deleting ? 'Deleting...' : 'Yes, Delete Room'}
                            </button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default AdminRoomManager;

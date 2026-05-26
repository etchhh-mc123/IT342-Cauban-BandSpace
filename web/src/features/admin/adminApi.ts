import api from '../../api/axios';

// ─── Types ───────────────────────────────────────────────────────────────────

export interface Room {
    id?: number;
    name: string;
    description: string;
    equipmentList: string;
    capacity: number;
    pricePerHour: number;
    status?: string;
    updatedAt?: string;
    displayOrder?: number;
    imageUrl?: string;
}

export interface BookingDetail {
    id: number;
    bookingDate: string;
    startTime: string;
    durationHours: number;
    status: string;
    user: {
        id: number;
        firstName: string;
        lastName: string;
        bandName?: string;
        email: string;
    };
    room: {
        id: number;
        name: string;
        pricePerHour: number;
    };
}

// ─── Booking API calls ────────────────────────────────────────────────────────

// Admin: Fetch every booking across all rooms (master calendar)
export const fetchAllBookings = async (): Promise<BookingDetail[]> => {
    const res = await api.get('/bookings/all');
    return res.data;
};

// Calendar: Fetch bookings for a specific room (conflict view for musicians too)
export const fetchBookingsByRoom = async (roomId: number): Promise<BookingDetail[]> => {
    const res = await api.get(`/bookings/room/${roomId}`);
    return res.data;
};

// Admin: Cancel a booking by ID (sets status to CANCELLED)
export const cancelBookingById = async (id: number): Promise<void> => {
    await api.delete(`/bookings/${id}`);
};

// ─── Room Admin API calls ─────────────────────────────────────────────────────

// Admin: Fetch all rooms
export const fetchAllRooms = async (): Promise<Room[]> => {
    const res = await api.get('/rooms');
    return res.data;
};

// Admin: Create a new room
export const createRoom = async (room: Room): Promise<Room> => {
    const res = await api.post('/rooms', room);
    return res.data;
};

// Admin: Update a room (edit details or toggle MAINTENANCE)
export const updateRoom = async (id: number, room: Partial<Room>): Promise<Room> => {
    const res = await api.put(`/rooms/${id}`, room);
    return res.data;
};

// Admin: Delete a room permanently
export const deleteRoom = async (id: number): Promise<void> => {
    await api.delete(`/rooms/${id}`);
};

// Admin: Reorder rooms
export const reorderRooms = async (orders: { id: number; displayOrder: number }[]): Promise<void> => {
    await api.put('/rooms/reorder', orders);
};

// Admin: Upload a room image
export const uploadRoomImage = async (id: number, file: File): Promise<Room> => {
    const formData = new FormData();
    formData.append('file', file);
    const res = await api.post(`/rooms/${id}/image`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
    });
    return res.data;
};

// Admin: Remove a room image
export const removeRoomImage = async (id: number): Promise<Room> => {
    const res = await api.delete(`/rooms/${id}/image`);
    return res.data;
};

// Admin: Confirm or Decline a booking
export const updateBookingStatus = async (
    id: number,
    status: 'CONFIRMED' | 'DECLINED',
    reason?: string
): Promise<BookingDetail> => {
    const res = await api.patch(`/bookings/${id}/status`, { status, reason: reason || '' });
    return res.data;
};

import api from '../../api/axios';

export interface BookingRequest {
    user: { id: number };
    room: { id: number };
    bookingDate: string;
    startTime: string;
    durationHours: number;
}

export const createBooking = async (bookingData: BookingRequest) => {
    try {
        const response = await api.post('/bookings', bookingData);
        return response.data;
    } catch (error: any) {
        if (error.response && error.response.status === 409) {
            throw new Error("This slot is already taken!");
        }
        throw new Error(error.response?.data || "Failed to create booking. Please try again.");
    }
};
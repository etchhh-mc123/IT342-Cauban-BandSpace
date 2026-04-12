import api from './axios';

export interface BookingRequest {
    user: { id: number };
    room: { id: number };
    bookingDate: string;
    startTime: string;
    durationHours: number;
}

export const createBooking = async (bookingData: BookingRequest) => {
    try {
        // Correct path: /bookings (baseURL handles the /api prefix)
        const response = await api.post('/bookings', bookingData);
        return response.data;
    } catch (error: any) {
        // Captures the 409 Conflict error from your BookingController
        if (error.response && error.response.status === 409) {
            throw new Error("This slot is already taken!");
        }
        throw new Error(error.response?.data || "Failed to create booking. Please try again.");
    }
};
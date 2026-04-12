import api from './axios'; // Import your centralized instance

export const fetchRooms = async () => {
    try {
        const response = await api.get('/rooms'); // Much cleaner!
        return response.data;
    } catch (error) {
        console.error("Error fetching studios:", error);
        throw error;
    }
};
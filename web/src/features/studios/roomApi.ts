import api from '../../api/axios';

export const fetchRooms = async () => {
    try {
        const response = await api.get('/rooms');
        return response.data;
    } catch (error) {
        console.error("Error fetching studios:", error);
        throw error;
    }
};
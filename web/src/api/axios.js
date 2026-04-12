import axios from 'axios';

const api = axios.create({
    baseURL: 'http://localhost:8080/api', // Changed to the root API
});

export default api;
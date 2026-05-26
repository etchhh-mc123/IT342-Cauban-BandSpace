import axios from 'axios';

const api = axios.create({
    // UPDATED sa 8080 - 8081
    baseURL: 'http://localhost:8081/api',
});

export default api;
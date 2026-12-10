
import axios from 'axios';

// All frontend requests go through the API Gateway.
const api = axios.create({
    baseURL: '/api',
    headers: {
        'Content-Type': 'application/json',
    },
});

// Add the login token automatically when it exists.
api.interceptors.request.use((config) => {
    const token = localStorage.getItem('accessToken');

    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
});

// Return a readable error message.
export function getErrorMessage(error, fallback = 'Something went wrong.') {
    const data = error.response?.data;

    if (typeof data === 'string' && data.trim()) {
        return data;
    }

    if (data?.message) {
        return data.message;
    }

    return fallback;
}

export default api;

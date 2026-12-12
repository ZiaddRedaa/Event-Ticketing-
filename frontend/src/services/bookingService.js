

const API_URL = '/api';

function getAccessToken() {
    return (
        localStorage.getItem('accessToken') ||
        localStorage.getItem('token') ||
        sessionStorage.getItem('accessToken') ||
        sessionStorage.getItem('token')
    );
}

async function sendRequest(url, options = {}) {
    const token = getAccessToken();

    const response = await fetch(`${API_URL}${url}`, {
        ...options,
        headers: {
            ...(options.body ? { 'Content-Type': 'application/json' } : {}),
            ...(token ? { Authorization: `Bearer ${token}` } : {}),
            ...options.headers,
        },
    });

    const text = await response.text();
    let data = null;

    try {
        data = text ? JSON.parse(text) : null;
    } catch {
        data = text;
    }

    if (!response.ok) {
        const error = new Error(
            typeof data === 'string'
                ? data
                : data?.message || `Request failed (${response.status})`
        );

        error.status = response.status;
        throw error;
    }

    return data;
}

export async function getMyBookings(page = 0, size = 9) {
    return sendRequest(`/bookings?page=${page}&size=${size}`);
}

export function getEventBookings(eventId, page, signal) {
    return sendRequest(`/bookings/events/${eventId}?page=${page}`, { signal });
}


export async function cancelBooking(bookingId) {
    return sendRequest(`/bookings/${bookingId}/cancel`, {
        method: 'POST',
    });
}

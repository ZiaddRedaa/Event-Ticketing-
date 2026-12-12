
const API_URL = '/api';

export function getAccessToken() {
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

    const responseText = await response.text();

    let data = null;

    if (responseText) {
        try {
            data = JSON.parse(responseText);
        } catch {
            data = responseText;
        }
    }

    if (!response.ok) {
        const error = new Error(
            typeof data === 'string'
                ? data
                : data?.detail || data?.message || `Request failed (${response.status})`
        );

        error.status = response.status;
        error.type = data?.type;
        throw error;
    }

    return data;
}

export function getEventById(eventId) {
    return sendRequest(`/events/${eventId}`);
}

export function getEventTicketTypes(eventId) {
    return sendRequest(`/tickets/events/${eventId}/types`);
}

export function getEventBookingStatus(eventId) {
    return sendRequest(`/bookings/events/${eventId}/status`);
}

export function createBooking(eventId, ticketTypeId) {
    return sendRequest('/bookings', {
        method: 'POST',
        body: JSON.stringify({
            eventId: Number(eventId),
            ticketTypeId: Number(ticketTypeId),
            quantity: 1,
        }),
    });
}

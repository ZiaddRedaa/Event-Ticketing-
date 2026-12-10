
const API_URL = '/api';

async function sendRequest(url, options = {}) {
    const response = await fetch(`${API_URL}${url}`, {
        ...options,
        headers: {
            ...(options.body ? { 'Content-Type': 'application/json' } : {}),
            ...options.headers,
        },
    });

    const text = await response.text();

    let data = text;

    try {
        data = text ? JSON.parse(text) : null;
    } catch {

    }

    if (!response.ok) {
        const message =
            typeof data === 'string'
                ? data
                : data?.message || data?.error || 'Something went wrong.';

        throw new Error(message);
    }

    return data;
}

// Create a customer account
export function registerClient(userData) {
    return sendRequest('/auth/register/client', {
        method: 'POST',
        body: JSON.stringify(userData),
    });
}

// Login and get the current user
export async function loginUser(email, password) {
    const session = await sendRequest('/auth/login', {
        method: 'POST',
        body: JSON.stringify({ email, password }),
    });

    if (!session?.accessToken) {
        throw new Error('The server did not return an access token.');
    }

    const user = await sendRequest('/users/me', {
        headers: {
            Authorization: `Bearer ${session.accessToken}`,
        },
    });

    localStorage.setItem('accessToken', session.accessToken);
    localStorage.setItem('user', JSON.stringify(user));

    if (session.expiresIn) {
        const expiresAt = Date.now() + session.expiresIn * 1000;
        localStorage.setItem('expiresAt', String(expiresAt));
    }

    return user;
}



export function getCurrentUser() {
    const user = localStorage.getItem('user');

    if (!user) {
        return null;
    }

    try {
        return JSON.parse(user);
    } catch {
        return null;
    }
}




export function logoutUser() {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('user');
    localStorage.removeItem('expiresAt');
}


import api from '../api/axiosClient.js';

export async function getPendingEvents(page = 0, size = 20) {
    const response = await api.get('/admin/events', {
        params: { page, size },
    });

    return response.data;
}

export async function approveEvent(id) {
    const response = await api.patch(`/admin/events/${id}/approve`);
    return response.data;
}

export async function rejectEvent(id, reason) {
    const response = await api.patch(`/admin/events/${id}/reject`, { reason });
    return response.data;
}

export async function getAdminUsers({ role, status, page = 0, size = 20 } = {}) {
    const response = await api.get('/admin/users', {
        params: {
            role: role || undefined,
            status: status || undefined,
            page,
            size,
        },
    });

    return response.data;
}

export async function approveOrganizer(id) {
    const response = await api.patch(`/admin/organizers/${id}/approve`);
    return response.data;
}

export async function updateUserRole(id, role) {
    const response = await api.patch(`/admin/users/${id}/role`, { role });
    return response.data;
}

export async function updateUserStatus(id, status) {
    const response = await api.patch(`/admin/users/${id}/status`, { status });
    return response.data;
}

export async function createAdmin(user) {
    const response = await api.post('/admin/users', user);
    return response.data;
}

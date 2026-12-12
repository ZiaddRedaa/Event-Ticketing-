


import api from '../api/axiosClient.js';



export async function getCategories() {
    const response = await api.get('/categories');
    return response.data;
}



export async function getEvents(title, categoryId, date, page) {
    const response = await api.get('/events', {
        params: {
            title: title || undefined,
            categoryId: categoryId || undefined,
            date: date || undefined,
            page: page,
            size: 9,
        },
    });

    return response.data;
}


// Organizer: one page of the events owned by the signed-in organizer.
export async function getMyEvents(page = 0, size = 100) {
    const response = await api.get('/organizer/events', {
        params: { page, size },
    });

    return response.data;
}

// Organizer: every owned event (the API allows at most 100 per page).
export async function getAllMyEvents() {
    const first = await getMyEvents(0, 100);

    let items = first.content || [];

    for (let page = 1; page < (first.totalPages || 0); page++) {
        const next = await getMyEvents(page, 100);
        items = items.concat(next.content || []);
    }

    return items;
}

export async function getMyEvent(id, signal) {
    const response = await api.get(`/organizer/events/${id}`, { signal });
    return response.data;
}

export async function getMyEventImage(id, signal) {
    const response = await api.get(`/organizer/events/${id}/image`, { responseType: 'blob', signal });
    return response.data;
}

export async function saveMyEvent(id, event, image) {
    const body = new FormData();
    body.append('event', new Blob([JSON.stringify(event)], { type: 'application/json' }));
    if (image) body.append('image', image);

    const options = { headers: { 'Content-Type': undefined } };
    const response = id
        ? await api.put(`/organizer/events/${id}`, body, options)
        : await api.post('/organizer/events', body, options);
    return response.data;
}

export async function createEventTicketType(id, ticket) {
    const response = await api.post(`/tickets/events/${id}/types`, ticket);
    return response.data;
}

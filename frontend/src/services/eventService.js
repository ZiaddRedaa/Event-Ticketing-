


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

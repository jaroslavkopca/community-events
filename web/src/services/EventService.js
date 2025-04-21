import api from '@/auth/api.js'

export const createEvent = (payload) =>
    api.post('/api/core/events', payload)

export const getOrganizerEvent = () =>
    api.get('/api/core/events/organizer')

export const updateEvent = (id, data) =>
    api.patch(`/api/core/events/${id}`, data)

export const deleteEvent = (id) =>
    api.delete(`/api/core/events/${id}`)

import api from '@/auth/api.js'

export const createEvent = (payload) =>
    api.post('/core/events', payload)

export const getOrganizerEvent = () =>
    api.get('/core/events/organizer')

export const updateEvent = (id, data) =>
    api.patch(`/core/events/${id}`, data)

export const deleteEvent = (id) =>
    api.delete(`/core/events/${id}`)

export const inviteUser = (receiverId) =>
    api.post('/core/request/invite', { receiverId })

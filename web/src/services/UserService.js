import api from '@/auth/api.js'

export const inviteUser = (receiverId) =>
    api.post('/api/core/request/invite', { receiverId })

export const updateStatus = (status) =>
    api.patch('/api/core/users/status', status)

export const registerUser = (form) =>
    api.post('/api/core/auth/register', form)

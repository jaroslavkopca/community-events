import api from '@/auth/api.js'

export const fetchUserById = (id) => {
    return api.get(`/api/core/users/${id}`)
}
export const inviteUser = (receiverId) =>
    api.post(`/api/core/requests/invite/${receiverId}`)

export const updateStatus = (status) =>
    api.patch('/api/core/users/status', status)

export const registerUser = (form) =>
    api.post('/auth-server/custom/register', form)

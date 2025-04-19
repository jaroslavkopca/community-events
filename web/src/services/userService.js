import api from '@/auth/api.js'

export const inviteUser = (receiverId) =>
    api.post('/core/request/invite', { receiverId })

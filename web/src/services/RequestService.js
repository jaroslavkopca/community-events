import api from '@/auth/api.js'

export const cancelRequest = (id) => {
    api.post(`/api/core/requests/${id}/cancel`)
}

export const acceptRequest = (id) => {
    api.post(`/api/core/requests/${id}/accept`)
}

export const declineRequest = (id) => {
    api.post(`/api/core/requests/${id}/decline`)
}

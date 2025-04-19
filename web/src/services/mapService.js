import api from '@/auth/api.js'

export const getNearbyEvents = (lat, lng, radiusKm = 2) =>
    api.get(`/map/nearby-events?lat=${lat}&lng=${lng}&radiusKm=${radiusKm}`)

export const getNearbyUsers = (lat, lng, radiusKm = 2) =>
    api.get(`/map/nearby-users?lat=${lat}&lng=${lng}&radiusKm=${radiusKm}`)

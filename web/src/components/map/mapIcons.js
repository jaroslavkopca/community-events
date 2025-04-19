import L from 'leaflet'

export function getEventIcon(category) {
    const iconMap = {
        PARTY: '🎉',
        HOBBY: '🎨',
        SPORTS: '🏀',
        SOCIAL: '🧑‍🤝‍🧑',
    }

    return L.divIcon({
        className: 'event-marker-icon',
        html: `<div class="event-icon">${iconMap[category] || '📍'}</div>`,
        iconSize: [28, 28],
        iconAnchor: [14, 14],
    })
}

export function getUserAvatarIcon(avatarUrl) {
    const fallback = '/default-avatar.png' // ← your placeholder image
    const src = avatarUrl || fallback

    return L.divIcon({
        className: 'user-avatar-icon',
        html: `<img src="${src}" alt="avatar" class="avatar" />`,
        iconSize: [32, 32],
        iconAnchor: [16, 16],
    })
}

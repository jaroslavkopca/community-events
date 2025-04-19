import L from 'leaflet'

export function getEventIcon(category) {
    const iconMap = {
        PARTY: '🎉',
        HOBBY: '🎨',
        SPORTS: '🏀',
        SOCIAL: '🧑‍🤝‍🧑',
    }

    const iconEl = document.createElement('div')
    iconEl.className = 'event-icon'
    iconEl.innerText = iconMap[category] || '📍'

    return L.divIcon({
        className: 'event-marker-icon',
        html: iconEl.outerHTML,
        iconSize: [28, 28],
        iconAnchor: [14, 14],
    })
}


export function getUserAvatarIcon(avatarUrl) {
    const fallback = '/default-avatar.png'
    const src = avatarUrl || fallback

    return L.divIcon({
        className: 'user-avatar-icon-wrapper',
        html: `<img src="${src}" alt="avatar" class="user-avatar-image" />`,
        iconSize: [32, 32],
        iconAnchor: [16, 16]
    })
}

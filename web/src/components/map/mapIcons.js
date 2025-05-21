import L from 'leaflet'
import defaultAvatar from '@/assets/default-avatar.png'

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


export function getUserAvatarIcon(avatarUrl, isPublic = false) {
    const src = avatarUrl || defaultAvatar

    const wrapper = document.createElement('div')
    wrapper.style.position = 'relative'
    wrapper.style.display = 'inline-block'

    const img = document.createElement('img')
    img.src = src
    img.alt = 'avatar'
    img.style.width = '48px'
    img.style.height = '48px'
    img.style.borderRadius = '50%'
    img.style.border = '2px solid #ffc107'
    img.style.objectFit = 'cover'

    wrapper.appendChild(img)

    if (isPublic) {
        const statusDot = document.createElement('div')
        statusDot.style.position = 'absolute'
        statusDot.style.bottom = '2px'
        statusDot.style.right = '2px'
        statusDot.style.width = '12px'
        statusDot.style.height = '12px'
        statusDot.style.borderRadius = '50%'
        statusDot.style.background = '#4caf50'
        statusDot.style.border = '2px solid white'
        wrapper.appendChild(statusDot)
    }

    return L.divIcon({
        className: '',
        html: wrapper.outerHTML,
        iconSize: [28, 28],
        iconAnchor: [14, 14]
    })
}

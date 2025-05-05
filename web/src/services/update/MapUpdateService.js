import SseService from '@/services/SseService.js'
import {useAuthStore} from '@/auth/auth.js'
import {jwtDecode} from 'jwt-decode'

class MapUpdateService {
    constructor() {
        this.topics = ['map/events', 'map/users']
    }

    start({ onEventUpdate, onUserUpdate }) {
        SseService.subscribe('sse/map', 'map/events', (res) => {
            if (res.visible) onEventUpdate(res.event)
            else onEventUpdate({ ...res.event, remove: true })
        })

        SseService.subscribe('sse/map', 'map/users', (res) => {
            if (res.visible) onUserUpdate(res.user)
            else onUserUpdate({ ...res.user, remove: true })
        })
    }

    stop() {
        this.topics.forEach(topic => {
            SseService.unsubscribeByPrefix('map')
        })
    }
}

export default new MapUpdateService()

function setupSseListeners() {
    MapUpdateService.start({
        onEventUpdate: (event) => {
            if (event.remove) {
                removeEvent(event.id)
            } else {
                addOrUpdateEvent(event)
            }
        },
        onUserUpdate: (user) => {
            if (user.remove) {
                removeUser(user.id)
            } else {
                addOrUpdateUser(user)
            }
        }
    })
}

class TokenUpdateService {
    start() {
        const auth = useAuthStore()
        const token = auth.token
        if (!token) return

        const userId = this.getUserId(token)
        if (!userId) return

        SseService.subscribe('sse/user', `user/token/${userId}`, (payload) => {
            const newToken = payload.token
            if (!newToken) return

            try {
                auth.setNewToken(newToken)
            } catch (e) {
                console.error('Failed to process new token:', e)
            }
        })
    }

    getUserId(token) {
        try {
            return jwtDecode(token)?.userId
        } catch {
            return null
        }
    }
}

export default new TokenUpdateService()

import SseService from '@/services/SseService.js'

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

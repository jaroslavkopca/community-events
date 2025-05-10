import SseService from '@/services/update/SseService.js'
import {useUserStore} from '@/store/userStore.js'
import {useEventStore} from '@/store/eventStore.js'

class MapUpdateService {
    async start() {
        const userStore = useUserStore()
        const eventStore = useEventStore()

        await Promise.all([
            SseService.subscribe('sse/map', 'map/users', ({ user, visible }) => {
                user.visible = visible
                userStore.updatePartial(user.id, user)
            }),
            SseService.subscribe('sse/map', 'map/events',  ({ event, visible }) => {
                event.visible = visible
                eventStore.updatePartial(event.id, event)
            })
        ])
    }

    stop() {
        SseService.unsubscribeByPrefix('map')
    }
}

export default new MapUpdateService()

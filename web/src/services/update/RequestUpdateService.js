import SseService from "@/services/update/SseService.js";
import {useRequestStore} from "@/store/requestStore.js";
import {useAuthStore} from "@/auth/auth.js";

class RequestUpdateService {
    async start() {
        const auth = useAuthStore()
        const requestStore = useRequestStore()

        try {
            SseService.subscribe('sse/request', `request/update/${auth.userId}`, (payload) => {
                const request = payload.request
                requestStore.updatePartial(request.id, request)
            })
        } catch (e) {
            console.error('Failed to subscribe to request updates:', e)
        }
    }

    stop() {
        SseService.unsubscribeByPrefix('request')
    }
}

export default new RequestUpdateService()

import SseService from '@/services/update/SseService.js'
import {useAuthStore} from '@/auth/auth.js'
import {jwtDecode} from 'jwt-decode'

class TokenUpdateService {
    async start() {
        const auth = useAuthStore()
        try {
            await SseService.subscribe('sse/user', `user/token/${auth.userId}`, (payload) => {
                const newToken = payload.token
                if (!newToken) return

                try {
                    auth.setNewToken(newToken)
                } catch (e) {
                    console.error('Failed to process new token:', e)
                }
            })
        } catch (e) {
            console.error('Failed to subscribe to token updates:', e)
        }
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

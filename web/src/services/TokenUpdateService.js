import SseService from '@/services/SseService.js'
import {useAuthStore} from '@/auth/auth.js'
import {jwtDecode} from 'jwt-decode'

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

            console.log('🔐 Received new access token via SSE')

            try {
                const decoded = jwtDecode(newToken)
                auth.token = newToken
                localStorage.setItem('token', newToken)
                auth.role = decoded.roles?.[0] || null
                localStorage.setItem('role', auth.role)
            } catch (e) {
                console.error('❌ Failed to process new token:', e)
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

import SseService from '@/services/SseService.js'
import {useAuthStore} from '@/auth/auth.js'
import {jwtDecode} from 'jwt-decode'

class UserUpdateService {
    start() {
        const auth = useAuthStore()
        const token = auth.token
        if (!token) return

        const userId = this.getUserId(token)

        SseService.subscribe('sse/user',`user/status/${userId}`, (userUpdate) => {
            if (userUpdate.id === userId) {
                console.log('🔄 Updating own user status from SSE:', userUpdate.status)
                auth.setStatus(userUpdate.status)

                if (userUpdate.status === 'ORGANIZING') {
                    auth.setRole('ORGANIZER')
                } else if (userUpdate.status === 'LOOKING') {
                    auth.setRole('USER')
                }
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

export default new UserUpdateService()

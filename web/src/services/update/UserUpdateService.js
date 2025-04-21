import {useAuthStore} from '@/auth/auth.js'
import {jwtDecode} from 'jwt-decode'

class UserUpdateService {
    start() {
        const auth = useAuthStore()
        const token = auth.token
        if (!token) return

        const userId = this.getUserId(token)

        // TODO Use this for editing user info, not user state. That is for tokens.

        // SseService.subscribe('sse/user',`user/status/${userId}`, (userUpdate) => {
        //     if (userUpdate.id === userId) {
        //         console.log('🔄 Updating own user status from SSE:', userUpdate.status)
        //         auth.setId
        //         auth.setStatus(userUpdate.status)
        //         auth.setRole(userUpdate.role)
        //     }
        // })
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

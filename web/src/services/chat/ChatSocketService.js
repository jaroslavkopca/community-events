import Stomp from 'stompjs'
import {useAuthStore} from '@/auth/auth.js'
import {useChatStore} from '@/store/chatStore.js'

class ChatSocketService {
    constructor() {
        this.stompClient = null
        this.connected = false
        this.listeners = []
    }

    connect() {
        const auth = useAuthStore()
        const token = auth.token
        if (!token || this.connected) return

        const socket = new WebSocket(`ws://localhost:8085/ws/chat?access_token=${token}`)
        this.stompClient = Stomp.over(socket)
        this.stompClient.connect({ Authorization: `Bearer ${token}` }, this.onConnect, this.onError)
    }

    onConnect = () => {
        this.connected = true
        console.log('[ChatSocket] Connected')

        this.stompClient.subscribe('/user/queue/messages', msg => {
            const payload = JSON.parse(msg.body)
            const chatStore = useChatStore()
            chatStore.processIncomingMessage(payload)
        })
    }

    onMessage(callback) {
        this.listeners.push(callback)
    }

    onError = (error) => {
        console.error('[ChatSocket] Connection error:', error)
        this.connected = false
    }

    sendMessage(content, chatId) {
        if (!this.connected || !this.stompClient) {
            console.warn('[ChatSocket] Cannot send, not connected')
            return
        }
        this.stompClient.send('/app/send', {}, JSON.stringify({ content, chatId }))
    }

    disconnect() {
        if (this.stompClient && this.connected) {
            this.stompClient.disconnect(() => {
                console.log('[ChatSocket] Disconnected')
                this.connected = false
            })
        }
    }
}

export default new ChatSocketService()

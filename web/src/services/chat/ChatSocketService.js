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
        this.stompClient.subscribe('/user/queue/seen-update', update => {
            const payload = JSON.parse(update.body)
            const chatStore = useChatStore()
            chatStore.updateSeen(payload)
        })
        this.stompClient.subscribe('/user/queue/chat-update', update => {
            const payload = JSON.parse(update.body)
            const chatStore = useChatStore()
            chatStore.updateChat(payload)
        })
        this.stompClient.subscribe('/user/queue/typing', res => {
            const payload = JSON.parse(res.body)
            const chatStore = useChatStore()
            chatStore.processTyping(payload)
        })
    }

    onError = (error) => {
        console.error('[ChatSocket] Connection error:', error)
        this.connected = false
    }

    sendMessage(chatId, content) {
        if (!this.connected || !this.stompClient) {
            console.warn('[ChatSocket] Cannot send, not connected')
            return
        }
        this.stompClient.send('/app/sendMessage', {}, JSON.stringify({ chatId, content }))
    }

    notifySeen(chatId, userId) {
        if (!this.connected || !this.stompClient) {
            console.warn('[ChatSocket] Cannot send, not connected')
            return
        }
        this.stompClient.send('/app/seen', {}, JSON.stringify({ chatId : chatId, seenByUserId: userId }))
    }

    notifyTyping(chatId, typing) {
        if (!this.connected || !this.stompClient) {
            console.warn('[ChatSocket] Cannot send, not connected')
            return
        }
        this.stompClient.send('/app/typing', {}, JSON.stringify({ chatId, typing }))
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

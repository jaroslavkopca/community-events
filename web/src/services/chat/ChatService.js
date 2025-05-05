// src/services/chat/ChatService.js
import api from '@/auth/api.js'
import {useChatStore} from '@/store/chatStore.js'

class ChatService {
    page = 0
    size = 10
    hasMore = true
    loading = false

    get chatStore() {
        return useChatStore()
    }

    reset() {
        this.page = 0
        this.hasMore = true
        this.loading = false
    }

    async initialize() {
        this.reset()
        await this.loadChats()
        await this.loadUnreadCounts()
    }

    async loadChats() {
        if (this.loading || !this.hasMore) return
        this.loading = true

        try {
            const res = await api.get('/api/chat', {
                params: { page: this.page, size: this.size, sort: 'lastUpdated,asc' }
            })

            if (res.data.success) {
                const chats = res.data.payload.content

                if (this.page === 0) {
                    this.chatStore.setChats(chats)
                } else {
                    const combined = [...this.chatStore.chats, ...chats]
                    this.chatStore.setChats(combined)
                }

                this.hasMore = !res.data.payload.last
                this.page++
            }
        } catch (e) {
            console.error('Failed to load chats:', e)
        } finally {
            this.loading = false
        }
    }

    async loadUnreadCounts() {
        const store = this.chatStore
        const promises = store.chats.map(async chat => {
            try {
                const res = await api.get('/api/chat/messages/unread', {
                    params: { chatId: chat.id }
                })
                if (res.data.success) {
                    store.setUnreadCount(chat.id, res.data.payload)
                }
            } catch (e) {
                console.error(`Failed to fetch unread count for chat ${chat.id}`, e)
            }
        })

        await Promise.all(promises)
    }

    async createChat(currentUserId, otherUserId) {
        if (!currentUserId || !otherUserId) return null

        try {
            const res = await api.post('/api/chat', {
                participantIds: [currentUserId, Number(otherUserId)],
            })

            if (res.data.success) {
                const chat = res.data.payload
                this.chatStore.addChat(chat)
                return chat
            }
        } catch (e) {
            console.error('Failed to create chat:', e)
        }

        return null
    }
}

export default new ChatService()

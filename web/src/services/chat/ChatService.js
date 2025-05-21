import api from '@/auth/api.js'
import {useChatStore} from '@/store/chatStore.js'

class ChatService {
    page = 0
    size = 10
    hasMore = true
    loading = false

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
        const chatStore = useChatStore()

        try {
            const res = await api.get('/api/chat', {
                params: { page: this.page, size: this.size, sort: 'lastUpdated,asc' }
            })

            if (res.data.success) {
                const chats = res.data.payload.content
                
                if (this.page === 0) {
                    await chatStore.setChats(chats)
                } else {
                    const combined = [...this.chatStore.chats, ...chats]
                    await chatStore.setChats(combined)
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
        const store = useChatStore()
        const promises = Object.values(store.chats).map(async chat => {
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

    async findChatWithUser(userId) {
        try {
            const res = await api.get(`/api/chat/user/${userId}`);
            if (res.data.success) {
                return res.data.payload;
            }
            return null;
        } catch (e) {
            console.error('Failed to find chat with user:', e);
            return null;
        }
    }

}

export default new ChatService()

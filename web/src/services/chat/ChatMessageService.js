// src/services/chat/ChatMessageService.js
import api from '@/auth/api.js'
import {useChatStore} from '@/store/chatStore.js'

class ChatMessageService {
    loading = false
    pageMap = {} // chatId -> page
    hasMoreMap = {} // chatId -> boolean

    get chatStore() {
        return useChatStore()
    }

    reset(chatId) {
        this.pageMap[chatId] = 0
        this.hasMoreMap[chatId] = true
    }

    async loadMessages(chatId, { prepend = false } = {}) {
        if (this.loading || !this.hasMoreMap[chatId]) return
        this.loading = true

        const page = this.pageMap[chatId] || 0

        try {
            const res = await api.get('/api/chat/messages', {
                params: { chatId, page, size: 20, sort: 'timestamp,desc' }
            })

            if (res.data.success) {
                const messages = res.data.payload.content.reverse()

                if (page === 0 || !prepend) {
                    this.chatStore.setMessages(chatId, messages)
                } else {
                    this.chatStore.prependMessages(chatId, messages)
                }

                this.hasMoreMap[chatId] = !res.data.payload.last
                this.pageMap[chatId] = page + 1
            }
        } finally {
            this.loading = false
        }
    }
}

export default new ChatMessageService()

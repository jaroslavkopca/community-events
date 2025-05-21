import {defineStore} from 'pinia'
import api from '@/auth/api.js'
import {useAuthStore} from '@/auth/auth.js'
import {useUserStore} from '@/store/userStore.js'

export const useChatStore = defineStore('chat', {
    state: () => ({
        chats: /** @type {{ [id: string]: ChatDTO & { messages: { [msgId: string]: ChatMessage } } }} */ ({}),
        typing: /** @type {{ [chatId: string]: Set<number> }} */ ({}),
        unreadCounts: /** @type {{ [chatId: string]: number }} */ ({}),
    }),

    actions: {
        // ─── CRUD ─────────────────────────────────────────────
        async fetchChat(id) {
            const res = await api.get(`/api/chat/${id}`)
            if (res.data?.success) this.updatePartial(id, res.data.payload)
            return this.chats[id]
        },

        updatePartial(id, partial) {
            if (!this.chats[id]) {
                this.chats[id] = { ...partial, messages: {} }
            } else {
                const preservedMessages = this.chats[id].messages || {}
                this.chats[id] = {
                    ...this.chats[id],
                    ...partial,
                    messages: preservedMessages
                }
            }
        },

        // ─── CHATS ─────────────────────────────────────────────
        async setChats(chatList) {
            const userStore = useUserStore()
            const myId = useAuthStore().userId
            const allParticipantIds = new Set()

            chatList.forEach(chat => {
                chat.participantIds.forEach(id => allParticipantIds.add(id))
                this.updatePartial(chat.id, chat)
            })

            await Promise.all([...allParticipantIds].map(id => userStore.fetchUser(id)))

            Object.values(this.chats).forEach(chat => {
                if (!chat.title) {
                    const otherId = chat.participantIds.find(id => id !== myId)
                    const user = userStore.users[otherId]
                    chat.title = user?.username || `User ${otherId}`
                }
            })
        },

        // ─── MESSAGES ──────────────────────────────────────────
        setMessages(chatId, msgList) {
            if (!this.chats[chatId]) return
            const messageMap = {}
            msgList.forEach(msg => {
                messageMap[msg.id] = msg
            })
            this.chats[chatId].messages = messageMap
        },

        prependMessages(chatId, msgList) {
            if (!this.chats[chatId]) return
            const messages = this.chats[chatId].messages || {}
            msgList.forEach(msg => {
                messages[msg.id] = msg
            })
        },

        addMessage(chatId, msg) {
            if (!this.chats[chatId]) return
            if (!this.chats[chatId].messages) this.chats[chatId].messages = {}
            this.chats[chatId].messages[msg.id] = msg

            const myId = useAuthStore().userId
            const lastRead = this.chats[chatId].lastReadTimestamps?.[myId]
            if (!lastRead || new Date(lastRead) < new Date(msg.timestamp)) {
                this.incrementUnreadCount(chatId)
            }

            this.chats[chatId].lastMessage = msg
            this.chats[chatId].lastUpdated = msg.timestamp
        },

        processIncomingMessage(msg) {
            this.addMessage(msg.chatId, msg)
        },

        // ─── UNREAD COUNTS ─────────────────────────────────────
        setUnreadCount(chatId, count) {
            this.unreadCounts[chatId] = count
        },

        incrementUnreadCount(chatId) {
            this.unreadCounts[chatId] = (this.unreadCounts[chatId] || 0) + 1
        },

        resetUnreadCount(chatId) {
            this.unreadCounts[chatId] = 0
        },

        // ─── TYPING ────────────────────────────────────────────
        updateTyping(chatId, userId, typing) {
            if (!this.typing[chatId]) this.typing[chatId] = new Set()
            if (typing) this.typing[chatId].add(userId)
            else this.typing[chatId].delete(userId)
        },

        processTyping({ chatId, userId, typing }) {
            this.updateTyping(chatId, userId, typing)
        }
    }
})

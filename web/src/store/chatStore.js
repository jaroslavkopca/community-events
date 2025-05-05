import {defineStore} from 'pinia'
import {useAuthStore} from '@/auth/auth.js'
import api from '@/auth/api.js'

export const useChatStore = defineStore('chat', {
    state: () => ({
        chats: /** @type {Chat[]} */ ([]),
        participants: /** @type {{ [userId: number]: ChatParticipant }} */ ({}),
        messages: /** @type {{ [chatId: string]: ChatMessage[] }} */ ({}),
        typing: /** @type {{ [chatId: string]: Set<number> }} */ ({}),
        unreadCounts: /** @type {{ [chatId: string]: number }} */ ({}),
    }),

    actions: {
        // ─── CHATS ────────────────────────────────────────────
        async setChats(chatList) {
            this.chats = []
            const allParticipantIds = new Set()
            const myId = useAuthStore().userId

            chatList.forEach(chat => {
                chat.participantIds.forEach(id => allParticipantIds.add(id))
                this.addChat(chat)
            })

            await this.loadParticipantsForChats([...allParticipantIds])

            this.chats.forEach(chat => {
                if (!chat.title) {
                    const otherId = chat.participantIds.find(id => id !== myId)
                    const user = this.participants[otherId]
                    chat.title = user?.username || `User ${otherId}`
                }
            })
        },

        addChat(chat) {
            const exists = this.chats.some(c => c.id === chat.id)
            if (!exists) {
                this.chats.unshift(chat)
                this.messages[chat.id] = this.messages[chat.id] || []
            }
        },

        updateChat(chatUpdate) {
            const chat = this.chats.find(c => c.id === chatUpdate.id)
            if (!chat) return

            if (typeof chatUpdate.active === 'boolean') chat.active = chatUpdate.active
            if (chatUpdate.lastUpdated) chat.lastUpdated = chatUpdate.lastUpdated
            if (chatUpdate.lastReadTimestamps) chat.lastReadTimestamps = chatUpdate.lastReadTimestamps

            this.recountUnread(chat)
        },

        // ─── MESSAGES ──────────────────────────────────────────
        setMessages(chatId, msgList) {
            this.messages[chatId] = msgList
        },

        prependMessages(chatId, msgList) {
            this.messages[chatId] = [...msgList, ...(this.messages[chatId] || [])]
        },

        addMessage(chatId, msg) {
            if (!this.messages[chatId]) this.messages[chatId] = []
            this.messages[chatId].push(msg)

            const chat = this.chats.find(c => c.id === chatId)
            if (!chat) return

            const myId = useAuthStore().userId
            const isMine = msg.senderId === myId

            const lastRead = chat.lastReadTimestamps?.[myId]

            if (!lastRead || new Date(lastRead) < new Date(msg.timestamp)) {
                this.incrementUnreadCount(chatId)
            }

            chat.lastMessage = msg
            chat.lastUpdated = msg.timestamp
        },

        processIncomingMessage(msg) {
            this.addMessage(msg.chatId, msg)
        },

        // ─── PARTICIPANTS ─────────────────────────────────────
        setParticipants(participantList) {
            participantList.forEach(this.addParticipant)
        },

        addParticipant(participant) {
            this.participants[String(participant.userId)] = participant
        },

        async loadParticipantsForChats(userIds) {
            const idsToLoad = userIds.filter(id => !(id in this.participants))
            if (idsToLoad.length === 0) return

            try {
                const res = await api.get('/api/chat/participants', {
                    params: { ids: idsToLoad.join(',') }
                })

                if (res.data.success) {
                    this.setParticipants(res.data.payload)
                } else {
                    console.warn('Failed to load participants', res.data.code)
                }
            } catch (err) {
                console.error('Error loading participants', err)
            }
        },

        // ─── UNREAD COUNTS ────────────────────────────────────
        setUnreadCount(chatId, count) {
            this.unreadCounts[chatId] = count
        },

        incrementUnreadCount(chatId) {
            this.unreadCounts[chatId] = (this.unreadCounts[chatId] || 0) + 1
        },

        recountUnread(chat) {
            if (chat.lastMessage.timestamp < chat.lastReadTimestamps[useAuthStore().userId]) {
                this.resetUnreadCount(chat.id)
            }
        },

        resetUnreadCount(chatId) {
            this.unreadCounts[chatId] = 0
        },

        // ─── TYPING ───────────────────────────────────────────
        updateTyping(chatId, userId, typing) {
            if (!this.typing[chatId]) this.typing[chatId] = new Set()
            if (typing) this.typing[chatId].add(userId)
            else this.typing[chatId].delete(userId)
        },

        processTyping({ chatId, userId, typing }) {
            this.updateTyping(chatId, userId, typing)
        },
    }
})

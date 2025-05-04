import {defineStore} from 'pinia'
import {useAuthStore} from "@/auth/auth.js";

export const useChatStore = defineStore('chat', {
    state: () => ({
        chats: /** @type {Chat[]} */ ([]),
        messages: /** @type {{ [chatId: string]: ChatMessage[] }} */ ({}),
        typing: /** @type {{ [chatId: string]: Set<number> }} */ ({}),
        lastRead: {},  // { chatId: lastReadMessageId }
        unreadCounts: {}
    }),

    actions: {
        setChats(chatList) {
            chatList.forEach(chat => this.addChat(chat))
        },

        addChat(chat) {
            const exists = this.chats.some(c => c.id === chat.id)
            if (!exists) {
                // Determine the title based on the other user's username
                const myId = useAuthStore().userId
                const otherUserId = chat.participants.find(participant => participant.id !== myId).id

                if (!chat.title && chat.participants) {
                    const other = chat.participants.find(p => p.id === otherUserId)
                    chat.title = other ? other.username : `User ${otherUserId}`
                }

                this.chats.unshift(chat)
                this.messages[chat.id] = this.messages[chat.id] || []
            }
        },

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
            if (chat) {
                if (msg.sender.id === useAuthStore().userId) {
                    this.resetUnreadCount(chat.id)
                    chat.lastReadTimestamps = msg.timestamp
                } else {
                    this.incrementUnreadCount(chat.id)
                }
                chat.lastMessage = msg
                chat.lastUpdated = msg.timestamp
            }
        },

        updateMessage(chatId, updatedMessage) {
            const msgs = this.messages[chatId]
            if (!msgs) return
            const idx = msgs.findIndex(m => m.id === updatedMessage.id)
            if (idx !== -1) {
                this.messages[chatId][idx] = { ...msgs[idx], ...updatedMessage }
            }
        },

        updateChat(chatUpdate) {
            const chat = this.chats.find(c => c.id === chatUpdate.id)
            if (!chat) return

            if (typeof chatUpdate.active === 'boolean') chat.active = chatUpdate.active
            if (chatUpdate.lastUpdated) chat.lastUpdated = chatUpdate.lastUpdated
            chat.lastReadTimestamps = chatUpdate.lastReadTimestamps
        },

        setUnreadCount(chatId, count) {
            this.unreadCounts[chatId] = count
        },

        incrementUnreadCount(chatId) {
            this.unreadCounts[chatId] = (this.unreadCounts[chatId] || 0) + 1
        },

        resetUnreadCount(chatId) {
            this.unreadCounts[chatId] = 0
        },

        updateSeen(update) {
            const chat = this.chats.find(c => c.id === update.chatId)
            if (!chat) return
            if (!chat.lastReadTimestamps) chat.lastReadTimestamps = {}

            if (
                !chat.lastReadTimestamps[update.seenByUserId] ||
                new Date(update.timestamp) > new Date(chat.lastReadTimestamps[update.seenByUserId])
            ) {
                chat.lastReadTimestamps[update.seenByUserId] = update.timestamp

                if (update.seenByUserId === useAuthStore().userId) {
                    this.resetUnreadCount(update.chatId)
                }
            }
        },

        updateTyping(chatId, userId, typing) {
            if (!this.typing[chatId]) this.typing[chatId] = new Set()
            if (typing) this.typing[chatId].add(userId)
            else this.typing[chatId].delete(userId)
        },

        processIncomingMessage(msg) {
            this.addMessage(msg.chatId, msg)
        },

        processUpdateMessage(msg) {
            this.updateMessage(msg.chatId, msg)
        },

        processTyping(payload) {
            this.updateTyping(payload.chatId, payload.userId, payload.typing)
        },
    }
})

import {defineStore} from 'pinia'

export const useChatStore = defineStore('chat', {
    state: () => ({
        chats: [],
        messages: {},
        unread: {},
    }),

    actions: {
        setChats(chats) {
            this.chats = chats
                .map(c => ({
                    ...c,
                    timestamp: new Date(c.timestamp).getTime()
                }))
                .sort((a, b) => b.timestamp - a.timestamp)
        },

        setMessages(chatId, msgs) {
            this.messages[chatId] = msgs
                .slice()
                .sort((a, b) => new Date(a.timestamp) - new Date(b.timestamp))
        },

        prependMessages(chatId, msgs) {
            const sorted = msgs
                .slice()
                .sort((a, b) => new Date(a.timestamp) - new Date(b.timestamp))
            this.messages[chatId] = [...sorted, ...(this.messages[chatId] || [])]
        },

        addMessage(chatId, msg, isCurrentChatOpen) {
            if (!this.messages[chatId]) this.messages[chatId] = []
            this.messages[chatId].push(msg)

            // mark chat as unread if it's not open
            if (!isCurrentChatOpen) {
                this.unread[chatId] = true
                const chat = this.chats.find(c => c.id === chatId)
                if (chat) {
                    chat.unreadCount = (chat.unreadCount || 0) + 1
                }
            }

            // update chat order
            const existingChat = this.chats.find(c => c.id === chatId)
            if (existingChat) {
                existingChat.lastMessage = msg.content
                existingChat.timestamp = msg.timestamp
                this.chats = [
                    existingChat,
                    ...this.chats.filter(c => c.id !== chatId),
                ]
            } else {
                // optional: fetch chat info from server
                this.chats.unshift({
                    id: chatId,
                    title: `Chat ${chatId}`,
                    lastMessage: msg.content,
                    timestamp: msg.timestamp,
                })
            }
        },

        processIncomingMessage(msg) {
            const isOpen = false
            this.addMessage(msg.chatId, msg, isOpen)
        },

        markAsRead(chatId) {
            this.unread[chatId] = false
            const chat = this.chats.find(c => c.id === chatId)
            if (chat) {
                chat.unreadCount = 0
            }
        }

    }

})

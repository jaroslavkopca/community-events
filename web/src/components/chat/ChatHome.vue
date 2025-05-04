<template>
  <div class="chat-home" @scroll="handleScroll">
    <div
        v-for="chat in chatStore.chats"
        :key="chat.id"
        class="chat-card"
        :class="{ unseen: isUnseen(chat.id), inactive: !chat.active }"
        @click="$emit('open-chat', chat.id)"
    >
      <div class="avatar">
        {{ chat.title.charAt(0).toUpperCase() }}
        <span v-if="unreadCount(chat.id) > 0" class="badge">{{ unreadCount(chat.id) }}</span>
      </div>

      <div class="chat-content">
        <div class="chat-header">
          <span class="chat-title">{{ chat.title }}</span>
          <span class="chat-time">{{ formatTime(chat.lastUpdated) }}</span>
        </div>
        <div class="chat-preview">
          <span>{{ chat.lastMessage?.content || 'No messages yet' }}</span>
          <span v-if="!chat.active" class="inactive-label">Inactive chat</span>
        </div>
      </div>
    </div>

    <div class="fab-form" v-if="showForm">
      <form @submit.prevent="createChat">
        <input v-model="newUserId" type="number" placeholder="User ID" required />
        <button type="submit">Start Chat</button>
      </form>
    </div>

    <button class="fab" @click="showForm = !showForm">➕</button>
  </div>
</template>

<script setup>
import {onMounted, ref} from 'vue'
import {useChatStore} from '@/store/chatStore.js'
import {useAuthStore} from '@/auth/auth.js'
import api from '@/auth/api.js'

const chatStore = useChatStore()
const auth = useAuthStore()
const newUserId = ref('')
const showForm = ref(false)

const page = ref(0)
const size = 10
const hasMore = ref(true)
const loading = ref(false)


const loadChats = async () => {
  if (loading.value || !hasMore.value) return
  loading.value = true

  try {
    const res = await api.get('/api/chat', {
      params: { page: page.value, size, sort: 'lastUpdated,asc' }
    })

    if (res.data.success) {
      const fetched = res.data.payload.content

      if (page.value === 0) {
        chatStore.setChats(fetched)
      } else {
        const combined = [...chatStore.chats, ...fetched]
        chatStore.setChats(combined)
      }

      hasMore.value = !res.data.payload.last
      page.value++
    }
  } catch (e) {
    console.error('Failed to load chats:', e)
  } finally {
    loading.value = false
  }
}

const loadUnreadMsgCount = async () => {
  for (const chat of chatStore.chats) {
    try {
      const res = await api.get('/api/chat/messages/unreadCount', {
        params: { chatId: chat.id }
      })

      if (res.data.success) {
        chatStore.setUnreadCount(chat.id, res.data.payload)
      }
    } catch (e) {
      console.error(`Failed to fetch unread count for chat ${chat.id}`, e)
    }
  }
}

function isUnseen(chatId) {
  const chat = chatStore.chats.find(c => c.id === chatId)
  const lastSeen = chat?.lastReadTimestamps?.[auth.userId]
  const lastMsgTime = chat?.lastMessage?.timestamp
  return lastMsgTime && (!lastSeen || new Date(lastMsgTime) > new Date(lastSeen))
}

function unreadCount(chatId) {
  return chatStore.unreadCounts[chatId] || 0
}

onMounted(async () => {
  await loadChats()
  loadUnreadMsgCount()
})


function handleScroll(e) {
  const bottom = e.target.scrollHeight - e.target.scrollTop <= e.target.clientHeight + 40
  if (bottom) loadChats()
}

function formatTime(dateStr) {
  if (!dateStr) return ''
  const now = new Date()
  const date = new Date(dateStr)
  const sameDay = now.toDateString() === date.toDateString()
  const sameMinute = Math.abs(now - date) < 5000

  if (sameMinute) return 'Just now'
  if (sameDay) return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
  return date.toLocaleDateString([], { day: '2-digit', month: '2-digit' })
}

const createChat = async () => {
  const currentUserId = auth?.userId
  if (!currentUserId || !newUserId.value) return

  try {
    const res = await api.post('/api/chat', {
      participantIds: [currentUserId, Number(newUserId.value)],
    })
    if (res.data.success) {
      chatStore.addChat(res.data.payload)
      newUserId.value = ''
      showForm.value = false
    }
  } catch (e) {
    console.error('Create chat failed:', e)
  }
}
</script>


<style scoped>
.chat-home {
  padding: 1rem;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  background: #f9f9f9;
  position: relative;
}

.chat-card {
  display: flex;
  gap: 0.75rem;
  padding: 12px 16px;
  border-radius: 12px;
  background: white;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
  cursor: pointer;
  transition: background 0.2s;
}
.chat-card.unseen {
  background: #fffbea;
}
.chat-card:hover {
  background: #f3f3f3;
}

.avatar {
  position: relative;
  background: var(--primary-color);
  color: white;
  font-weight: bold;
  font-size: 18px;
  width: 44px;
  height: 44px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
}

.badge {
  position: absolute;
  bottom: -4px;
  right: -4px;
  background: red;
  color: white;
  font-size: 10px;
  font-weight: bold;
  padding: 2px 6px;
  border-radius: 12px;
  box-shadow: 0 0 0 2px white;
}

.chat-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  font-weight: 600;
  font-size: 0.95rem;
  margin-bottom: 4px;
}

.chat-title {
  color: #222;
  max-width: 70%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.chat-time {
  color: #999;
  font-size: 0.75rem;
  flex-shrink: 0;
}

.chat-preview {
  font-size: 0.88rem;
  color: #666;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.fab {
  position: fixed;
  bottom: 90px;
  right: 24px;
  background: var(--primary-color);
  color: white;
  border: none;
  font-size: 24px;
  border-radius: 50%;
  width: 52px;
  height: 52px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.25);
  cursor: pointer;
  z-index: 10;
}

.fab-form {
  position: fixed;
  bottom: 160px;
  right: 20px;
  background: white;
  padding: 10px;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
}

.fab-form input {
  padding: 6px;
  border: 1px solid #ccc;
  border-radius: 4px;
  width: 100px;
}

.fab-form button {
  background: var(--primary-color);
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
  margin-left: 6px;
  cursor: pointer;
}
.chat-card.inactive {
  background: #f0f0f0;
  opacity: 0.7;
  cursor: default;
}

.inactive-label {
  background: #888;
  color: white;
  font-size: 10px;
  padding: 1px 6px;
  border-radius: 8px;
  margin-left: 6px;
}

</style>

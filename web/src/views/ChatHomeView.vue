<template>
  <div class="chat-home">
    <div
        class="chat-item"
        v-for="chat in chatStore.chats"
        :key="chat.id"
        @click="$emit('open-chat', chat.id)"
    >
      <strong>
        {{ chat.title }}
        <span v-if="chatStore.unread[chat.id]" class="badge">●</span>
      </strong>
      <p>{{ chat.lastMessage }}</p>
    </div>

    <form class="create-chat-form" @submit.prevent="createChat">
      <input
          v-model="newUserId"
          type="number"
          placeholder="User ID"
          required
      />
      <button type="submit">Start Chat</button>
    </form>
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

const createChat = async () => {
  const currentUserId = auth?.userId
  if (!currentUserId || !newUserId.value) return

  try {
    const res = await api.post('/api/chat', {
      participantIds: [currentUserId, Number(newUserId.value)],
    })

    if (res.data.success) {
      chatStore.setChats([...chatStore.chats, res.data.payload])
      newUserId.value = ''
    }
  } catch (e) {
    console.error('Create chat failed:', e)
  }
}

onMounted(async () => {
  try {
    const response = await api.get("/api/chat")
    if (response.data.success) {
      chatStore.setChats(response.data.payload)
    }
  } catch (e) {
    console.error('Fetch failed:', e)
  }
})
</script>

<style scoped>
.chat-home {
  padding: 1rem;
  position: relative;
}

.chat-item {
  border-bottom: 1px solid #ccc;
  padding: 1rem 0;
  cursor: pointer;
}

.badge {
  color: red;
  font-size: 0.8rem;
  margin-left: 6px;
}

.create-chat-form {
  position: fixed;
  bottom: 90px;
  right: 20px;
  background: white;
  padding: 10px;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
  display: flex;
  gap: 0.5rem;
}

.create-chat-form input {
  padding: 6px;
  border: 1px solid #ccc;
  border-radius: 4px;
  width: 100px;
}

.create-chat-form button {
  background: var(--primary-color);
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
  cursor: pointer;
}
</style>

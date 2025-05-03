<template>
  <div class="chat-room">
    <div class="top-bar">
      <button @click="$emit('back')">← Back</button>
      <span class="chat-title">{{ chatTitle }}</span>
    </div>

    <div class="messages" ref="container" @scroll="handleScroll">
      <div
          v-for="(msg, idx) in sortedMessages"
          :key="idx"
      >
        <ChatMessage :message="msg" :currentUserId="auth.userId" />
      </div>

    </div>

    <form class="input-row" @submit.prevent="send">
      <input
          v-model="text"
          type="text"
          class="chat-input"
          placeholder="Type a message..."
      />
      <button class="send-button" type="submit">➤</button>
    </form>
  </div>
</template>

<script setup>
import {computed, nextTick, onMounted, onUpdated, ref} from 'vue'
import {useChatStore} from '@/store/chatStore.js'
import {useAuthStore} from '@/auth/auth.js'
import ChatSocketService from '@/services/chat/ChatSocketService.js'
import api from "@/auth/api.js";
import ChatMessage from "@/components/chat/ChatMessage.vue";

const props = defineProps({ chatId: String })
const container = ref()
const text = ref('')
const page = ref(0)
const chatStore = useChatStore()
const auth = useAuthStore()

const chatTitle = computed(() => {
  const chat = chatStore.chats.find(c => c.id === props.chatId)
  return chat?.title || 'Chat'
})

const sortedMessages = computed(() =>
    (chatStore.messages[props.chatId] || []).slice().sort((a, b) =>
        new Date(a.timestamp) - new Date(b.timestamp)
    )
)

const loadMessages = async () => {
  try {
    const res = await api.get(`/api/chat/messages`, {
      params: {
        chatId : props.chatId,
        page: page.value,
        size: 20
      }
    })

    if (res.data.success) {
      const messages = res.data.payload
      if (page.value === 0) chatStore.setMessages(props.chatId, messages)
      else chatStore.prependMessages(props.chatId, messages)
    } else {
      console.warn('[Chat] Message fetch failed:', res.data)
    }
  } catch (e) {
    console.error('[Chat] Message fetch error:', e)
  }
}

function send() {
  if (!text.value.trim()) return
  ChatSocketService.sendMessage(text.value, props.chatId)
  text.value = ''
}

function handleScroll() {
  if (container.value.scrollTop === 0) {
    page.value++
    loadMessages()
  }
}

function isNearBottom() {
  const el = container.value
  const threshold = 100
  return el.scrollHeight - el.scrollTop - el.clientHeight < threshold
}

onUpdated(() => {
  nextTick(() => {
    const el = container.value
    if (isNearBottom()) {
      el.scrollTop = el.scrollHeight
    }
  })
})


onMounted(() => {
  chatStore.markAsRead(props.chatId)
  loadMessages()
})

</script>

<style scoped>
.incoming {
  background: #f0f0f0;
  align-self: flex-start;
  border-left: 4px solid #2196f3;
}
.outgoing {
  background: #dcf8c6;
  align-self: flex-end;
  border-right: 4px solid #4caf50;
}

.chat-room {
  display: flex;
  flex-direction: column;
  height: 100%;
}
.top-bar {
  padding: 0.5rem;
  background: #f3f3f3;
}
.messages {
  flex: 1;
  overflow-y: auto;
  padding: 1rem;
}
.msg {
  padding: 0.5rem;
  margin-bottom: 0.5rem;
  border-radius: 6px;
  max-width: 60%;
}
.incoming {
  background: #eef;
  align-self: flex-start;
}
.outgoing {
  background: #cce5ff;
  align-self: flex-end;
}
.input-row {
  display: flex;
  padding: 0.5rem;
  gap: 0.5rem;
}
.msg-wrapper {
  display: flex;
  margin-bottom: 0.75rem;
  align-items: flex-start;
  max-width: 80%;
}

.incoming {
  flex-direction: row;
  align-self: flex-start;
}

.outgoing {
  flex-direction: row-reverse;
  align-self: flex-end;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  margin: 0 0.5rem;
  object-fit: cover;
}

.msg-bubble {
  background-color: #f1f1f1;
  padding: 0.6rem 0.9rem;
  border-radius: 16px;
  max-width: 100%;
  word-break: break-word;
}

.outgoing .msg-bubble {
  background-color: #d0f0c0;
}

.msg-user {
  font-size: 0.75rem;
  color: #555;
  margin-bottom: 2px;
}

.msg-content {
  font-size: 0.9rem;
  color: #222;
}
.input-row {
  display: flex;
  padding: 0.75rem;
  border-top: 1px solid #ddd;
  background: #fff;
}

.chat-input {
  flex: 1;
  padding: 0.6rem 1rem;
  font-size: 1rem;
  border: 1px solid #ccc;
  border-radius: 20px;
  outline: none;
}

.send-button {
  margin-left: 0.5rem;
  background: var(--primary-color);
  color: white;
  border: none;
  padding: 0.6rem 1rem;
  border-radius: 50%;
  cursor: pointer;
  font-size: 1.2rem;
}

</style>

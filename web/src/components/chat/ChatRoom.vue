<template>
  <div class="chat-room">
    <div class="top-bar">
      <button @click="$emit('back')">← Back</button>
      <span class="chat-title">{{ chat?.title }}</span>
    </div>

    <div class="messages" ref="container" @scroll="handleScroll">
      <div v-for="(msg, idx) in messages" :key="msg.id">
        <div v-if="idx === unreadSeparatorIndex" class="unread-separator">Unread messages</div>
        <ChatMessage :message="msg" :currentUserId="auth.userId" />
      </div>
    </div>

    <form class="input-row" @submit.prevent="send" v-if="chat?.active">
      <input
          v-model="text"
          type="text"
          class="chat-input"
          placeholder="Type a message..."
      />
      <button class="send-button" type="submit">➤</button>
    </form>
    <div class="inactive-warning" v-else>
      This chat is inactive. You cannot send messages.
    </div>
  </div>
</template>

<script setup>
import {computed, nextTick, onMounted, ref, watch} from 'vue'
import {useChatStore} from '@/store/chatStore.js'
import {useAuthStore} from '@/auth/auth.js'
import ChatSocketService from '@/services/chat/ChatSocketService.js'
import api from "@/auth/api.js"
import ChatMessage from "@/components/chat/ChatMessage.vue"

const props = defineProps({
  chatId: String,
  visible: Boolean
})

const container = ref()
const text = ref('')
const page = ref(0)
const chatStore = useChatStore()
const auth = useAuthStore()
const typingTimeout = ref(null)
const hasMore = ref(true)
const loading = ref(false)

const chat = computed(() => chatStore.chats.find(c => c.id === props.chatId))
const messages = computed(() => chatStore.messages[props.chatId] || [])
const unreadSeparatorIndex = ref(null)

function computeUnreadSeparatorIndex() {
  const lastSeen = chat.value?.lastReadTimestamps?.[auth.userId]
  unreadSeparatorIndex.value = messages.value.findIndex(m => new Date(m.timestamp) > new Date(lastSeen))
}


function isAtBottom() {
  const el = container.value
  return el && el.scrollHeight - el.scrollTop - el.clientHeight < 50
}

function scrollToBottom() {
  nextTick(() => {
    if (container.value) {
      container.value.scrollTop = container.value.scrollHeight
    }
  })
}

function notifySeen() {
  ChatSocketService.notifySeen(props.chatId, auth.userId)
}

function handleScroll() {
  if (container.value.scrollTop === 0) {
    loadMessages()
  }

  // only notify if user manually scrolled to bottom
  if (isAtBottom()) {
    notifySeen()
  }
}

function send() {
  if (!text.value.trim()) return
  ChatSocketService.sendMessage(props.chatId, text.value)
  text.value = ''
  scrollToBottom()
  computeUnreadSeparatorIndex()
}

async function loadMessages() {
  if (loading.value || !hasMore.value) return
  loading.value = true

  try {
    const res = await api.get('/api/chat/messages', {
      params: { chatId: props.chatId, page: page.value, size: 20, sort: 'timestamp,desc' }
    })

    if (res.data.success) {
      const newMessages = res.data.payload.content.reverse()

      if (page.value === 0) {
        chatStore.setMessages(props.chatId, newMessages)
        await nextTick()
        scrollToBottom()
      } else {
        chatStore.prependMessages(props.chatId, newMessages)
        await nextTick()
        container.value.scrollTop = 1400
      }

      hasMore.value = !res.data.payload.last
      page.value++
    }
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await loadMessages()
  computeUnreadSeparatorIndex()
})

// onActivated(async () => {
//   page.value = 0
//   hasMore.value = true
//   computeUnreadSeparatorIndex()
//   await nextTick()
//
//   if (unreadSeparatorIndex.value !== -1) {
//     const el = container.value?.children[unreadSeparatorIndex.value]
//     el?.scrollIntoView({ behavior: 'auto', block: 'center' })
//   } else {
//     scrollToBottom()
//   }
//
//   notifySeen()
// })

// Watch for new messages → scroll to bottom if at bottom, and notify seen
watch(
    () => messages.value.length,
    (newLen, oldLen) => {
      if (newLen > oldLen && isAtBottom()) {
        scrollToBottom()
      }
    }
)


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

.unread-separator {
  text-align: center;
  font-size: 0.8rem;
  font-weight: bold;
  color: #555;
  margin: 1rem 0;
  border-top: 1px solid #ccc;
  padding-top: 0.5rem;
}

</style>

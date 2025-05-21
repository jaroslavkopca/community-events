<template>
  <div class="chat-room">
    <div class="top-bar">
      <button class="back-button" @click="router.push({ name: 'chat-home' })">←</button>
      <span class="chat-title">
        {{ loading ? 'Loading...' : chat?.title || 'Chat' }}
      </span>
      <div class="event-info" v-if="chat?.active">
        <span class="event-label">Event Info</span>
      </div>
    </div>

    <div v-if="loading" class="messages flex items-center justify-center text-gray-500 text-sm">
      Loading chat...
    </div>

    <div v-else-if="error" class="messages flex items-center justify-center text-red-500 text-sm">
      {{ error }}
    </div>

    <div v-else class="messages" ref="container" @scroll="handleScroll">
      <div v-if="messages?.length === 0" class="no-messages-placeholder">
        This is the beginning of your conversation. Say hi 👋
      </div>
      <div v-for="(msg, idx) in messages" :key="msg.id" class="fade-in">
        <div v-if="idx === unreadSeparatorIndex" class="unread-separator">Unread messages</div>
        <ChatMessage :chat="chat" :message="msg" :currentUserId="auth.userId" />
        <SeenMarker :users="seenMarkersAtIndex(idx)" :isMine="messages[idx]?.senderId === auth.userId"/>
      </div>
      <TypingBubble v-for="user in typingParticipants" :key="user.id" :user="user" :isMine="user.id === auth.userId" />
    </div>

    <form class="input-row" @submit.prevent="send" v-if="chat?.active && !loading && !error">
      <input
          v-model="text"
          type="text"
          class="chat-input"
          placeholder="Type a message..."
          @keydown="handleKey"
      />
      <button class="send-button" type="submit">➤</button>
    </form>

    <div v-else-if="!loading && chat && !chat.active" class="inactive-warning">
      This chat is inactive. You cannot send messages.
    </div>
  </div>
</template>


<script setup>
import {computed, nextTick, onMounted, ref, watch} from 'vue'
import {useChatStore} from '@/store/chatStore.js'
import {useAuthStore} from '@/auth/auth.js'
import {useUserStore} from '@/store/userStore.js'
import ChatSocketService from '@/services/chat/ChatSocketService.js'
import ChatMessageService from '@/services/chat/ChatMessageService.js'
import chatMessageService from '@/services/chat/ChatMessageService.js'
import TypingBubble from '@/components/chat/TypingBubble.vue'
import SeenMarker from '@/components/chat/SeenMarker.vue'
import ChatMessage from '@/components/chat/ChatMessage.vue'
import router from '@/router'

const chatStore = useChatStore()
const userStore = useUserStore()
const auth = useAuthStore()

const props = defineProps({ chatId: String })

const chat = computed(() => chatStore.chats[props.chatId])

const messages = computed(() => {
  const raw = chat.value?.messages || {}
  return Object.values(raw).sort((a, b) => new Date(a.timestamp) - new Date(b.timestamp))
})

const error = ref(null)
const loading = ref(false)
const container = ref()
const text = ref('')
const unreadSeparatorIndex = ref(null)
let typingTimeout = null

function send() {
  if (!text.value.trim()) return
  ChatSocketService.sendMessage(props.chatId, text.value)
  text.value = ''
}

function handleScroll() {
  if (container.value.scrollTop === 0) {
    ChatMessageService.loadMessages(props.chatId, { prepend: true })
  }
  if (isAtBottom()) {
    notifySeen()
  }
}

function scrollToBottom(force = false) {
  nextTick(() => {
    const el = container.value
    if (el) {
      const shouldScroll = isAtBottom() || force
      if (shouldScroll || messages.value.length < 5) {
        el.scrollTop = el.scrollHeight
      }
      notifySeen()
    }
  })
}

function isAtBottom() {
  const el = container.value
  return el && el.scrollHeight - el.scrollTop - el.clientHeight < 100
}

function scrollToUnreadSeparator() {
  nextTick(() => {
    if (unreadSeparatorIndex.value == null || unreadSeparatorIndex.value < 0) return
    const allElems = container.value?.querySelectorAll('.fade-in')
    const target = allElems?.[unreadSeparatorIndex.value]
    if (target) {
      target.scrollIntoView({ behavior: 'auto', block: 'center' })
    }
  })
}

function notifySeen() {
  chatStore.resetUnreadCount(props.chatId)
  ChatSocketService.notifySeen(props.chatId, auth.userId)
}

const typingParticipants = computed(() => {
  const typing = chatStore.typing[props.chatId] || new Set()
  return chat.value?.participantIds
      ?.filter(id => typing.has(id) && id !== auth.userId)
      .map(id => userStore.users[id])
      .filter(Boolean) || []
})

function computeUnreadSeparatorIndex() {
  const lastSeen = chat.value?.lastReadTimestamps?.[auth.userId]
  if (!lastSeen) return
  const index = messages.value.findIndex(m => new Date(m.timestamp) > new Date(lastSeen))
  unreadSeparatorIndex.value = index >= 0 ? index : null
}

function seenMarkersAtIndex(index) {
  const currentMsg = messages.value?.[index]
  if (!currentMsg || !chat.value?.participantIds) return []

  const currentTime = new Date(currentMsg.timestamp)

  return chat.value.participantIds
      .filter(id => id !== auth.userId)
      .filter(id => {
        const seenTime = new Date(chat.value?.lastReadTimestamps?.[id] || 0)
        const nextMsg = messages.value?.[index + 1]
        return currentTime <= seenTime && (!nextMsg || new Date(nextMsg.timestamp) > seenTime)
      })
      .map(id => userStore.users[id])
      .filter(Boolean)
}

function handleKey(e) {
  const value = e.target.value.trim()

  if ((e.key === 'Backspace' || e.key === 'Enter') && value.length > 0) {
    ChatSocketService.notifyTyping(props.chatId, false)
    clearTimeout(typingTimeout)
  } else if (value.length > 0) {
    ChatSocketService.notifyTyping(props.chatId, true)

    clearTimeout(typingTimeout)
    typingTimeout = setTimeout(() => {
      ChatSocketService.notifyTyping(props.chatId, false)
    }, 2000)
  }
}

watch(typingParticipants, (newVal, oldVal) => {
  if (newVal.length && newVal.length !== oldVal.length) scrollToBottom()
})

watch(() => messages.value?.length ?? 0,
    (newLen, oldLen) => {
      if (newLen > oldLen) {
        scrollToBottom()
      }
    }
)

onMounted(async () => {
  loading.value = true
  try {
    if (!chat.value) {
      await chatStore.fetchChat(props.chatId)
    }
    chatMessageService.reset(props.chatId)
    await ChatMessageService.loadMessages(props.chatId)
    computeUnreadSeparatorIndex()
    await nextTick()
    scrollToUnreadSeparator()
  } catch (e) {
    console.error('Failed to load chat:', e)
    error.value = 'Failed to load chat.'
  } finally {
    loading.value = false
  }
})
</script>




<style scoped>
.chat-room {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: #fff;
}

.top-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #f8f8f8;
  padding: 0.75rem 1rem;
  border-bottom: 1px solid #ddd;
}

.back-button {
  font-size: 1.25rem;
  background: none;
  border: none;
  cursor: pointer;
}

.event-info {
  font-size: 0.85rem;
  font-weight: bold;
  color: var(--primary-color);
}

.messages {
  flex: 1;
  overflow-y: auto;
  padding: 1rem;
  display: flex;
  flex-direction: column;
}

.input-row {
  display: flex;
  padding: 0.75rem 1rem;
  background: #fff;
  border-top: 1px solid #ddd;
  align-items: center;
  gap: 0.75rem;
}

.chat-input {
  flex: 1;
  padding: 0.6rem 1rem;
  font-size: 1rem;
  border: 1px solid #ccc;
  border-radius: 24px;
  outline: none;
  background: #fafafa;
}

.send-button {
  background: var(--primary-color);
  color: white;
  border: none;
  font-size: 1.2rem;
  padding: 0.6rem 1rem;
  border-radius: 50%;
  cursor: pointer;
}

.inactive-warning {
  text-align: center;
  color: #999;
  padding: 1rem;
  font-size: 0.95rem;
}

.unread-separator {
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 1rem 0;
  color: #666;
  font-size: 0.75rem;
  font-weight: 500;
  position: relative;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.unread-separator::before,
.unread-separator::after {
  content: "";
  flex: 1;
  height: 1px;
  background: #ccc;
  margin: 0 12px;
  opacity: 0.4;
}


.no-messages-placeholder {
  text-align: center;
  color: #888;
  font-style: italic;
  margin: 2rem 0;
}


@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.fade-in {
  animation: fadeInUp 0.3s ease both;
}

.typing-indicator {
  margin-top: 0.5rem;
  margin-left: 0.5rem;
  display: flex;
  gap: 4px;
  height: 16px;
  align-items: center;
}

.typing-dot {
  width: 6px;
  height: 6px;
  background-color: #bbb;
  border-radius: 50%;
  animation: blink 1.4s infinite ease-in-out both;
}

.typing-dot:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-dot:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes blink {
  0%, 80%, 100% {
    opacity: 0;
    transform: scale(0.8);
  }
  40% {
    opacity: 1;
    transform: scale(1);
  }
}

</style>

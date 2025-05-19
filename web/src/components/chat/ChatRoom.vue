<template>
  <div class="chat-room">
    <div class="top-bar">
      <button class="back-button" @click="$emit('back')">←</button>
      <span class="chat-title">Chat with {{ chat?.title }}</span>
      <div class="event-info" v-if="chat?.active">
        <!-- Placeholder for event title or status -->
        <span class="event-label">Event Info</span>
      </div>
    </div>

    <div class="messages" ref="container" @scroll="handleScroll">
      <div v-if="messages.length === 0" class="no-messages-placeholder">
        This is the beginning of your conversation. Say hi 👋
      </div>
      <div v-for="(msg, idx) in messages" :key="msg.id" class="fade-in">
        <div v-if="idx === unreadSeparatorIndex" class="unread-separator">Unread messages</div>
        <ChatMessage :chat="chat" :message="msg" :currentUserId="auth.userId" />
        <SeenMarker :users="seenMarkersAtIndex(idx)" :isMine="messages[idx]?.senderId === auth.userId"/>
      </div>
      <TypingBubble v-for="user in typingParticipants" :key="user.id" :user="user" :isMine="user.id === auth.userId" />
    </div>
    <form class="input-row" @submit.prevent="send" v-if="chat?.active">
      <input
          v-model="text"
          type="text"
          class="chat-input"
          placeholder="Type a message..."
          @keydown="handleKey"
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
import ChatMessageService from '@/services/chat/ChatMessageService.js'
import ChatMessage from '@/components/chat/ChatMessage.vue'
import SeenMarker from '@/components/chat/SeenMarker.vue'
import TypingBubble from '@/components/chat/TypingBubble.vue'
import {useUserStore} from "@/store/userStore.js";

const props = defineProps({ chat: Object })
const container = ref()
const text = ref('')
const chatStore = useChatStore()
const userStore = useUserStore()
const auth = useAuthStore()

const chat = computed(() => chatStore.chats.find(c => c.id === props.chat.id))
const messages = computed(() => chatStore.messages[props.chat.id] || [])
const unreadSeparatorIndex = ref(null)

let typingTimeout = null

function send() {
  if (!text.value.trim()) return
  ChatSocketService.sendMessage(props.chat.id, text.value)
  text.value = ''
}


function handleScroll() {
  if (container.value.scrollTop === 0) {
    ChatMessageService.loadMessages(props.chat.id, { prepend: true })
  }
  notifySeen()
}

function scrollToBottom(force = false) {
  nextTick(() => {
    const el = container.value
    if (el) {
      const shouldScroll = isAtBottom() || force
      if (shouldScroll || messages.value.length < 5) {
        el.scrollTop = el.scrollHeight
      }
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
  ChatSocketService.notifySeen(props.chat.id, auth.userId)
}

const typingParticipants = computed(() => {
  const typing = chatStore.typing[props.chat.id] || new Set()
  return chat.value?.participantIds
      ?.filter(id => typing.has(id) && id !== auth.userId)
      .map(id => userStore.users[id])
      .filter(Boolean) || []
})

function computeUnreadSeparatorIndex() {
  const lastSeen = chat.value?.lastReadTimestamps?.[auth.userId]
  unreadSeparatorIndex.value = messages.value.findIndex(m => new Date(m.timestamp) > new Date(lastSeen))
}

function seenMarkersAtIndex(index) {
  const currentMsg = messages.value?.[index]
  if (!currentMsg || !chat.value?.participantIds) return []

  const currentTime = new Date(currentMsg.timestamp)

  return chat.value.participantIds
      .filter(id => id !== auth.userId)
      .filter(id => {
        const seenTime = new Date(chat.value.lastReadTimestamps?.[id] || 0)
        const nextMsg = messages.value?.[index + 1]
        return currentTime <= seenTime && (!nextMsg || new Date(nextMsg.timestamp) > seenTime)
      })
      .map(id => userStore.users[id])
      .filter(Boolean)
}

function handleKey(e) {
  const value = e.target.value.trim()

  if ((e.key === 'Backspace' || e.key === 'Enter') && value.length > 0) {
    ChatSocketService.notifyTyping(props.chat.id, false)
    clearTimeout(typingTimeout)
  } else if (value.length > 0) {
    ChatSocketService.notifyTyping(props.chat.id, true)

    clearTimeout(typingTimeout)
    typingTimeout = setTimeout(() => {
      ChatSocketService.notifyTyping(props.chat.id, false)
    }, 2000)
  }
}

watch(typingParticipants, (newVal, oldVal) => {
  if (newVal.length && newVal.length !== oldVal.length) scrollToBottom()
})

watch(() => messages.value.length, (newLen, oldLen) => {
  if (newLen > oldLen) {
    scrollToBottom()
  }
})

onMounted(async () => {
  ChatMessageService.reset(props.chat.id)
  await ChatMessageService.loadMessages(props.chat.id)
  computeUnreadSeparatorIndex()
  scrollToUnreadSeparator()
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

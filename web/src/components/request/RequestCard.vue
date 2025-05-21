<template>
  <div v-if="request" class="request-card">
    <div class="event-emoji-icon">{{ icon }}</div>

    <div class="info">
      <div class="title">{{ request.eventTitle }}</div>

      <div class="subtitle">
        <span v-if="type === 'received'">
          <strong>{{ request.requesterName }}</strong> invited you
        </span>
        <span v-else>
          You invited <strong>{{ request.recipientName }}</strong>
        </span>
      </div>

      <div class="meta">
        <span class="tag">{{ request.type }}</span>
        <span class="status" :class="statusClass">{{ request.status }}</span>
      </div>

      <div class="actions">
        <button @click="router.push({ name: 'chat-room', params: { chatId: chatId } })">Chat</button>
        <button @click="router.push({ name: 'map-event-info', params: { eventId: request.eventId } })">Map</button>

        <button
            v-if="type === 'sent' && request.status === 'PENDING'"
            class="cancel"
            @click="cancelRequest(request.id)"
        >
          Cancel
        </button>

        <template v-if="type === 'received' && request.status === 'PENDING'">
          <button class="accept" @click="acceptRequest(request.id)">Accept</button>
          <button class="decline" @click="declineRequest(request.id)">Decline</button>
        </template>
      </div>
    </div>
  </div>
</template>


<script setup>
import {computed, onMounted, ref} from "vue";
import router from "@/router/index.js";
import {acceptRequest, cancelRequest, declineRequest} from "@/services/RequestService.js";
import {useRequestStore} from "@/store/requestStore.js";
import chatService from "@/services/chat/ChatService.js";
import {useUserStore} from "@/store/userStore.js";
import {useEventStore} from "@/store/eventStore.js";

const props = defineProps({
  requestId: Number,
  type: String
})

const requestStore = useRequestStore()
const userStore = useUserStore()
const eventStore = useEventStore()

const request = computed(() => requestStore.requests[props.requestId])
const chatId = ref(null)
const loading = ref(false)
const error = ref(null)

const otherUserId = computed(() => {
  if (!request.value) return null
  return props.type === 'received' ? request.value.requesterId : request.value.recipientId
})

const event = computed(() => eventStore.events[request.value?.eventId])
const icon = computed(() => event.value?.emoji || '🎉') // fallback emoji

onMounted(async () => {
  if (!request.value) return

  loading.value = true
  try {
    // Load user if needed
    const userId = otherUserId.value
    if (userId && !userStore.users[userId]) {
      await userStore.fetchUser(userId)
    }

    // Load event if needed
    const eid = request.value.eventId
    if (eid && !eventStore.events[eid]) {
      await eventStore.fetchEvent(eid)
    }

    // Fetch chat
    chatId.value = await chatService.findChatWithUser(userId)
  } catch (e) {
    console.error(e)
    error.value = 'Failed to load data'
  } finally {
    loading.value = false
  }
})

const statusClass = computed(() => {
  switch (request.value?.status) {
    case 'PENDING': return 'status-pending'
    case 'ACCEPTED': return 'status-accepted'
    case 'DENIED': return 'status-denied'
    default: return ''
  }
})
</script>


<style scoped>
.request-card {
  display: flex;
  background: white;
  border: 1px solid #ddd;
  border-radius: 12px;
  padding: 12px;
  margin-bottom: 10px;
  box-shadow: 0 2px 6px rgba(0,0,0,0.05);
}

.event-emoji-icon {
  width: 48px;
  height: 48px;
  font-size: 28px;
  background: white;
  border: 2px solid #ffc107;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
}

.info {
  flex: 1;
}

.title {
  font-weight: bold;
  font-size: 16px;
  margin-bottom: 4px;
}

.subtitle {
  font-size: 14px;
  color: #666;
  margin-bottom: 6px;
}

.meta {
  display: flex;
  gap: 10px;
  margin-bottom: 6px;
  font-size: 13px;
}

.tag {
  background: #eee;
  padding: 2px 6px;
  border-radius: 6px;
  text-transform: lowercase;
}

.status {
  padding: 2px 6px;
  border-radius: 6px;
}

.status-pending {
  background: #fff3cd;
  color: #856404;
}
.status-accepted {
  background: #d4edda;
  color: #155724;
}
.status-denied {
  background: #f8d7da;
  color: #721c24;
}

.actions {
  display: flex;
  gap: 8px;
  margin-top: 6px;
}

.actions .accept {
  background-color: #d4edda;
  color: #155724;
}

.actions .decline {
  background-color: #f8d7da;
  color: #721c24;
}

.actions button {
  padding: 4px 10px;
  font-size: 13px;
  border: none;
  border-radius: 6px;
  background-color: #f0f0f0;
  cursor: pointer;
}

.actions .cancel {
  background-color: #ffe1e1;
  color: #b10000;
}
</style>

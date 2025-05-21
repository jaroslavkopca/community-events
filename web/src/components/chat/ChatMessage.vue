<template>
  <div v-if="chat" :class="['msg-wrapper', isMine ? 'outgoing' : 'incoming']">
    <div class="avatar">
      {{ chat?.title?.charAt(0)?.toUpperCase() || '?' }}
    </div>
    <div class="msg-group">
      <div class="timestamp">{{ formatTime(message.timestamp) }}</div>
      <div class="msg-bubble">
        <div class="msg-content">{{ message.content }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import {computed} from 'vue'

const props = defineProps({
  chat: Object,
  message: Object,
  currentUserId: [String, Number]
})

const isMine = computed(() => props.message.senderId === props.currentUserId)

function formatTime(ts) {
  const date = new Date(ts)
  return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
}
</script>

<style scoped>
.msg-wrapper {
  display: flex;
  align-items: flex-end;
  margin: 0.5rem 0;
  width: 100%;
}


.incoming {
  flex-direction: row;
  align-self: flex-start;
}

.outgoing {
  flex-direction: row-reverse;
  align-self: flex-end;
}

.msg-group {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.outgoing .msg-group {
  align-items: flex-end;
}

.timestamp {
  font-size: 0.65rem;
  color: #999;
  margin-bottom: 0.25rem;
}

.msg-bubble {
  background-color: #fff;
  padding: 0.6rem 1rem;
  border-radius: 18px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  max-width: 240px;
  word-break: break-word;
  margin-right: 1rem;
}

.incoming .msg-bubble {
  background-color: #f1f1f1;
}

.outgoing .msg-bubble {
  background-color: #d9fdd3;
}

.msg-content {
  font-size: 0.95rem;
  color: #222;
}

.msg-status {
  font-size: 0.75rem;
  margin-top: 2px;
  color: #888;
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
</style>

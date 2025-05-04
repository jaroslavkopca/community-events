<template>
  <div :class="['msg-wrapper', isMine ? 'outgoing' : 'incoming']">
    <img class="avatar" :src="message.avatarUrl || '/default-avatar.png'" alt="avatar" />
    <div class="msg-bubble">
      <div class="msg-user">{{ message.sender.username || 'User' }}</div>
      <div class="msg-content">{{ message.content }}</div>
    </div>
  </div>
</template>

<script setup>
import {computed} from 'vue'

const props = defineProps({
  message: {
    type: Object,
    required: true
  },
  currentUserId: {
    type: [String, Number],
    required: true
  }
})

const isMine = computed(() => props.message.sender.id === props.currentUserId)
</script>

<style scoped>
.msg-wrapper {
  display: flex;
  margin-bottom: 0.75rem;
  align-items: flex-start;
  max-width: 85%;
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
</style>

<template>
  <div :class="['typing-message', isMine ? 'mine' : 'other']">

    <div class="avatar">
      <img :src="user.avatarUrl || '/default-avatar.png'" :alt="user.username" />
    </div>
    <div class="msg-bubble">
      <span class="dot" v-for="n in 3" :key="n"></span>
    </div>
  </div>
</template>

<script setup>
defineProps({
  user: Object,
  isMine: Boolean
})
</script>

<style scoped>
.typing-message {
  display: flex;
  align-items: flex-end;
  margin: 0.4rem 0;
}

.typing-message.mine {
  flex-direction: row-reverse;
  justify-content: flex-end;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  overflow: hidden;
  margin: 0 0.5rem;
  flex-shrink: 0;
  background: #eee;
  border: 1px solid #ddd;
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.msg-bubble {
  background-color: #f2f2f2;
  padding: 0.5rem 1rem;
  border-radius: 20px;
  min-width: 52px;
  height: 26px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.typing-message.mine .msg-bubble {
  background-color: var(--primary-color);
}

.dot {
  width: 6px;
  height: 6px;
  background-color: #999;
  border-radius: 50%;
  animation: blink 1.4s infinite ease-in-out both;
}

.typing-message.mine .dot {
  background-color: white;
}

.dot:nth-child(2) {
  animation-delay: 0.2s;
}

.dot:nth-child(3) {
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

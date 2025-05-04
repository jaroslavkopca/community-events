<!-- components/chat/SeenMarker.vue -->
<template>
  <div :class="['seen-marker', isMine ? 'right' : 'left']" v-if="users.length">
  <img
        v-for="user in users"
        :key="user.id"
        :src="user.avatarUrl || '/default-avatar.png'"
        class="seen-avatar"
        :alt="user.username"
        :title="user.username"
    />
  </div>
</template>

<script setup>
defineProps({
  users: Array,
  isMine: Boolean
})

</script>

<style scoped>
.seen-avatar {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 0 0 0 1px white;
  position: relative;
  cursor: default;
}

.seen-avatar:hover::after {
  content: 'seen';
  position: absolute;
  bottom: 120%;
  left: 50%;
  transform: translateX(-50%);
  background: #333;
  color: white;
  padding: 2px 6px;
  font-size: 10px;
  border-radius: 4px;
  white-space: nowrap;
  opacity: 1;
  pointer-events: none;
  z-index: 10;
}

.seen-avatar::after {
  content: '';
  opacity: 0;
  transition: opacity 0.2s;
}

.seen-marker {
  display: flex;
  gap: 4px;
  margin: 0.2rem 0.5rem 0.2rem 0.5rem;
}

.seen-marker.right {
  justify-content: flex-end;
}

.seen-marker.left {
  justify-content: flex-start;
}

</style>

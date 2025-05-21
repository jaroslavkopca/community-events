<template>
  <button
      v-if="!auth.isParticipant"
      class="fab-button"
      @click="handleClick">
    🎉
  </button>
</template>

<script setup>
import {useAuthStore} from '@/auth/auth.js'
import {useRouter} from 'vue-router'

const auth = useAuthStore()
const router = useRouter()

function handleClick() {
  if (auth.isOrganizer) {
    router.push({ name: 'map-event-organizer' })
  } else {
    router.push({ name: 'map-event-create' })
  }
}
</script>

<style scoped>
.fab-button {
  position: fixed;
  bottom: 36px;
  left: 50%;
  transform: translateX(-50%);
  width: 58px;
  height: 58px;
  border-radius: 50%;
  background: var(--primary-color, #ffc107);
  color: white;
  font-size: 22px;
  font-weight: bold;
  border: none;
  display: flex;
  justify-content: center;
  align-items: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transition: transform 0.2s ease, background-color 0.2s ease;
  z-index: 999;
}

.fab-button:hover {
  transform: translateX(-50%) scale(1.1);
  background-color: var(--hover-color, #ffb300);
}
</style>

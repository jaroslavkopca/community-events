<template>
  <div style="position: relative; display: inline-block;">
    <img
        :src="avatarUrl || defaultAvatar"
        alt="User Avatar"
        class="avatar"
        :style="{ width: size + 'px', height: size + 'px' }"
    />
    <div v-if="auth.status === 'PUBLIC' || auth.isOrganizer || auth.isParticipant" class="status-indicator" />
  </div>
</template>

<script setup>
import {useAuthStore} from '@/auth/auth.js'
import defaultAvatar from '@/assets/default-avatar.png'

const auth = useAuthStore()

const props = defineProps({
  avatarUrl: String,
  size: {
    type: [Number, String],
    default: 48
  }
})
</script>

<style scoped>
.avatar {
  border-radius: 50%;
  border: 2px solid #ffc107;
  object-fit: cover;
}

.status-indicator {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #4caf50;
  border: 2px solid white;
}
</style>

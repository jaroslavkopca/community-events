<template>
  <button class="account-button" @click="$emit('click')">
    <img
        :src="internalAvatarUrl"
        alt="Avatar"
        class="avatar"
        @error="onImageError"
    />
    <div v-if="auth.status === 'PUBLIC'" class="status-indicator" />
  </button>
</template>


<script setup>
import {ref} from 'vue'
import defaultAvatar from '@/assets/default-avatar.png'
import {useAuthStore} from "@/auth/auth.js";

const DEFAULT_AVATAR = defaultAvatar
const auth = useAuthStore();
const internalAvatarUrl = ref(auth.avatar || DEFAULT_AVATAR)

function onImageError() {
  internalAvatarUrl.value = DEFAULT_AVATAR
}
</script>


<style scoped>
.account-button {
  position: absolute;
  top: 16px;
  right: 16px;
  background: white;
  border: 2px solid var(--primary-color);
  border-radius: 50%;
  padding: 4px;
  cursor: pointer;
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.avatar {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
}

.status-indicator {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #4caf50; /* green dot */
  border: 2px solid white;
}
</style>

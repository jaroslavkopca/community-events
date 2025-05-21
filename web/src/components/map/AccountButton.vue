<template>
    <button class="account-button" @click="router.push({ name: 'map-account-modal' })">
      <UserAvatar :avatar-url="auth.avatarUrl" size="64" />
  </button>
</template>


<script setup>
import {useRouter} from 'vue-router'
import {ref} from 'vue'
import defaultAvatar from '@/assets/default-avatar.png'
import {useAuthStore} from '@/auth/auth.js'
import UserAvatar from "@/components/ui/UserAvatar.vue";

const auth = useAuthStore()
const DEFAULT_AVATAR = defaultAvatar
const internalAvatarUrl = ref(auth.avatarUrl || DEFAULT_AVATAR)
const router = useRouter()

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

</style>

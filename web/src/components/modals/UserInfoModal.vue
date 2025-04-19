<template>
  <div class="overlay">
    <div class="modal">
      <div class="avatar-wrapper">
        <img :src="user.avatarUrl || '/default-avatar.png'" class="avatar" />
      </div>
      <h3>{{ user.name }}</h3>
      <p>Status: {{ user.status }}</p>

      <button
          v-if="canInvite"
          @click="invite"
          class="invite-btn"
      >
        Invite to Event
      </button>

      <button class="close-btn" @click="$emit('close')">Close</button>
    </div>
  </div>
</template>

<script setup>
import api from '@/auth/axios.js'

const props = defineProps({ user: Object, canInvite: Boolean })
const emit = defineEmits(['close'])

const invite = async () => {
  try {
    await api.post('/api/core/request/invite', {
      receiverId: props.user.id
    })
    alert('Invitation sent!')
  } catch (err) {
    console.error('Failed to invite', err)
  }
}
</script>

<style scoped>
.overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}
.modal {
  background: white;
  border-radius: 12px;
  padding: 20px;
  width: 320px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.2);
  text-align: center;
}
.avatar-wrapper {
  margin-bottom: 12px;
}
.avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  border: 2px solid #ffc107;
}
.invite-btn {
  background: #ffc107;
  padding: 10px;
  width: 100%;
  border: none;
  border-radius: 8px;
  font-weight: bold;
  margin: 16px 0;
  cursor: pointer;
}
.close-btn {
  background: #eee;
  padding: 8px;
  width: 100%;
  border: none;
  border-radius: 8px;
  cursor: pointer;
}
</style>

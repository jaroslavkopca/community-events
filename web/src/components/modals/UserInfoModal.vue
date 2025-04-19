<template>
  <BaseModal :title="user.name" @close="$emit('close')">
    <div class="avatar-wrapper">
      <img :src="user.avatarUrl || '/default-avatar.png'" class="avatar" />
    </div>

    <p>Status: {{ user.status }}</p>

    <button
        v-if="canInvite"
        @click="invite"
        class="invite-btn"
    >
      Invite to Event
    </button>
  </BaseModal>
</template>

<script setup>
import BaseModal from '@/components/shared/BaseModal.vue'
import { inviteUser } from '@/services/userService.js'

const props = defineProps({ user: Object, canInvite: Boolean })
const emit = defineEmits(['close'])

const invite = async () => {
  try {
    await inviteUser(props.user.id)
    alert('Invitation sent!')
  } catch (err) {
    console.error('Failed to invite', err)
  }
}
</script>

<style scoped>
.avatar-wrapper {
  margin-bottom: 12px;
  text-align: center;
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
</style>

<template>
  <BaseModal :title="user.username">
      <UserAvatar :avatar-url="user.avatarUrl" size="64" />
      <UserStatusTag :status="user.status" />
      <InviteButton @click="invite">Invite to Event</InviteButton>
  </BaseModal>
</template>

<script setup>
import {defineProps} from 'vue'
import BaseModal from '@/components/modals/BaseModal.vue'
import UserAvatar from '@/components/ui/UserAvatar.vue'
import UserStatusTag from '@/components/ui/UserStatusTag.vue'
import {inviteUser} from '@/services/UserService.js'
import InviteButton from "@/components/buttons/InviteButton.vue";

const props = defineProps({
  user: Object,
  canInvite: Boolean
})

const invite = async () => {
  try {
    await inviteUser(props.user.id)
    alert('Invitation sent!')
  } catch (err) {
    console.error('Failed to invite user:', err)
  }
}
</script>

<style scoped>

</style>

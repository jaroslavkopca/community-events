<template>
  <BaseModal :title="title" @close="$emit('cancel')">
    <p class="msg">{{ message }}</p>
    <div class="footer">
      <DangerButton @click="$emit('confirm')">Yes</DangerButton>
      <SecondaryButton @click="$emit('cancel')">Cancel</SecondaryButton>
    </div>
  </BaseModal>
</template>

<script setup>
import BaseModal from './BaseModal.vue'
import DangerButton from './DangerButton.vue'
import SecondaryButton from './SecondaryButton.vue'

defineProps({
  title: String,
  message: String
})
</script>

<style scoped>
.msg {
  margin: 1rem 0;
  font-size: 15px;
}
.footer {
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
}
</style>

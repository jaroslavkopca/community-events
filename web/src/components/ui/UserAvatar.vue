<template>
  <img
      :src="avatarUrl || '/default-avatar.png'"
      alt="User Avatar"
      class="avatar"
  />
</template>

<script setup>
defineProps({
  avatarUrl: String
})
</script>

<style scoped>
.avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  border: 2px solid #ffc107;
}
</style>

<template>
  <img
      :src="user.avatarUrl || defaultAvatar"
      @error="onAvatarError"
      class="avatar"
      alt="User avatar"
  />
</template>

<script setup>
const defaultAvatar = '/img/default-avatar.png'

const onAvatarError = (event) => {
  event.target.src = defaultAvatar
}
</script>

<style scoped>
.avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
}
</style>

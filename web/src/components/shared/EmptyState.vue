<template>
  <div class="empty-state">
    <img v-if="icon" :src="icon" class="icon" />
    <p class="message">{{ message }}</p>
  </div>
</template>

<script setup>
defineProps({
  message: { type: String, required: true },
  icon: { type: String, default: '' }
})
</script>

<style scoped>
.empty-state {
  padding: 1.5rem;
  text-align: center;
  color: #777;
}
.icon {
  width: 48px;
  height: 48px;
  margin-bottom: 0.5rem;
}
.message {
  font-size: 14px;
}
</style>

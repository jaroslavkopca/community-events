<template>
  <div class="section-title">
    <slot name="icon" />
    <h2>{{ title }}</h2>
  </div>
</template>

<script setup>
defineProps({ title: String })
</script>

<style scoped>
.section-title {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 1rem;
}

.section-title h2 {
  font-size: 18px;
  color: #333;
}
</style>

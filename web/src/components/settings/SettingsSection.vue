<template>
  <section class="settings-section">
    <h3>{{ title }}</h3>
    <div class="content">
      <slot />
    </div>
  </section>
</template>

<script setup>
defineProps({ title: String })
</script>

<style scoped>
.settings-section {
  margin-bottom: 1.5rem;
}
.settings-section h3 {
  margin-bottom: 0.5rem;
  font-size: 16px;
  color: #333;
}
.content {
  background: white;
  padding: 1rem;
  border-radius: 10px;
  box-shadow: 0 2px 6px rgba(0,0,0,0.05);
}
</style>

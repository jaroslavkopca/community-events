<template>
  <div class="setting-row">
    <span class="label">{{ label }}</span>
    <slot />
  </div>
</template>

<script setup>
defineProps({ label: String })
</script>

<style scoped>
.setting-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.6rem 0;
  border-bottom: 1px solid #eee;
}
.label {
  font-weight: 500;
}
</style>

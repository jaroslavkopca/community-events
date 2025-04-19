<template>
  <img :src="`/icons/${name}.svg`" :alt="alt || name" class="icon" />
</template>

<script setup>
defineProps({
  name: { type: String, required: true },
  alt: String
})
</script>

<style scoped>
.icon {
  width: 24px;
  height: 24px;
}
</style>

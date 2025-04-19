<template>
  <span :class="['status-tag', statusClass]">{{ status }}</span>
</template>

<script setup>
defineProps({
  status: String
})

const statusClass = {
  LOOKING: 'tag-looking',
  ORGANIZING: 'tag-organizing',
  OFFLINE: 'tag-offline'
}
</script>

<style scoped>
.status-tag {
  padding: 0.2rem 0.5rem;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.tag-looking {
  background: #e1f5fe;
  color: #039be5;
}

.tag-organizing {
  background: #fff3e0;
  color: #fb8c00;
}

.tag-offline {
  background: #eee;
  color: #777;
}
</style>

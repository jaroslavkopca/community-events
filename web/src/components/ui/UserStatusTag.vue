<template>
  <span :class="['status-tag', statusClass[status] ?? '']">
    {{ status }}
  </span>
</template>

<script setup>
defineProps({ status: String })

const statusClass = {
  PUBLIC: 'bg-yellow-100 text-yellow-800 border-yellow-300',
  ORGANIZING: 'bg-orange-100 text-orange-800 border-orange-300',
  OFFLINE: 'bg-gray-200 text-gray-600 border-gray-300'
}
</script>

<style scoped>
.status-tag {
  padding: 4px 8px;
  font-size: 12px;
  font-weight: 500;
  border: 1px solid;
  border-radius: 8px;
}
</style>

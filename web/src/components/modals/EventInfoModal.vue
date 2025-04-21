<template>
  <BaseModal :title="event.title" @close="$emit('close')">
    <p class="category">{{ categoryEmoji(event.category) }} {{ event.category }}</p>
    <p class="desc">{{ event.description }}</p>

    <div class="info-row">
      <span class="label">Visibility:</span>
      <span>{{ event.visibility }}</span>
    </div>
  </BaseModal>
</template>

<script setup>
import BaseModal from '@/components/modals/BaseModal.vue'

const props = defineProps({ event: Object })
const categoryEmoji = (cat) => ({
  PARTY: '🎉',
  HOBBY: '🎨',
  SPORTS: '🏀',
  SOCIAL: '🧑‍🤝‍🧑'
})[cat] || '📍'
</script>

<style scoped>
.category {
  font-weight: bold;
  margin-bottom: 10px;
}
.desc {
  margin-bottom: 12px;
}
.info-row {
  display: flex;
  justify-content: space-between;
  margin: 8px 0;
}
.label {
  font-weight: bold;
}
</style>

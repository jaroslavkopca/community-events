<template>
  <div class="overlay">
    <div class="modal">
      <h3>{{ event.title }}</h3>
      <p class="category">{{ categoryEmoji(event.category) }} {{ event.category }}</p>
      <p class="desc">{{ event.description }}</p>

      <div class="info-row">
        <span class="label">Visibility:</span>
        <span>{{ event.visibility }}</span>
      </div>

      <button class="close-btn" @click="$emit('close')">Close</button>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({ event: Object })
const emit = defineEmits(['close'])

const categoryEmoji = (cat) => ({
  PARTY: '🎉',
  HOBBY: '🎨',
  SPORTS: '🏀',
  SOCIAL: '🧑‍🤝‍🧑'
})[cat] || '📍'
</script>

<style scoped>
.overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}
.modal {
  background: white;
  border-radius: 12px;
  padding: 20px;
  width: 320px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.2);
}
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
.close-btn {
  margin-top: 20px;
  width: 100%;
  background: #ffc107;
  border: none;
  padding: 8px 0;
  border-radius: 8px;
  cursor: pointer;
  font-weight: bold;
}
</style>

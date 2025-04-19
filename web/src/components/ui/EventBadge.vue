<template>
  <span :class="['badge', category.toLowerCase()]">
    {{ categoryEmoji[category] }} {{ category }}
  </span>
</template>

<script setup>
const props = defineProps({
  category: String
})

const categoryEmoji = {
  PARTY: '🎉',
  HOBBY: '🎨',
  SPORTS: '🏀',
  SOCIAL: '🧑‍🤝‍🧑'
}
</script>

<style scoped>
.badge {
  font-size: 13px;
  padding: 0.2rem 0.6rem;
  border-radius: 8px;
  background: #eee;
  display: inline-block;
}
</style>

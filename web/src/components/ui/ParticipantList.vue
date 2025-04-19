<template>
  <div class="participant-list">
    <p v-if="!participants?.length" class="empty">No participants yet</p>
    <ul>
      <li v-for="p in participants" :key="p.id">
        {{ p.name || p.username }}
      </li>
    </ul>
  </div>
</template>

<script setup>
defineProps({
  participants: Array
})
</script>

<style scoped>
.participant-list {
  margin-top: 1rem;
}

.empty {
  font-size: 13px;
  color: #888;
}

ul {
  list-style: none;
  padding: 0;
}

li {
  background: #f5f5f5;
  margin-bottom: 0.4rem;
  padding: 0.4rem 0.6rem;
  border-radius: 4px;
}
</style>

<template>
  <nav class="bottom-nav">
    <button
        class="nav-button"
        :class="{ active: currentView === 'map' }"
        @click="goTo('map')"
    >
      <span class="icon">🗺️</span>
      <span class="label">Map</span>
    </button>

    <button
        class="nav-button"
        :class="{ active: currentView === 'messages' }"
        @click="goTo('messages')"
    >
      <span class="icon">💬</span>
      <span class="label">Chat</span>
    </button>
  </nav>
</template>

<script setup>
const props = defineProps({
  currentView: String,
  onNavigate: Function
})

function goTo(view) {
  props.onNavigate?.(view)
}

</script>

<style scoped>
.bottom-nav {
  position: relative;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 72px;
  background: #fffef8;
  border-top: 1px solid var(--border-color);
  --border-radius: 0;
  padding: 0;
  box-shadow: 0 -1px 6px rgba(0, 0, 0, 0.05);
  z-index: 100;
}
.nav-button {
  flex: 1;
  height: 100%;
  border: none;
  background: none;
  font-size: 15px;
  font-weight: 600;
  background-color: var(--primary-color);
  color: var(--text-muted);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background 0.2s, color 0.2s;
}
.nav-button:hover {
  background-color: var(--hover-color);
  color: var(--text-heading);
}
</style>

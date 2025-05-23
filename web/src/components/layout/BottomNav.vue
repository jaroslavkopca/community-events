<template>
  <nav class="bottom-nav">
    <button
        class="nav-button"
        :class="{ active: isMap }"
        @click="goTo('/map')"
    >
      <span class="icon">🗺️</span>
      <span class="label">Map</span>
    </button>

    <button
        class="nav-button"
        :class="{ active: isChat }"
        @click="goTo('/chat')"
    >
      <span class="icon">💬</span>
      <span class="label">Chat</span>
    </button>
  </nav>
</template>

<script setup>
import {useRoute, useRouter} from 'vue-router'
import {computed} from 'vue'

const route = useRoute()
const router = useRouter()

const isMap = computed(() => route.name === 'map')
const isChat = computed(() =>
    route.name === 'chat-home' || route.name === 'chat-room'
)

function goTo(path) {
  if (route.path !== path) {
    router.push(path)
  }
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
  padding: 0;
  box-shadow: 0 -1px 6px rgba(0, 0, 0, 0.05);
  z-index: 100;
}

.nav-button {
  flex: 1;
  height: 100%;
  border: none;
  background: none;
  border-radius: 0;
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

.nav-button.active {
  background-color: var(--hover-color);
  color: var(--text-heading);
}
</style>

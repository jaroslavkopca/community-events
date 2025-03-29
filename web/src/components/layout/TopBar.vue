<template>
  <header class="top-bar">
    <MenuButton @toggle="toggleMenu" />
    <h1 class="app-name">Community Events</h1>
    <button class="profile-btn" @click="goToProfile">👤</button>
  </header>
</template>

<script setup>
  import MenuButton from './MenuButton.vue'
  import {useRouter} from 'vue-router'

  const router = useRouter()

  const goToProfile = () => {
    router.push('/profile')
  }

  const toggleMenu = () => {
    console.log('Menu toggled')
  }
</script>

<style scoped>
  .top-bar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 24px;
    height: 64px;
    width: 100vw; /* ✅ Touch full width */
    background: linear-gradient(
        to right,
        var(--topbar-dark) 0%,
        var(--topbar-light) 50%,
        var(--topbar-dark) 100%
    );
    color: white;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
    position: relative;
    left: 0;
    top: 0;
  }

  .app-name {
    font-size: 20px;
    font-weight: bold;
    color: var(--text-heading);
  }

  .profile-btn {
    background: white;
    color: var(--primary-color);
    font-size: 20px;
    padding: 6px 10px;
    border-radius: 50%;
    border: 2px solid var(--primary-color);
    cursor: pointer;
  }
</style>

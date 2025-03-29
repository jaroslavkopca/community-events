<template>
  <div class="home-page">
    <TopBar />

    <main class="home-main">
      <div class="map-placeholder">Map will go here</div>
    </main>

    <BottomNav />
  </div>
</template>

<script setup>
import TopBar from '../components/layout/TopBar.vue'
import BottomNav from '../components/layout/BottomNav.vue'
</script>

<style scoped>
.home-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
}

.home-main {
  flex: 1;
  background: #fefefe;
  display: flex;
  align-items: center;
  justify-content: center;
}

.map-placeholder {
  font-size: 16px;
  color: #999;
}
</style>

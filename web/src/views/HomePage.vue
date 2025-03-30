<template>
  <div class="home-page">
    <TopBar />

    <main class="home-main">
      <CityMap />
    </main>

    <BottomNav />
  </div>
</template>

<script setup>
import TopBar from "@/components/layout/TopBar.vue";
import BottomNav from "@/components/layout/BottomNav.vue";
import CityMap from "@/components/map/CityMap.vue";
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

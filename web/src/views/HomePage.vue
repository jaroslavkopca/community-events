<template>
  <div class="home-page">
    <TopBar />

    <main class="home-main">
      <CityMap ref="mapRef" />
    </main>

    <BottomNav :mapRef="mapRef" />
  </div>
</template>

<script setup>
import {onMounted, ref} from "vue";
import TopBar from "@/components/layout/TopBar.vue";
import BottomNav from "@/components/layout/BottomNav.vue";
import CityMap from "@/components/map/CityMap.vue";
import UserUpdateService from "@/services/update/UserUpdateService.js";
import TokenUpdateService from "@/services/update/TokenUpdateService.js";

const mapRef = ref(null)

onMounted(() => {
  UserUpdateService.start()
  TokenUpdateService.start()
})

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

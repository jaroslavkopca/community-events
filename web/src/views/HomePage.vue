<script setup>
import TopBar from '@/components/layout/TopBar.vue'
import BottomNav from '@/components/layout/BottomNav.vue'
import TokenUpdateService from '@/services/update/TokenUpdateService.js'
import RequestUpdateService from '@/services/update/RequestUpdateService.js'
import {onMounted} from 'vue'

onMounted(async () => {
  await TokenUpdateService.start()
  await RequestUpdateService.start()
})
</script>

<template>
  <div class="home-page">
    <TopBar />
    <main class="home-main">
      <router-view />
    </main>
    <BottomNav />
  </div>
</template>

<style scoped>
.home-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
}
.home-main {
  flex: 1;
  background: #fefefe;
  overflow: hidden;
}
</style>

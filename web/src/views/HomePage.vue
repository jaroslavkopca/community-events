<script setup>
import {onMounted, ref} from "vue";
import TopBar from "@/components/layout/TopBar.vue";
import BottomNav from "@/components/layout/BottomNav.vue";
import CityMap from "@/components/map/CityMap.vue";
import UserUpdateService from "@/services/update/UserUpdateService.js";
import TokenUpdateService from "@/services/update/TokenUpdateService.js";
import ChatView from "@/views/ChatView.vue";

const currentView = ref("map");
const selectedChatId = ref(null)
const mapRef = ref(null);

function handleNavigate(view) {
  currentView.value = view;
  selectedChatId.value = null;
}

onMounted(() => {
  UserUpdateService.start();
  TokenUpdateService.start();
});
</script>

<template>
  <div class="home-page">
    <TopBar />

    <main class="home-main">
      <CityMap v-if="currentView === 'map'" ref="mapRef" />
      <ChatView v-else />
    </main>
    <BottomNav :mapRef="mapRef" :onNavigate="handleNavigate" :currentView="currentView" />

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
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
</style>

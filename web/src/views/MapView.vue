<template>
  <div class="map-wrapper">
    <div id="map" class="map-container"></div>
    <AccountButton />
    <RequestButton />
    <EventButton />
    <router-view />
  </div>
</template>

<script setup>
import {onBeforeUnmount, onMounted} from 'vue'
import MapService from '@/services/MapService.js'
import MapUpdateService from '@/services/update/MapUpdateService.js'
import AccountButton from '@/components/map/AccountButton.vue'
import EventButton from '@/components/map/EventButton.vue'
import RequestButton from '@/components/map/RequestButton.vue'

onMounted(() => {
  MapService.init()
  MapUpdateService.start()
})
onBeforeUnmount(() => {
  MapService.destroy()
  MapUpdateService.stop()
})
</script>

<style scoped>
.map-wrapper {
  width: 100%;
  height: 100%;
  position: relative;
}
.map-container {
  width: 100%;
  height: 100%;
}
</style>

<template>
  <div class="map-wrapper">
    <div id="map" class="map-container"></div>

    <AccountButton @click="openModal('account')"/>
    <EventButton />
    <MapModal
        v-if="modalType"
        :type="modalType"
        :object="modalObject"
        :extraProps="modalProps"
        @close="closeModal"
    />

    <slot />
  </div>
</template>

<script setup>
import {onBeforeUnmount, onMounted, watch} from 'vue'
import MapService from '@/services/MapService.js'
import AccountButton from '@/components/map/AccountButton.vue'
import MapModal from '@/components/map/MapModal.vue'
import MapUpdateService from "@/services/update/MapUpdateService.js";
import {useModalManager} from "@/components/modals/useModalManager.js";
import EventButton from "@/components/map/EventButton.vue";

const { modalType, modalObject, modalProps, closeModal, openModal } = useModalManager()

onMounted(() => {
  MapService.init()
  MapUpdateService.start()
})
onBeforeUnmount(() => {
  MapUpdateService.stop()
  MapService.destroy()
})

watch(() => MapService.getState().selectedUser, (u) => u && openModal('user', u))
watch(() => MapService.getState().selectedEvent, (e) => e && openModal('event', e))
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

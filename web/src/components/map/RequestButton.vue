<template>
  <button class="request-button" @click="router.push({ name: 'map-request-modal' })">
    <img src="@/assets/request-icon.jpg" alt="Requests" class="icon" />
  </button>
</template>

<script setup>
import {useRouter} from 'vue-router'

const router = useRouter()
</script>

<style scoped>
.request-button {
  position: absolute;
  bottom: 16px;
  right: 16px;
  background: white;
  border: 2px solid var(--primary-color);
  border-radius: 50%;
  padding: 8px;
  width: 48px;
  height: 48px;
  cursor: pointer;
  z-index: 1000;
}
.icon {
  width: 100%;
  height: 100%;
  object-fit: contain;
}
</style>

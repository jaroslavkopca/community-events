<template>
  <button class="request-button" @click="router.push({ name: 'map-request-modal' })" aria-label="Requests">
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
  bottom: 24px;
  right: 24px;
  width: 72px;
  height: 72px;
  background-color: #fffbe6;
  border: 3px solid #ffc107; /* more vibrant yellow */
  border-radius: 50%;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
  padding: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease-in-out;
  cursor: pointer;
  z-index: 1000;
}

.request-button:hover {
  background-color: #ffec99;
  transform: scale(1.1);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.2);
}

.icon {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
  transition: transform 0.2s ease;
}

.request-button:hover .icon {
  transform: scale(1.05);
}
</style>

<template>
  <button class="map-action" @click="$emit('click')">
    <slot />
  </button>
</template>

<style scoped>
.map-action {
  position: absolute;
  bottom: 80px;
  right: 20px;
  background: #ffc107;
  color: black;
  border: none;
  border-radius: 50%;
  width: 56px;
  height: 56px;
  font-size: 24px;
  cursor: pointer;
  box-shadow: 0 4px 16px rgba(0,0,0,0.25);
  z-index: 1000;
}
</style>

<template>
  <button class="close-btn" @click="$emit('click')">
    ✖
  </button>
</template>

<style scoped>
.close-btn {
  background: none;
  border: none;
  font-size: 20px;
  cursor: pointer;
  position: absolute;
  top: 12px;
  right: 12px;
  color: #999;
}
</style>

<template>
  <div class="create-btn" @click="$emit('click')">
    <img src="@/assets/create-icon.svg" alt="Create Event" />
  </div>
</template>

<style scoped>
.create-btn {
  position: absolute;
  top: 16px;
  left: 16px;
  background: #fff;
  border-radius: 50%;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.25);
  padding: 10px;
  cursor: pointer;
  z-index: 1000;
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.create-btn img {
  width: 24px;
  height: 24px;
}
</style>

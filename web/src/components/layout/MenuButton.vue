<template>
  <button class="menu-btn" @click="$emit('toggle')">
    ☰
  </button>
</template>

<style scoped>
  .menu-btn {
    background: none;
    border: none;
    font-size: 24px;
    cursor: pointer;
    color: white;
  }
</style>

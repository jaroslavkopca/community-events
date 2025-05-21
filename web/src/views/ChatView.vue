<template>
  <div class="chat-view">
    <router-view />
  </div>
</template>

<script setup>
import {onBeforeUnmount, onMounted} from 'vue'
import ChatSocketService from '@/services/chat/ChatSocketService.js'
import ChatService from '@/services/chat/ChatService.js'

onMounted(async () => {
  await ChatService.initialize()
  ChatSocketService.connect()
})

onBeforeUnmount(() => {
  ChatSocketService.disconnect()
})
</script>

<style scoped>
.chat-view {
  height: 100%;
  display: flex;
  flex-direction: column;
}
</style>

<template>
  <div class="chat-view">
    <ChatHomeView v-if="!selectedChatId" @open-chat="handleOpenChat" />
    <ChatRoomView v-else :chatId="selectedChatId" @back="selectedChatId = null" />
  </div>
</template>

<script setup>
import {onBeforeUnmount, onMounted, ref} from 'vue'
import {useChatStore} from '@/store/chatStore.js'
import ChatHomeView from '@/views/ChatHomeView.vue'
import ChatRoomView from '@/views/ChatRoomView.vue'
import ChatService from '@/services/chat/ChatSocketService.js'


const chatStore = useChatStore()
const selectedChatId = ref(null)

function handleOpenChat(id) {
  selectedChatId.value = id
}

onMounted(() => {
  ChatService.connect()
  ChatService.onMessage((msg) => {
    chatStore.processIncomingMessage(msg)
  })
})

onBeforeUnmount(() => {
  ChatService.disconnect()
})
</script>

<style scoped>
.chat-view {
  height: 100%;
  display: flex;
  flex-direction: column;
}
</style>

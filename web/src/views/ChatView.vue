<template>
  <div class="chat-view">
    <ChatHome v-if="!selectedChat" :chats="chatStore.chats" @open-chat="handleOpenChat" />
    <ChatRoom v-else :chat="selectedChat" @back="selectedChat = null" />
  </div>
</template>

<script setup>
import {onBeforeUnmount, onMounted, ref} from 'vue'
import {useChatStore} from '@/store/chatStore.js'
import ChatHome from '@/components/chat/ChatHome.vue'
import ChatRoom from '@/components/chat/ChatRoom.vue'
import ChatSocketService from '@/services/chat/ChatSocketService.js'
import ChatService from '@/services/chat/ChatService.js'

const selectedChat = ref(null)
const chatStore = useChatStore()

function handleOpenChat(chat) {
  selectedChat.value = chat
}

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

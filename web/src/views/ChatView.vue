<template>
  <div class="chat-view">
    <ChatHome v-if="!selectedChat" @open-chat="handleOpenChat" />
      <ChatRoom
          v-if="selectedChat"
          :chat="selectedChat"
          @back="selectedChat = null"
      />
  </div>
</template>


<script setup>
import {onBeforeUnmount, onMounted, ref} from 'vue'
import {useChatStore} from '@/store/chatStore.js'
import ChatHome from '@/components/chat/ChatHome.vue'
import ChatRoom from '@/components/chat/ChatRoom.vue'
import ChatService from '@/services/chat/ChatSocketService.js'


const chatStore = useChatStore()
const selectedChat = ref(null)

function handleOpenChat(chat) {
  selectedChat.value = chat
}

onMounted(() => {
  ChatService.connect()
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

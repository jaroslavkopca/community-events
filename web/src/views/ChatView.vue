<template>
  <div class="chat-view">
    <ChatHome v-if="!selectedChatId" @open-chat="handleOpenChat" />
      <ChatRoom
          v-if="selectedChatId"
          :chatId="selectedChatId"
          @back="selectedChatId = null"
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
const selectedChatId = ref(null)

function handleOpenChat(id) {
  selectedChatId.value = id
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

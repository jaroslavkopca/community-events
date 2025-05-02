<script setup>
import {onBeforeUnmount, onMounted, ref} from 'vue'
import ChatService from '@/services/ChatService.js'

const messages = ref([])
const input = ref('')

onMounted(() => {
  ChatService.connect()
  ChatService.onMessage(msg => messages.value.push(msg))
})

onBeforeUnmount(() => {
  ChatService.disconnect()
})

const sendMessage = () => {
  if (input.value.trim()) {
    ChatService.send({ content: input.value })
    input.value = ''
  }
}
</script>

<template>
  <div>
    <div v-for="(msg, idx) in messages" :key="idx">{{ msg.content }}</div>
    <input v-model="input" @keyup.enter="sendMessage" />
    <button @click="sendMessage">Send</button>
  </div>
</template>

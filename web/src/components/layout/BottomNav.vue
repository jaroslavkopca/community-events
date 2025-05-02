<template>
  <nav class="bottom-nav">
    <button class="nav-button" @click="goTo('contacts')">Contacts</button>

    <button class="nav-center" @click="handleCenterClick">
      🎉
    </button>

    <button class="nav-button" @click="goTo('messages')">Messages</button>
  </nav>

  <div v-if="showManualLocation" class="manual-location-form">
    <p>Geolocation unavailable. Please enter your location manually:</p>
    <label>
      Latitude:
      <input v-model="manualLat" type="number" step="0.000001" />
    </label>
    <label>
      Longitude:
      <input v-model="manualLng" type="number" step="0.000001" />
    </label>
    <button @click="submitManualLocation">Submit Location</button>
  </div>
  <div class="debug-chat">
    <h3>🧪 Chat Debug</h3>
    <div class="chat-box">
      <div v-for="(msg, i) in messages" :key="i" class="chat-msg">
        {{ msg.content }}
      </div>
    </div>
    <input v-model="chatInput" @keyup.enter="sendChat" placeholder="Type message..." />
    <button @click="sendChat">Send</button>
  </div>
</template>
<script setup>
import {onBeforeUnmount, onMounted, ref} from 'vue'
import {useAuthStore} from '@/auth/auth.js'
import api from '@/auth/api.js'
import ChatService from '@/services/ChatService.js' // ✅ make sure this is the new WebSocket manager

const messages = ref([])
const chatInput = ref('')

onMounted(() => {
  ChatService.connect((msg) => {
    messages.value.push(msg)
  })
})

onBeforeUnmount(() => {
  ChatService.disconnect()
})

const sendChat = () => {
  if (!chatInput.value.trim()) return
  ChatService.sendMessage(chatInput.value.trim());
  chatInput.value = ''
}

const showManualLocation = ref(false)
  const manualLat = ref(null)
  const manualLng = ref(null)

  const props = defineProps({
    mapRef: Object
  })

  const auth = useAuthStore()

  function handleCenterClick() {
    if (!props.mapRef) return
      props.mapRef.openEventModal?.()
  }

  // Navigation to other sections
  const goTo = async (section) => {
    console.log(`Go to ${section}`)

    if (section === 'events') {
      const payload = { status: 'LOOKING' }

      if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
            async (pos) => {
              payload.latitude = pos.coords.latitude
              payload.longitude = pos.coords.longitude
              await sendStatusUpdate(payload)
            },
            () => {
              showManualLocation.value = true
            }
        )
      } else {
        showManualLocation.value = true
      }
    }
  }

  const submitManualLocation = async () => {
    const payload = {
      status: 'LOOKING',
      latitude: manualLat.value,
      longitude: manualLng.value
    }

    await sendStatusUpdate(payload)
    showManualLocation.value = false
  }

  const sendStatusUpdate = async (payload) => {
    try {
      const res = await api.patch('/api/core/users/status', payload)
      console.log('Status updated:', res.data)
    } catch (err) {
      console.error('Failed to update status:', err)
    }
  }
</script>



<style scoped>
  .manual-location-form {
    padding: 1rem;
    background: #fffbe6;
    border-top: 1px solid #ddd;
  }

  .manual-location-form label {
    display: block;
    margin-bottom: 0.5rem;
  }

  .manual-location-form input {
    margin-left: 0.5rem;
    width: 150px;
  }
</style>



<style scoped>
  .bottom-nav {
    position: relative;
    display: flex;
    justify-content: space-between;
    align-items: center;
    height: 72px;
    background: #fffef8;
    border-top: 1px solid var(--border-color);
    --border-radius: 0;
    padding: 0;
    box-shadow: 0 -1px 6px rgba(0, 0, 0, 0.05);
    z-index: 100;
  }

  .nav-button {
    flex: 1;
    height: 100%;
    border: none;
    background: none;
    font-size: 15px;
    font-weight: 600;
    background-color: var(--primary-color);
    color: var(--text-muted);
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: background 0.2s, color 0.2s;
  }

  .nav-button:hover {
    background-color: var(--hover-color);
    color: var(--text-heading);
  }

  .nav-center {
    position: absolute;
    top: -24px;
    left: 50%;
    transform: translateX(-50%);
    width: 58px;
    height: 58px;
    border-radius: 50%;
    background: var(--primary-color);
    color: white;
    font-size: 22px;
    font-weight: bold;
    border: none;
    display: flex;
    justify-content: center;
    align-items: center;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    transition: transform 0.2s ease, background-color 0.2s ease;
  }

  .nav-center:hover {
    transform: translateX(-50%) scale(1.1);
    background-color: var(--hover-color);
  }

  .debug-chat {
    padding: 1rem;
    background-color: #fffdf4;
    border-top: 1px solid #ddd;
  }

  .chat-box {
    max-height: 150px;
    overflow-y: auto;
    background: #f4f4f4;
    padding: 0.5rem;
    margin-bottom: 0.5rem;
    border-radius: 6px;
  }

  .chat-msg {
    margin-bottom: 0.25rem;
    padding: 4px 8px;
    background: #fff;
    border: 1px solid #ccc;
    border-radius: 4px;
  }

</style>

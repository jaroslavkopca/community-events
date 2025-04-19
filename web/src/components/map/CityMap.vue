<template>
  <div class="map-wrapper">
    <div id="map" class="map-container"></div>
    <EventCreateModal
        v-if="showCreateModal"
        :lat="userLat"
        :lng="userLng"
        @close="showCreateModal = false"
    />
    <EventInfoModal
        v-if="selectedEvent"
        :event="selectedEvent"
        @close="selectedEvent = null"
    />
    <OrganizerEventModal
        v-if="showOrganizerModal"
        :event="selectedOrganizerEvent"
        @close="showOrganizerModal = false"
        @onUpdated="refreshEvent"
    />
    <UserInfoModal
        v-if="selectedUser"
        :user="selectedUser"
        :canInvite=true
        @close="selectedUser = null"
    />

  </div>

</template>

<script setup>
import {onBeforeUnmount, onMounted, ref} from 'vue'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import api from '@/auth/axios.js'
import SseService from '@/services/SseService.js'
import EventCreateModal from '../modals/CreateEventModal.vue'
import {getEventIcon, getUserAvatarIcon} from './mapIcons.js'
import EventInfoModal from "@/components/modals/EventInfoModal.vue";
import UserInfoModal from "@/components/modals/UserInfoModal.vue";
import OrganizerEventModal from "@/components/modals/OrganizerEventModal.vue";
import {useAuthStore} from "@/auth/auth.js";

let map
const eventMarkers = new Map()
const userMarkers = new Map()
const DEFAULT_LOCATION = { lat: 50.087, lng: 14.421 }

const showCreateModal = ref(false)
const selectedOrganizerEvent = ref(null)
const showOrganizerModal = ref(false)

const userLat = ref(DEFAULT_LOCATION.lat)
const userLng = ref(DEFAULT_LOCATION.lng)

const selectedEvent = ref(null)
const selectedUser = ref(null)


onMounted(() => {
  initMapWithUserLocation()
})

onBeforeUnmount(() => {
  SseService.disconnectAll()
})

// --- INIT ---

function initMapWithUserLocation() {
  if (navigator.geolocation) {
    navigator.geolocation.getCurrentPosition(
        ({ coords }) => createMap(coords.latitude, coords.longitude),
        () => createMap(DEFAULT_LOCATION.lat, DEFAULT_LOCATION.lng)
    )
  } else {
    createMap(DEFAULT_LOCATION.lat, DEFAULT_LOCATION.lng)
  }
}

function openEventModal() {
  showCreateModal.value = true
}

defineExpose({
  openEventModal: async () => {
    const auth = useAuthStore()

    if (auth.role === 'ORGANIZER') {
      try {
        const res = await api.get('/api/core/events/organizer')
        selectedOrganizerEvent.value = res.data.payload
        showOrganizerModal.value = true
      } catch (err) {
        console.error('Failed to load organizer event:', err)
      }
    } else {
      showCreateModal.value = true
    }
  }
})


function createMap(lat, lng) {
  map = L.map('map').setView([lat, lng], 13)

  L.tileLayer('https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png', {
    attribution: '&copy; <a href="https://carto.com/">CartoDB</a>',
    maxZoom: 18,
  }).addTo(map)

  userLat.value = lat
  userLng.value = lng
  loadNearbyData(lat, lng)
  setupSseListeners()
}

// 💡 Events

function addOrUpdateEventMarker(event) {
  const existing = eventMarkers.get(event.id)
  const position = [event.latitude, event.longitude]
  const icon = getEventIcon(event.category)

  if (existing) {
    existing.setLatLng(position)
  } else {
    const marker = L.marker(position, { icon }).addTo(map)
    marker.on('click', () => showEventDetails(event))
    eventMarkers.set(event.id, marker)
  }
}

function removeEventMarker(eventId) {
  const marker = eventMarkers.get(eventId)
  if (marker) {
    map.removeLayer(marker)
    eventMarkers.delete(eventId)
  }
}

const showEventDetails = (event) => {
  selectedEvent.value = event
}

// 💡 Users

function addOrUpdateUserMarker(user) {
  const existing = userMarkers.get(user.id)
  const position = [user.latitude, user.longitude]
  const icon = getUserAvatarIcon('../../assets/avatar.svg')

  if (existing) {
    existing.setLatLng(position)
  } else {
    const marker = L.marker(position, { icon }).addTo(map)
    marker.on('click', () => showUserDetails(user))
    userMarkers.set(user.id, marker)
  }
}


function removeUserMarker(userId) {
  const marker = userMarkers.get(userId)
  if (marker) {
    map.removeLayer(marker)
    userMarkers.delete(userId)
  }
}

const showUserDetails = (user) => {
  selectedUser.value = user
}

// --- INITIAL DATA LOAD ---

async function loadNearbyData(lat, lng) {
  try {
    const [eventRes, userRes] = await Promise.all([
      api.get(`/api/map/nearby-events?lat=${lat}&lng=${lng}&radiusKm=2`),
      api.get(`/api/map/nearby-users?lat=${lat}&lng=${lng}&radiusKm=2`)
    ])
    eventRes.data.payload.forEach(addOrUpdateEventMarker)
    userRes.data.payload.forEach(addOrUpdateUserMarker)
  } catch (err) {
    console.error('Error loading map data:', err)
  }
}

// --- SSE LISTENERS ---

function setupSseListeners() {
  SseService.subscribe('sse/map','map/events', (event) => {
    if (event.status === 'ONGOING' || event.status === 'CREATED') {
      addOrUpdateEventMarker(event)
    } else {
      removeEventMarker(event.id)
    }
  })

  SseService.subscribe('sse/map','map/users', (user) => {
    if (user.status === 'LOOKING') {
      addOrUpdateUserMarker(user)
    } else {
      removeUserMarker(user.id)
    }
  })
}
</script>

<style scoped>
.map-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
}

.map-container {
  width: 100%;
  height: 100%;
  z-index: 0;
}

</style>

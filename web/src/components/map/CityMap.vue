<template>
  <div id="map" class="map-container"></div>
</template>

<script setup>
import {onBeforeUnmount, onMounted} from 'vue'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import api from '@/auth/axios.js'
import SseService from '@/services/SseService.js'

let map
const eventMarkers = new Map()
const userMarkers = new Map()
const DEFAULT_LOCATION = { lat: 50.087, lng: 14.421 }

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

function createMap(lat, lng) {
  map = L.map('map').setView([lat, lng], 13)

  L.tileLayer('https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png', {
    attribution: '&copy; <a href="https://carto.com/">CartoDB</a>',
    maxZoom: 18,
  }).addTo(map)

  addUserMarker(lat, lng)
  loadNearbyData(lat, lng)
  setupSseListeners()
}

// --- MARKERS ---

function addUserMarker(lat, lng) {
  const marker = L.marker([lat, lng], {
    icon: L.icon({
      iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
      iconAnchor: [12, 41],
    }),
  }).addTo(map)

  marker.bindPopup('<strong>You are here</strong>').openPopup()
}

// 💡 Events

function addOrUpdateEventMarker(event) {
  const existing = eventMarkers.get(event.id)
  const position = [event.latitude, event.longitude]

  if (existing) {
    existing.setLatLng(position)
    existing.setPopupContent(generateEventPopup(event))
  } else {
    const marker = L.marker(position).addTo(map)
    marker.bindPopup(generateEventPopup(event))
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

function generateEventPopup(event) {
  return `
    <strong>${event.title}</strong><br>
    ${event.description}<br><br>
    <button onclick="alert('Join ${event.title}')">Join</button>
  `
}

// 💡 Users

function addOrUpdateUserMarker(user) {
  const existing = userMarkers.get(user.id)
  const position = [user.latitude, user.longitude]

  if (existing) {
    existing.setLatLng(position)
    existing.setPopupContent(generateUserPopup(user))
  } else {
    const marker = L.marker(position, {
      icon: L.divIcon({
        className: 'user-marker',
        html: `<div style="background:#ffc107;border-radius:50%;width:16px;height:16px;"></div>`,
        iconSize: [16, 16],
        iconAnchor: [8, 8],
      }),
    }).addTo(map)

    marker.bindPopup(generateUserPopup(user))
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

function generateUserPopup(user) {
  return `<strong>${user.name}</strong><br>Status: ${user.status}`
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
  SseService.subscribe('map/events', (event) => {
    if (event.status === 'ONGOING') {
      addOrUpdateEventMarker(event)
    } else {
      removeEventMarker(event.id)
    }
  })

  SseService.subscribe('map/users', (user) => {
    if (user.status === 'LOOKING' || user.status === 'ORGANIZING') {
      addOrUpdateUserMarker(user)
    } else {
      removeUserMarker(user.id)
    }
  })
}
</script>

<style scoped>
.map-container {
  width: 100%;
  height: 100%;
  z-index: 0;

  
}
</style>

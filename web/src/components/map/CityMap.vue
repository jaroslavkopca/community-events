<template>
  <div id="map" class="map-container"></div>
</template>

<script setup>
import {onMounted} from 'vue'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import api from '@/auth/axios.js'

let map

function createMap(lat, lng) {
  map = L.map('map').setView([lat, lng], 13)

  L.tileLayer('https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png', {
    attribution: '&copy; <a href="https://carto.com/">CartoDB</a>',
    maxZoom: 18,
  }).addTo(map)

  // Show user marker
  const userMarker = L.marker([lat, lng], {
    icon: L.icon({
      iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
      iconAnchor: [12, 41],
    })
  }).addTo(map)

  userMarker.bindPopup('<strong>You are here</strong>').openPopup()

  loadNearbyEvents(lat, lng)
}

async function loadNearbyEvents(lat, lng) {
  try {
    const response = await api.get(`http://localhost:8085/api/location/nearby?lat=${lat}&lng=${lng}&radiusKm=2`)
    const events = response.data.payload

    events.forEach(event => {
      const marker = L.marker([event.latitude, event.longitude]).addTo(map)
      marker.bindPopup(`
        <strong>${event.title}</strong><br>
        ${event.description}<br><br>
        <button onclick="alert('Join ${event.title}')">Join</button>
      `)
    })
  } catch (err) {
    console.error('Error loading events:', err)
  }
}

onMounted(() => {
  if (navigator.geolocation) {
    navigator.geolocation.getCurrentPosition(
        (pos) => {
          const { latitude, longitude } = pos.coords
          createMap(latitude, longitude)
        },
        (err) => {
          console.warn('Geolocation failed, using fallback', err)
          createMap(50.087, 14.421) // Prague fallback
        }
    )
  } else {
    createMap(50.087, 14.421) // No geolocation support
  }
})
</script>

<style scoped>
.map-container {
  width: 100%;
  height: 100%;
  z-index: 0;
}
</style>

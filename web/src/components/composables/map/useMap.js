import {onBeforeUnmount, onMounted, reactive, ref} from 'vue'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import {getNearbyEvents, getNearbyUsers} from '@/services/MapService.js'
import {getEventIcon, getUserAvatarIcon} from '@/components/map/mapIcons.js'
import MapUpdateService from "@/services/update/MapUpdateService.js";

const DEFAULT_LOCATION = { lat: 50.087, lng: 14.421 }

export function useMap(selectedEvent, selectedUser) {
    const mapRef = ref(null)
    const userLat = ref(DEFAULT_LOCATION.lat)
    const userLng = ref(DEFAULT_LOCATION.lng)

    const state = reactive({
        events: new Map(),
        users: new Map()
    })

    onMounted(async () => await initMapWithUserLocation())
    onBeforeUnmount(() => {
        MapUpdateService.stop()
        clearAllMarkers()
    })

    async function initMapWithUserLocation() {
        if (navigator.geolocation) {
            navigator.geolocation.getCurrentPosition(
                ({coords}) => createMap(coords.latitude, coords.longitude),
                () => createMap(DEFAULT_LOCATION.lat, DEFAULT_LOCATION.lng)
            )
        } else {
            await createMap(DEFAULT_LOCATION.lat, DEFAULT_LOCATION.lng)
        }
    }

    async function createMap(lat, lng) {
        mapRef.value = L.map('map').setView([lat, lng], 13)
        L.tileLayer('https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png', {
            attribution: '&copy; <a href="https://carto.com/">CartoDB</a>',
            maxZoom: 18,
        }).addTo(mapRef.value)

        userLat.value = lat
        userLng.value = lng

        await loadNearbyData(lat, lng)
        setupSseListeners()
    }

    async function loadNearbyData(lat, lng) {
        try {
            const [eventRes, userRes] = await Promise.all([
                getNearbyEvents(lat, lng),
                getNearbyUsers(lat, lng)
            ])

            eventRes.data.payload.forEach(addOrUpdateEvent)
            userRes.data.payload.forEach(addOrUpdateUser)
        } catch (err) {
            console.error('Failed to load map data:', err)
        }
    }

    function setupSseListeners() {
        MapUpdateService.start({
            onEventUpdate: (event) => {
                if (event.remove) {
                    removeEvent(event.id)
                } else {
                    addOrUpdateEvent(event)
                }
            },
            onUserUpdate: (user) => {
                if (user.remove) {
                    removeUser(user.id)
                } else {
                    addOrUpdateUser(user)
                }
            }
        })
    }

    // Core logic - internal map state
    function addOrUpdateEvent(event) {
        if (!event.id || !event.latitude || !event.longitude) return

        const pos = [event.latitude, event.longitude]
        const icon = getEventIcon(event.category)

        const existing = state.events.get(event.id)
        if (existing) {
            existing.marker.setLatLng(pos)
            existing.marker.setIcon(icon)
            existing.data = event
        } else {
            const marker = L.marker(pos, { icon }).addTo(mapRef.value)
            marker.on('click', () => (selectedEvent.value = event))
            state.events.set(event.id, { marker, data: event })
        }
    }

    function removeEvent(id) {
        const entry = state.events.get(id)
        if (entry) {
            mapRef.value.removeLayer(entry.marker)
            state.events.delete(id)
        }
    }

    function addOrUpdateUser(user) {
        if (!user.id || !user.latitude || !user.longitude) return

        const pos = [user.latitude, user.longitude]
        const icon = getUserAvatarIcon(user.avatar || '/default-avatar.png')

        const existing = state.users.get(user.id)
        if (existing) {
            existing.marker.setLatLng(pos)
            existing.marker.setIcon(icon)
            existing.data = user
        } else {
            const marker = L.marker(pos, { icon }).addTo(mapRef.value)
            marker.on('click', () => (selectedUser.value = user))
            state.users.set(user.id, { marker, data: user })
        }
    }

    function removeUser(id) {
        const entry = state.users.get(id)
        if (entry) {
            mapRef.value.removeLayer(entry.marker)
            state.users.delete(id)
        }
    }

    function clearAllMarkers() {
        state.events.forEach(e => mapRef.value.removeLayer(e.marker))
        state.users.forEach(u => mapRef.value.removeLayer(u.marker))
        state.events.clear()
        state.users.clear()
    }

    return {
        mapRef,
        userLat,
        userLng,
        state, // you can use this to access live markers elsewhere
        addOrUpdateEvent,
        addOrUpdateUser
    }
}

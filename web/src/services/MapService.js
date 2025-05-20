import {reactive, ref, watch} from 'vue'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import {getNearbyEvents, getNearbyUsers} from '@/services/API/MapApi.js'
import {getEventIcon, getUserAvatarIcon} from '@/components/map/mapIcons.js'
import MapUpdateService from '@/services/update/MapUpdateService.js'
import {debounce} from 'lodash-es'

const DEFAULT_LOCATION = { lat: 50.087, lng: 14.421 }

class MapService {
    mapRef = ref(null)
    userLat = ref(DEFAULT_LOCATION.lat)
    userLng = ref(DEFAULT_LOCATION.lng)

    markerRefs = {
        events: new Map(),
        users: new Map()
    }

    mapState = reactive({
        selectedUser: null,
        selectedEvent: null
    })

    userStore = null
    eventStore = null

    async init() {
        const { useUserStore } = await import('@/store/userStore.js')
        const { useEventStore } = await import('@/store/eventStore.js')
        this.userStore = useUserStore()
        this.eventStore = useEventStore()

        if (!L.Marker.prototype._patchedZoomFix) {
            const originalZoomFn = L.Marker.prototype._animateZoom
            L.Marker.prototype._animateZoom = function (e) {
                if (!this._map) return
                const pos = this._map._latLngToNewLayerPoint(this._latlng, e.zoom, e.center).round()
                this._setPos(pos)
            }
            L.Marker.prototype._patchedZoomFix = true
        }

        if (navigator.geolocation) {
            navigator.geolocation.getCurrentPosition(
                ({ coords }) => this.createMap(coords.latitude, coords.longitude),
                () => this.createMap(DEFAULT_LOCATION.lat, DEFAULT_LOCATION.lng)
            )
        } else {
            await this.createMap(DEFAULT_LOCATION.lat, DEFAULT_LOCATION.lng)
        }
    }

    async createMap(lat, lng) {
        if (this.mapRef.value) {
            this.destroy() // clean any previous map before creating a new one
        }

        this.mapRef.value = L.map('map').setView([lat, lng], 13)
        L.tileLayer('https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png', {
            attribution: '&copy; <a href="https://carto.com/">CartoDB</a>',
            maxZoom: 18,
        }).addTo(this.mapRef.value)

        this.userLat.value = lat
        this.userLng.value = lng

        this.setupWatchers()
        await this.loadNearbyData(lat, lng)
    }

    async loadNearbyData(lat, lng) {
        try {
            const [eventRes, userRes] = await Promise. all([
                getNearbyEvents(lat, lng),
                getNearbyUsers(lat, lng)
            ])

            eventRes.data.payload.forEach(e => {
                e.visible = true
                this.eventStore.updatePartial(e.id, e)
            })

            userRes.data.payload.forEach(u => {
                u.visible = true
                this.userStore.updatePartial(u.id, u)
            })
        } catch (err) {
            console.error('Failed to load map data:', err)
        }
    }

    setupWatchers() {
        watch(
            () => ({ ...this.eventStore.events }),
            debounce(() => this.syncEventMarkers(), 100),
            { deep: true }
        )

        watch(
            () => ({ ...this.userStore.users }),
            debounce(() => this.syncUserMarkers(), 100),
            { deep: true }
        )
    }

    syncEventMarkers() {
        const map = this.mapRef.value
        if (!map || !map._loaded || map._leaflet_id == null) return

        const storeEvents = this.eventStore.events
        const markers = this.markerRefs.events

        markers.forEach((marker, id) => {
            if (!storeEvents[id] || !storeEvents[id].visible) {
                map.removeLayer(marker)
                markers.delete(id)
            }
        })

        Object.values(storeEvents).forEach(event => {
            if (!event.id || !event.latitude || !event.longitude || !event.visible) return

            const pos = [event.latitude, event.longitude]
            const icon = getEventIcon(event.category)

            if (markers.has(event.id)) {
                const marker = markers.get(event.id)
                if (!marker.getLatLng().equals(pos)) {
                    marker.setLatLng(pos)
                }
                marker.setIcon(icon)
            } else {
                const marker = L.marker(pos, { icon }).addTo(map)
                marker.on('click', () => {
                    if (this.mapState.selectedEvent?.id === event.id) {
                        this.mapState.selectedEvent = null
                        setTimeout(() => {
                            this.mapState.selectedEvent = event
                        }, 0)
                    } else {
                        this.mapState.selectedEvent = event
                    }
                })
                markers.set(event.id, marker)
            }
        })
    }

    syncUserMarkers() {
        const map = this.mapRef.value
        if (!map || !map._loaded || map._leaflet_id == null) return

        const storeUsers = this.userStore.users
        const markers = this.markerRefs.users

        markers.forEach((marker, id) => {
            if (!storeUsers[id] || !storeUsers[id].visible) {
                map.removeLayer(marker)
                markers.delete(id)
            }
        })

        Object.values(storeUsers).forEach(user => {
            if (!user.id || !user.latitude || !user.longitude || !user.visible) return

            const pos = [user.latitude, user.longitude]
            const icon = getUserAvatarIcon(user.avatar || '/default-avatar.png')

            if (markers.has(user.id)) {
                const marker = markers.get(user.id)
                if (!marker.getLatLng().equals(pos)) {
                    marker.setLatLng(pos)
                }
                marker.setIcon(icon)
            } else {
                const marker = L.marker(pos, { icon }).addTo(map)
                marker.on('click', () => {
                    if (this.mapState.selectedUser?.id === user.id) {
                        this.mapState.selectedUser = null
                        setTimeout(() => {
                            this.mapState.selectedUser = user
                        }, 0)
                    } else {
                        this.mapState.selectedUser = user
                    }
                })
                markers.set(user.id, marker)
            }
        })
    }

    destroy() {
        MapUpdateService.stop()

        const map = this.mapRef.value
        if (map) {
            map.stop() // cancel any pan/zoom animations

            this.markerRefs.events.forEach(marker => map.removeLayer(marker))
            this.markerRefs.users.forEach(marker => map.removeLayer(marker))
            this.markerRefs.events.clear()
            this.markerRefs.users.clear()

            map.remove()
            this.mapRef.value = null
        }
    }

    getState() {
        return this.mapState
    }
}

export default new MapService()

import { getEventIcon } from '@/components/map/mapIcons.js'

export function useEventMarkers(mapRef, onClick) {
    let markers = new Map()

    function addOrUpdateEventMarker(event) {
        clearEventMarkers()
        if (!event.id || !event.latitude || !event.longitude) return

        const pos = [event.latitude, event.longitude]
        const icon = getEventIcon(event.category)

        const existing = markers.get(event.id)

        if (existing) {
            existing.marker.setLatLng(pos)
            // Optionally update the icon if category changes
            existing.marker.setIcon(icon)
            // Update the stored event data too
            existing.data = event
        } else {
            const marker = L.marker(pos, { icon }).addTo(mapRef.value)
            marker.on('click', () => onClick?.(event))
            markers.set(event.id, { marker, data: event })
        }
    }

    function removeEventMarker(id) {
        const entry = markers.get(id)
        if (entry) {
            mapRef.value.removeLayer(entry.marker)
            markers.delete(id)
        }
    }

    function clearEventMarkers() {
        markers.forEach(entry => mapRef.value.removeLayer(entry.marker))
        markers.clear()
    }

    return {
        addOrUpdateEventMarker,
        removeEventMarker,
        clearEventMarkers
    }
}

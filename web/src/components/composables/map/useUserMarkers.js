import { getUserAvatarIcon } from '@/components/map/mapIcons.js'

export function useUserMarkers(mapRef, onClick) {
    const markers = new Map()

    function addOrUpdateUserMarker(user) {
        if (!user.id || !user.latitude || !user.longitude) return
        if (user.status !== 'LOOKING') removeUserMarker(user.id)
        const pos = [user.latitude, user.longitude]
        const icon = getUserAvatarIcon('/default-avatar.svg') // You can dynamically change based on user here

        const existing = markers.get(user.id)
        if (existing) {
            existing.marker.setLatLng(pos)
            existing.marker.setIcon(icon) // In case avatar updates
            existing.data = user // Save updated user info
        } else {
            const marker = L.marker(pos, { icon }).addTo(mapRef.value)
            marker.on('click', () => onClick?.(user))
            markers.set(user.id, { marker, data: user })
        }
    }

    function removeUserMarker(id) {
        const entry = markers.get(id)
        if (entry) {
            mapRef.value.removeLayer(entry.marker)
            markers.delete(id)
        }
    }

    function clearUserMarkers() {
        markers.forEach(entry => mapRef.value.removeLayer(entry.marker))
        markers.clear()
    }

    return {
        addOrUpdateUserMarker,
        removeUserMarker,
        clearUserMarkers
    }
}

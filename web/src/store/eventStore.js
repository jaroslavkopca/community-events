// stores/eventStore.js
import {defineStore} from 'pinia'
import api from '@/auth/api.js'

export const useEventStore = defineStore('event', {
    state: () => ({
        events: /** @type {{ [id: number]: EventDTO }} */ ({})
    }),

    actions: {
        async fetchEvent(id) {
            const res = await api.get(`/api/core/events/${id}`)
            if (res.data?.success) this.updatePartial(id, res.data.payload)
            return this.events[id]
        },

        updatePartial(id, partial) {
            this.events[id] = { ...this.events[id], ...partial }
        }
    }

})

import {defineStore} from 'pinia'
import api from '@/auth/api.js'
import {useAuthStore} from '@/auth/auth.js'

export const useRequestStore = defineStore('requestStore', {
    state: () => ({
        requests: /** @type {{ [id: number]: RequestDTO }} */ ({})
    }),

    getters: {
        receivedRequests: (state) => {
            const auth = useAuthStore()
            return Object.values(state.requests).filter(r => r.recipientId === auth.userId)
        },
        sentRequests: (state) => {
            const auth = useAuthStore()
            return Object.values(state.requests).filter(r => r.requesterId === auth.userId)
        },
    },

    actions: {
        async fetchMyRequests() {
            const auth = useAuthStore()
            try {
                const res = await api.get(`/api/core/requests/user/${auth.userId}`)
                if (res.data?.success) {
                    const requests = res.data.payload
                    requests.forEach(req => {
                        this.updatePartial(req.id, req)
                    })
                }
            } catch (e) {
                console.error('Failed to fetch requests:', e)
            }
        },

        updatePartial(id, partial) {
            this.requests[id] = { ...this.requests[id], ...partial }
        }
    }

})

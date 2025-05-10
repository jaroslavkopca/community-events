// stores/userStore.js
import {defineStore} from 'pinia'
import api from '@/auth/api.js'

export const useUserStore = defineStore('user', {
    state: () => ({
        users: /** @type {{ [id: number]: UserDTO }} */ ({})
    }),

    actions: {
        async fetchUser(id) {
            if (this.users[id]?.status) return this.users[id] // cached
            const res = await api.get(`/api/core/users/${id}`)
            if (res.data?.success) this.users[id] = res.data.payload
            return this.users[id]
        },

        updatePartial(id, partial) {
            this.users[id] = { ...this.users[id], ...partial }
        }
    },

    getters: {
        getById: (state) => (id) => state.users[id]
    }
})

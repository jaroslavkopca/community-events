import {defineStore} from 'pinia'
import axios from 'axios'
import {jwtDecode} from 'jwt-decode'

export const useAuthStore = defineStore('auth', {
    state: () => ({
        token: localStorage.getItem('token') || null
    }),
    getters: {
        isAuthenticated: (state) => {
            if (!state.token) return false
            try {
                const decoded = jwtDecode(state.token)
                return decoded.exp * 1000 > Date.now()
            } catch {
                return false
            }
        },
        username: (state) => {
            try {
                const decoded = jwtDecode(state.token)
                return decoded.sub
            } catch {
                return null
            }
        }
    },
    actions: {
        async login(username, password) {
            const response = await axios.post('http://localhost:8085/auth-server/login', {
                username,
                password
            })

            this.token = response.data.access_token
            localStorage.setItem('token', this.token)

            // Set default header for all future axios requests
            axios.defaults.headers.common['Authorization'] = `Bearer ${this.token}`
        },
        logout() {
            this.token = null
            localStorage.removeItem('token')
            delete axios.defaults.headers.common['Authorization']
        }
    }
})

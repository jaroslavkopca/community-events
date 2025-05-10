import {defineStore} from 'pinia'
import api from './api.js'
import {jwtDecode} from 'jwt-decode'
import axios from 'axios'
import sse from '@/services/update/SseService.js'

let logoutTimer = null

const authAxios = axios.create({
    baseURL: 'http://localhost:8085',
    withCredentials: true
})

export const useAuthStore = defineStore('auth', {
    state: () => ({
        token: localStorage.getItem('token') || null,
        userId: null,
        username: null,
        roles: null,
        status: null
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
        isOrganizer: (state) => state.roles?.includes('ORGANIZER')
    },

    actions: {
        setNewToken(token) {
            const decoded = jwtDecode(token)
            this.token = token
            this.userId = decoded.userId
            this.username = decoded.username
            this.roles = decoded.roles || []
            this.status = decoded.status || null
            localStorage.setItem('token', token)
            api.defaults.headers.common['Authorization'] = `Bearer ${token}`
            this._setAutoRefresh()
            this.startExpiryWatcher()
        },

        clearAuthStore() {
            this.token = null
            this.userId = null
            this.username = null
            this.roles = null
            this.status = null
            localStorage.removeItem('token')
            delete api.defaults.headers.common['Authorization']
        },

        async login(username, password) {
            const res = await authAxios.post('/auth-server/custom/login', { username, password })
            const accessToken = res.data.payload.access_token

            this.setNewToken(accessToken)
        },

        logout() {
            return api.post('/auth-server/custom/logout', {}, { withCredentials: true }).catch(() => {}).finally(() => {
                sse.disconnectAll()
                this.clearAuthStore()
                if (logoutTimer) clearTimeout(logoutTimer)
            })
        },

        async initialize() {
            const token = localStorage.getItem('token')
            if (token) {
                try {
                    const decoded = jwtDecode(token)
                    if (decoded.exp * 1000 > Date.now()) {
                        this.setNewToken(token)
                        return
                    }
                } catch {
                    // corrupted token
                }
            }

            await this.refreshAccessToken()
        },

        async refreshAccessToken() {
            // Check if any cookies exist (optional: look for specific refresh cookie name)
            if (!document.cookie || document.cookie.trim() === '') {
                return
            }

            const res = await authAxios.post('/auth-server/token/refresh', {})
            const accessToken = res.data.payload.access_token

            this.setNewToken(accessToken)
        },

        _setAutoRefresh() {
            if (logoutTimer) clearTimeout(logoutTimer)
            try {
                const decoded = jwtDecode(this.token)
                const timeLeft = decoded.exp * 1000 - Date.now()
                logoutTimer = setTimeout(() => {
                    this.refreshAccessToken().catch(() => {
                        this.logout()
                        window.location.href = '/login'
                    })
                }, timeLeft - 30_000)
            } catch {
                this.logout()
            }
        },

        startExpiryWatcher() {
            setInterval(() => {
                if (!this.token) return

                try {
                    const decoded = jwtDecode(this.token)
                    const timeLeft = decoded.exp * 1000 - Date.now()

                    if (timeLeft < 60_000 && timeLeft > 30_000) {
                        console.warn('Token expiring soon, refreshing...')
                    }

                    if (timeLeft < 30_000) {
                        this.refreshAccessToken().catch(() => {
                            this.logout()
                            window.location.href = '/login'
                        })
                    }
                } catch {
                    this.logout()
                    window.location.href = '/login'
                }
            }, 10_000)
        }
    }
})

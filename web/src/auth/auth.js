import {defineStore} from 'pinia'
import api from './axios.js'
import {jwtDecode} from 'jwt-decode'
import axios from "axios";

let logoutTimer = null

const authAxios = axios.create({
    baseURL: 'http://localhost:8085',
    withCredentials: true
})

/**
 * Authentication store for managing access tokens and user session lifecycle.
 *
 * Handles login, logout, token initialization, automatic refresh, and expiration tracking.
 * Uses localStorage to persist access tokens across page reloads.
 */
export const useAuthStore = defineStore('auth', {
    state: () => ({
        token: localStorage.getItem('token') || null,
        role: null,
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
        isOrganizer: (state) => state.role === 'ORGANIZER'
    },

    actions: {
        setStatus(newStatus) {
            this.status = newStatus
        },

        setRole(newRole) {
            this.role = newRole
            localStorage.setItem('role', newRole)
        },

        /**
         * Authenticate user with credentials and store access token.
         */
        async login(username, password) {
            const res = await authAxios.post('/auth-server/custom/login', { username, password })

            const decoded = jwtDecode(res.data.payload.access_token)
            this.token = res.data.payload.access_token
            this.role = decoded.roles[0] || null
            localStorage.setItem('token', this.token)
            localStorage.setItem('role', this.role)
            api.defaults.headers.common['Authorization'] = `Bearer ${this.token}`
            this._setAutoRefresh()
            this.startExpiryWatcher()

            import('@/services/UserUpdateService.js').then(module => module.default.start())
        },


        /**
         * Clear access token from state and storage.
         * Also sends a logout request to backend to invalidate refresh cookie.
         */
        logout() {
            this.token = null
            localStorage.removeItem('token')
            delete api.defaults.headers.common['Authorization']
            if (logoutTimer) clearTimeout(logoutTimer)

            authAxios.post('/auth-server/custom/logout', {}, { withCredentials: true }).catch(() => {})
        },

        /**
         * Initialize authentication state on app startup.
         *
         * Attempt to reuse stored token if valid.
         * If token is missing or expired, attempt to refresh it using cookie.
         * If refresh fails, log out the user.
         */
        async initialize() {
            const token = localStorage.getItem('token')
            const role = localStorage.getItem('role')

            if (token) {
                try {
                    const decoded = jwtDecode(token)
                    if (decoded.exp * 1000 > Date.now()) {
                        this.token = token
                        this.role = decoded.role || role
                        api.defaults.headers.common['Authorization'] = `Bearer ${token}`
                        this._setAutoRefresh()
                        this.startExpiryWatcher()
                        import('@/services/UserUpdateService.js').then(module => module.default.start())
                        return
                    }
                } catch {
                }
            }

            try {
                await this.refreshAccessToken()
                this._setAutoRefresh()
                this.startExpiryWatcher()
            } catch (er) {
                this.logout()
            }
        },

        /**
         * Request a new access token using the refresh token (stored in HttpOnly cookie).
         */
        async refreshAccessToken() {
            const res = await authAxios.post('/auth-server/token/refresh', {})
            this.token = res.data.payload.access_token
            localStorage.setItem('token', this.token)
            api.defaults.headers.common['Authorization'] = `Bearer ${this.token}`
            this._setAutoRefresh()
        },

        /**
         * Schedule automatic refresh slightly before token expiration.
         */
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

        /**
         * Periodically check token expiration.
         */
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

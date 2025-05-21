import axios from 'axios'
import {useAuthStore} from '@/auth/auth.js'
import router from "@/router/index.js";

const api = axios.create({
    baseURL: 'http://localhost:8085',
    withCredentials: true
})

api.interceptors.request.use(config => {
    const authStore = useAuthStore()
    if (authStore.token) {
        config.headers['Authorization'] = `Bearer ${authStore.token}`
    } else {
        delete config.headers['Authorization']
    }
    return config
})

/**
 * Response interceptor that retries 401s using refresh token (if available).
 *
 * If the request fails due to expired access token:
 * - Attempt to refresh token
 * - Retry the original request with new token
 * - On failure, force logout and redirect to login page
 */
api.interceptors.response.use(
    response => response,
    async error => {
        const authStore = useAuthStore()
        const originalRequest = error.config

        if (error.response?.status === 401 && !originalRequest._retry) {
            originalRequest._retry = true
            try {
                await authStore.refreshAccessToken()
                originalRequest.headers['Authorization'] = `Bearer ${authStore.token}`
                return api(originalRequest)
            } catch (err) {
                authStore.logout()
                router.push({ name: 'login' })
                return Promise.reject(err)
            }
        }

        return Promise.reject(error)
    }
)

export default api

import {createApp} from 'vue'
import App from './App.vue'
import {createPinia} from 'pinia'
import {useAuthStore} from '@/auth/auth.js'
import router from './router'
import './assets/styles/main.css'
import './assets/styles/variables.css'

const app = createApp(App)
const pinia = createPinia()
app.use(pinia)

const authStore = useAuthStore(pinia)

authStore.initialize().finally(() => {
    app.use(router)
    app.mount('#app')
})

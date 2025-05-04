import {createRouter, createWebHistory} from 'vue-router'
import HomePage from '../views/HomePage.vue'
import LoginPage from '../views/LoginPage.vue'
import RegisterPage from '../views/RegisterPage.vue'
import {useAuthStore} from '@/auth/auth.js'
import ChatHome from "@/components/chat/ChatHome.vue";
import ChatRoom from "@/components/chat/ChatRoom.vue";

const routes = [
    { path: '/', component: HomePage, meta: { requiresAuth: true } },
    { path: '/login', component: LoginPage },
    { path: '/register', component: RegisterPage },
    { path: '/messages', name: 'chat-home', component: ChatHome },
    { path: '/messages/:id', name: 'chat-room', component: ChatRoom }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

router.beforeEach((to, from, next) => {
    const authStore = useAuthStore()

    if (to.meta.requiresAuth && !authStore.isAuthenticated) {
        next('/login')
    } else if ((to.path === '/login' || to.path === '/register') && authStore.isAuthenticated) {
        next('/')
    } else {
        next()
    }
})

export default router

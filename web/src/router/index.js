import {createRouter, createWebHistory} from 'vue-router'
import HomePage from '../views/HomePage.vue'
import LoginPage from '../views/LoginPage.vue'
import RegisterPage from '../views/RegisterPage.vue'
import {useAuthStore} from '@/auth/auth.js'
import ChatHomeView from "@/views/ChatHomeView.vue";
import ChatRoomView from "@/views/ChatRoomView.vue";

const routes = [
    { path: '/', component: HomePage, meta: { requiresAuth: true } },
    { path: '/login', component: LoginPage },
    { path: '/register', component: RegisterPage },
    { path: '/messages', name: 'chat-home', component: ChatHomeView },
    { path: '/messages/:id', name: 'chat-room', component: ChatRoomView }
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

import {createRouter, createWebHistory} from 'vue-router'
import {useAuthStore} from '@/auth/auth.js'

// Layout
import AppLayout from '@/views/HomePage.vue'

// Public views
import LoginPage from '@/views/LoginPage.vue'
import RegisterPage from '@/views/RegisterPage.vue'

// Views
import MapView from '@/views/MapView.vue'
import ChatView from '@/views/ChatView.vue'
import ChatHome from '@/components/chat/ChatHome.vue'
import ChatRoom from '@/components/chat/ChatRoom.vue'

// Modals
import UserInfoModal from '@/components/modals/UserInfoModal.vue'
import EventInfoModal from '@/components/modals/EventInfoModal.vue'
import RequestModal from '@/components/modals/RequestModal.vue'
import UserAccountModal from '@/components/modals/UserAccountModal.vue'
import CreateEventModal from "@/components/modals/CreateEventModal.vue";
import OrganizerEventModal from "@/components/modals/OrganizerEventModal.vue";

const router = createRouter({
    history: createWebHistory(),
    routes: [
        {
            path: '/',
            component: AppLayout,
            meta: { requiresAuth: true },
            children: [
                {
                    path: 'map',
                    name: 'map',
                    component: MapView,
                    children: [
                        { path: 'modal/user/:userId', name: 'map-user-info', component: UserInfoModal, props: true },
                        { path: 'modal/event/:eventId', name: 'map-event-info', component: EventInfoModal, props: true },
                        { path: 'modal/event/create', name: 'map-event-create', component: CreateEventModal, props: true },
                        { path: 'modal/event/organizer', name: 'map-event-organizer', component: OrganizerEventModal, props: true },
                        { path: 'modal/request', name: 'map-request-modal', component: RequestModal },
                        { path: 'modal/account', name: 'map-account-modal', component: UserAccountModal }
                    ]
                },
                {
                    path: 'chat',
                    name: 'chat',
                    component: ChatView,
                    children: [
                        { path: '', name: 'chat-home', component: ChatHome },
                        { path: ':chatId/messages', name: 'chat-room', component: ChatRoom, props: true }
                    ]
                }
            ]
        },
        { path: '/login', name: 'login', component: LoginPage },
        { path: '/register', name: 'register', component: RegisterPage }
    ]
})

// Global navigation guard
router.beforeEach((to, from, next) => {
    const authStore = useAuthStore()
    const isPublic = to.name === 'login' || to.name === 'register'

    if (to.meta.requiresAuth && !authStore.isAuthenticated) {
        authStore.logout()
        return next({ name: 'login' })
    }

    if (isPublic && authStore.isAuthenticated) {
        return next({ name: 'map' })
    }

    next()
})

export default router

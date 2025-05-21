import {ref} from 'vue'
import {useRouter} from 'vue-router'
import {useAuthStore} from '@/auth/auth.js'

export default function useLoginForm() {
    const username = ref('')
    const password = ref('')
    const error = ref('')
    const router = useRouter()
    const auth = useAuthStore()

    const submit = async () => {
        error.value = ''
        try {
            await auth.login(username.value, password.value)
            router.push({'name': 'map'})
        } catch (err) {
            const res = err?.response?.data
            const fallback = 'Login failed. Please try again.'
            error.value = res?.messages?.at(-1)?.message || fallback
        }
    }

    return {
        username,
        password,
        error,
        submit
    }
}

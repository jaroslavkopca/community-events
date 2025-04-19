import { reactive, ref } from 'vue'
import { object, ref as yupRef, string } from 'yup'
import api from '@/auth/api.js'
import { useRouter } from 'vue-router'

export default function useRegisterForm() {
    const router = useRouter()

    const form = reactive({
        email: '',
        username: '',
        name: '',
        surname: '',
        password: '',
        confirmPassword: ''
    })

    const errors = reactive({
        email: '',
        username: '',
        name: '',
        surname: '',
        password: '',
        confirmPassword: ''
    })

    const isSubmitting = ref(false)
    const submitError = ref('')

    const schema = object({
        email: string().email('Invalid email').required('Email is required'),
        username: string().required('Username is required').min(3),
        name: string().required('First name is required'),
        surname: string().required('Last name is required'),
        password: string().required('Password is required').min(8, 'Password must be at least 8 characters'),
        confirmPassword: string()
            .oneOf([yupRef('password')], 'Passwords do not match')
            .required('Password confirmation is required'),
    })

    const clearErrors = () => {
        Object.keys(errors).forEach(key => (errors[key] = ''))
    }

    const submit = async () => {
        clearErrors()
        submitError.value = ''

        try {
            await schema.validate(form, { abortEarly: false })
            isSubmitting.value = true

            await api.post('/core/auth/register', form)
            router.push('/login')
        } catch (error) {
            if (error.name === 'ValidationError') {
                error.inner.forEach(err => {
                    errors[err.path] = err.message
                })
            } else {
                const res = error?.response?.data
                const fallback = 'Registration failed'
                submitError.value = res?.messages?.at(-1)?.message || fallback
            }
        } finally {
            isSubmitting.value = false
        }
    }

    return {
        form,
        errors,
        isSubmitting,
        submitError,
        submit
    }
}

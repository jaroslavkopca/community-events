<template>
  <div class="auth-page">
    <div class="auth-box">
      <h2 class="auth-title">Login</h2>
      <form @submit.prevent="submitLogin">
        <TextInput
            label="Username"
            id="username"
            placeholder="Enter your username"
            v-model="username"
        />
        <TextInput
            label="Password"
            id="password"
            type="password"
            placeholder="Enter your password"
            v-model="password"
        />
        <FormButton>Login</FormButton>
        <p v-if="error" class="auth-error">{{ error }}</p>
      </form>
      <p class="auth-link">
        Don't have an account?
        <router-link to="/register">Register</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import {ref} from 'vue'
import {useAuthStore} from '@/auth/auth.js'
import {useRouter} from 'vue-router'
import TextInput from '@/components/inputs/TextInput.vue'
import FormButton from '@/components/buttons/FormButton.vue'

const username = ref('')
const password = ref('')
const error = ref('')
const auth = useAuthStore()
const router = useRouter()

const submitLogin = async () => {
  error.value = ''
  try {
    await auth.login(username.value, password.value)
    router.push('/')
  } catch (err) {
    const res = err?.response?.data
    const fallback = 'Login failed. Please try again.'

    if (res?.messages?.length) {
      error.value = res.messages.at(-1)?.message || fallback
    } else {
      error.value = fallback
    }
  }

}
</script>

<style scoped src="@/assets/styles/auth.css"></style>r

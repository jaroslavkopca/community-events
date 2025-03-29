<template>
  <div class="auth-page">
    <div class="auth-box">
      <h2 class="auth-title">Register</h2>
      <form @submit.prevent="submitRegister">
        <TextInput
            label="Username"
            id="username"
            placeholder="Choose a username"
            v-model="username"
        />
        <TextInput
            label="Password"
            id="password"
            type="password"
            placeholder="Create a password"
            v-model="password"
        />
        <TextInput
            label="Confirm Password"
            id="confirm"
            type="password"
            placeholder="Repeat your password"
            v-model="confirm"
        />
        <FormButton>Register</FormButton>
        <p v-if="error" class="auth-error">{{ error }}</p>
      </form>
      <p class="auth-link">
        Already have an account?
        <router-link to="/login">Login</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import {ref} from 'vue'
import {useRouter} from 'vue-router'
import TextInput from '@/components/inputs/TextInput.vue'
import FormButton from '@/components/buttons/FormButton.vue'
// Replace this with your actual registration logic (store or API)
const username = ref('')
const password = ref('')
const confirm = ref('')
const error = ref('')
const router = useRouter()

const submitRegister = async () => {
  if (password.value !== confirm.value) {
    error.value = 'Passwords do not match'
    return
  }

  try {
    // TODO: replace with your store/auth logic
    // await auth.register(username.value, password.value)
    console.log('Registered with:', username.value, password.value)
    router.push('/login')
  } catch (err) {
    error.value = 'Registration failed'
  }
}
</script>

<style scoped src="@/assets/styles/auth.css"></style>


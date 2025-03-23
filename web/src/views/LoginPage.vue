<template>
  <div class="login-container">
    <h2>Login</h2>
    <form @submit.prevent="submitLogin">
      <input v-model="username" placeholder="Username" required />
      <input v-model="password" type="password" placeholder="Password" required />
      <button type="submit">Login</button>
      <p v-if="error" class="error">{{ error }}</p>
    </form>
  </div>
</template>

<script setup>
import {ref} from 'vue'
import {useAuthStore} from '../store/auth'
import {useRouter} from 'vue-router'

const username = ref('')
const password = ref('')
const error = ref('')
const auth = useAuthStore()
const router = useRouter()

const submitLogin = async () => {
  try {
    await auth.login(username.value, password.value)
    router.push('/')
  } catch (err) {
    error.value = 'Invalid credentials'
  }
}
</script>

<style scoped>
.login-container {
  max-width: 400px;
  margin: 100px auto;
  text-align: center;
}
input {
  display: block;
  width: 100%;
  margin: 10px 0;
}
button {
  padding: 10px 20px;
}
.error {
  color: red;
}
</style>

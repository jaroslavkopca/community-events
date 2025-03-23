<template>
  <div class="home">
    <h1>Welcome, {{ username }}</h1>
    <button @click="logout">Logout</button>
  </div>
</template>

<script setup>
import {useAuthStore} from '../store/auth'
import {useRouter} from 'vue-router'

const auth = useAuthStore()
const router = useRouter()

const username = auth.username

const logout = () => {
  auth.logout()
  router.push('/login')
}
</script>

<style scoped>
.home {
  text-align: center;
  margin-top: 100px;
}
</style>

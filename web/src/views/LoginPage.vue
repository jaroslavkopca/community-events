<template>
  <div class="auth-page">
    <div class="auth-box">
      <h2 class="auth-title">Login</h2>

      <form @submit.prevent="submit">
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
import useLoginForm from '@/components/composables/forms/useLoginForm.js'
import TextInput from '@/components/inputs/TextInput.vue'
import FormButton from '@/components/buttons/FormButton.vue'

const { username, password, error, submit } = useLoginForm()
</script>

<style scoped src="@/assets/styles/auth.css"></style>

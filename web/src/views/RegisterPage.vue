<template>
  <div class="auth-page">
    <div class="auth-box">
      <h2 class="auth-title">Register</h2>

      <form @submit.prevent="submit">
        <TextInput
            label="Email"
            placeholder="Enter your email"
            v-model="form.email"
            :error="errors.email"
        />
        <TextInput
            label="Username"
            placeholder="Choose a username"
            v-model="form.username"
            :error="errors.username"
        />
        <TextInput
            label="First Name"
            placeholder="Your first name"
            v-model="form.name"
            :error="errors.name"
        />
        <TextInput
            label="Last Name"
            placeholder="Your last name"
            v-model="form.surname"
            :error="errors.surname"
        />
        <TextInput
            label="Password"
            type="password"
            placeholder="Create a password"
            v-model="form.password"
            :error="errors.password"
        />
        <TextInput
            label="Confirm Password"
            type="password"
            placeholder="Repeat your password"
            v-model="form.confirmPassword"
            :error="errors.confirmPassword"
        />

        <FormButton :disabled="isSubmitting">Register</FormButton>
        <p v-if="submitError" class="auth-error">{{ submitError }}</p>
      </form>

      <p class="auth-link">
        Already have an account?
        <router-link to="/login">Login</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import useRegisterForm from '@/components/composables/forms/useRegisterForm.js'
import TextInput from '@/components/inputs/TextInput.vue'
import FormButton from '@/components/buttons/FormButton.vue'

const { form, errors, isSubmitting, submitError, submit } = useRegisterForm()
</script>

<style scoped src="@/assets/styles/auth.css"></style>

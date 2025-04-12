<template>
  <div class="auth-page">
    <div class="auth-box">
      <h2 class="auth-title">Register</h2>
      <form @submit.prevent="submitRegister">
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
import {reactive, ref} from 'vue';
import {object, ref as yupRef, string} from 'yup';
import TextInput from '@/components/inputs/TextInput.vue';
import FormButton from '@/components/buttons/FormButton.vue';
import {useRouter} from 'vue-router';
import api from '@/auth/axios.js';

const router = useRouter();
const submitError = ref('');
const isSubmitting = ref(false);

// Form data
const form = reactive({
  email: '',
  username: '',
  name: '',
  surname: '',
  password: '',
  confirmPassword: ''
});

// Error messages
const errors = reactive({
  email: '',
  username: '',
  name: '',
  surname: '',
  password: '',
  confirmPassword: ''
});

// Yup validation schema
const schema = object({
  email: string().email('Invalid email').required('Email is required'),
  username: string().required('Username is required').min(3),
  name: string().required('First name is required'),
  surname: string().required('Last name is required'),
  password: string().required('Password is required').min(8, 'Password must be at least 8 characters'),
  confirmPassword: string()
      .oneOf([yupRef('password')], 'Passwords do not match')
      .required('Password confirmation is required'),
});

// Form submit
const submitRegister = async () => {
  clearErrors();
  submitError.value = '';

  try {
    schema.validateSync(form, {abortEarly: false});

    isSubmitting.value = true;
    await api.post('/api/core/auth/register', form);
    router.push('/login');
  } catch (error) {
    if (error.name === 'ValidationError') {
      error.inner.forEach(err => {
        errors[err.path] = err.message;
      });
    } else {
      const res = error?.response?.data
      const fallback = 'Registration failed'

      if (res?.messages?.length) {
        submitError.value = res.messages.at(-1)?.message || fallback
      } else {
        submitError.value = fallback
      }
    }
  } finally {
    isSubmitting.value = false;
  }
};

const clearErrors = () => {
  for (const key in errors) {
    errors[key] = '';
  }
};
</script>

<style scoped src="@/assets/styles/auth.css"></style>

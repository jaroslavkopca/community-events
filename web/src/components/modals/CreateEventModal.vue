<template>
  <div class="overlay">
    <div class="modal">
      <h2 class="modal-title">Create Event</h2>
      <form @submit.prevent="submit">
        <TextInput
            label="Title"
            placeholder="Enter event title"
            v-model="form.title"
            :error="errors.title"
        />

        <TextInput
            label="Description"
            type="textarea"
            placeholder="Write a short description"
            v-model="form.description"
            :error="errors.description"
        />

        <div class="select-group">
          <label>Category</label>
          <select v-model="form.category">
            <option disabled value="">Select a category</option>
            <option value="PARTY">Party</option>
            <option value="HOBBY">Hobby</option>
            <option value="SPORTS">Sports</option>
            <option value="SOCIAL">Social</option>
          </select>
          <p class="error" v-if="errors.category">{{ errors.category }}</p>
        </div>

        <div class="select-group">
          <label>Visibility</label>
          <select v-model="form.visibility">
            <option value="PUBLIC">Public</option>
            <option value="PRIVATE">Private</option>
          </select>
          <p class="error" v-if="errors.visibility">{{ errors.visibility }}</p>
        </div>

        <FormButton :disabled="isSubmitting">Create</FormButton>

        <p class="form-error" v-if="submitError">{{ submitError }}</p>
        <button class="cancel-btn" type="button" @click="$emit('close')">Cancel</button>
      </form>
    </div>
  </div>
</template>

<script setup>
import {reactive, ref} from 'vue'
import {object, string} from 'yup'
import api from '@/auth/axios.js'
import TextInput from '@/components/inputs/TextInput.vue'
import FormButton from '@/components/buttons/FormButton.vue'

const emit = defineEmits(['close'])
const props = defineProps({ lat: Number, lng: Number })

const form = reactive({
  title: '',
  description: '',
  category: '',
  visibility: 'PUBLIC'
})

const errors = reactive({
  title: '',
  description: '',
  category: '',
  visibility: ''
})

const isSubmitting = ref(false)
const submitError = ref('')

const schema = object({
  title: string().required('Title is required').min(5, 'Minimum 5 characters'),
  description: string().required('Description is required').min(10, 'Minimum 10 characters'),
  category: string().required('Category is required'),
  visibility: string().required('Visibility is required'),
})

const submit = async () => {
  clearErrors()
  submitError.value = ''

  try {
    await schema.validate(form, {abortEarly: false})
    isSubmitting.value = true

    await api.post('/api/core/events', {
      title: form.title.trim(),
      description: form.description.trim(),
      eventCategory: form.category,
      visibility: form.visibility,
      latitude: props.lat,
      longitude: props.lng
    })
    emit('close')
  } catch (error) {
    if (error.name === 'ValidationError') {
      error.inner.forEach(err => {
        errors[err.path] = err.message
      })
    } else {
      const res = error?.response?.data
      submitError.value = res?.messages?.[0]?.message || 'Event creation failed'
    }
  } finally {
    isSubmitting.value = false
  }
}

const clearErrors = () => {
  for (const key in errors) {
    errors[key] = ''
  }
}
</script>

<style scoped>
.overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 9999;
}

.modal {
  background: white;
  padding: 24px;
  border-radius: 12px;
  width: 360px;
  max-width: 90%;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.25);
}

.modal-title {
  margin-bottom: 1rem;
  font-size: 20px;
  text-align: center;
}

.select-group {
  display: flex;
  flex-direction: column;
  margin-bottom: 1rem;
}

.select-group select {
  padding: 8px;
  border: 1px solid #ccc;
  border-radius: 6px;
}

.error {
  color: red;
  font-size: 13px;
  margin-top: 4px;
}

.form-error {
  color: red;
  font-size: 14px;
  margin-top: 8px;
  text-align: center;
}

.cancel-btn {
  display: block;
  margin: 12px auto 0;
  background: transparent;
  border: none;
  color: #555;
  text-decoration: underline;
  cursor: pointer;
}
</style>

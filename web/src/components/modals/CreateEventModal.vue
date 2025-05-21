<template>
  <BaseModal title="Create Event" @close="$emit('close')">
    <form @submit.prevent="submit">
      <TextInput label="Title" placeholder="Enter event title" v-model="form.title" :error="errors.title" />
      <TextArea label="Description" placeholder="Write a short description" v-model="form.description" :error="errors.description" />

      <SelectInput
          label="Category"
          v-model="form.category"
          :options="[
          { value: 'PARTY', label: 'Party' },
          { value: 'HOBBY', label: 'Hobby' },
          { value: 'SPORTS', label: 'Sports' },
          { value: 'SOCIAL', label: 'Social' }
        ]"
          :error="errors.category"
      />

      <SelectInput
          label="Visibility"
          v-model="form.visibility"
          :options="[
          { value: 'PUBLIC', label: 'Public' },
          { value: 'PRIVATE', label: 'Private' }
        ]"
          :error="errors.visibility"
      />

      <FormButton :disabled="isSubmitting">Create</FormButton>
      <p class="form-error" v-if="submitError">{{ submitError }}</p>
    </form>
  </BaseModal>
</template>

<script setup>
import {reactive, ref} from 'vue'
import {object, string} from 'yup'
import BaseModal from '@/components/modals/BaseModal.vue'
import FormButton from '@/components/buttons/FormButton.vue'
import TextInput from '@/components/inputs/TextInput.vue'
import TextArea from '@/components/inputs/TextArea.vue'
import SelectInput from '@/components/inputs/SelectInput.vue'
import {createEvent} from '@/services/EventService.js'
import MapService from "@/services/MapService.js";
import router from "@/router/index.js";

const emit = defineEmits(['close'])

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
  title: string().required('Title is required').min(5),
  description: string().required('Description is required').min(10),
  category: string().required('Category is required'),
  visibility: string().required('Visibility is required')
})

const submit = async () => {
  if (isSubmitting.value) return
  Object.keys(errors).forEach(key => (errors[key] = ''))
  submitError.value = ''

  try {
    await schema.validate(form, { abortEarly: false })
    isSubmitting.value = true

    const lat = MapService.userLat.value
    const lng = MapService.userLng.value

    if (!lat || !lng) {
      throw new Error('User location not available')
    }

    await createEvent({
      title: form.title.trim(),
      description: form.description.trim(),
      eventCategory: form.category,
      visibility: form.visibility,
      latitude: lat,
      longitude: lng
    })

    emit('close')
  } catch (error) {
    if (error.name === 'ValidationError') {
      error.inner.forEach(err => (errors[err.path] = err.message))
    } else {
      const res = error?.response?.data
      submitError.value = res?.messages?.[0]?.message || error.message || 'Event creation failed'
    }
  } finally {
    isSubmitting.value = false
    router.replace({ name: 'map' })
  }
}

</script>

<style scoped>
.form-error {
  color: red;
  font-size: 14px;
  margin-top: 1rem;
  text-align: center;
}
</style>

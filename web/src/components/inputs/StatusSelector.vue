<template>
  <SelectInput
      label="Status"
      v-model="status"
      :options="statusOptions"
      @update:modelValue="update"
  />
</template>

<script setup>
import { ref } from 'vue'
import SelectInput from './SelectInput.vue'
import { useAuthStore } from '@/auth/auth'

const auth = useAuthStore()
const status = ref(auth.status || 'LOOKING')

const statusOptions = [
  { value: 'LOOKING', label: 'Looking for plans' },
  { value: 'OFFLINE', label: 'Offline' }
]

function update(val) {
  auth.setStatus(val)
}
</script>

<template>
  <button
      :class="['base-button', variantClass, { 'is-loading': loading }]"
      :disabled="loading || disabled"
      @click="handleClick"
  >
    <span v-if="loading" class="spinner"></span>
    <slot v-else />
  </button>
</template>

<script setup>
import {ref} from 'vue'

const emit = defineEmits(['click-done'])

const props = defineProps({
  variant: { type: String, default: 'primary' },
  action: { type: Function, required: true },
  disabled: Boolean
})

const loading = ref(false)

const handleClick = async () => {
  if (loading.value) return
  loading.value = true
  try {
    await props.action()
    emit('click-done')
  } catch (err) {
    console.error('AsyncButton error:', err)
  } finally {
    loading.value = false
  }
}

const variantClass = {
  primary: 'btn-primary',
  secondary: 'btn-secondary',
  danger: 'btn-danger',
  ghost: 'btn-ghost'
}[props.variant] || 'btn-primary'
</script>

<style scoped>
.base-button {
  padding: 0.5rem 1rem;
  border-radius: 8px;
  font-weight: 600;
  font-size: 14px;
  border: none;
  cursor: pointer;
  transition: 0.2s ease;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  position: relative;
}

.base-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-primary { background: #ffc107; color: #000; }
.btn-secondary { background: #f2f2f2; color: #333; }
.btn-danger { background: #e53935; color: white; }
.btn-ghost { background: transparent; border: 1px solid #ccc; color: #555; }

.spinner {
  width: 16px;
  height: 16px;
  border: 2px solid transparent;
  border-top: 2px solid #000;
  border-radius: 50%;
  animation: spin 0.6s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>

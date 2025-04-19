<template>
  <button
      :class="['base-button', variantClass]"
      :disabled="disabled"
      @click="$emit('click')"
  >
    <slot />
  </button>
</template>

<script setup>
const props = defineProps({
  variant: {
    type: String,
    default: 'primary'
  },
  disabled: Boolean
})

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
  border: none;
  cursor: pointer;
  font-size: 14px;
  transition: 0.2s ease;
}

.btn-primary {
  background: #ffc107;
  color: #000;
}

.btn-secondary {
  background: #f2f2f2;
  color: #333;
}

.btn-danger {
  background: #e53935;
  color: white;
}

.btn-ghost {
  background: transparent;
  border: 1px solid #ccc;
  color: #555;
}

.base-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>

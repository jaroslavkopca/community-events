<template>
  <PrimaryButton :disabled="disabled" v-bind="$attrs">
    <slot />
  </PrimaryButton>
</template>

<script setup>
import PrimaryButton from './PrimaryButton.vue'

defineProps({
  disabled: Boolean
})
</script>


<style scoped>
.form-button {
  width: 100%;
  padding: 12px;
  background-color: var(--primary-color);
  color: white;
  font-weight: 600;
  font-size: 16px;
  border: none;
  border-radius: var(--border-radius);
  cursor: pointer;
  transition: background-color 0.2s ease, box-shadow 0.2s ease;
}

.form-button:hover:not(:disabled) {
  background-color: var(--hover-color);
  box-shadow: 0 2px 8px rgba(250, 204, 21, 0.3);
}

.form-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

</style>

<template>
  <div class="text-input">
    <label :for="id" class="text-input__label">{{ label }}</label>
    <input
        :id="id"
        :type="type"
        :placeholder="placeholder"
        :value="modelValue"
        @input="$emit('update:modelValue', $event.target.value)"
        :class="['text-input__field', { 'text-input__field--error': error }]"
    />
    <p v-if="error" class="text-input__error">{{ error }}</p>
  </div>
</template>

<script setup>
defineProps({
  label: String,
  placeholder: String,
  id: String,
  type: {
    type: String,
    default: 'text',
  },
  modelValue: String,
  error: {
    type: String,
    default: ''
  }
})
defineEmits(['update:modelValue'])
</script>

<style scoped>
.text-input {
  margin-bottom: 1rem;
}

.text-input__label {
  display: block;
  margin-bottom: 4px;
  font-size: 14px;
  font-weight: 600;
}

.text-input__field {
  width: 100%;
  padding: 10px 16px;
  border: 1px solid var(--input-border);
  border-radius: var(--border-radius);
  font-size: 16px;
  line-height: 1.4;
  transition: border 0.2s, box-shadow 0.2s;
  box-sizing: border-box;
}

.text-input__field:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px var(--accent-color);
}

/* Add error styling */
.text-input__field--error {
  border-color: red;
}

.text-input__error {
  margin-top: 4px;
  font-size: 13px;
  color: red;
}
</style>

<template>
  <div class="text-input">
    <label v-if="label">{{ label }}</label>
    <input
        :type="type"
        :placeholder="placeholder"
        :value="modelValue"
        @input="$emit('update:modelValue', $event.target.value)"
    />
    <p v-if="error" class="error">{{ error }}</p>
  </div>
</template>

<script setup>
defineProps({
  label: String,
  placeholder: String,
  error: String,
  modelValue: String,
  type: {
    type: String,
    default: 'text'
  }
})
</script>

<style scoped>
.text-input {
  margin-bottom: 1rem;
}

input {
  width: 100%;
  padding: 0.5rem 0.75rem;
  border: 1px solid #ccc;
  border-radius: 6px;
  font-size: 14px;
}

.error {
  color: red;
  font-size: 12px;
  margin-top: 4px;
}
</style>

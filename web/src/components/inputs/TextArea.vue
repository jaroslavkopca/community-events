<template>
  <div class="text-area">
    <label v-if="label">{{ label }}</label>
    <textarea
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
  modelValue: String
})
</script>

<style scoped>
.text-area {
  margin-bottom: 1rem;
}

textarea {
  width: 100%;
  padding: 0.5rem 0.75rem;
  border: 1px solid #ccc;
  border-radius: 6px;
  font-size: 14px;
  min-height: 80px;
  resize: vertical;
}

.error {
  color: red;
  font-size: 12px;
  margin-top: 4px;
}
</style>

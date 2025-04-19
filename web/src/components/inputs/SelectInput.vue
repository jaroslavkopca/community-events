<template>
  <div class="select-input">
    <label v-if="label">{{ label }}</label>
    <select :value="modelValue" @change="$emit('update:modelValue', $event.target.value)">
      <option disabled value="">-- Select --</option>
      <option v-for="option in options" :key="option.value" :value="option.value">
        {{ option.label }}
      </option>
    </select>
    <p v-if="error" class="error">{{ error }}</p>
  </div>
</template>

<script setup>
defineProps({
  label: String,
  modelValue: String,
  options: {
    type: Array,
    required: true
  },
  error: String
})
</script>

<style scoped>
.select-input {
  margin-bottom: 1rem;
}
select {
  width: 100%;
  padding: 0.5rem;
  font-size: 14px;
  border-radius: 6px;
  border: 1px solid #ccc;
}
.error {
  color: red;
  font-size: 12px;
  margin-top: 4px;
}
</style>

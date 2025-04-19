<template>
  <div class="search-input">
    <input
        type="text"
        :placeholder="placeholder"
        v-model="modelValue"
        @input="$emit('update:modelValue', $event.target.value)"
    />
  </div>
</template>

<script setup>
defineProps({
  placeholder: { type: String, default: 'Search...' },
  modelValue: String
})
</script>

<style scoped>
.search-input {
  width: 100%;
}
input {
  width: 100%;
  padding: 0.5rem 0.75rem;
  border: 1px solid #ccc;
  border-radius: 8px;
  font-size: 14px;
}
</style>

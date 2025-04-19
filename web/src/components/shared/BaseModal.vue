<template>
  <div class="overlay" @click.self="$emit('close')">
    <div class="modal" :style="{ width }">
      <header class="modal-header" v-if="title || $slots.header">
        <slot name="header">
          <h2 class="modal-title">{{ title }}</h2>
        </slot>
        <button class="close-btn" v-if="showClose" @click="$emit('close')">✖</button>
      </header>

      <section class="modal-body">
        <slot />
      </section>

      <footer class="modal-footer" v-if="$slots.footer">
        <slot name="footer" />
      </footer>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({
  title: String,
  showClose: { type: Boolean, default: true },
  width: { type: String, default: '360px' }
})
</script>

<style scoped>
.overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 9999;
}
.modal {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.25);
  max-width: 90%;
}
.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.modal-title {
  font-size: 1.2rem;
  font-weight: bold;
}
.close-btn {
  background: none;
  border: none;
  font-size: 18px;
  cursor: pointer;
}
.modal-body {
  margin-top: 1rem;
}
.modal-footer {
  margin-top: 1.5rem;
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
}
</style>

<template>
  <div class="modal-overlay" @click.self="onClose">
    <div class="modal">
      <header class="modal-header">
        <h2>Manage Event</h2>
        <button class="close-btn" @click="$emit('close')">✖</button>
      </header>

      <section class="modal-body">
        <!-- Editable Event Info -->
        <div class="form-group">
          <label>Title:</label>
          <input v-model="editableEvent.title" :readonly="!editMode" />
        </div>

        <div class="form-group">
          <label>Description:</label>
          <textarea v-model="editableEvent.description" :readonly="!editMode" />
        </div>

        <!-- Participants -->
        <div class="participants">
          <h3>Participants ({{ event.participants?.length || 0 }})</h3>
          <ul>
            <li v-for="p in event.participants" :key="p.id">
              {{ p.name || p.username }}
            </li>
          </ul>
        </div>
      </section>

      <footer class="modal-footer">
        <button @click="toggleEditMode">
          {{ editMode ? 'Cancel Edit' : 'Edit' }}
        </button>
        <button v-if="editMode" @click="saveChanges" class="save-btn">Save</button>
        <button class="cancel-btn" @click="cancelEvent">Cancel Event</button>
      </footer>
    </div>
  </div>
</template>

<script setup>
import {reactive, ref, watch} from 'vue'
import api from '@/auth/axios.js'

const props = defineProps({
  event: Object,
  onClose: Function,
  onUpdated: Function
})

const editMode = ref(false)
const editableEvent = reactive({
  title: props.event.title,
  description: props.event.description
})

watch(() => props.event, (newEvent) => {
  editableEvent.title = newEvent.title
  editableEvent.description = newEvent.description
})

function toggleEditMode() {
  editMode.value = !editMode.value
}

async function saveChanges() {
  try {
    const res = await api.patch(`/api/core/events/${props.event.id}`, {
      title: editableEvent.title,
      description: editableEvent.description
    })

    editMode.value = false
    props.onUpdated?.(res.data.payload)
  } catch (err) {
    console.error('Failed to save event changes:', err)
  }
}

async function cancelEvent() {
  try {
    await api.patch(`/api/core/events/${props.event.id}/cancel`)
    props.onUpdated?.()
    props.onClose()
  } catch (err) {
    console.error('Failed to cancel event:', err)
  }
}
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 999;
}

.modal {
  background: white;
  padding: 1.5rem;
  width: 400px;
  border-radius: 12px;
  box-shadow: 0 2px 16px rgba(0, 0, 0, 0.25);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.close-btn {
  background: none;
  border: none;
  font-size: 20px;
  cursor: pointer;
}

.modal-body {
  margin-top: 1rem;
}

.form-group {
  margin-bottom: 1rem;
}

input,
textarea {
  width: 100%;
  padding: 0.4rem;
  border: 1px solid #ccc;
  border-radius: 6px;
  font-size: 14px;
}

.participants ul {
  list-style: none;
  padding: 0;
  margin: 0.5rem 0 0;
}

.participants li {
  background: #f5f5f5;
  padding: 0.4rem 0.6rem;
  border-radius: 4px;
  margin-bottom: 0.4rem;
}

.modal-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 1.2rem;
}

.save-btn {
  background: #4caf50;
  color: white;
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

.cancel-btn {
  background: #e53935;
  color: white;
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}
</style>

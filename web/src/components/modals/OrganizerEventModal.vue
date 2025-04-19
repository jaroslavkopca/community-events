<template>
  <BaseModal :key="event?.id" title="Manage Event" @close="$emit('close')">
  <LoadingSpinner v-if="loading" />
    <div v-else-if="event">
      <TextInput label="Title" v-model="editableEvent.title" :readonly="!editMode" />
      <TextArea label="Description" v-model="editableEvent.description" :readonly="!editMode" />
      <ParticipantList :participants="event.participants" />
    </div>

    <div v-else>
      <p class="error">Failed to load organizer event.</p>
    </div>

    <template #footer v-if="event">
      <p v-if="cancelError" class="error">{{ cancelError }}</p>
      <SecondaryButton @click="toggleEditMode">
        {{ editMode ? 'Cancel Edit' : 'Edit' }}
      </SecondaryButton>
      <PrimaryButton v-if="editMode" @click="saveChanges">Save</PrimaryButton>
      <DangerButton :disabled="loading" @click="cancelEventHandler">
        {{ loading ? 'Deleting...' : 'Delete Event' }}
      </DangerButton>
    </template>
  </BaseModal>
</template>

<script setup>
import { reactive, ref, watch, onMounted } from 'vue'
import BaseModal from '@/components/shared/BaseModal.vue'
import TextInput from '@/components/inputs/TextInput.vue'
import TextArea from '@/components/inputs/TextArea.vue'
import ParticipantList from '@/components/ui/ParticipantList.vue'
import PrimaryButton from '@/components/buttons/PrimaryButton.vue'
import SecondaryButton from '@/components/buttons/SecondaryButton.vue'
import DangerButton from '@/components/buttons/DangerButton.vue'
import LoadingSpinner from '@/components/shared/LoadingSpinner.vue'
import { getOrganizerEvent, updateEvent, deleteEvent } from '@/services/eventService.js'

const props = defineProps({
  event: Object,
  onClose: Function,
  onUpdated: Function
})

const event = ref(props.event ?? null)
const editMode = ref(false)
const loading = ref(false)

const cancelError = ref('')

const editableEvent = reactive({
  title: '',
  description: ''
})

watch(() => event.value, (e) => {
  if (e) {
    editableEvent.title = e.title
    editableEvent.description = e.description
  }
})

onMounted(async () => {
  if (!event.value) {
    loading.value = true
    try {
      const res = await getOrganizerEvent()
      event.value = res.data.payload
    } catch (err) {
      console.error('Failed to load organizer event:', err)
    } finally {
      loading.value = false
    }
  }
})

function toggleEditMode() {
  editMode.value = !editMode.value
}

async function saveChanges() {
  try {
    const res = await updateEvent(event.value.id, {
      title: editableEvent.title,
      description: editableEvent.description
    })
    event.value = res.data.payload
    editMode.value = false
    props.onUpdated?.(res.data.payload)
  } catch (err) {
    console.error('Failed to save event changes:', err)
  }
}

async function cancelEventHandler() {
  if (loading.value) return
  console.log('Cancel clicked')
  cancelError.value = ''
  loading.value = true

  try {
    await deleteEvent(event.value.id)
    props.onUpdated?.()
    props.onClose()
  } catch (error) {
    const res = error?.response?.data
    const fallback = 'Failed to delete event'
    cancelError.value = res?.messages?.at(-1)?.message || fallback
  } finally {
    loading.value = false
  }
}

// async function cancelEventHandler() {
//   if (loading.value) return
//   loading.value = true
//   cancelError.value = ''
//
//   try {
//     await deleteEvent(event.value.id)
//     props.onUpdated?.()
//     props.onClose()
//   } catch (error) {
//     const res = error?.response?.data
//     const fallback = 'Failed to delete event'
//     cancelError.value = res?.messages?.at(-1)?.message || fallback
//   } finally {
//     loading.value = false
//   }
// }


</script>

<style scoped>
.error {
  color: red;
  font-size: 14px;
  text-align: center;
  margin-top: 1rem;
}
</style>

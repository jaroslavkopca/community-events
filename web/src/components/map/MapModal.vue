<template>
  <component
      :is="modalComponent"
      v-if="modalComponent"
      v-bind="modalProps"
      @close="$emit('close')"
  />
</template>

<script setup>
import {computed} from 'vue'
import UserInfoModal from '@/components/modals/UserInfoModal.vue'
import EventInfoModal from '@/components/modals/EventInfoModal.vue'
import UserAccountModal from '@/components/modals/UserAccountModal.vue'
import EventCreateModal from '@/components/modals/CreateEventModal.vue'
import OrganizerEventModal from '@/components/modals/OrganizerEventModal.vue'
import RequestModal from '@/components/modals/RequestModal.vue'

const props = defineProps({
  type: String,
  object: Object,
  extraProps: Object
})

const emit = defineEmits(['close'])

const modalComponent = computed(() => {
  switch (props.type) {
    case 'user': return UserInfoModal
    case 'event': return EventInfoModal
    case 'account': return UserAccountModal
    case 'create-event': return EventCreateModal
    case 'organizer-event': return OrganizerEventModal
    case 'requests': return RequestModal
    default: return null
  }
})

const modalProps = computed(() => {
  const base = props.object ? { user: props.object } : {}
  if (props.type === 'event') return { event: props.object }
  if (props.type === 'organizer-event') return { event: props.object }
  if (props.type === 'create-event') return { ...props.extraProps }
  return { ...base, ...props.extraProps }
})
</script>

<template>
  <BaseModal v-if="event" :title="event.title">
    <div class="event-modal-content">
      <p class="category">{{ categoryEmoji(event.category) }} {{ event.category }}</p>
      <p class="desc">{{ event.description }}</p>

      <div class="info-group">
        <div class="info-row"><span class="label">Status:</span> <span>{{ event.status }}</span></div>
        <div class="info-row"><span class="label">Visibility:</span> <span>{{ event.eventVisibility }}</span></div>
        <div class="info-row"><span class="label">Location:</span> <span>📍 {{ formatLocation(event) }}</span></div>
      </div>

      <div class="user-section" v-if="organizer">
        <p class="section-title">Organizer</p>
        <div class="user-card">
          <img :src="organizer.avatar || defaultAvatar" class="avatar" />
          <div class="user-info">
            <p class="username">{{ organizer.username }}</p>
            <p class="email">{{ organizer.email }}</p>
          </div>
        </div>
      </div>

      <div class="user-section">
        <p class="section-title">Participants ({{ participants.length }})</p>
        <div v-if="participants.length === 0" class="empty">No participants yet</div>
        <ul class="participant-list">
          <li v-for="user in participants" :key="user.id" class="participant-card">
            <img :src="user.avatar || defaultAvatar" class="avatar" />
            <div class="user-info">
              <p class="username">{{ user.username }}</p>
              <p class="email">{{ user.email }}</p>
            </div>
          </li>
        </ul>
      </div>
    </div>
  </BaseModal>

  <BaseModal v-else-if="error" title="Error">
    <p class="error">{{ error }}</p>
  </BaseModal>
</template>

<script setup>
import {computed, onMounted, ref} from 'vue'
import BaseModal from '@/components/modals/BaseModal.vue'
import {useEventStore} from '@/store/eventStore.js'
import {useUserStore} from '@/store/userStore.js'
import defaultAvatar from '@/assets/default-avatar.png'

const props = defineProps({ eventId: String })
const emit = defineEmits(['close'])

const eventStore = useEventStore()
const userStore = useUserStore()

const error = ref(null)
const event = computed(() => eventStore.events[props.eventId])
const organizer = ref(null)
const participants = ref([])

onMounted(async () => {
  try {
    await eventStore.fetchEvent(props.eventId)

    if (event.value) {
      const organizerId = event.value.organizerId
      const participantIds = event.value.participantIds || []

      organizer.value = await userStore.fetchUser(organizerId)

      const loadedParticipants = []
      for (const id of participantIds) {
        const user = await userStore.fetchUser(id)
        if (user) loadedParticipants.push(user)
      }
      participants.value = loadedParticipants
    }
  } catch (e) {
    console.error('Failed to load event or users:', e)
    error.value = 'Failed to load event details.'
  }
})

const formatLocation = (event) => {
  return `${event.latitude.toFixed(3)}, ${event.longitude.toFixed(3)}`
}

const categoryEmoji = (cat) => ({
  PARTY: '🎉',
  HOBBY: '🎨',
  SPORTS: '🏀',
  SOCIAL: '🧑‍🤝‍🧑'
})[cat] || '📍'
</script>

<style scoped>
.event-modal-content {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.category {
  font-weight: bold;
  font-size: 1.1rem;
  color: #ffc107;
}

.desc {
  font-style: italic;
  color: #555;
  line-height: 1.4;
}

.info-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding-top: 8px;
  border-top: 1px solid #eee;
}

.info-row {
  display: flex;
  justify-content: space-between;
  font-size: 0.95rem;
}

.label {
  font-weight: 500;
  color: #333;
}

.user-section {
  margin-top: 1rem;
}

.section-title {
  font-weight: bold;
  margin-bottom: 0.5rem;
  font-size: 1rem;
}

.user-card,
.participant-card {
  display: flex;
  align-items: center;
  background: #fdfdfd;
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 0.6rem;
  margin-bottom: 0.5rem;
}

.avatar {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  object-fit: cover;
  margin-right: 0.8rem;
  border: 2px solid #ffc107;
}

.user-info {
  display: flex;
  flex-direction: column;
}

.username {
  font-weight: 600;
  color: #222;
}

.email {
  font-size: 0.85rem;
  color: #666;
}

.empty {
  font-size: 13px;
  color: #888;
  font-style: italic;
}

.error {
  color: red;
  text-align: center;
}
</style>

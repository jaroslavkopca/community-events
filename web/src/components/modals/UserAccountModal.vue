<template>
  <BaseModal title="Your Account" @close="$emit('close')">
    <div class="account-modal">
      <UserAvatar :avatar-url="auth.avatarUrl" size="64" />

      <div class="info">
        <p class="username">{{ auth.username || 'Unknown User' }}</p>

        <Checkbox
            v-if="!isOrganizer && !isParticipant"
            v-model="isPublic"
            label="Visible on map (Public)"
            @update:modelValue="handleStatusToggle"
        />


        <div class="actions">
          <SecondaryButton @click="editProfile">Edit Profile</SecondaryButton>
          <DangerButton @click="handleLogout">Logout</DangerButton>
        </div>
      </div>
    </div>

    <p class="error" v-if="error">{{ error }}</p>
  </BaseModal>
</template>

<script setup>
import {ref, watch} from 'vue'
import {useAuthStore} from '@/auth/auth.js'
import {useRouter} from "vue-router";

import BaseModal from '@/components/modals/BaseModal.vue'
import UserAvatar from '@/components/ui/UserAvatar.vue'
import SecondaryButton from '@/components/buttons/SecondaryButton.vue'
import DangerButton from '@/components/buttons/DangerButton.vue'
import Checkbox from "@/components/inputs/Checkbox.vue";
import {updateStatus} from '@/services/UserService.js'

const emit = defineEmits(['close'])
const auth = useAuthStore()
const router = useRouter()
const error = ref('')

const isPublic = ref(auth.status === 'PUBLIC')
const isOrganizer = ref(auth.isOrganizer)
const isParticipant = ref(auth.isParticipant)
const isLoggingOut = ref(false)

watch(
    () => auth.status,
    (newStatus) => {
      isPublic.value = newStatus === 'PUBLIC'
    }
)

async function handleStatusToggle() {
  error.value = ''
  const newStatus = isPublic.value ? 'PUBLIC' : 'ONLINE'

  try {
    const payload = { status: newStatus }

    if (newStatus === 'PUBLIC') {
      const coords = await getUserLocation()
      payload.latitude = coords.latitude
      payload.longitude = coords.longitude
    }
    await updateStatus(payload)
  } catch (err) {
    error.value = 'Failed to update status.'
    isPublic.value = auth.status === 'PUBLIC'
  }
}

function getUserLocation() {
  return new Promise((resolve, reject) => {
    if (!navigator.geolocation) {
      return reject(new Error('Geolocation not supported'))
    }

    navigator.geolocation.getCurrentPosition(
        (pos) => resolve(pos.coords),
        () => reject(new Error('Failed to get location'))
    )
  })
}

async function handleLogout() {
  if (isLoggingOut.value) return
  isLoggingOut.value = true
  await auth.logout()
  emit('close')
  router.push('/login')
}

function editProfile() {
  alert('Edit profile functionality coming soon!')
}
</script>

<style scoped>
.account-modal {
  display: flex;
  gap: 1.5rem;
  align-items: flex-start;
}

.info {
  flex: 1;
}

.username {
  font-weight: bold;
  font-size: 1.1rem;
  margin-bottom: 0.5rem;
}

.status-toggle {
  margin-bottom: 1rem;
}

.actions {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.error {
  margin-top: 1rem;
  color: red;
  font-size: 0.9rem;
  text-align: center;
}
</style>

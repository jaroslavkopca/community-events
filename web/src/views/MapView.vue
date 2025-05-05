<template>
  <div class="map-wrapper">
    <div id="map" class="map-container"></div>

    <AccountButton
        :avatar-url="useAuthStore().avatar"
        :show-status="useAuthStore().status === 'PUBLIC'"
        @click="openUserAccountModal"
    />
    <UserAccountModal v-if="showUserAccountModal" @close="closeUserAccountModal" />

    <EventCreateModal
        v-if="showCreateModal"
        :lat="userLat"
        :lng="userLng"
        @close="closeCreateModal"
    />

    <EventInfoModal
        v-if="selectedEvent"
        :event="selectedEvent"
        @close="deselectEvent"
    />

    <OrganizerEventModal
        v-if="showOrganizerModal"
        :event="selectedOrganizerEvent"
        @close="closeOrganizerModal"
    />

    <UserInfoModal
        v-if="selectedUser"
        :user="selectedUser"
        :canInvite="true"
        @close="deselectUser"
    />

  </div>
</template>

<script setup>
import {useMap} from '@/components/composables/map/useMap.js'
import {useEventModals} from '@/components/composables/map/useEventModals.js'

import EventCreateModal from '@/components/modals/CreateEventModal.vue'
import EventInfoModal from '@/components/modals/EventInfoModal.vue'
import UserInfoModal from '@/components/modals/UserInfoModal.vue'
import OrganizerEventModal from '@/components/modals/OrganizerEventModal.vue'

import {useAuthStore} from '@/auth/auth.js'
import UserAccountModal from "@/components/modals/UserAccountModal.vue";
import {useShowUserAccountModal} from "@/components/composables/user/showUserAccountModal.js";
import AccountButton from "@/components/buttons/AccountButton.vue";

const {
  showCreateModal,
  showOrganizerModal,
  selectedOrganizerEvent,
  selectedEvent,
  selectedUser,
  openCreateModal,
  closeCreateModal,
  openOrganizerModal,
  closeOrganizerModal,
  deselectEvent,
  deselectUser
} = useEventModals()

const {
  showUserAccountModal,
  openUserAccountModal,
  closeUserAccountModal
} = useShowUserAccountModal()

const {
  mapRef,
  userLat,
  userLng
} = useMap(selectedEvent, selectedUser)

defineExpose({
  openEventModal: async () => {
    const auth = useAuthStore()
    if (auth.roles.indexOf('ORGANIZER') !== -1) {
      try {
        openOrganizerModal()
      } catch (err) {
        console.error('Failed to load organizer event:', err)
      }
    } else {
      openCreateModal()
    }
  }
})
</script>

<style scoped>
.map-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
}
.map-container {
  width: 100%;
  height: 100%;
  z-index: 0;
}

</style>

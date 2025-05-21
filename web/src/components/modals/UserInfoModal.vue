<template>
  <BaseModal v-if="user" :title="user.username || 'User Info'">
    <div v-if="loading" class="p-4 text-center text-sm text-gray-500">Loading...</div>
    <div v-else-if="error" class="p-4 text-center text-sm text-red-500">{{ error }}</div>
    <div v-else class="p-4 space-y-4">
      <div class="flex items-center gap-4">
        <img :src="user.avatar || defaultAvatar" alt="Avatar" class="avatar" />
        <div class="flex flex-col">
          <div class="text-lg font-semibold">{{ user.username }}</div>
          <div class="text-sm text-gray-500">{{ user.email }}</div>
          <UserStatusTag :status="user.status" class="mt-1 w-max" />
        </div>
      </div>

      <div v-if="chatId" class="flex justify-end">
        <button class="text-blue-500 text-sm flex items-center gap-1" @click="router.push({ name: 'chat-room', params: { chatId: chatId } })">
          💬 Chat
        </button>
      </div>

      <AsyncButton
          v-if="canInvite"
          variant="primary"
          :action="handleInvite"
          class="w-full"
      >
        Invite to Event
      </AsyncButton>
    </div>
  </BaseModal>

  <BaseModal v-else-if="error" title="Error">
    <p class="p-4 text-red-500 text-center">{{ error }}</p>
  </BaseModal>
</template>

<script setup>
import {computed, onMounted, ref} from 'vue'
import BaseModal from '@/components/modals/BaseModal.vue'
import UserStatusTag from '@/components/ui/UserStatusTag.vue'
import AsyncButton from '@/components/buttons/AsyncButton.vue'
import {inviteUser} from '@/services/UserService.js'
import {useUserStore} from '@/store/userStore.js'
import {useAuthStore} from '@/auth/auth.js'
import {useEventStore} from '@/store/eventStore.js'
import {useChatStore} from '@/store/chatStore.js'
import defaultAvatar from '@/assets/default-avatar.png'
import router from "@/router/index.js";
import chatService from "@/services/chat/ChatService.js";

const props = defineProps({ userId: String })
const emit = defineEmits(['close'])

const userStore = useUserStore()
const eventStore = useEventStore()
const chatStore = useChatStore()
const auth = useAuthStore()

const user = computed(() => userStore.users[props.userId])
const userEvent = ref(null)
const chatId = ref(null)
const error = ref(null)
const loading = ref(false)

const isOrganizer = computed(() => userEvent.value?.organizerId === user.value?.id)
const canInvite = computed(() =>
    user.value?.status === 'PUBLIC' &&
    auth.userId !== user.value?.id &&
    auth.roles.includes('ORGANIZER')
)

onMounted(async () => {
  loading.value = true
  try {
    if (!user.value) {
      await userStore.fetchUser(props.userId)
    }
    chatId.value = await chatService.findChatWithUser(props.userId)
  } catch (e) {
    console.error(e)
    error.value = 'Failed to load user info'
  } finally {
    loading.value = false
  }
})

const handleInvite = async () => {
  try {
    await inviteUser(props.userId)
  } catch (err) {
    console.error('Invite failed:', err)
  }
}
</script>

<style scoped>
.avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  border: 2px solid #ffc107;
  object-fit: cover;
}
</style>

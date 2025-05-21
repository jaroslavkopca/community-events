<template>
  <div class="participant-list">
    <p v-if="!users.length" class="empty">No participants yet</p>
    <ul v-else>
      <li v-for="user in users" :key="user.id" class="participant-card">
        <img :src="user.avatar || defaultAvatar" alt="Avatar" class="avatar" />
        <div class="info">
          <p class="username">{{ user.username }}</p>
          <p class="email" v-if="user.email">{{ user.email }}</p>
        </div>
      </li>
    </ul>
  </div>
</template>

<script setup>
import {onMounted, ref, watch} from 'vue'
import {useUserStore} from '@/store/userStore.js'
import defaultAvatar from '@/assets/default-avatar.png'

const props = defineProps({
  participantIds: {
    type: Array,
    required: true
  }
})

const users = ref([])
const store = useUserStore()

const loadUsers = async () => {
  if (!props.participantIds?.length) {
    users.value = []
    return
  }

  const all = []
  for (const id of props.participantIds) {
    const user = await store.fetchUser(id)
    if (user) all.push(user)
  }
  users.value = all
}

onMounted(loadUsers)
watch(() => props.participantIds, loadUsers, { deep: true })
</script>

<style scoped>
.participant-list {
  margin-top: 1rem;
}

.empty {
  font-size: 13px;
  color: #888;
  text-align: center;
}

ul {
  list-style: none;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
}

.participant-card {
  display: flex;
  align-items: center;
  background: #fefefe;
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 0.6rem 0.8rem;
  box-shadow: 0 1px 2px rgba(0,0,0,0.05);
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  margin-right: 0.8rem;
  object-fit: cover;
  border: 2px solid #ffc107;
}

.info {
  display: flex;
  flex-direction: column;
}

.username {
  font-weight: 600;
  color: #333;
}

.email {
  font-size: 0.85rem;
  color: #777;
}
</style>

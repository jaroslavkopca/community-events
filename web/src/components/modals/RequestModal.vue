<template>
  <BaseModal v-if="requests" :title="'Your Requests'">
    <div class="request-modal-content">
      <h3>Received</h3>
      <div v-if="receivedRequests.length === 0">No received requests</div>
      <div v-else class="request-list">
        <RequestCard
            v-for="req in receivedRequests"
            :key="req.id"
            :request-id="req.id"
            type="received"
        />
      </div>

      <h3>Sent</h3>
      <div v-if="sentRequests.length === 0">No sent requests</div>
      <div v-else class="request-list">
        <RequestCard
            v-for="req in sentRequests"
            :key="req.id"
            :request-id="req.id"
            type="sent"
        />
      </div>
    </div>
  </BaseModal>
</template>


<script setup>
import {computed, onMounted, ref, watch} from "vue";
import {useRequestStore} from "@/store/requestStore.js";
import RequestCard from "@/components/request/RequestCard.vue";
import BaseModal from "@/components/modals/BaseModal.vue";
import {useRouter} from "vue-router";

const store = useRequestStore()
const router = useRouter()
const error = ref(null)
const loading = ref(false)

const requests = computed(() => store.requests)
const receivedRequests = computed(() =>  store.receivedRequests)
const sentRequests = computed(() =>  store.sentRequests)

onMounted(async () => {
  loading.value = true
  try {
      await store.fetchMyRequests()
      console.log(store.requests)
  } catch (e) {
    console.error('Failed to load requests:', e)
    error.value = 'Failed to load requests.'
  } finally {
    loading.value = false
  }
})

watch(() => store.requests, () => {
console.log('Requests changed watcher')
})
</script>

<style scoped>
.request-modal-content {
  max-height: 60vh;
  overflow-y: auto;
  padding-right: 6px;
}

.request-modal-content::-webkit-scrollbar {
  width: 6px;
}
.request-modal-content::-webkit-scrollbar-thumb {
  background-color: #ccc;
  border-radius: 3px;
}
</style>

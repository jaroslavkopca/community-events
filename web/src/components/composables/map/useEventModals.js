import { ref } from 'vue'

export function useEventModals() {
    const showCreateModal = ref(false)
    const showOrganizerModal = ref(false)

    const selectedOrganizerEvent = ref(null)
    const selectedEvent = ref(null)
    const selectedUser = ref(null)

    const openCreateModal = () => (showCreateModal.value = true)
    const closeCreateModal = () => (showCreateModal.value = false)

    const openOrganizerModal = (event) => {
        selectedOrganizerEvent.value = event
        showOrganizerModal.value = true
    }
    const closeOrganizerModal = () => (showOrganizerModal.value = false)

    const selectEvent = (event) => (selectedEvent.value = event)
    const deselectEvent = () => (selectedEvent.value = null)

    const selectUser = (user) => (selectedUser.value = user)
    const deselectUser = () => (selectedUser.value = null)

    return {
        showCreateModal,
        showOrganizerModal,
        selectedOrganizerEvent,
        selectedEvent,
        selectedUser,
        openCreateModal,
        closeCreateModal,
        openOrganizerModal,
        closeOrganizerModal,
        selectEvent,
        deselectEvent,
        selectUser,
        deselectUser
    }
}

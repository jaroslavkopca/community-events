import { ref } from 'vue'

const showUserAccountModal = ref(false)

export function useShowUserAccountModal() {
    const openUserAccountModal = () => (showUserAccountModal.value = true)
    const closeUserAccountModal = () => (showUserAccountModal.value = false)

    return {
        showUserAccountModal,
        openUserAccountModal,
        closeUserAccountModal
    }
}

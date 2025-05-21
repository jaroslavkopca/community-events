// import {readonly, ref} from 'vue'
//
// const modalType = ref(null)
// const modalObject = ref(null)
// const modalProps = ref({})
//
// function openModal(type, object = null, extraProps = {}) {
//     modalType.value = type
//     modalObject.value = object
//     modalProps.value = extraProps
// }
//
// function closeModal() {
//     modalType.value = null
//     modalObject.value = null
//     modalProps.value = {}
// }
//
// export function useModalManager() {
//     return {
//         modalType: readonly(modalType),
//         modalObject: readonly(modalObject),
//         modalProps: readonly(modalProps),
//         openModal,
//         closeModal
//     }
// }

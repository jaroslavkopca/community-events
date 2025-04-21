<template>
  <PrimaryButton class="invite-btn" v-bind="$attrs">
    <slot>Invite</slot>
  </PrimaryButton>
</template>

<script setup>
import PrimaryButton from './PrimaryButton.vue'
</script>

<script setup lang="ts">
const account = defineModel<string>({ required: true })

function onInput(event: Event) {
  const input = event.target as HTMLInputElement
  account.value = input.value.replace(/\D/g, '').slice(0, 10)
  input.value = account.value
}
</script>

<template>
  <input :value="account" class="field" inputmode="numeric" autocomplete="off" placeholder="0000000000" @input="onInput" />
</template>

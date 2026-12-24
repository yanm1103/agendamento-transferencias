<script setup lang="ts">
const account = defineModel<string>({ required: true })

function onInput(event: Event) {
  const input = event.target as HTMLInputElement
  const digits = onlyDigits(input.value).slice(0, 10)
  const caret = onlyDigits(input.value.slice(0, input.selectionStart ?? undefined)).length

  // Escrevendo os dígitos direto invés de ler account.value aqui pois ele só muda depois que o componente pai atualiza.
  // Com o valor antigo, o texto era trocado duas vezes, e o cursor pulava para o fim ao corrigir um dígito do meio
  if (input.value !== digits) {
    input.value = digits
    input.setSelectionRange(caret, caret)
  }
  account.value = digits
}

function onlyDigits(text: string) {
  return text.replace(/\D/g, '')
}
</script>

<template>
  <input :value="account" class="field" inputmode="numeric" autocomplete="off" placeholder="0000000000" @input="onInput" />
</template>

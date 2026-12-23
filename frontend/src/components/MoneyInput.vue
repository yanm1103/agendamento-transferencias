<script setup lang="ts">
import { formatCents } from '../utils/format'

defineOptions({ inheritAttrs: false })

// Guardando em centavos inteiros invés de reais aqui pois contas com casas decimais em JavaScript introduzem erro.
// Por exemplo, 0.1 + 0.2 != 0.3
const cents = defineModel<number>({ required: true })

// 13 dígitos inteiros + 2 casas, o mesmo limite da API
const MAX_DIGITS = 15

function display() {
  return cents.value ? formatCents(cents.value) : ''
}

function onInput(event: Event) {
  const input = event.target as HTMLInputElement
  cents.value = Number(input.value.replace(/\D/g, '').slice(0, MAX_DIGITS))
  input.value = display()
}
</script>

<template>
  <div class="relative">
    <span class="pointer-events-none absolute inset-y-0 left-3 flex items-center text-muted" aria-hidden="true">R$</span>
    <input v-bind="$attrs" :value="display()" class="field pl-10!" inputmode="numeric" autocomplete="off" placeholder="0,00" @input="onInput" />
  </div>
</template>

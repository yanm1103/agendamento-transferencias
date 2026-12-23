<script setup lang="ts">
import { CalendarDays } from '@lucide/vue'

defineOptions({ inheritAttrs: false })

// A data fica sempre como texto (2026-12-25), sem virar um Date, para nenhum fuso mudar o dia escolhido
const date = defineModel<string>({ required: true })
</script>

<template>
  <div class="relative">
    <input v-bind="$attrs" v-model="date" type="date" class="field" />
    <CalendarDays class="pointer-events-none absolute right-3 top-3 size-5 text-accent" aria-hidden="true" />
  </div>
</template>

<style scoped>
/* O ícone do navegador fica invisível, mas continua clicável, atrás do nosso */
input::-webkit-calendar-picker-indicator {
  opacity: 0;
  cursor: pointer;
}
</style>

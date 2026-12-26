<script setup lang="ts">
import { analyticsEnabled } from '../utils/analytics'
</script>

<template>
  <aside class="bg-warning-tint px-4 py-3 text-center text-sm text-warning-ink">
    ⚠️ Ambiente de demonstração rodando em
    <a href="https://render.com" target="_blank" rel="noopener" class="italic underline underline-offset-2">Render</a>.
    O primeiro acesso pode levar cerca de 1 minuto, e os agendamentos são apagados quando o servidor reinicia.
    <template v-if="analyticsEnabled">O uso é medido de forma anônima.</template>
  </aside>
</template>

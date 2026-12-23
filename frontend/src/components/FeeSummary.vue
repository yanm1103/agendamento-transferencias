<script setup lang="ts">
import type { Simulation } from '../api/transfers'
import { formatCurrency } from '../utils/format'

defineProps<{ amountInCents: number; simulation: Simulation | null; loading: boolean; error: string }>()
</script>

<template>
  <div v-if="error" role="alert" class="rounded bg-danger-tint px-4 py-3 text-sm text-danger">{{ error }}</div>
  <div v-else class="rounded bg-tint px-4 py-3" aria-live="polite" :aria-busy="loading">
    <dl v-if="simulation" class="space-y-1.5 text-sm tabular-nums">
      <div class="flex justify-between gap-4">
        <dt class="text-muted">Valor</dt>
        <dd>{{ formatCurrency(amountInCents / 100) }}</dd>
      </div>
      <div class="flex justify-between gap-4">
        <dt class="text-muted">Taxa</dt>
        <dd>{{ formatCurrency(simulation.fee) }}</dd>
      </div>
      <div class="flex items-baseline justify-between gap-4 pt-1 font-semibold">
        <dt>Total</dt>
        <dd class="text-lg">{{ formatCurrency(simulation.totalAmount) }}</dd>
      </div>
    </dl>
    <p v-else class="text-sm text-muted">
      {{ loading ? 'Calculando a taxa…' : 'Informe o valor e a data para ver a taxa.' }}
    </p>
  </div>
</template>

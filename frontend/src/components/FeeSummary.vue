<script setup lang="ts">
import { TriangleAlert } from '@lucide/vue'

import type { Simulation } from '../api/transfers'
import { formatCurrency } from '../utils/format'
import FeeRow from './FeeRow.vue'

defineProps<{ amountInCents: number; simulation: Simulation | null; loading: boolean; error: string; canRetry: boolean }>()
const emit = defineEmits<{ retry: [] }>()
</script>

<template>
  <!-- A mesma altura em todos os estados, para o formulário não mudar de tamanho a cada troca de data -->
  <div v-if="error" role="alert" class="flex min-h-28 items-center gap-3 rounded-lg bg-danger-tint px-4 py-3 text-sm text-danger">
    <TriangleAlert class="size-6 shrink-0" aria-hidden="true" />
    <div>
      <p>{{ error }}</p>
      <button v-if="canRetry" type="button" class="mt-2 font-medium underline underline-offset-4" @click="emit('retry')">
        Tentar novamente
      </button>
    </div>
  </div>
  <div v-else class="flex min-h-28 flex-col justify-center rounded-lg bg-tint px-4 py-3" aria-live="polite" :aria-busy="loading">
    <dl v-if="simulation" class="space-y-1.5 text-sm tabular-nums">
      <div class="flex justify-between gap-4">
        <dt class="text-muted">Valor</dt>
        <dd>{{ formatCurrency(amountInCents / 100) }}</dd>
      </div>
      <FeeRow :fee="simulation.fee" :rule="simulation.feeRule" />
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

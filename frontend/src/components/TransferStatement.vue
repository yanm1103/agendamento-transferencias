<script setup lang="ts">
import { ArrowRight, CalendarClock } from '@lucide/vue'

import type { Transfer } from '../api/transfers'
import { formatCurrency, formatDate, formatDateTime } from '../utils/format'
import FeeRow from './FeeRow.vue'

defineProps<{ transfers: Transfer[]; loading: boolean; error: string }>()
const emit = defineEmits<{ retry: [] }>()
</script>

<template>
  <section class="card" aria-labelledby="statement-title">
    <header class="flex items-baseline justify-between gap-4 border-b border-line p-5 sm:p-6">
      <h2 id="statement-title" class="text-xl font-semibold">Extrato</h2>
      <p v-if="transfers.length" class="text-sm text-muted tabular-nums">
        {{ transfers.length }} {{ transfers.length === 1 ? 'agendamento' : 'agendamentos' }}
      </p>
    </header>

    <div v-if="error" role="alert" class="p-5 sm:px-6">
      <p class="text-sm text-danger">{{ error }}</p>
      <button type="button" class="button-secondary mt-4" @click="emit('retry')">Tentar novamente</button>
    </div>
    <p v-else-if="loading" class="p-5 text-sm text-muted sm:px-6" role="status">Carregando agendamentos…</p>
    <div v-else-if="!transfers.length" class="flex flex-col items-center px-6 py-14 text-center">
      <CalendarClock class="size-10 text-accent" :stroke-width="1.5" aria-hidden="true" />
      <p class="mt-4 font-medium">Nenhuma transferência agendada</p>
      <p class="mt-1 text-sm text-muted">Os agendamentos que você confirmar aparecem aqui.</p>
    </div>

    <ul v-else class="divide-y divide-line">
      <li v-for="transfer in transfers" :key="transfer.id" class="flex flex-wrap justify-between gap-x-6 gap-y-3 p-5 tabular-nums sm:px-6">
        <div>
          <p class="flex items-center gap-2 font-medium">
            <span><span class="sr-only">De </span>{{ transfer.sourceAccount }}</span>
            <ArrowRight class="size-4 shrink-0 text-accent" aria-hidden="true" />
            <span><span class="sr-only">para </span>{{ transfer.destinationAccount }}</span>
          </p>
          <p class="mt-1.5 text-sm">Transferência em {{ formatDate(transfer.transferDate) }}</p>
          <p class="mt-0.5 text-sm text-muted">Agendada em {{ formatDateTime(transfer.scheduledAt) }}</p>
        </div>
        <dl class="w-full space-y-0.5 text-sm sm:w-64">
          <div class="flex justify-between gap-4">
            <dt class="text-muted">Valor</dt>
            <dd>{{ formatCurrency(transfer.amount) }}</dd>
          </div>
          <FeeRow :fee="transfer.fee" :rule="transfer.feeRule" />
          <div class="flex justify-between gap-4 font-semibold">
            <dt>Total</dt>
            <dd>{{ formatCurrency(transfer.totalAmount) }}</dd>
          </div>
        </dl>
      </li>
    </ul>
  </section>
</template>

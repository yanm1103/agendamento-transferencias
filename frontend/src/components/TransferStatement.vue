<script setup lang="ts">
import { ArrowRight, CalendarClock, Search, SearchX, SlidersHorizontal } from '@lucide/vue'
import { ref, toRef } from 'vue'

import type { Transfer } from '../api/transfers'
import { useTransferFilters } from '../composables/useTransferFilters'
import { formatCurrency, formatDate, formatDateTime } from '../utils/format'
import AccountInput from './AccountInput.vue'
import FeeRow from './FeeRow.vue'
import FormField from './FormField.vue'
import MoneyInput from './MoneyInput.vue'

const props = defineProps<{ transfers: Transfer[]; loading: boolean; error: string }>()
const emit = defineEmits<{ retry: [] }>()

const { filters, filtered, fieldCount, active, clear } = useTransferFilters(toRef(props, 'transfers'))
const showFields = ref(false)
</script>

<template>
  <section class="card" aria-labelledby="statement-title">
    <header class="flex items-baseline justify-between gap-4 border-b border-line p-5 sm:p-6">
      <h2 id="statement-title" class="text-xl font-semibold">Extrato</h2>
      <p v-if="transfers.length" class="text-sm text-muted tabular-nums">
        <template v-if="active">{{ filtered.length }} de </template>{{ transfers.length }}
        {{ transfers.length === 1 ? 'agendamento' : 'agendamentos' }}
      </p>
    </header>

    <div v-if="transfers.length" role="search" class="border-b border-line p-5 sm:px-6">
      <div class="flex gap-3">
        <div class="relative grow">
          <Search class="pointer-events-none absolute top-3 left-3 size-5 text-accent" aria-hidden="true" />
          <input v-model="filters.search" type="search" class="field pl-10!" placeholder="Conta, data ou valor" aria-label="Buscar no extrato" />
        </div>
        <button
          type="button"
          class="button-secondary flex shrink-0 items-center gap-2 px-3! sm:px-4!"
          :aria-expanded="showFields"
          aria-controls="statement-filters"
          @click="showFields = !showFields"
        >
          <SlidersHorizontal class="size-5 text-accent" aria-hidden="true" />
          <span class="sr-only sm:not-sr-only">Filtros</span>
          <span v-if="fieldCount" class="tabular-nums">({{ fieldCount }})</span>
        </button>
      </div>
      <div v-show="showFields" id="statement-filters" class="mt-4 grid gap-4 sm:grid-cols-2">
        <FormField id="filter-source" label="Conta de origem">
          <AccountInput id="filter-source" v-model="filters.sourceAccount" />
        </FormField>
        <FormField id="filter-destination" label="Conta de destino">
          <AccountInput id="filter-destination" v-model="filters.destinationAccount" />
        </FormField>
        <FormField id="filter-min" label="Valor mínimo">
          <MoneyInput id="filter-min" v-model="filters.minInCents" />
        </FormField>
        <FormField id="filter-max" label="Valor máximo">
          <MoneyInput id="filter-max" v-model="filters.maxInCents" />
        </FormField>
      </div>
      <button v-if="active" type="button" class="mt-4 text-sm font-medium text-accent underline underline-offset-4" @click="clear">
        Limpar filtros
      </button>
    </div>

    <div v-if="error" role="alert" class="p-5 sm:px-6" :class="{ 'border-b border-line': transfers.length }">
      <p class="text-sm text-danger">
        {{ error }}<template v-if="transfers.length"> O extrato abaixo pode estar desatualizado.</template>
      </p>
      <button type="button" class="button-secondary mt-4" @click="emit('retry')">Tentar novamente</button>
    </div>
    <!-- Com o extrato já na tela, ele continua visível enquanto atualiza, para não piscar a cada agendamento -->
    <p v-if="loading && !transfers.length" class="p-5 text-sm text-muted sm:px-6" role="status">Carregando agendamentos…</p>
    <div v-else-if="!transfers.length && !error" class="flex flex-col items-center px-6 py-14 text-center">
      <CalendarClock class="size-10 text-accent" :stroke-width="1.5" aria-hidden="true" />
      <p class="mt-4 font-medium">Nenhuma transferência agendada</p>
      <p class="mt-1 text-sm text-muted">Os agendamentos que você confirmar aparecem aqui.</p>
    </div>

    <div v-else-if="transfers.length && !filtered.length" class="flex flex-col items-center px-6 py-14 text-center" role="status">
      <SearchX class="size-10 text-accent" :stroke-width="1.5" aria-hidden="true" />
      <p class="mt-4 font-medium">Nenhum agendamento encontrado</p>
      <p class="mt-1 text-sm text-muted">Revise a busca ou limpe os filtros.</p>
    </div>

    <ul v-else-if="filtered.length" class="divide-y divide-line">
      <li v-for="transfer in filtered" :key="transfer.id" class="flex flex-wrap justify-between gap-x-6 gap-y-3 p-5 tabular-nums sm:px-6">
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

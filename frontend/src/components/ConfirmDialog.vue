<script setup lang="ts">
import { onMounted, useTemplateRef } from 'vue'

import type { NewTransfer } from '../api/transfers'
import { formatCurrency, formatDate } from '../utils/format'

defineProps<{ transfer: NewTransfer; totalAmount: number; submitting: boolean }>()
const emit = defineEmits<{ confirm: []; cancel: [] }>()

// Usando o <dialog> do navegador pois ele já prende o foco na janela e fecha com Esc
const dialog = useTemplateRef<HTMLDialogElement>('dialog')
onMounted(() => dialog.value?.showModal())
</script>

<template>
  <dialog
    ref="dialog"
    class="card m-auto w-[calc(100%-2rem)] max-w-md p-6 text-ink backdrop:bg-black/50"
    aria-labelledby="confirm-title"
    @cancel.prevent="submitting || emit('cancel')"
  >
    <h2 id="confirm-title" class="text-xl font-semibold">Confirmar agendamento</h2>
    <dl class="mt-5 space-y-3 text-sm tabular-nums">
      <div class="flex justify-between gap-4">
        <dt class="text-muted">Conta de origem</dt>
        <dd>{{ transfer.sourceAccount }}</dd>
      </div>
      <div class="flex justify-between gap-4">
        <dt class="text-muted">Conta de destino</dt>
        <dd>{{ transfer.destinationAccount }}</dd>
      </div>
      <div class="flex justify-between gap-4">
        <dt class="text-muted">Data da transferência</dt>
        <dd>{{ formatDate(transfer.transferDate) }}</dd>
      </div>
      <div class="flex justify-between gap-4 border-t border-line pt-3">
        <dt class="text-muted">Valor</dt>
        <dd>{{ formatCurrency(transfer.amount) }}</dd>
      </div>
      <div class="flex justify-between gap-4">
        <dt class="text-muted">Taxa</dt>
        <dd>{{ formatCurrency(transfer.expectedFee) }}</dd>
      </div>
      <div class="flex items-baseline justify-between gap-4 font-semibold">
        <dt>Total</dt>
        <dd class="text-xl">{{ formatCurrency(totalAmount) }}</dd>
      </div>
    </dl>
    <div class="mt-6 flex flex-col-reverse gap-3 sm:flex-row sm:justify-end">
      <button type="button" class="button-secondary" :disabled="submitting" @click="emit('cancel')">Voltar</button>
      <button type="button" class="button-primary" :disabled="submitting" @click="emit('confirm')">
        {{ submitting ? 'Agendando…' : 'Confirmar' }}
      </button>
    </div>
  </dialog>
</template>

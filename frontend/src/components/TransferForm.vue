<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'

import { ApiRequestError, getDateRange, scheduleTransfer, type DateRange, type NewTransfer, type Simulation } from '../api/transfers'
import { isCompleteDate, useFeeSimulation } from '../composables/useFeeSimulation'
import { track } from '../utils/analytics'
import AccountInput from './AccountInput.vue'
import ConfirmDialog from './ConfirmDialog.vue'
import DateInput from './DateInput.vue'
import FeeSummary from './FeeSummary.vue'
import FormField from './FormField.vue'
import MoneyInput from './MoneyInput.vue'

const emit = defineEmits<{ scheduled: [] }>()

const sourceAccount = ref('')
const destinationAccount = ref('')
const amountInCents = ref(0)
const transferDate = ref('')

const { simulation, error: feeError, canRetry, loading: simulating, refresh } = useFeeSimulation(amountInCents, transferDate)

const dateRange = ref<DateRange | null>(null)

// O limite do calendário é só uma ajuda, pois ainda é possível digitar outra data. Se ele não carregar,
// o formulário continua funcionando, e a API recusa a data sem taxa
onMounted(async () => {
  dateRange.value = await getDateRange().catch(() => null)
})

const fieldErrors = ref<Record<string, string>>({})
const submitError = ref('')
const succeeded = ref(false)
const submitting = ref(false)
const pending = ref<{ transfer: NewTransfer; simulation: Simulation } | null>(null)

// Identifica a transferência que está no formulário. Se a resposta da API se perder, confirmar de novo envia a mesma
// chave, e a API devolve o que já gravou invés de agendar duas vezes
let idempotencyKey = crypto.randomUUID()

// Ao começar outra transferência, a mensagem de sucesso da anterior deixa de fazer sentido
watch([sourceAccount, destinationAccount, amountInCents, transferDate], (values) => {
  if (values.some(Boolean)) succeeded.value = false
  idempotencyKey = crypto.randomUUID()
})

// Ao mexer em um campo, o erro dele deixa de valer até a próxima revisão
watch(sourceAccount, () => {
  delete fieldErrors.value.sourceAccount
  // Com os 10 dígitos preenchidos, o único erro possível no destino é ser igual à origem, que acabou de mudar
  if (destinationAccount.value.length === 10) delete fieldErrors.value.destinationAccount
})
watch(destinationAccount, () => delete fieldErrors.value.destinationAccount)
watch(amountInCents, () => delete fieldErrors.value.amount)
watch(transferDate, () => delete fieldErrors.value.transferDate)

// Validando aqui só para dar retorno imediato. Quem garante as regras é a API, que valida tudo de novo
function validate() {
  const errors: Record<string, string> = {}
  if (sourceAccount.value.length !== 10) errors.sourceAccount = 'A conta de origem deve ter 10 dígitos'
  if (destinationAccount.value.length !== 10) {
    errors.destinationAccount = 'A conta de destino deve ter 10 dígitos'
  } else if (destinationAccount.value === sourceAccount.value) {
    errors.destinationAccount = 'A conta de destino deve ser diferente da conta de origem'
  }
  if (amountInCents.value <= 0) errors.amount = 'Informe o valor da transferência'
  if (!transferDate.value) {
    errors.transferDate = 'Informe a data da transferência'
  } else if (!isCompleteDate(transferDate.value)) {
    errors.transferDate = 'Informe o ano com 4 dígitos'
  }
  fieldErrors.value = errors
  return Object.keys(errors).length === 0
}

function review() {
  submitError.value = ''
  succeeded.value = false
  if (!validate() || !simulation.value) return
  pending.value = {
    simulation: simulation.value,
    transfer: {
      sourceAccount: sourceAccount.value,
      destinationAccount: destinationAccount.value,
      amount: amountInCents.value / 100,
      transferDate: transferDate.value,
      expectedFee: simulation.value.fee,
    },
  }
  track('confirmation-opened')
}

async function confirm() {
  if (!pending.value) return
  submitting.value = true
  try {
    await scheduleTransfer(pending.value.transfer, idempotencyKey)
    clear()
    succeeded.value = true
    track('transfer-scheduled')
    emit('scheduled')
  } catch (cause) {
    const error = cause as ApiRequestError
    submitError.value = error.message
    track('request-rejected', { code: error.code })
    fieldErrors.value = error.fields ?? {}
    if (error.code === 'FEE_CHANGED') refresh()
  } finally {
    submitting.value = false
    pending.value = null
  }
}

function clear() {
  sourceAccount.value = ''
  destinationAccount.value = ''
  amountInCents.value = 0
  transferDate.value = ''
}
</script>

<template>
  <form class="card p-5 sm:p-6" novalidate @submit.prevent="review">
    <h2 class="text-xl font-semibold">Nova transferência</h2>

    <p v-if="succeeded" role="status" class="mt-4 rounded-lg bg-tint px-4 py-3 text-sm font-medium text-accent">
      Transferência agendada.
    </p>
    <p v-if="submitError" role="alert" class="mt-4 rounded-lg bg-danger-tint px-4 py-3 text-sm text-danger">
      {{ submitError }}
    </p>

    <div class="mt-5 space-y-4">
      <FormField id="source-account" v-slot="{ invalid, describedBy }" label="Conta de origem" :error="fieldErrors.sourceAccount">
        <AccountInput id="source-account" v-model="sourceAccount" :aria-invalid="invalid" :aria-describedby="describedBy" />
      </FormField>
      <FormField id="destination-account" v-slot="{ invalid, describedBy }" label="Conta de destino" :error="fieldErrors.destinationAccount">
        <AccountInput id="destination-account" v-model="destinationAccount" :aria-invalid="invalid" :aria-describedby="describedBy" />
      </FormField>
      <div class="grid gap-4 sm:grid-cols-2">
        <FormField id="amount" v-slot="{ invalid, describedBy }" label="Valor" :error="fieldErrors.amount">
          <MoneyInput id="amount" v-model="amountInCents" :aria-invalid="invalid" :aria-describedby="describedBy" />
        </FormField>
        <FormField id="transfer-date" v-slot="{ invalid, describedBy }" label="Data da transferência" :error="fieldErrors.transferDate">
          <DateInput id="transfer-date" v-model="transferDate" :min="dateRange?.firstDate" :max="dateRange?.lastDate" :aria-invalid="invalid" :aria-describedby="describedBy" />
        </FormField>
      </div>
      <FeeSummary :amount-in-cents="amountInCents" :simulation="simulation" :loading="simulating" :error="feeError" :can-retry="canRetry" @retry="refresh" />
    </div>

    <button type="submit" class="button-primary mt-5 w-full" :disabled="simulating || !!feeError">Revisar agendamento</button>
  </form>

  <ConfirmDialog
    v-if="pending"
    :transfer="pending.transfer"
    :simulation="pending.simulation"
    :submitting="submitting"
    @confirm="confirm"
    @cancel="pending = null"
  />
</template>

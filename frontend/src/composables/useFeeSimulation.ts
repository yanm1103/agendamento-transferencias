import { onScopeDispose, ref, watch, type Ref } from 'vue'

import { simulateFee, type ApiRequestError, type Simulation } from '../api/transfers'
import { track } from '../utils/analytics'

const DEBOUNCE_IN_MS = 300

export function useFeeSimulation(amountInCents: Ref<number>, transferDate: Ref<string>) {
  const simulation = ref<Simulation | null>(null)
  const error = ref('')
  const canRetry = ref(false)
  const loading = ref(false)

  let timer: ReturnType<typeof setTimeout> | undefined
  let controller: AbortController | undefined

  function reset() {
    clearTimeout(timer)
    // Cancelando a chamada anterior pois ela poderia responder depois da nova e mostrar uma taxa desatualizada
    controller?.abort()
    simulation.value = null
    error.value = ''
    canRetry.value = false
    loading.value = false
  }

  function refresh() {
    reset()
    if (amountInCents.value <= 0 || !isCompleteDate(transferDate.value)) return
    loading.value = true
    // Esperando a pessoa parar de digitar pois, sem isso, cada tecla faria uma chamada ao servidor
    timer = setTimeout(run, DEBOUNCE_IN_MS)
  }

  async function run() {
    const current = new AbortController()
    controller = current
    try {
      const result = await simulateFee(amountInCents.value / 100, transferDate.value, current.signal)
      if (current.signal.aborted) return
      simulation.value = result
      track('fee-simulated', { feeDays: `${result.feeRule.fromDay}-${result.feeRule.toDay}` })
    } catch (cause) {
      if (current.signal.aborted) return
      error.value = (cause as Error).message
      // Repetir só ajuda em falha de conexão. Uma data sem taxa, por exemplo, seria recusada de novo
      canRetry.value = (cause as ApiRequestError).code === 'UNAVAILABLE'
      track('request-rejected', { code: (cause as ApiRequestError).code })
    } finally {
      if (!current.signal.aborted) loading.value = false
    }
  }

  watch([amountInCents, transferDate], refresh)
  onScopeDispose(reset)

  return { simulation, error, canRetry, loading, refresh }
}

// Enquanto a pessoa digita o ano, o navegador já informa datas como 0002-12-25
export function isCompleteDate(date: string) {
  return /^[1-9]\d{3}-\d{2}-\d{2}$/.test(date)
}

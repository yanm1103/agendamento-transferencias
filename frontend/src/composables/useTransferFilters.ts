import { computed, reactive, watch, type Ref } from 'vue'

import type { Transfer } from '../api/transfers'
import { track } from '../utils/analytics'
import { formatRate } from '../utils/fee'
import { formatCurrency, formatDate, formatDateTime } from '../utils/format'

const NO_FILTERS = { search: '', sourceAccount: '', destinationAccount: '', minInCents: 0, maxInCents: 0 }

// Filtrando no navegador invés da API aqui pois o extrato já vem completo, e assim o resultado é imediato.
// Se um dia ele passar a ter paginação, o filtro precisa ir para a API
export function useTransferFilters(transfers: Ref<Transfer[]>) {
  const filters = reactive({ ...NO_FILTERS })

  const filtered = computed(() =>
    transfers.value.filter(
      (transfer) =>
        matchesText(transfer, filters.search) &&
        transfer.sourceAccount.includes(filters.sourceAccount) &&
        transfer.destinationAccount.includes(filters.destinationAccount) &&
        isInRange(transfer.amount, filters.minInCents, filters.maxInCents),
    ),
  )

  const fieldCount = computed(
    () =>
      [filters.sourceAccount, filters.destinationAccount, filters.minInCents, filters.maxInCents].filter(Boolean).length,
  )
  const active = computed(() => fieldCount.value > 0 || !!filters.search.trim())

  // Um evento por uso, e não um por tecla digitada
  watch(active, (isActive) => {
    if (isActive) track('filter-used')
  })

  function clear() {
    Object.assign(filters, NO_FILTERS)
  }

  return { filters, filtered, fieldCount, active, clear }
}

function isInRange(amount: number, minInCents: number, maxInCents: number) {
  // Arredondando pois, em JavaScript, 1.15 * 100 dá 114.99999999999999
  const cents = Math.round(amount * 100)
  return cents >= minInCents && (!maxInCents || cents <= maxInCents)
}

function matchesText(transfer: Transfer, search: string) {
  const term = normalize(search)
  if (!term) return true
  const content = normalize(
    [
      transfer.sourceAccount,
      transfer.destinationAccount,
      formatDate(transfer.transferDate),
      formatDateTime(transfer.scheduledAt),
      formatCurrency(transfer.amount),
      formatCurrency(transfer.fee),
      formatCurrency(transfer.totalAmount),
      formatRate(transfer.feeRule),
    ].join(' | '),
  )
  // Procurando também sem o ponto de milhar, para "1000" encontrar "R$ 1.000,00"
  return content.includes(term) || content.replaceAll('.', '').includes(term)
}

// O Intl separa "R$" do número com um espaço especial, diferente do espaço que a pessoa digita
function normalize(text: string) {
  return text.toLowerCase().replace(/\s+/g, ' ').trim()
}

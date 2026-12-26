import { afterEach, describe, expect, it, vi } from 'vitest'
import { nextTick, ref } from 'vue'

import type { Transfer } from '../api/transfers'
import { useTransferFilters } from './useTransferFilters'

const transfers: Transfer[] = [
  {
    id: 1, sourceAccount: '0012345678', destinationAccount: '9876543210', amount: 1000, fee: 82, totalAmount: 1082,
    feeRule: { fromDay: 11, toDay: 20, fixedAmount: 0, percentage: 8.2 },
    transferDate: '2027-01-07', scheduledAt: '2026-12-23T19:00:00Z',
  },
  {
    id: 2, sourceAccount: '1111122222', destinationAccount: '0012345678', amount: 1.15, fee: 12, totalAmount: 13.15,
    feeRule: { fromDay: 1, toDay: 10, fixedAmount: 12, percentage: 0 },
    transferDate: '2026-12-28', scheduledAt: '2026-12-24T01:00:00Z',
  },
]

function idsWith(values: Partial<ReturnType<typeof useTransferFilters>['filters']>) {
  const { filters, filtered } = useTransferFilters(ref(transfers))
  Object.assign(filters, values)
  return filtered.value.map((transfer) => transfer.id)
}

describe('useTransferFilters', () => {
  afterEach(() => vi.unstubAllGlobals())

  it('tracks one event per use, not one per key typed', async () => {
    const umami = { track: vi.fn() }
    vi.stubGlobal('umami', umami)
    const { filters } = useTransferFilters(ref(transfers))

    for (const search of ['9', '98', '987']) {
      filters.search = search
      await nextTick()
    }

    expect(umami.track.mock.calls).toEqual([['filter-used', undefined]])
  })

  it.each([
    ['98765', [1]],
    ['07/01/2027', [1]],
    ['8,2%', [1]],
    ['R$ 1.000,00', [1]],
    ['1000', [1]],
    // 01:00 do dia 24 em UTC aparece no extrato como 22:00 do dia 23
    ['23/12/2026, 22:00', [2]],
    ['  ', [1, 2]],
    ['nada disso', []],
  ])('searches %s in everything the statement shows', (search, expected) => {
    expect(idsWith({ search })).toEqual(expected)
  })

  it('tells source and destination accounts apart', () => {
    expect(idsWith({ sourceAccount: '0012345678' })).toEqual([1])
    expect(idsWith({ destinationAccount: '0012345678' })).toEqual([2])
  })

  it('includes both ends of the amount range', () => {
    expect(idsWith({ minInCents: 100000 })).toEqual([1])
    expect(idsWith({ maxInCents: 115 })).toEqual([2])
    expect(idsWith({ minInCents: 115, maxInCents: 100000 })).toEqual([1, 2])
  })

  it('combines filters and clears them all', () => {
    const { filters, filtered, active, clear } = useTransferFilters(ref(transfers))
    Object.assign(filters, { search: '0012345678', sourceAccount: '1111' })
    expect(filtered.value.map((transfer) => transfer.id)).toEqual([2])

    clear()

    expect(active.value).toBe(false)
    expect(filtered.value).toHaveLength(2)
  })
})

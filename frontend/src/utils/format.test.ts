import { describe, expect, it } from 'vitest'

import { formatCents, formatDate, formatDateTime } from './format'

describe('format', () => {
  it('keeps the calendar day regardless of the browser time zone', () => {
    expect(formatDate('2026-12-25')).toBe('25/12/2026')
  })

  it('shows the scheduling moment in the business time zone', () => {
    // 01:00 do dia 24 em UTC ainda é 22:00 do dia 23 no Brasil
    expect(formatDateTime('2026-12-24T01:00:00Z')).toBe('23/12/2026, 22:00')
  })

  it('formats cents as reais', () => {
    expect(formatCents(123456789)).toBe('1.234.567,89')
  })
})

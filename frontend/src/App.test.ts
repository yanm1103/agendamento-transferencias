import { flushPromises, mount } from '@vue/test-utils'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'

import App from './App.vue'
import TransferForm from './components/TransferForm.vue'

const transfer = {
  id: 1,
  sourceAccount: '0012345678',
  destinationAccount: '9876543210',
  amount: 1000,
  fee: 12,
  feeRule: { fromDay: 1, toDay: 10, fixedAmount: 12, percentage: 0 },
  totalAmount: 1012,
  transferDate: '2027-01-02',
  scheduledAt: '2026-12-24T12:00:00Z',
}
const listMock = vi.fn()

describe('App', () => {
  beforeEach(() => {
    listMock.mockReset()
    vi.stubGlobal('matchMedia', () => ({ matches: false }))
    vi.stubGlobal('fetch', (url: string) =>
      url.endsWith('/date-range') ? Promise.resolve(new Response('{}')) : listMock(),
    )
  })

  afterEach(() => vi.unstubAllGlobals())

  it('shows the loading state, not an empty statement, while retrying', async () => {
    listMock.mockRejectedValueOnce(new TypeError('Failed to fetch'))
    const app = mount(App)
    await flushPromises()

    listMock.mockReturnValueOnce(new Promise(() => {}))
    await app.get('[role=alert] button').trigger('click')

    expect(app.text()).toContain('Carregando agendamentos')
    expect(app.text()).not.toContain('Nenhuma transferência agendada')
  })

  it('shows only the error when the first load fails', async () => {
    listMock.mockRejectedValueOnce(new TypeError('Failed to fetch'))
    const app = mount(App)
    await flushPromises()

    expect(app.get('[role=alert]').text()).not.toContain('desatualizado')
    expect(app.text()).not.toContain('Nenhuma transferência agendada')
    expect(app.text()).not.toContain('Nenhum agendamento encontrado')
  })

  it('keeps the statement visible, with a warning, when the reload fails', async () => {
    listMock.mockResolvedValueOnce(new Response(JSON.stringify([transfer])))
    const app = mount(App)
    await flushPromises()

    listMock.mockRejectedValueOnce(new TypeError('Failed to fetch'))
    app.getComponent(TransferForm).vm.$emit('scheduled')
    await flushPromises()

    expect(app.get('[role=alert]').text()).toContain('pode estar desatualizado')
    expect(app.text()).toContain('9876543210')
  })

  it('keeps the statement visible while it reloads', async () => {
    listMock.mockResolvedValueOnce(new Response(JSON.stringify([transfer])))
    const app = mount(App)
    await flushPromises()

    listMock.mockReturnValueOnce(new Promise(() => {}))
    app.getComponent(TransferForm).vm.$emit('scheduled')
    await flushPromises()

    expect(app.text()).toContain('9876543210')
    expect(app.text()).not.toContain('Carregando agendamentos')
  })
})

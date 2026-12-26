import { flushPromises, mount } from '@vue/test-utils'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'

import TransferForm from './TransferForm.vue'

const percentageRule = { fromDay: 11, toDay: 20, fixedAmount: 0, percentage: 8.2 }
const fixedRule = { fromDay: 1, toDay: 10, fixedAmount: 12, percentage: 0 }
const fetchMock = vi.fn()

function respond(status: number, body: unknown) {
  fetchMock.mockResolvedValueOnce(new Response(JSON.stringify(body), { status }))
}

async function fill(destinationAccount = '0000000002', transferDate = '2027-01-07') {
  const form = mount(TransferForm)
  await form.get('#source-account').setValue('0012345678')
  await form.get('#destination-account').setValue(destinationAccount)
  await form.get('#amount').setValue('100000')
  await form.get('#transfer-date').setValue(transferDate)
  await vi.runAllTimersAsync()
  await flushPromises()
  return form
}

function postCalls() {
  return fetchMock.mock.calls.filter(([, options]) => options.method === 'POST')
}

function lastBody() {
  return JSON.parse(fetchMock.mock.lastCall![1].body)
}

describe('TransferForm', () => {
  beforeEach(() => {
    vi.useFakeTimers()
    fetchMock.mockReset()
    vi.stubGlobal('fetch', fetchMock)
    respond(200, { firstDate: '2026-12-23', lastDate: '2027-02-11' })
    HTMLDialogElement.prototype.showModal = vi.fn()
  })

  afterEach(() => {
    vi.useRealTimers()
    vi.unstubAllGlobals()
  })

  it('only lets the calendar offer dates that have a fee', async () => {
    const form = mount(TransferForm)
    await flushPromises()

    expect(form.get('#transfer-date').attributes()).toMatchObject({ min: '2026-12-23', max: '2027-02-11' })
  })

  it('shows the fee calculated by the API with a single call', async () => {
    respond(200, { fee: 82, feeRule: percentageRule, totalAmount: 1082 })
    const form = await fill()

    expect(form.text()).toContain('1.082,00')
    expect(postCalls()).toHaveLength(1)
    expect(lastBody()).toEqual({ amount: 1000, transferDate: '2027-01-07' })
  })

  it('explains the applied rule when hovering the fee', async () => {
    respond(200, { fee: 82, feeRule: percentageRule, totalAmount: 1082 })
    const form = await fill()
    const tooltip = form.get('[role=tooltip]')
    expect(form.text()).toContain('(8,2%)')
    expect(tooltip.attributes('style')).toContain('display: none')

    await form.get('.cursor-help').trigger('mouseenter')

    expect(tooltip.attributes('style') ?? '').not.toContain('display: none')
    expect(tooltip.text()).toBe('De 11 até 20 dias para a transferência, é aplicada a taxa de 8,2%.')
  })

  it('schedules only after confirmation, sending the fee that was shown', async () => {
    respond(200, { fee: 82, feeRule: percentageRule, totalAmount: 1082 })
    const form = await fill()
    await form.get('form').trigger('submit')
    expect(postCalls()).toHaveLength(1)

    respond(201, { id: 1 })
    await form.get('dialog .button-primary').trigger('click')
    await flushPromises()

    expect(lastBody()).toMatchObject({ sourceAccount: '0012345678', amount: 1000, expectedFee: 82 })
    expect(form.emitted('scheduled')).toHaveLength(1)
    expect(form.text()).toContain('Transferência agendada')

    await form.get('#source-account').setValue('1')
    expect(form.text()).not.toContain('Transferência agendada')
  })

  it('tracks each step without sending accounts or amounts', async () => {
    const umami = { track: vi.fn() }
    vi.stubGlobal('umami', umami)
    respond(200, { fee: 82, feeRule: percentageRule, totalAmount: 1082 })
    const form = await fill()

    await form.get('form').trigger('submit')
    respond(422, { code: 'SAME_ACCOUNT', message: 'Contas iguais', fields: {} })
    await form.get('dialog .button-primary').trigger('click')
    await flushPromises()

    await form.get('form').trigger('submit')
    respond(201, { id: 1 })
    await form.get('dialog .button-primary').trigger('click')
    await flushPromises()

    expect(umami.track.mock.calls).toEqual([
      ['fee-simulated', { feeDays: '11-20' }],
      ['confirmation-opened', undefined],
      ['request-rejected', { code: 'SAME_ACCOUNT' }],
      ['confirmation-opened', undefined],
      ['transfer-scheduled', undefined],
    ])
  })

  it('repeats the key when retrying, and changes it for another transfer', async () => {
    const simulation = { fee: 82, feeRule: percentageRule, totalAmount: 1082 }
    respond(200, simulation)
    const form = await fill()

    async function confirm() {
      await form.get('form').trigger('submit')
      await form.get('dialog .button-primary').trigger('click')
      await flushPromises()
      return fetchMock.mock.lastCall![1].headers['Idempotency-Key']
    }

    fetchMock.mockRejectedValueOnce(new TypeError('Failed to fetch'))
    const firstKey = await confirm()
    fetchMock.mockRejectedValueOnce(new TypeError('Failed to fetch'))
    const retryKey = await confirm()
    await form.get('#destination-account').setValue('0000000003')
    respond(201, { id: 1 })
    const otherKey = await confirm()

    expect(firstKey).toMatch(/^[0-9a-f-]{36}$/)
    expect(retryKey).toBe(firstKey)
    expect(otherKey).not.toBe(firstKey)
  })

  it('alerts and blocks the transfer when no fee applies', async () => {
    respond(422, { code: 'NO_APPLICABLE_FEE', message: 'Não há taxa aplicável', fields: {} })
    const form = await fill()

    expect(form.get('[role=alert]').text()).toContain('Não há taxa aplicável')
    expect(form.get('button[type=submit]').attributes('disabled')).toBeDefined()
    expect(form.text()).not.toContain('Tentar novamente')
  })

  it('lets the user retry the simulation after a connection failure', async () => {
    fetchMock.mockRejectedValueOnce(new TypeError('Failed to fetch'))
    const form = await fill()

    respond(200, { fee: 82, feeRule: percentageRule, totalAmount: 1082 })
    await form.get('[role=alert] button').trigger('click')
    await vi.runAllTimersAsync()
    await flushPromises()

    expect(form.find('[role=alert]').exists()).toBe(false)
    expect(form.text()).toContain('1.082,00')
    expect(form.get('button[type=submit]').attributes('disabled')).toBeUndefined()
  })

  it('simulates again when the fee changed before the confirmation', async () => {
    respond(200, { fee: 82, feeRule: percentageRule, totalAmount: 1082 })
    const form = await fill()
    await form.get('form').trigger('submit')

    respond(409, { code: 'FEE_CHANGED', message: 'A taxa mudou', fields: {} })
    respond(200, { fee: 12, feeRule: fixedRule, totalAmount: 1012 })
    await form.get('dialog .button-primary').trigger('click')
    await flushPromises()
    await vi.runAllTimersAsync()
    await flushPromises()

    expect(form.get('[role=alert]').text()).toContain('A taxa mudou')
    expect(form.text()).toContain('1.012,00')
    expect(form.find('dialog').exists()).toBe(false)
  })

  it('asks for the full year when it was typed with two digits', async () => {
    const form = await fill('0000000002', '0027-01-07')
    await form.get('form').trigger('submit')

    expect(form.find('dialog').exists()).toBe(false)
    expect(form.get('#transfer-date-error').text()).toBe('Informe o ano com 4 dígitos')
  })

  it('clears only the error of the field that was edited', async () => {
    const form = mount(TransferForm)
    await form.get('form').trigger('submit')
    const fields = { 'source-account': '1', 'destination-account': '2', amount: '100', 'transfer-date': '2027-01-07' }
    const visibleErrors = () => Object.keys(fields).filter((id) => form.find(`#${id}-error`).exists())
    expect(visibleErrors()).toEqual(Object.keys(fields))

    for (const [id, value] of Object.entries(fields)) {
      const others = visibleErrors().filter((other) => other !== id)
      await form.get(`#${id}`).setValue(value)
      expect(visibleErrors()).toEqual(others)
    }
  })

  it('clears the same account error when the source account changes', async () => {
    respond(200, { fee: 82, feeRule: percentageRule, totalAmount: 1082 })
    const form = await fill('0012345678')
    await form.get('form').trigger('submit')
    expect(form.find('#destination-account-error').exists()).toBe(true)

    await form.get('#source-account').setValue('0012345679')

    expect(form.find('#destination-account-error').exists()).toBe(false)
  })

  it('does not open the confirmation for the same account', async () => {
    respond(200, { fee: 82, feeRule: percentageRule, totalAmount: 1082 })
    const form = await fill('0012345678')
    await form.get('form').trigger('submit')

    expect(form.find('dialog').exists()).toBe(false)
    expect(form.text()).toContain('deve ser diferente')
  })
})

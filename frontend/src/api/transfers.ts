export interface FeeRule {
  fromDay: number
  toDay: number
  fixedAmount: number
  percentage: number
}

export interface Simulation {
  fee: number
  feeRule: FeeRule
  totalAmount: number
}

export interface DateRange {
  firstDate: string
  lastDate: string
}

export interface Transfer {
  id: number
  sourceAccount: string
  destinationAccount: string
  amount: number
  fee: number
  feeRule: FeeRule
  totalAmount: number
  transferDate: string
  scheduledAt: string
}

export interface NewTransfer {
  sourceAccount: string
  destinationAccount: string
  amount: number
  transferDate: string
  expectedFee: number
}

export class ApiRequestError extends Error {
  readonly code: string
  readonly fields: Record<string, string>

  constructor(code: string, message: string, fields: Record<string, string> = {}) {
    super(message)
    this.code = code
    this.fields = fields
  }
}

const BASE_PATH = '/api/transfers'

export function getDateRange(): Promise<DateRange> {
  return send('/date-range')
}

export function simulateFee(amount: number, transferDate: string, signal?: AbortSignal): Promise<Simulation> {
  return send('/simulation', { method: 'POST', body: JSON.stringify({ amount, transferDate }), signal })
}

export function scheduleTransfer(transfer: NewTransfer, idempotencyKey: string): Promise<Transfer> {
  return send('', { method: 'POST', body: JSON.stringify(transfer), headers: { 'Idempotency-Key': idempotencyKey } })
}

export function listTransfers(): Promise<Transfer[]> {
  return send('')
}

async function send<T>(path: string, options: RequestInit = {}): Promise<T> {
  let response: Response
  try {
    response = await fetch(BASE_PATH + path, { ...options, headers: { 'Content-Type': 'application/json', ...options.headers } })
  } catch (error) {
    // Um cancelamento feito por nós não é falha de conexão, então quem chamou é que decide o que fazer
    if (options.signal?.aborted) throw error
    throw unavailable()
  }

  const body = await response.json().catch(() => null)
  // Conferindo o corpo também pois, enquanto a API acorda, a hospedagem pode responder com uma página HTML
  if (response.ok && body !== null) return body as T
  if (body?.code) throw new ApiRequestError(body.code, body.message, body.fields)
  throw unavailable()
}

function unavailable() {
  return new ApiRequestError('UNAVAILABLE', 'Não foi possível falar com o servidor. Tente novamente em instantes.')
}

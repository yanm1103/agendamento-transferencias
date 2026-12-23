const currency = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })
const decimal = new Intl.NumberFormat('pt-BR', { minimumFractionDigits: 2 })

// Usando o fuso do negócio invés do fuso do navegador aqui pois o extrato deve mostrar o mesmo horário
// para todo mundo, esteja a pessoa onde estiver
const dateTime = new Intl.DateTimeFormat('pt-BR', {
  dateStyle: 'short',
  timeStyle: 'short',
  timeZone: 'America/Sao_Paulo',
})

export function formatCurrency(value: number): string {
  return currency.format(value)
}

export function formatCents(cents: number): string {
  return decimal.format(cents / 100)
}

// Separando o texto invés de usar new Date() aqui pois new Date('2026-12-25') é meia-noite em UTC,
// que no Brasil ainda é dia 24
export function formatDate(isoDate: string): string {
  const [year, month, day] = isoDate.split('-')
  return `${day}/${month}/${year}`
}

export function formatDateTime(instant: string): string {
  return dateTime.format(new Date(instant))
}

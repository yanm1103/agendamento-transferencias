import type { FeeRule } from '../api/transfers'
import { formatCurrency } from './format'

const percentage = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 2 })

export function formatRate(rule: FeeRule): string {
  const parts: string[] = []
  if (rule.fixedAmount > 0) parts.push(formatCurrency(rule.fixedAmount))
  if (rule.percentage > 0) parts.push(`${percentage.format(rule.percentage)}%`)
  return parts.join(' + ') || formatCurrency(0)
}

export function describeRule(rule: FeeRule): string {
  return `${describePeriod(rule)}, é aplicada a taxa de ${formatRate(rule)}.`
}

function describePeriod({ fromDay, toDay }: FeeRule): string {
  if (toDay === 0) return 'Para transferência no mesmo dia'
  if (fromDay === toDay) return `Com ${toDay} dias para a transferência`
  return `De ${fromDay} até ${toDay} dias para a transferência`
}

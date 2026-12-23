import { expect, it } from 'vitest'

import { describeRule } from './fee'

// O Intl separa "R$" do número com um espaço especial, que não quebra linha
const text = (value: string) => value.replace(/\s/g, ' ')

it.each([
  [{ fromDay: 11, toDay: 20, fixedAmount: 0, percentage: 8.2 }, 'De 11 até 20 dias para a transferência, é aplicada a taxa de 8,2%.'],
  [{ fromDay: 1, toDay: 10, fixedAmount: 12, percentage: 0 }, 'De 1 até 10 dias para a transferência, é aplicada a taxa de R$ 12,00.'],
  [{ fromDay: 0, toDay: 0, fixedAmount: 3, percentage: 2.5 }, 'Para transferência no mesmo dia, é aplicada a taxa de R$ 3,00 + 2,5%.'],
])('describes the rule %o', (rule, expected) => {
  expect(text(describeRule(rule))).toBe(expected)
})

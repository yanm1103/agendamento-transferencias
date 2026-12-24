import { mount } from '@vue/test-utils'
import { expect, it } from 'vitest'
import { nextTick, ref } from 'vue'

import AccountInput from './AccountInput.vue'

// Simula a edição no ponto do cursor, trocando o trecho entre start e end pelo texto
async function edit(initial: string, text: string, start: number, end: number) {
  const account = ref(initial)
  const parent = mount({
    components: { AccountInput },
    setup: () => ({ account }),
    template: '<AccountInput v-model="account" />',
  })
  const input = parent.get('input').element
  input.setRangeText(text, start, end, 'end')
  await parent.get('input').trigger('input')
  await nextTick()
  return { account: account.value, shown: input.value, caret: input.selectionStart }
}

it.each([
  ['deleting a digit in the middle', '0012345678', '', 3, 4, '001345678', 3],
  ['typing a digit in the middle', '001345678', '2', 3, 3, '0012345678', 4],
  ['typing a letter in the middle', '001345678', 'a', 3, 3, '001345678', 3],
  ['pasting a formatted account', '', '00123.4567-8', 0, 0, '0012345678', 10],
  ['typing beyond the limit', '0012345678', '9', 3, 3, '0019234567', 4],
])('keeps only digits and the caret in place when %s', async (_, initial, text, start, end, expected, caret) => {
  expect(await edit(initial, text, start, end)).toEqual({ account: expected, shown: expected, caret })
})

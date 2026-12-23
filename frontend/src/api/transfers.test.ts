import { afterEach, expect, it, vi } from 'vitest'

import { listTransfers } from './transfers'

afterEach(() => vi.unstubAllGlobals())

it.each([
  ['an HTML page instead of data', () => Promise.resolve(new Response('<html></html>', { status: 200 }))],
  ['an error without details', () => Promise.resolve(new Response('', { status: 502 }))],
  ['no connection', () => Promise.reject(new TypeError('Failed to fetch'))],
])('reports the API as unavailable when it gets %s', async (_, fetchResult) => {
  vi.stubGlobal('fetch', vi.fn(fetchResult))

  await expect(listTransfers()).rejects.toMatchObject({ code: 'UNAVAILABLE' })
})

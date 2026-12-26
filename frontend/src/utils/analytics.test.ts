import { afterEach, describe, expect, it, vi } from 'vitest'

async function load(websiteId: string) {
  vi.stubEnv('VITE_UMAMI_WEBSITE_ID', websiteId)
  vi.resetModules()
  return import('./analytics')
}

function script() {
  return document.head.querySelector<HTMLScriptElement>('script[data-website-id]')
}

describe('analytics', () => {
  afterEach(() => {
    vi.unstubAllEnvs()
    vi.unstubAllGlobals()
    script()?.remove()
  })

  it('does not load anything without a website id', async () => {
    const { analyticsEnabled, startAnalytics } = await load('')
    startAnalytics()

    expect(analyticsEnabled).toBe(false)
    expect(script()).toBeNull()
  })

  it('loads the script for the configured website', async () => {
    const { analyticsEnabled, startAnalytics } = await load('site-id')
    startAnalytics()

    expect(analyticsEnabled).toBe(true)
    expect(script()?.dataset.websiteId).toBe('site-id')
  })

  it('ignores events when the script did not load', async () => {
    const { track } = await load('site-id')

    expect(() => track('filter-used')).not.toThrow()
  })

  it('sends events when the script is loaded', async () => {
    const umami = { track: vi.fn() }
    vi.stubGlobal('umami', umami)
    const { track } = await load('site-id')

    track('request-rejected', { code: 'SAME_ACCOUNT' })

    expect(umami.track).toHaveBeenCalledWith('request-rejected', { code: 'SAME_ACCOUNT' })
  })
})

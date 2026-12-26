import { mount } from '@vue/test-utils'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'

import ThemeToggle from './ThemeToggle.vue'

function open(systemIsDark: boolean) {
  vi.stubGlobal('matchMedia', () => ({ matches: systemIsDark }))
  return mount(ThemeToggle)
}

function theme() {
  return document.documentElement.dataset.theme
}

describe('ThemeToggle', () => {
  beforeEach(() => localStorage.clear())
  afterEach(() => vi.unstubAllGlobals())

  it('follows the system on every visit until the user chooses', () => {
    open(true).unmount()
    expect(theme()).toBe('dark')

    open(false)
    expect(theme()).toBe('light')
  })

  it('keeps the choice of the user over the system', async () => {
    const toggle = open(true)
    await toggle.trigger('click')
    expect(theme()).toBe('light')
    toggle.unmount()

    open(true)
    expect(theme()).toBe('light')
  })

  it('ignores the theme saved without a choice by older versions', () => {
    localStorage.setItem('theme', 'light')
    open(true)

    expect(theme()).toBe('dark')
  })
})

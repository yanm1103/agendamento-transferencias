<script setup lang="ts">
import { Moon, Sun } from '@lucide/vue'
import { ref, watchEffect } from 'vue'

const STORAGE_KEY = 'theme'
const dark = ref(localStorage.getItem(STORAGE_KEY) === 'dark')

watchEffect(() => {
  const theme = dark.value ? 'dark' : 'light'
  document.documentElement.dataset.theme = theme
  localStorage.setItem(STORAGE_KEY, theme)
})
</script>

<template>
  <button
    type="button"
    class="flex size-11 items-center justify-center rounded-lg transition-colors hover:bg-white/15 focus-visible:outline-white"
    :aria-label="dark ? 'Usar tema claro' : 'Usar tema escuro'"
    @click="dark = !dark"
  >
    <component :is="dark ? Sun : Moon" class="size-5" aria-hidden="true" />
  </button>
</template>

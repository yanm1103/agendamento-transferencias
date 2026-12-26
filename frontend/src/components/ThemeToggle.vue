<script setup lang="ts">
import { Moon, Sun } from '@lucide/vue'
import { ref, watchEffect } from 'vue'

// Usando um nome diferente do antigo 'theme' pois ele era gravado como claro mesmo sem a pessoa escolher, e quem já
// visitou o site continuaria preso ao tema claro
const STORAGE_KEY = 'chosen-theme'
const chosen = localStorage.getItem(STORAGE_KEY)
const dark = ref(chosen ? chosen === 'dark' : matchMedia('(prefers-color-scheme: dark)').matches)

watchEffect(() => {
  document.documentElement.dataset.theme = dark.value ? 'dark' : 'light'
})

// Gravando só no clique pois, sem uma escolha, o site deve acompanhar o tema do aparelho a cada visita
function toggle() {
  dark.value = !dark.value
  localStorage.setItem(STORAGE_KEY, dark.value ? 'dark' : 'light')
}
</script>

<template>
  <button
    type="button"
    class="flex size-11 items-center justify-center rounded-lg transition-colors hover:bg-white/15 focus-visible:outline-white"
    :aria-label="dark ? 'Usar tema claro' : 'Usar tema escuro'"
    @click="toggle"
  >
    <component :is="dark ? Sun : Moon" class="size-5" aria-hidden="true" />
  </button>
</template>

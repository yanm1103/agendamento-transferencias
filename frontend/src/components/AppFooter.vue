<script setup lang="ts">
import { Globe } from '@lucide/vue'
</script>

<template>
  <footer class="border-t border-line text-sm text-muted">
    <div class="mx-auto flex max-w-6xl items-center justify-between gap-4 px-4 py-4 sm:px-6">
      <p>Desenvolvido por Yan Moura Virginio. 2026.</p>
      <a
        href="https://yanm1103.github.io/"
        target="_blank"
        rel="noopener"
        class="shrink-0 text-accent underline-offset-4 hover:underline"
        aria-label="Site de Yan: https://yanm1103.github.io/"
      >
        <Globe class="size-6 sm:hidden" aria-hidden="true" />
        <span class="hidden sm:inline">https://yanm1103.github.io/</span>
      </a>
    </div>
  </footer>
</template>

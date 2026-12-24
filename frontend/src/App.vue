<script setup lang="ts">
import { ArrowLeftRight } from '@lucide/vue'
import { onMounted, ref } from 'vue'

import { listTransfers, type Transfer } from './api/transfers'
import AppFooter from './components/AppFooter.vue'
import DemoBanner from './components/DemoBanner.vue'
import ThemeToggle from './components/ThemeToggle.vue'
import TransferForm from './components/TransferForm.vue'
import TransferStatement from './components/TransferStatement.vue'

// O aviso só vale para a versão hospedada, então fica desligado para quem roda o projeto na própria máquina
const showDemoBanner = import.meta.env.VITE_DEMO_BANNER === 'true'

const transfers = ref<Transfer[]>([])
const loading = ref(true)
const error = ref('')

async function loadTransfers() {
  error.value = ''
  loading.value = true
  try {
    transfers.value = await listTransfers()
  } catch (cause) {
    error.value = (cause as Error).message
  } finally {
    loading.value = false
  }
}

onMounted(loadTransfers)
</script>

<template>
  <div class="flex min-h-dvh flex-col">
    <header class="bg-brand text-white">
      <div class="mx-auto flex max-w-6xl items-center justify-between px-4 py-3 sm:px-6">
        <h1 class="flex items-center gap-3 text-lg font-semibold">
          <ArrowLeftRight class="size-6 shrink-0" aria-hidden="true" />
          Agendamento de transferências
        </h1>
        <ThemeToggle />
      </div>
    </header>
    <main class="mx-auto grid w-full max-w-6xl items-start gap-6 px-4 py-6 sm:px-6 sm:py-10 lg:grid-cols-[minmax(0,5fr)_minmax(0,7fr)]">
      <TransferForm @scheduled="loadTransfers" />
      <TransferStatement :transfers="transfers" :loading="loading" :error="error" @retry="loadTransfers" />
    </main>
    <AppFooter class="mt-auto" />
    <DemoBanner v-if="showDemoBanner" />
  </div>
</template>

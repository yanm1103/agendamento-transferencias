<script setup lang="ts">
import { computed, ref, useId } from 'vue'

import type { FeeRule } from '../api/transfers'
import { describeRule, formatRate } from '../utils/fee'
import { formatCurrency } from '../utils/format'

const props = defineProps<{ fee: number; rule: FeeRule }>()

const tooltipId = useId()
const open = ref(false)
const description = computed(() => describeRule(props.rule))
</script>

<template>
  <div class="relative flex cursor-help justify-between gap-4" @mouseenter="open = true" @mouseleave="open = false">
    <dt class="text-muted">
      <!-- Usando um botão pois, só com hover, o aviso não apareceria no celular nem para quem navega pelo teclado -->
      <button
        type="button"
        class="cursor-help! rounded-sm text-left underline decoration-dotted underline-offset-4"
        :aria-describedby="tooltipId"
        @focus="open = true"
        @blur="open = false"
        @click="open = true"
        @keydown.esc.stop.prevent="open = false"
      >
        Taxa <span class="text-xs">({{ formatRate(rule) }})</span>
      </button>
    </dt>
    <dd>
      {{ formatCurrency(fee) }}
      <span
        v-show="open"
        :id="tooltipId"
        role="tooltip"
        class="absolute right-0 bottom-full z-10 w-64 rounded-lg bg-ink px-3 py-2 text-left text-xs leading-relaxed font-normal text-card shadow-lg"
      >
        {{ description }}
      </span>
    </dd>
  </div>
</template>

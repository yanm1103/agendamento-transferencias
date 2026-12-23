<script setup lang="ts">
defineProps<{ id: string; label: string; error?: string }>()
</script>

<template>
  <div>
    <label :for="id" class="mb-1.5 block text-sm font-medium">{{ label }}</label>
    <slot :invalid="!!error" :described-by="error ? `${id}-error` : undefined" />
    <p v-if="error" :id="`${id}-error`" class="mt-1.5 text-sm text-danger">{{ error }}</p>
  </div>
</template>

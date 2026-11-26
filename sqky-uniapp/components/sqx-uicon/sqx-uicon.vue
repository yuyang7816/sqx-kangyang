<template>
  <u-icon :name="resolvedName" v-bind="$attrs" />
</template>

<script setup>
import { computed } from 'vue'
import { normalizeUiconName } from '@/utils/uicon.js'

const props = defineProps({
  name: { type: String, default: '' },
  fallback: { type: String, default: 'question-circle' },
})

const resolvedName = computed(() => normalizeUiconName(props.name, props.fallback))
</script>

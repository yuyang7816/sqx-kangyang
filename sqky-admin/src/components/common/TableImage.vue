<script setup>
defineProps({
  src: { type: String, default: '' },
  size: { type: Number, default: 40 },
  preview: { type: Boolean, default: true },
  previewList: { type: Array, default: null },
  fit: { type: String, default: 'cover' },
  round: { type: Boolean, default: false },
  width: { type: Number, default: 0 },
  height: { type: Number, default: 0 },
})
</script>

<template>
  <el-image
    v-if="src"
    :src="src"
    :fit="fit"
    :preview-src-list="preview ? (previewList || [src]) : undefined"
    :preview-teleported="true"
    :style="{
      width: `${width || size}px`,
      height: `${height || size}px`,
      borderRadius: round ? '50%' : '6px',
    }"
    class="table-image"
  />
  <span v-else class="table-image-empty">-</span>
</template>

<style scoped>
.table-image {
  display: block;
  background: var(--el-fill-color-light);
}
.table-image-empty {
  color: var(--el-text-color-placeholder);
}
</style>

<template>
  <image
    class="sqx-image"
    :class="{ 'sqx-image--fill': mode !== 'widthFix' && mode !== 'heightFix' }"
    :src="src"
    :mode="mode"
    :lazy-load="lazyLoad"
    :show-menu-by-longpress="showMenuByLongpress"
    @click="onPreview"
  />
</template>

<script setup>
import { previewImages } from '@/utils/previewImage.js'

const props = defineProps({
  /** 当前展示图 */
  src: { type: String, default: '' },
  /** 预览图集（可左右滑动）；不传则仅预览当前图 */
  urls: { type: Array, default: null },
  mode: { type: String, default: 'aspectFill' },
  /** 是否允许点击预览 */
  preview: { type: Boolean, default: true },
  lazyLoad: { type: Boolean, default: false },
  showMenuByLongpress: { type: Boolean, default: false },
})

const emit = defineEmits(['preview'])

function onPreview(e) {
  if (!props.preview || !props.src) return
  // 仅开启预览时拦截冒泡，避免父级再跳转；关闭预览时把点击交给外层容器
  if (typeof e?.stopPropagation === 'function') e.stopPropagation()
  const list = props.urls?.length ? props.urls : [props.src]
  previewImages(list, props.src)
  emit('preview', { src: props.src, urls: list })
}
</script>

<style lang="scss" scoped>
.sqx-image {
  display: block;
  width: 100%;
}

.sqx-image--fill {
  height: 100%;
}
</style>

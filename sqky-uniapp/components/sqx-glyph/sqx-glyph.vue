<template>
  <image
    class="sqx-glyph"
    :src="src"
    :style="boxStyle"
    mode="aspectFit"
  />
</template>

<script setup>
import { computed } from 'vue'

const ICON_MAP = {
  back: '/static/icons/action/back.png',
  heart: '/static/icons/action/heart.png',
  'heart-fill': '/static/icons/action/heart-fill.png',
  share: '/static/icons/action/share.png',
  cart: '/static/icons/action/cart.png',
  check: '/static/icons/action/check.png',
  minus: '/static/icons/action/minus.png',
  'minus-muted': '/static/icons/action/minus-muted.png',
  plus: '/static/icons/action/plus.png',
  'plus-light': '/static/icons/action/plus-light.png',
  'plus-muted': '/static/icons/action/plus-muted.png',
}

const props = defineProps({
  name: { type: String, required: true },
  /** 图标边长，单位 rpx */
  size: { type: [Number, String], default: 40 },
})

const src = computed(() => ICON_MAP[props.name] || ICON_MAP.back)

const boxStyle = computed(() => {
  const s = `${props.size}rpx`
  return { width: s, height: s }
})
</script>

<style lang="scss" scoped>
.sqx-glyph {
  display: block;
  flex-shrink: 0;
}
</style>

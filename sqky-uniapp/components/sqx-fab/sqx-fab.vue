<template>
  <view
    class="sqx-fab"
    :style="fabStyle"
    @click="$emit('click')"
  >
    <u-icon :name="icon" :size="iconSize" color="#fff" />
    <slot />
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  icon: { type: String, default: 'plus' },
  iconSize: { type: [Number, String], default: 48 },
  /** 距底部额外偏移 rpx */
  bottom: { type: Number, default: 40 },
  /** 距右侧 rpx */
  right: { type: Number, default: 40 },
  /** 直径 rpx */
  size: { type: Number, default: 112 },
})

defineEmits(['click'])

const fabStyle = computed(() => ({
  right: `${props.right}rpx`,
  bottom: `calc(${props.bottom}rpx + constant(safe-area-inset-bottom))`,
  width: `${props.size}rpx`,
  height: `${props.size}rpx`,
  borderRadius: `${props.size / 2}rpx`,
}))
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.sqx-fab {
  position: fixed;
  /* #ifdef H5 || APP-PLUS */
  bottom: calc(40rpx + env(safe-area-inset-bottom));
  /* #endif */
  display: flex;
  align-items: center;
  justify-content: center;
  background: $sqx-brand-gradient;
  box-shadow: $sqx-shadow-float;
  z-index: 99;
}
</style>

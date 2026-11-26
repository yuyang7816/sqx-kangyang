<template>
  <view class="sqx-card" :class="[`sqx-card--${padding}`]" :style="cardStyle">
    <slot />
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  /** 内边距档位：none=0 / sm=16 / md=24 / lg=32 */
  padding: { type: String, default: 'md' },
  /** 是否显示卡片阴影 */
  shadow: { type: Boolean, default: true },
  /** 圆角 rpx，默认 20 */
  radius: { type: [Number, String], default: 20 },
  /** 外边距，如 "20rpx 24rpx 0" */
  margin: { type: String, default: '' },
})

const cardStyle = computed(() => ({
  borderRadius: `${props.radius}rpx`,
  boxShadow: props.shadow ? 'var(--sqx-shadow-card, 0 2rpx 16rpx rgba(0,0,0,0.06))' : 'none',
  margin: props.margin || undefined,
}))
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.sqx-card {
  background: $sqx-bg-card;
  box-sizing: border-box;
  max-width: 100%;

  &--none { padding: 0; }
  &--sm { padding: 16rpx; }
  &--md { padding: $sqx-padding-card; }
  &--lg { padding: 32rpx; }
}
</style>

<template>
  <view class="sqx-tag" :class="[`sqx-tag--${type}`, `sqx-tag--${size}`]">
    <slot>{{ text }}</slot>
  </view>
</template>

<script setup>
defineProps({
  text: { type: String, default: '' },
  /** green / orange / gray / red / blue / purple */
  type: { type: String, default: 'green' },
  /** sm / md — 高度与字号跟全局按钮 Token 对齐 */
  size: { type: String, default: 'md' },
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

/* 状态按钮：固定高度，避免各页 padding 覆盖导致大小不一 */
.sqx-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  border-radius: $sqx-radius-round;
  height: $sqx-btn-h-sm;
  padding: 0 $sqx-btn-px-sm;
  font-size: $sqx-btn-fs-sm;
  font-weight: 600;
  line-height: 1;
  white-space: nowrap;
  flex-shrink: 0;
  border: 1rpx solid transparent;

  &--sm {
    height: 40rpx;
    padding: 0 12rpx;
    font-size: 22rpx;
  }

  &--md {
    height: $sqx-btn-h-sm;
    padding: 0 $sqx-btn-px-sm;
    font-size: $sqx-btn-fs-sm;
  }

  &--green {
    background: $sqx-brand-light;
    color: $sqx-brand-dark;
    border-color: rgba(29, 185, 84, 0.22);
  }
  &--orange {
    background: $sqx-orange-light;
    color: $sqx-orange;
    border-color: rgba(255, 107, 0, 0.22);
  }
  &--gray {
    background: #EEF1F4;
    color: #5A6270;
    border-color: #D7DCE3;
  }
  &--red {
    background: #FEECEC;
    color: #F56C6C;
    border-color: rgba(245, 108, 108, 0.22);
  }
  &--blue {
    background: #E8F0FE;
    color: $sqx-blue;
    border-color: rgba(41, 121, 255, 0.22);
  }
  &--purple {
    background: $sqx-purple-light;
    color: $sqx-purple;
    border-color: rgba(124, 58, 237, 0.22);
  }
}
</style>

<template>
  <view class="sqx-section-header">
    <text class="sqx-section-header__title">{{ title }}</text>
    <text
      v-if="moreText"
      class="sqx-section-header__more"
      @click="$emit('more')"
    >{{ moreText }}</text>
    <slot name="extra" />
  </view>
</template>

<script setup>
defineProps({
  title: { type: String, default: '' },
  moreText: { type: String, default: '' },
})
defineEmits(['more'])
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.sqx-section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 28rpx $sqx-gap-page 16rpx;
}

.sqx-section-header__title {
  font-size: 32rpx;
  font-weight: bold;
  color: $sqx-text-primary;
}

.sqx-section-header__more {
  font-size: 28rpx;
  color: $sqx-text-secondary;
}
</style>

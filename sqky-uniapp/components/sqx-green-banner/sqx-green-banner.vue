<template>
  <view class="sqx-green-banner" @click="$emit('click')">
    <view class="sqx-green-banner__left">
      <text class="sqx-green-banner__title">{{ title }}</text>
      <text v-if="subtitle" class="sqx-green-banner__sub">{{ subtitle }}</text>
      <view v-if="btnText" class="sqx-green-banner__btn">{{ btnText }}</view>
    </view>
    <image
      v-if="illustration"
      class="sqx-green-banner__illu"
      :src="illustration"
      mode="aspectFit"
    />
    <slot name="right" />
  </view>
</template>

<script setup>
defineProps({
  title: { type: String, default: '智慧康养 乐享晚年' },
  subtitle: { type: String, default: '' },
  btnText: { type: String, default: '' },
  illustration: { type: String, default: '' },
})
defineEmits(['click'])
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.sqx-green-banner {
  position: relative;
  min-height: 320rpx;
  border-radius: $sqx-radius-xl;
  background: $sqx-brand-gradient;
  overflow: hidden;
  display: flex;
  align-items: center;
  padding: 0 32rpx;
  box-sizing: border-box;
}

.sqx-green-banner__left {
  flex: 1;
  z-index: 2;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.sqx-green-banner__title {
  font-size: 40rpx;
  font-weight: 800;
  color: #fff;
  line-height: 1.3;
}

.sqx-green-banner__sub {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.85);
  line-height: 1.4;
}

.sqx-green-banner__btn {
  margin-top: 8rpx;
  align-self: flex-start;
  background: #fff;
  color: $sqx-brand;
  font-size: 28rpx;
  font-weight: 600;
  padding: 10rpx 28rpx;
  border-radius: 28rpx;
}

.sqx-green-banner__illu {
  width: 220rpx;
  height: 160rpx;
  flex-shrink: 0;
  border-radius: $sqx-radius-md;
}
</style>

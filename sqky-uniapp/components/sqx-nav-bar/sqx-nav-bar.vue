<template>
  <sqx-safe-top
    :bg="bg"
    :fixed="fixed"
    :placeholder="placeholder"
    :capsule-padding="capsulePadding"
    :overlay="overlay"
    :padding-left="paddingLeft"
  >
    <view class="sqx-nav-bar">
      <view class="sqx-nav-bar__side sqx-nav-bar__side--left" @click="handleBack">
        <view v-if="showBack" class="sqx-nav-bar__back">
          <u-icon name="arrow-left" :color="backIconColor" :size="backIconSize" />
        </view>
        <slot v-else name="left" />
      </view>
      <view class="sqx-nav-bar__center">
        <slot name="center">
          <text class="sqx-nav-bar__title" :style="{ color: titleColor }">{{ title }}</text>
        </slot>
      </view>
      <view class="sqx-nav-bar__side sqx-nav-bar__side--right">
        <slot name="right" />
      </view>
    </view>
  </sqx-safe-top>
</template>

<script setup>
import { goBack as navGoBack } from '@/utils/nav.js'

const props = defineProps({
  title: { type: String, default: '' },
  bg: { type: String, default: '#ffffff' },
  showBack: { type: Boolean, default: true },
  autoBack: { type: Boolean, default: true },
  fallbackUrl: { type: String, default: '' },
  backIconColor: { type: String, default: '#333333' },
  backIconSize: { type: [String, Number], default: 20 },
  titleColor: { type: String, default: '#222222' },
  fixed: { type: Boolean, default: true },
  placeholder: { type: Boolean, default: true },
  capsulePadding: { type: Boolean, default: true },
  overlay: { type: Boolean, default: false },
  paddingLeft: { type: Number, default: 12 },
})

const emit = defineEmits(['back'])

function handleBack() {
  if (!props.showBack) return
  emit('back')
  if (props.autoBack) {
    navGoBack(props.fallbackUrl || undefined)
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.sqx-nav-bar {
  flex: 1;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  box-sizing: border-box;
}

.sqx-nav-bar__side {
  min-width: 120rpx;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  min-height: 100%;

  &--left {
    width: 120rpx;
    justify-content: flex-start;
  }

  &--right {
    width: auto;
    min-width: 120rpx;
    max-width: 260rpx;
    justify-content: flex-end;
  }
}

.sqx-nav-bar__back {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-left: -8rpx;

  &:active {
    opacity: 0.72;
  }
}

.sqx-nav-bar__center {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.sqx-nav-bar__title {
  font-size: 34rpx;
  font-weight: 700;
  line-height: 1.2;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>

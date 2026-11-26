<template>
  <view class="sqx-empty" :class="{ 'sqx-empty--compact': compact }">
    <view v-if="useUicon" class="sqx-empty__icon-wrap">
      <sqx-uicon :name="icon" :size="iconSize" color="#dddddd" />
    </view>
    <view v-else class="sqx-empty__emoji">{{ icon }}</view>
    <text class="sqx-empty__text">{{ text }}</text>
    <view v-if="btnText" class="sqx-empty__btn" @click="$emit('action')">{{ btnText }}</view>
    <slot />
  </view>
</template>

<script setup>
import SqxUicon from '@/components/sqx-uicon/sqx-uicon.vue'

defineProps({
  /** emoji 或 u-icon name */
  icon: { type: String, default: '📭' },
  /** 是否用 u-icon 渲染 icon */
  useUicon: { type: Boolean, default: false },
  iconSize: { type: [Number, String], default: 120 },
  text: { type: String, default: '暂无数据' },
  btnText: { type: String, default: '' },
  /** 卡片内嵌等紧凑场景，减小上下留白 */
  compact: { type: Boolean, default: false },
})
defineEmits(['action'])
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.sqx-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 120rpx 40rpx;
  color: $sqx-text-placeholder;
}

.sqx-empty__emoji {
  font-size: 120rpx;
  margin-bottom: 24rpx;
  line-height: 1;
}

.sqx-empty__icon-wrap {
  margin-bottom: 24rpx;
}

.sqx-empty__text {
  font-size: 28rpx;
  color: $sqx-text-placeholder;
}

.sqx-empty__btn {
  margin-top: 32rpx;
  padding: 16rpx 48rpx;
  background: $sqx-brand;
  color: #fff;
  border-radius: $sqx-radius-pill;
  font-size: 28rpx;
}

.sqx-empty--compact {
  padding: 40rpx 24rpx;

  .sqx-empty__emoji {
    font-size: 80rpx;
    margin-bottom: 16rpx;
  }
}
</style>

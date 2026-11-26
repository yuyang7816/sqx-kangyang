<template>
  <view
    class="sqx-nav-search"
    :class="{ 'sqx-nav-search--on-green': variant === 'on-green' }"
    @click="$emit('click')"
  >
    <view class="sqx-nav-search__icon">
      <u-icon name="search" color="var(--sqx-brand-dark)" size="25" />
    </view>
    <text class="sqx-nav-search__placeholder">{{ placeholder }}</text>
    <view v-if="variant !== 'on-green'" class="sqx-nav-search__hint">
      <u-icon name="arrow-right" color="var(--sqx-brand)" size="15" />
    </view>
  </view>
</template>

<script setup>
defineProps({
  placeholder: { type: String, default: '搜索服务、活动、商品' },
  /**
   * 顶栏角色（与 sqx-safe-top 配套）：
   * - default：内容型页（首页/社区）— 浅底/白顶 + 描边白胶囊
   * - on-green：工具型页（商城/服务）— 实心品牌绿顶 + 白胶囊
   * 不要四 Tab 强行统一成同一种，按页面任务选角色。
   */
  variant: { type: String, default: 'default' },
})
defineEmits(['click'])
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.sqx-nav-search {
  flex: 1;
  height: 72rpx;
  min-width: 0;
  /* 内容型浅顶：白胶囊需清晰描边，避免白贴浅绿「看不见边」 */
  background: #ffffff;
  border: 2rpx solid rgba(29, 185, 84, 0.32);
  border-radius: $sqx-radius-pill;
  display: flex;
  align-items: center;
  padding: 0 18rpx 0 12rpx;
  gap: 14rpx;
  box-sizing: border-box;
  box-shadow: 0 4rpx 14rpx rgba(29, 185, 84, 0.12);
  transition: transform 120ms ease, box-shadow 120ms ease;

  &:active {
    transform: scale(0.985);
    box-shadow: 0 2rpx 8rpx rgba(29, 185, 84, 0.1);
  }

  &--on-green {
    background: rgba(255, 255, 255, 0.98);
    border-color: rgba(255, 255, 255, 0.72);
    box-shadow: 0 5rpx 16rpx rgba(8, 117, 48, 0.16);
  }

  &__icon {
    width: 44rpx;
    height: 44rpx;
    flex-shrink: 0;
    border-radius: $sqx-radius-round;
    background: $sqx-brand-light;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  &__placeholder {
    color: $sqx-text-secondary;
    font-size: 26rpx;
    flex: 1;
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__hint {
    width: 28rpx;
    height: 28rpx;
    flex-shrink: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    opacity: 0.8;
  }
}
</style>

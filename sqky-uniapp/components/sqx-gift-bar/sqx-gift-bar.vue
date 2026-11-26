<template>
  <scroll-view scroll-x class="sqx-gift-bar" :show-scrollbar="false">
    <view class="sqx-gift-bar__list">
      <view
        v-for="item in items"
        :key="item.id ?? item.title"
        class="sqx-gift-bar__item"
        @click="$emit('click', item)"
      >
        <view v-if="item.badge" class="sqx-gift-bar__badge">{{ item.badge }}</view>
        <image
          v-if="item.image"
          class="sqx-gift-bar__img"
          :src="item.image"
          mode="aspectFill"
        />
        <view v-else class="sqx-gift-bar__icon-wrap">
          <text class="sqx-gift-bar__emoji">{{ item.emoji || '🎁' }}</text>
        </view>
        <view class="sqx-gift-bar__info">
          <text class="sqx-gift-bar__title">{{ item.title }}</text>
          <text v-if="item.subtitle" class="sqx-gift-bar__sub">{{ item.subtitle }}</text>
        </view>
        <view v-if="item.actionText" class="sqx-gift-bar__action">{{ item.actionText }}</view>
      </view>
    </view>
  </scroll-view>
</template>

<script setup>
/** 礼物/福利横滑条：积分兑换、拼团等促销入口 */
defineProps({
  items: {
    type: Array,
    default: () => [],
    /** [{ id, title, subtitle, image, emoji, badge, actionText }] */
  },
})
defineEmits(['click'])
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.sqx-gift-bar {
  white-space: nowrap;
  width: 100%;
}

.sqx-gift-bar__list {
  display: inline-flex;
  gap: 16rpx;
  padding: 0 $sqx-gap-page;
  box-sizing: border-box;
}

.sqx-gift-bar__item {
  position: relative;
  display: inline-flex;
  align-items: center;
  gap: 16rpx;
  min-width: 320rpx;
  max-width: 420rpx;
  padding: 20rpx 24rpx;
  background: $sqx-bg-card;
  border-radius: $sqx-radius-lg;
  box-shadow: $sqx-shadow-card;
  white-space: normal;
  vertical-align: top;
}

.sqx-gift-bar__badge {
  position: absolute;
  top: 12rpx;
  right: 12rpx;
  background: $sqx-orange;
  color: #fff;
  font-size: 18rpx;
  padding: 2rpx 10rpx;
  border-radius: $sqx-radius-sm;
}

.sqx-gift-bar__img,
.sqx-gift-bar__icon-wrap {
  width: 80rpx;
  height: 80rpx;
  border-radius: $sqx-radius-md;
  flex-shrink: 0;
}

.sqx-gift-bar__icon-wrap {
  background: $sqx-brand-light;
  display: flex;
  align-items: center;
  justify-content: center;
}

.sqx-gift-bar__emoji {
  font-size: 40rpx;
}

.sqx-gift-bar__info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.sqx-gift-bar__title {
  font-size: 28rpx;
  font-weight: bold;
  color: $sqx-text-primary;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.sqx-gift-bar__sub {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.sqx-gift-bar__action {
  flex-shrink: 0;
  font-size: 26rpx;
  color: $sqx-brand;
  font-weight: 600;
}
</style>

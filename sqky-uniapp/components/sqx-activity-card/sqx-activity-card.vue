<template>
  <view :class="['sqx-activity-card', fullWidth && 'sqx-activity-card--full']" @click="$emit('click')">
    <view class="sqx-activity-card__cover-wrap">
      <sqx-image
        v-if="cover"
        :src="cover"
        mode="aspectFill"
        class="sqx-activity-card__cover"
      />
      <view
        v-else
        class="sqx-activity-card__cover sqx-activity-card__cover--fallback"
        :style="coverStyle"
      >
        <text class="sqx-activity-card__emoji">{{ coverEmoji }}</text>
      </view>
      <view v-if="statusText" class="sqx-activity-card__status">
        <sqx-tag :text="statusText" :type="statusType" size="sm" />
      </view>
    </view>
    <view class="sqx-activity-card__info">
      <text class="sqx-activity-card__name">{{ title }}</text>
      <view v-if="startTime" class="sqx-activity-card__meta">
        <view class="sqx-activity-card__meta-icon">
          <u-icon name="clock" size="14" color="#999999" />
        </view>
        <text class="sqx-activity-card__meta-text">{{ startTime }}</text>
      </view>
      <view v-if="location" class="sqx-activity-card__meta">
        <view class="sqx-activity-card__meta-icon">
          <u-icon name="map" size="15" color="#999999" />
        </view>
        <text class="sqx-activity-card__meta-text">{{ location }}</text>
      </view>
      <view class="sqx-activity-card__footer">
        <slot name="footer">
          <view v-if="joinCount" class="sqx-activity-card__count">+{{ joinCount }}</view>
        </slot>
        <slot name="action" />
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  title: { type: String, default: '' },
  cover: { type: String, default: '' },
  coverBg: { type: String, default: 'linear-gradient(135deg,#d4edda,#a8d5ba)' },
  coverEmoji: { type: String, default: '📅' },
  startTime: { type: String, default: '' },
  location: { type: String, default: '' },
  statusText: { type: String, default: '' },
  /** green / orange / gray */
  statusType: { type: String, default: 'green' },
  joinCount: { type: [Number, String], default: 0 },
  /** 纵向完整铺满容器宽度，避免横滑裁切 */
  fullWidth: { type: Boolean, default: false },
})

defineEmits(['click'])

const coverStyle = computed(() => ({ background: props.coverBg }))
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.sqx-activity-card {
  /* 默认宽；首页/社区会用内联 style 按屏宽算成「一屏正好 2 张」 */
  width: 340rpx;
  box-sizing: border-box;
  background: $sqx-bg-card;
  border-radius: $sqx-radius-lg;
  overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
  display: inline-block;
  vertical-align: top;
  flex-shrink: 0;

  &--full {
    width: 100%;
    display: block;
  }
}

.sqx-activity-card__cover-wrap {
  position: relative;
  width: 100%;
  height: 220rpx;
  overflow: hidden;
}

.sqx-activity-card__cover {
  width: 100%;
  height: 100%;
  display: block;

  &--fallback {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 100%;
  }
}

.sqx-activity-card--full .sqx-activity-card__cover-wrap {
  height: 280rpx;
}

.sqx-activity-card--full .sqx-activity-card__cover {
  height: 100%;
}

.sqx-activity-card__emoji {
  font-size: 72rpx;
}

.sqx-activity-card__status {
  position: absolute;
  top: 14rpx;
  right: 14rpx;
  z-index: 1;

  /* 封面叠层状态：略小、带轻阴影，避免压住画面 */
  :deep(.sqx-tag) {
    box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.16);
  }
}

.sqx-activity-card__info {
  padding: 16rpx 20rpx 20rpx;
  min-width: 0;
  box-sizing: border-box;
}

.sqx-activity-card__name {
  font-size: 28rpx;
  font-weight: bold;
  color: $sqx-text-primary;
  margin-bottom: 10rpx;
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.sqx-activity-card__meta {
  display: flex;
  align-items: center;
  gap: 8rpx;
  color: $sqx-text-secondary;
  font-size: 26rpx;
  margin-bottom: 6rpx;
  min-width: 0;
}

/* 固定槽位：两行图标左缘对齐，避免字形内边距导致文字错位 */
.sqx-activity-card__meta-icon {
  width: 24rpx;
  height: 24rpx;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;

  :deep(.u-icon) {
    display: flex !important;
    align-items: center;
    justify-content: center;
  }

  :deep(.u-icon__icon) {
    line-height: 1 !important;
  }
}

.sqx-activity-card__meta-text {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.sqx-activity-card__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12rpx;
}

.sqx-activity-card__count {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}
</style>

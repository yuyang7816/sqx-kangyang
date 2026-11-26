<template>
  <view class="sqx-list-card" @click="$emit('click')">
    <view v-if="image" class="sqx-list-card__thumb">
      <sqx-image :src="image" mode="aspectFill" />
    </view>
    <view class="sqx-list-card__body">
      <view class="sqx-list-card__head">
        <text class="sqx-list-card__title">{{ title }}</text>
        <sqx-tag v-if="statusText" :text="statusText" :type="statusType" size="md" />
      </view>
      <view v-if="subtitle" class="sqx-list-card__sub">{{ subtitle }}</view>
      <view v-for="(row, idx) in metaRows" :key="idx" class="sqx-list-card__meta">
        <view v-if="row.icon" class="sqx-list-card__meta-icon">
          <sqx-uicon :name="row.icon" size="22" color="#999999" />
        </view>
        <text>{{ row.text }}</text>
      </view>
      <view v-if="price != null && price !== ''" class="sqx-list-card__price">
        <text v-if="pricePrefix" class="sqx-list-card__price-prefix">{{ pricePrefix }}</text>
        <text>{{ price }}</text>
      </view>
      <view v-if="$slots.footer" class="sqx-list-card__footer">
        <slot name="footer" />
      </view>
    </view>
    <slot />
  </view>
</template>

<script setup>
import SqxUicon from '@/components/sqx-uicon/sqx-uicon.vue'

defineProps({
  image: { type: String, default: '' },
  title: { type: String, default: '' },
  subtitle: { type: String, default: '' },
  /** [{ icon, text }] */
  metaRows: { type: Array, default: () => [] },
  price: { type: [String, Number], default: '' },
  pricePrefix: { type: String, default: '' },
  statusText: { type: String, default: '' },
  statusType: { type: String, default: 'green' },
})
defineEmits(['click'])
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.sqx-list-card {
  display: flex;
  gap: 20rpx;
  background: $sqx-bg-card;
  border-radius: $sqx-radius-lg;
  padding: $sqx-padding-card;
  box-shadow: $sqx-shadow-card;
  box-sizing: border-box;
}

.sqx-list-card__thumb {
  width: 160rpx;
  height: 160rpx;
  border-radius: $sqx-radius-md;
  flex-shrink: 0;
  background: $sqx-bg-page;
  overflow: hidden;
}

.sqx-list-card__body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.sqx-list-card__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12rpx;
}

.sqx-list-card__title {
  flex: 1;
  font-size: 28rpx;
  font-weight: bold;
  color: $sqx-text-primary;
  line-height: 1.4;
}

.sqx-list-card__sub {
  font-size: 28rpx;
  color: $sqx-text-secondary;
}

.sqx-list-card__meta {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.sqx-list-card__meta-icon {
  width: 28rpx;
  height: 28rpx;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.sqx-list-card__price {
  font-size: 30rpx;
  font-weight: bold;
  color: $sqx-orange;
  margin-top: 4rpx;
}

.sqx-list-card__price-prefix {
  font-size: 26rpx;
  font-weight: normal;
  margin-right: 4rpx;
}

.sqx-list-card__footer {
  margin-top: 8rpx;
}
</style>

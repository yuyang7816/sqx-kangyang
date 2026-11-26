<template>
  <view class="empty-box">
    <view class="empty-icon">{{ icon }}</view>
    <text class="empty-text">{{ text }}</text>
    <view v-if="btnText" class="empty-btn" @click="$emit('action')">{{ btnText }}</view>
  </view>
</template>

<script setup>
defineProps({
  icon: { type: String, default: '📭' },
  text: { type: String, default: '暂无数据' },
  btnText: { type: String, default: '' },
})
defineEmits(['action'])
</script>

<style lang="scss" scoped>
.empty-box {
  display: flex; flex-direction: column; align-items: center;
  padding: 120rpx 40rpx; color: #bbb;
}
.empty-icon { font-size: 120rpx; margin-bottom: 24rpx; }
.empty-text { font-size: 28rpx; color: #bbb; }
.empty-btn {
  margin-top: 32rpx; padding: 16rpx 48rpx;
  background: #1DB954; color: #fff; border-radius: 48rpx; font-size: 28rpx;
}
</style>

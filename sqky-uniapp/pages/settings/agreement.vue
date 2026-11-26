<template>
  <view class="page-container agreement-page">
  <sqx-nav-bar title="协议" />

    <view v-if="loading" class="loading-box">
      <u-loading-icon color="#1DB954" />
      <text>加载中...</text>
    </view>
    <view v-else-if="error" class="empty-box">
      <text>{{ error }}</text>
      <view class="retry-btn" @click="load">重新加载</view>
    </view>
    <view v-else class="content-card card mx-24 mt-16">
      <view class="content-title">{{ title }}</view>
      <!-- #ifdef H5 -->
      <view class="content-body" v-html="content" />
      <!-- #endif -->
      <!-- #ifndef H5 -->
      <rich-text class="content-body" :nodes="content" />
      <!-- #endif -->
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiSettingsAgreement } from '@/api/index.js'

const loading = ref(true)
const error = ref('')
const title = ref('')
const content = ref('')
let agreementType = 'user'

onLoad((options) => {
  agreementType = options.type === 'privacy' ? 'privacy' : 'user'
  const navTitle = agreementType === 'privacy' ? '隐私政策' : '用户协议'
  uni.setNavigationBarTitle({ title: navTitle })
  load()
})

const load = async () => {
  loading.value = true
  error.value = ''
  try {
    const res = await apiSettingsAgreement(agreementType)
    if (res.code === 0 && res.data) {
      title.value = res.data.title || (agreementType === 'privacy' ? '隐私政策' : '用户协议')
      content.value = res.data.content || '暂无内容'
    } else {
      error.value = res.msg || '加载失败'
    }
  } catch (e) {
    error.value = '网络异常，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.mx-24 { margin: 0 24rpx; }
.mt-16 { margin-top: 16rpx; }
.loading-box, .empty-box { display: flex; flex-direction: column; align-items: center; padding: 120rpx 40rpx; color: #999; gap: 16rpx; }
.retry-btn { margin-top: 24rpx; color: #1DB954; font-size: 28rpx; }
.content-title { font-size: 34rpx; font-weight: bold; color: #222; margin-bottom: 24rpx; text-align: center; }
.content-body { font-size: 28rpx; color: #666; line-height: 1.8; word-break: break-all; }
</style>

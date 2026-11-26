<template>
  <view class="page-container">
  <sqx-nav-bar title="关于我们" />

    <view class="about-header">
      <image :src="APP_LOGO" mode="aspectFit" class="logo" />
      <view class="app-name">社区康养</view>
      <view class="version">v{{ version }}</view>
    </view>

    <view class="card mx-24 desc-card">
      <view class="desc-text">{{ appDesc }}</view>
    </view>

    <view class="card mx-24 nav-list">
      <view class="nav-item" @click="goAgreement('user')">
        <text>用户协议</text>
        <u-icon name="arrow-right" color="#ccc" size="32" />
      </view>
      <view class="divider" />
      <view class="nav-item" @click="goAgreement('privacy')">
        <text>隐私政策</text>
        <u-icon name="arrow-right" color="#ccc" size="32" />
      </view>
      <view class="divider" />
      <view class="nav-item" @click="callPhone">
        <text>联系我们</text>
        <text style="color:#999;font-size:26rpx;">{{ contactPhone }}</text>
      </view>
    </view>

    <view class="copyright">© 2026 社区康养 All Rights Reserved</view>
  </view>
</template>

<script setup>
import { APP_LOGO } from '@/common/assets'
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { apiSettingsVersion } from '@/api/index.js'
import { showToast } from '@/utils/index.js'

const version = ref('1.0.0')
const contactPhone = ref('400-800-8888')
const appDesc = ref('社区康养平台致力于为社区居民提供便捷的健康管理、社区服务、生活购物等一站式服务，让长者享受智慧幸福晚年。')

onShow(async () => {
  try {
    const res = await apiSettingsVersion()
    if (res.code === 0 && res.data) {
      if (res.data.version) version.value = res.data.version
      if (res.data.contactPhone) contactPhone.value = res.data.contactPhone
    }
  } catch (e) {}
})

const goAgreement = (type) => uni.navigateTo({ url: `/pages/settings/agreement?type=${type}` })
const callPhone = () => {
  const num = contactPhone.value.replace(/-/g, '')
  if (!num) return showToast('暂无客服电话')
  uni.makePhoneCall({ phoneNumber: num })
}
</script>

<style lang="scss" scoped>
.mx-24 { margin: 0 24rpx; }
.about-header { display: flex; flex-direction: column; align-items: center; padding: 80rpx 40rpx 40rpx; }
.logo { width: 140rpx; height: 140rpx; border-radius: 36rpx; margin-bottom: 20rpx; }
.app-name { font-size: 40rpx; font-weight: bold; color: #222; margin-bottom: 8rpx; }
.version { font-size: 28rpx; color: #bbb; }
.desc-card { margin-bottom: 16rpx; }
.desc-text { font-size: 26rpx; color: #666; line-height: 1.8; }
.nav-list { padding: 0; }
.nav-item { display: flex; justify-content: space-between; align-items: center; padding: 28rpx 24rpx; font-size: 28rpx; color: #333; }
.divider { height: 1rpx; background: #f0f0f0; }
.copyright { text-align: center; font-size: 26rpx; color: #bbb; padding: 48rpx 0 60rpx; }
</style>

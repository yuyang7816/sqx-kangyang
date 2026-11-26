<template>
  <view class="page-container px-24">
  <sqx-nav-bar title="隐私设置" />

    <view class="card mt-16">
      <view class="setting-row">
        <view class="setting-label">
          <text>健康数据可见（家属）</text>
        </view>
        <u-switch v-model="healthVisible" activeColor="#1DB954" @change="save" />
      </view>
      <view class="divider" />
      <view class="setting-row">
        <view class="setting-label">
          <text>位置信息授权</text>
        </view>
        <u-switch v-model="locationEnabled" activeColor="#1DB954" @change="save" />
      </view>
      <view class="divider" />
      <view class="setting-row">
        <view class="setting-label">
          <text>消息推送</text>
        </view>
        <u-switch v-model="pushEnabled" activeColor="#1DB954" @change="save" />
      </view>
    </view>

    <view class="link-row card mt-16" @click="goAgreement('privacy')">
      <text>查看隐私政策</text>
      <u-icon name="arrow-right" color="#ccc" size="32" />
    </view>

    <view class="logout-btn" @click="deleteAccount">注销账号</view>

    <u-modal v-model:show="deleteShow" title="注销账号" content="账号注销后数据将无法恢复，确认注销？" showCancelButton confirmColor="#F56C6C" @confirm="doDelete" @cancel="deleteShow=false" />
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { showToast } from '@/utils/index.js'
import { apiSettingsPreference, apiSettingsUpdatePreference } from '@/api/index.js'
import { mapPreferenceToLocal, mapLocalToPreferenceBo } from '@/utils/user.js'
import { useStore } from '@/store/index.js'

const store = useStore()
const healthVisible = ref(true)
const locationEnabled = ref(true)
const pushEnabled = ref(true)
const deleteShow = ref(false)
const saving = ref(false)

onShow(async () => {
  if (!store.token) return
  try {
    const res = await apiSettingsPreference()
    if (res.code === 0 && res.data) {
      const local = mapPreferenceToLocal(res.data)
      healthVisible.value = local.healthVisible
      locationEnabled.value = local.locationEnabled
      pushEnabled.value = local.pushEnabled
    }
  } catch (e) {}
})

const save = async () => {
  if (!store.token || saving.value) return
  saving.value = true
  try {
    const res = await apiSettingsUpdatePreference(mapLocalToPreferenceBo({
      healthVisible: healthVisible.value,
      locationEnabled: locationEnabled.value,
      pushEnabled: pushEnabled.value,
    }))
    if (res.code === 0) {
      showToast('设置已保存', 'success')
    } else {
      showToast(res.msg || '保存失败')
    }
  } finally {
    saving.value = false
  }
}

const goAgreement = (type) => uni.navigateTo({ url: `/pages/settings/agreement?type=${type}` })
const deleteAccount = () => { deleteShow.value = true }
const doDelete = () => {
  deleteShow.value = false
  showToast('注销申请已提交，3个工作日内处理')
}
</script>

<style lang="scss" scoped>
.mt-16 { margin-top: 16rpx; }
.setting-row { display: flex; justify-content: space-between; align-items: center; padding: 28rpx 0; }
.setting-label { font-size: 28rpx; color: #333; }
.divider { height: 1rpx; background: #f0f0f0; }
.link-row { display: flex; justify-content: space-between; align-items: center; padding: 28rpx 24rpx; font-size: 28rpx; color: #333; }
.logout-btn { text-align: center; color: #F56C6C; font-size: 30rpx; margin-top: 60rpx; padding: 32rpx; background: #fff; border-radius: 20rpx; }
</style>

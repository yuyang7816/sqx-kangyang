<template>
  <view class="profile-page">
    <sqx-nav-bar title="个人资料" />

    <scroll-view scroll-y class="profile-scroll">
      <!-- 头像 -->
      <view class="avatar-block">
        <view class="avatar">
          <sqx-image :src="form.avatar || defaultAvatar" mode="aspectFill" />
        </view>
        <view class="avatar-tip" @click="onChangeAvatar">
          <u-icon name="camera-fill" color="#fff" size="28" />
          <text>更换头像</text>
        </view>
      </view>

      <view class="form-section">
        <sqx-card padding="lg" :radius="24" margin="0 0 24rpx" class="form-card">
        <view class="input-group">
          <view class="input-label required">名称</view>
          <view class="input-wrap">
            <u-input
              v-model="form.userName"
              placeholder="请输入昵称"
              maxlength="32"
              clearable
              :customStyle="inputStyle"
            />
          </view>
        </view>

        <view class="input-group">
          <view class="input-label required">电话</view>
          <view class="input-wrap">
            <u-input
              v-model="form.phone"
              type="number"
              maxlength="11"
              placeholder="请输入手机号"
              clearable
              :customStyle="inputStyle"
            />
          </view>
        </view>

        <view class="input-group">
          <view class="input-label">性别</view>
          <view class="gender-group">
            <view
              :class="['gender-btn', form.sex === 1 && 'gender-btn--active']"
              @click="form.sex = 1"
            >
              <u-icon name="man" :color="form.sex === 1 ? '#fff' : '#999'" size="28" />
              <text>男</text>
            </view>
            <view
              :class="['gender-btn', form.sex === 2 && 'gender-btn--active gender-btn--female']"
              @click="form.sex = 2"
            >
              <u-icon name="woman" :color="form.sex === 2 ? '#fff' : '#999'" size="28" />
              <text>女</text>
            </view>
          </view>
        </view>

        <view class="input-group input-group--last">
          <view class="input-label">年龄</view>
          <view class="input-wrap">
            <u-input
              v-model="form.age"
              type="number"
              maxlength="3"
              placeholder="请输入年龄"
              :customStyle="inputStyle"
            />
          </view>
        </view>
        </sqx-card>
      </view>

      <view class="safe-bottom" />
    </scroll-view>

    <view class="footer">
      <u-button
        text="保存"
        type="primary"
        color="#1DB954"
        :loading="saving"
        :customStyle="saveBtnStyle"
        @click="onSave"
      />
    </view>
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { apiGetUserInfo, apiUpdateUserProfile } from '@/api/index.js'
import { chooseAndUploadImages, showToast } from '@/utils/index.js'
import { normalizeUserInfo } from '@/utils/user.js'
import { setUserInfo } from '@/store/index.js'
import { showApiError } from '@/common/mock.js'
import { useDefaultAvatar } from '@/composables/useDefaultAvatar.js'
import { useShellGateOnShow } from '@/composables/useShellGate.js'

const defaultAvatar = useDefaultAvatar()
const form = reactive({
  avatar: '',
  userName: '',
  phone: '',
  sex: null,
  age: '',
})
const saving = ref(false)

const inputStyle = {
  width: '100%',
  boxSizing: 'border-box',
  background: '#F5F7F9',
  borderRadius: '16rpx',
  padding: '0 24rpx',
  height: '88rpx',
}
const saveBtnStyle = {
  height: '88rpx',
  borderRadius: '44rpx',
  fontSize: '32rpx',
  fontWeight: '600',
}

const fillForm = (raw) => {
  const info = normalizeUserInfo(raw) || {}
  form.avatar = info.avatar || ''
  form.userName = info.userName || info.nickname || ''
  form.phone = info.phone || ''
  form.sex = info.sex === 1 || info.sex === 2 ? info.sex : null
  form.age = info.age != null && info.age !== '' ? String(info.age) : ''
}

const loadProfile = async () => {
  try {
    const res = await apiGetUserInfo()
    if (res?.code === 0 && res.data) {
      fillForm(res.data)
      setUserInfo(normalizeUserInfo(res.data))
    } else if (res?.code !== 0) {
      showApiError(res?.msg || '加载失败')
    }
  } catch (e) {
    showApiError('网络连接失败')
  }
}

onShow(() => {
  if (!useShellGateOnShow({ requireLogin: true, redirect: '/pages/my/profile' })) return
  loadProfile()
})

const onChangeAvatar = async () => {
  try {
    const urls = await chooseAndUploadImages(1)
    if (urls?.[0]) {
      form.avatar = urls[0]
      showToast('头像已更新，请保存')
    }
  } catch (e) {
    // chooseAndUploadImages 已 toast
  }
}

const onSave = async () => {
  const userName = (form.userName || '').trim()
  const phone = (form.phone || '').trim()
  if (!userName) return showToast('请输入名称')
  if (!/^1[3-9]\d{9}$/.test(phone)) return showToast('请输入正确的手机号')

  let age = null
  if (form.age !== '' && form.age != null) {
    age = Number(form.age)
    if (!Number.isInteger(age) || age < 1 || age > 150) {
      return showToast('请输入有效年龄')
    }
  }

  const payload = {
    userName,
    phone,
    avatar: form.avatar || '',
  }
  if (form.sex === 1 || form.sex === 2) payload.sex = form.sex
  if (age != null) payload.age = age

  saving.value = true
  try {
    const res = await apiUpdateUserProfile(payload)
    if (res?.code !== 0) {
      showApiError(res?.msg || '保存失败')
      return
    }
    const infoRes = await apiGetUserInfo()
    if (infoRes?.code === 0 && infoRes.data) {
      setUserInfo(normalizeUserInfo(infoRes.data))
      fillForm(infoRes.data)
    }
    showToast('保存成功')
    setTimeout(() => uni.navigateBack(), 500)
  } catch (e) {
    showApiError('网络连接失败')
  } finally {
    saving.value = false
  }
}
</script>

<style lang="scss" scoped>
.profile-page {
  min-height: 100vh;
  background: #f5f7f9;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
  width: 100%;
  overflow-x: hidden;
}

.profile-scroll {
  flex: 1;
  height: 0;
  width: 100%;
  box-sizing: border-box;
  overflow-x: hidden;
}

.avatar-block {
  position: relative;
  width: 180rpx;
  height: 180rpx;
  margin: 40rpx auto 32rpx;
}

.avatar {
  width: 180rpx;
  height: 180rpx;
  border-radius: 50%;
  border: 6rpx solid #fff;
  box-shadow: 0 8rpx 24rpx rgba(29, 185, 84, 0.18);
  background: #e8e8e8;
  overflow: hidden;
}

.avatar-tip {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 56rpx;
  border-radius: 0 0 90rpx 90rpx;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;

  text {
    color: #fff;
    font-size: 26rpx;
  }
}

.form-section {
  width: 100%;
  padding: 0 24rpx;
  box-sizing: border-box;
}

.form-card {
  width: 100%;
  max-width: 100%;
  box-sizing: border-box;
  overflow: hidden;
}

.input-group {
  margin-bottom: 28rpx;
  width: 100%;
  min-width: 0;

  &--last {
    margin-bottom: 0;
  }
}

.input-label {
  font-size: 28rpx;
  color: #333;
  margin-bottom: 12rpx;
  font-weight: 500;

  &.required::before {
    content: '*';
    color: #ff4d4f;
    margin-right: 6rpx;
  }
}

.input-wrap {
  width: 100%;
  min-width: 0;
  overflow: hidden;
}

.gender-group {
  display: flex;
  gap: 24rpx;
  width: 100%;
  min-width: 0;
  box-sizing: border-box;
}

.gender-btn {
  flex: 1;
  min-width: 0;
  height: 88rpx;
  border-radius: 16rpx;
  background: #f5f7f9;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  color: #666;
  font-size: 28rpx;

  &--active {
    background: #1db954;
    color: #fff;
  }

  &--female.gender-btn--active {
    background: #ff6b9d;
  }
}

.safe-bottom {
  height: 160rpx;
}

.footer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 16rpx 32rpx calc(16rpx + env(safe-area-inset-bottom));
  background: #fff;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.04);
  box-sizing: border-box;
  width: 100%;
}
</style>

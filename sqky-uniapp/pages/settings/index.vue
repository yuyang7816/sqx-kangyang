<template>
  <view class="settings-page" :class="{ 'settings-page--elder': elderMode }">
    <sqx-nav-bar title="设置" />

    <!-- 适老化 / 通知 -->
    <view class="settings-card">
      <view class="setting-row">
        <view class="setting-label">
          <view class="icon-wrap icon-wrap--elder">
            <u-icon name="man" color="#FF8A3D" size="20" />
          </view>
          <view class="setting-label-col">
            <text class="setting-text">长辈模式</text>
            <text class="setting-hint">加大字号、文案完整显示，方便长辈阅读</text>
          </view>
        </view>
        <u-switch
          v-model="elderMode"
          activeColor="#1DB954"
          inactiveColor="#E5E5E5"
          size="24"
          @change="onElderChange"
        />
      </view>

      <view class="setting-divider" />

      <view class="font-size-block" :class="{ 'font-size-block--disabled': elderMode }">
        <view class="setting-row setting-row--font-title">
          <view class="setting-label">
            <view class="icon-wrap icon-wrap--font">
              <u-icon name="edit-pen" :color="elderMode ? '#C8CDD2' : '#FF9500'" size="20" />
            </view>
            <view class="setting-label-col">
              <text class="setting-text">字体大小</text>
              <text v-if="elderMode" class="setting-hint">长辈模式已接管字号</text>
            </view>
          </view>
          <view class="font-size-preview">
            <text class="font-small">A</text>
            <text class="font-large">A</text>
          </view>
        </view>
        <view class="font-size-track" @click.stop="onFontSizeTrackTap">
          <view class="font-size-bar">
            <view class="font-size-bar__fill" :style="{ width: fontFillWidth }" />
          </view>
          <view
            v-for="(item, idx) in fontSizeOptions"
            :key="item.key"
            class="font-size-stop"
            :class="{ active: fontSizeIdx === idx }"
            :style="{ left: item.left }"
            @click="onFontSizeChange(idx)"
          >
            <view class="font-size-stop__dot" />
          </view>
        </view>
        <view class="font-size-labels">
          <text
            v-for="(item, idx) in fontSizeOptions"
            :key="'label-' + item.key"
            :class="{ active: fontSizeIdx === idx }"
            @click="onFontSizeChange(idx)"
          >{{ item.label }}</text>
        </view>
      </view>

      <view class="setting-divider" />

      <view class="setting-row">
        <view class="setting-label">
          <view class="icon-wrap icon-wrap--bell">
            <u-icon name="bell" color="#1DB954" size="20" />
          </view>
          <text class="setting-text">消息通知</text>
        </view>
        <u-switch
          v-model="notifyEnabled"
          activeColor="#1DB954"
          inactiveColor="#E5E5E5"
          size="24"
          @change="onNotifyChange"
        />
      </view>
    </view>

    <!-- 隐私 / 关于 -->
    <view class="settings-card settings-card--nav">
      <view class="nav-row" @click="goPrivacy">
        <view class="setting-label">
          <view class="icon-wrap icon-wrap--privacy">
            <u-icon name="lock" color="#8A9199" size="20" />
          </view>
          <text class="setting-text">隐私设置</text>
        </view>
        <u-icon name="arrow-right" color="#C8CDD2" size="14" />
      </view>
      <view class="setting-divider setting-divider--inset" />
      <view class="nav-row" @click="goAbout">
        <view class="setting-label">
          <view class="icon-wrap icon-wrap--about">
            <u-icon name="info-circle" color="#8A9199" size="20" />
          </view>
          <text class="setting-text">关于我们</text>
        </view>
        <u-icon name="arrow-right" color="#C8CDD2" size="14" />
      </view>
    </view>

    <view class="logout-btn" @click="logout">退出登录</view>

    <u-modal
      v-model:show="logoutShow"
      title="退出登录"
      content="确定要退出当前账号吗？"
      showCancelButton
      @confirm="doLogout"
      @cancel="logoutShow = false"
    />
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useStore, clearUser, setElderMode, setFontSize } from '@/store/index.js'
import { setUnreadCount } from '@/composables/useShellGate.js'
import { showToast } from '@/utils/index.js'
import { apiSettingsPreference, apiSettingsUpdatePreference } from '@/api/index.js'
import {
  FONT_SIZE_KEYS,
  FONT_SIZE_DEFAULT_IDX,
  fontSizeFromIdx,
  fontSizeToIdx,
  mapPreferenceToLocal,
  mapLocalToPreferenceBo,
} from '@/utils/user.js'

const store = useStore()
const elderMode = ref(store.elderMode)
const fontSizeIdx = ref(fontSizeToIdx(store.fontSize))
const notifyEnabled = ref(true)
const logoutShow = ref(false)
const saving = ref(false)

const fontSizeOptions = [
  { key: 'normal', label: '小', left: '0%' },
  { key: 'large', label: '标准', left: '50%' },
  { key: 'xlarge', label: '大', left: '100%' },
]

const fontFillWidth = computed(() => {
  if (fontSizeIdx.value <= 0) return '0%'
  if (fontSizeIdx.value === 1) return '50%'
  return '100%'
})

onShow(async () => {
  if (!store.token) return
  try {
    const res = await apiSettingsPreference()
    if (res.code === 0 && res.data) {
      const local = mapPreferenceToLocal(res.data)
      elderMode.value = local.elderMode
      fontSizeIdx.value = local.fontSizeIdx ?? FONT_SIZE_DEFAULT_IDX
      notifyEnabled.value = local.notifyEnabled
      setElderMode(local.elderMode)
      setFontSize(fontSizeFromIdx(local.fontSizeIdx ?? FONT_SIZE_DEFAULT_IDX))
    }
  } catch (e) {}
})

const savePreference = async (patch) => {
  if (!store.token || saving.value) return
  saving.value = true
  try {
    const res = await apiSettingsUpdatePreference(mapLocalToPreferenceBo(patch))
    if (res.code !== 0) showToast(res.msg || '保存失败')
  } finally {
    saving.value = false
  }
}

const onElderChange = (v) => {
  setElderMode(v)
  savePreference({ elderMode: v })
  showToast(v ? '已开启长辈模式，字体由长辈模式控制' : '已关闭长辈模式')
}

const onFontSizeTrackTap = () => {
  if (elderMode.value) showToast('请先关闭长辈模式')
}

const onFontSizeChange = (v) => {
  if (elderMode.value) {
    showToast('请先关闭长辈模式')
    return
  }
  const idx = typeof v === 'number' ? v : fontSizeIdx.value
  fontSizeIdx.value = idx
  const key = FONT_SIZE_KEYS[idx] ?? FONT_SIZE_KEYS[FONT_SIZE_DEFAULT_IDX]
  setFontSize(key)
  savePreference({ fontSizeIdx: idx })
}

const onNotifyChange = (v) => {
  if (v) {
    // #ifdef MP-WEIXIN
    uni.requestSubscribeMessage({
      tmplIds: [],
      complete: () => savePreference({ notifyEnabled: v }),
    })
    // #endif
    // #ifndef MP-WEIXIN
    savePreference({ notifyEnabled: v })
    // #endif
    showToast('通知已开启', 'success')
  } else {
    savePreference({ notifyEnabled: v })
  }
}

const logout = () => {
  logoutShow.value = true
}
const doLogout = () => {
  logoutShow.value = false
  clearUser()
  setUnreadCount(0)
  uni.reLaunch({ url: '/pages/auth/login' })
}

const goPrivacy = () => uni.navigateTo({ url: '/pages/settings/privacy' })
const goAbout = () => uni.navigateTo({ url: '/pages/settings/about' })
</script>

<style lang="scss" scoped>
.settings-page {
  min-height: 100vh;
  background: #f5f7f9;
  box-sizing: border-box;
  padding-bottom: 80rpx;

  &--elder {
    .setting-text {
      font-size: 34rpx;
    }

    .setting-hint {
      font-size: 28rpx;
    }

    .logout-btn {
      font-size: 34rpx;
      height: 104rpx;
    }

    .font-size-labels text {
      font-size: 32rpx;
    }
  }
}

.settings-card {
  margin: 24rpx 32rpx 0;
  padding: 8rpx 28rpx;
  background: #fff;
  border-radius: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.03);

  &--nav {
    padding: 0 28rpx;
  }
}

.setting-row,
.nav-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 104rpx;
}

.setting-row--font-title {
  min-height: 72rpx;
}

.setting-label {
  display: flex;
  align-items: center;
  gap: 20rpx;
  flex-shrink: 0;
}

.setting-label-col {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.setting-text {
  font-size: 30rpx;
  color: #222;
  line-height: 1.2;
}

.setting-hint {
  font-size: 26rpx;
  color: #999;
  line-height: 1.3;
  max-width: 420rpx;
}

.icon-wrap {
  width: 44rpx;
  height: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.font-size-block {
  padding: 8rpx 0 16rpx;

  &--disabled {
    opacity: 0.45;
  }
}

.font-size-preview {
  display: flex;
  align-items: baseline;
  gap: 16rpx;

  .font-small {
    font-size: 26rpx;
    color: #999;
  }

  .font-large {
    font-size: 36rpx;
    color: #999;
    line-height: 1;
  }
}

.font-size-track {
  position: relative;
  height: 48rpx;
  margin: 8rpx 12rpx 0;
  display: flex;
  align-items: center;
}

.font-size-bar {
  width: 100%;
  height: 8rpx;
  border-radius: 8rpx;
  background: #e5e5e5;
  overflow: hidden;

  &__fill {
    height: 100%;
    background: #1db954;
    border-radius: 8rpx;
    transition: width 0.2s ease;
  }
}

.font-size-stop {
  position: absolute;
  top: 50%;
  width: 48rpx;
  height: 48rpx;
  margin-left: -24rpx;
  transform: translateY(-50%);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1;

  &__dot {
    width: 20rpx;
    height: 20rpx;
    border-radius: 50%;
    background: #fff;
    border: 4rpx solid #d0d0d0;
    box-sizing: border-box;
    transition: all 0.2s ease;
  }

  &.active .font-size-stop__dot {
    width: 28rpx;
    height: 28rpx;
    border-color: #1db954;
    background: #1db954;
    box-shadow: 0 0 0 6rpx rgba(29, 185, 84, 0.18);
  }
}

.font-size-labels {
  display: flex;
  justify-content: space-between;
  padding: 4rpx 4rpx 0;
  margin-top: 4rpx;

  text {
    font-size: 28rpx;
    color: #999;
    width: 33.33%;
    text-align: center;
    padding: 10rpx 0;
    line-height: 1.2;

    &.active {
      color: #1db954;
      font-weight: 600;
    }

    &:first-child {
      text-align: left;
      padding-left: 4rpx;
    }

    &:last-child {
      text-align: right;
      padding-right: 4rpx;
    }
  }
}

.setting-divider {
  height: 1rpx;
  background: #f0f2f5;

  &--inset {
    margin-left: 64rpx;
  }
}

.logout-btn {
  margin: 48rpx 32rpx 0;
  height: 96rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  border-radius: 24rpx;
  border: 1rpx solid #eceef0;
  color: #f56c6c;
  font-size: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.03);
}
</style>

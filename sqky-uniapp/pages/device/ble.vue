<template>
  <view class="ble-page">
  <sqx-nav-bar title="蓝牙搜索设备" />

    <scroll-view scroll-y class="ble-scroll">
      <!-- block: scan-status · status-bar -->
      <sqx-card padding="md" :radius="20" margin="24rpx 24rpx 0" class="block-scan-status">
        <view class="scan-status" :class="{ 'scan-status--searching': searching }" @click="!searching && startSearch()">
          <view v-if="searching" class="scan-radar">
            <view class="scan-radar__ring scan-radar__ring--1" />
            <view class="scan-radar__ring scan-radar__ring--2" />
            <view class="scan-radar__dot">
              <u-icon name="wifi" color="#fff" size="28" />
            </view>
          </view>
          <view v-else class="scan-done-icon">
            <u-icon name="checkmark-circle" color="var(--sqx-brand)" size="48" />
          </view>
          <view class="scan-status__text-wrap">
            <text class="scan-status__title">{{ scanStatusText }}</text>
            <text v-if="!searching" class="scan-status__hint">点击重新搜索</text>
          </view>
          <u-loading-icon v-if="searching" color="var(--sqx-brand)" size="36" />
        </view>
      </sqx-card>

      <!-- block: device-list · ble-device-list -->
      <view class="block-device-list">
        <view class="section-title-row">
          <u-icon name="wifi" color="#6366F1" size="36" />
          <text>{{ deviceListTitle }}</text>
        </view>

        <view v-if="devices.length" class="device-cards">
          <sqx-card
            v-for="dev in devices"
            :key="dev.deviceId"
            padding="md"
            :radius="20"
            margin="0 24rpx 12rpx"
            :class="['device-card', selectedDevice?.deviceId === dev.deviceId && 'device-card--active']"
            @click="selectDevice(dev)"
          >
            <view class="device-card__body">
              <view class="device-card__icon" :style="{ background: getDeviceBg(dev) }">
                <u-icon name="wifi" color="#fff" size="44" />
              </view>
              <view class="device-card__info">
                <text class="device-card__name">{{ getDeviceName(dev) }}</text>
                <text class="device-card__mac">{{ formatMac(dev.deviceId) }}</text>
              </view>
              <view class="device-card__rssi">
                <text class="device-card__rssi-badge">{{ formatRssi(dev.RSSI) }}</text>
                <text class="device-card__rssi-label">信号</text>
              </view>
              <view v-if="selectedDevice?.deviceId === dev.deviceId" class="device-card__check">
                <u-icon name="checkmark-circle-fill" color="var(--sqx-brand)" size="40" />
              </view>
            </view>
          </sqx-card>
        </view>

        <view v-else-if="!searching" class="device-empty">
          <sqx-empty
            icon="📡"
            text="未发现设备，请靠近设备后重试"
            btn-text="重新搜索"
            @action="startSearch"
          />
        </view>
      </view>

      <!-- block: manual · text-link -->
      <view class="block-manual" @click="goManualBind">
        <text class="manual-link">手动输入设备码</text>
        <u-icon name="arrow-right" color="var(--sqx-brand)" size="28" />
      </view>

      <view class="bottom-spacer" />
    </scroll-view>

    <!-- block: bind-btn · primary-button fixed-bottom -->
    <view class="submit-bar">
      <view
        class="submit-btn"
        :class="{ 'submit-btn--disabled': !canBind || binding }"
        @click="submitBind"
      >
        <u-loading-icon v-if="binding" size="28" color="#fff" />
        <text v-else>{{ bindLabel }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onUnmounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiBindDevice } from '@/api/index.js'
import { checkLogin, showToast } from '@/utils/index.js'
import SqxCard from '@/components/sqx-card/sqx-card.vue'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'

const devices = ref([])
const searching = ref(false)
const selectedDevice = ref(null)
const binding = ref(false)
let eventChannel = null
let discoveryStarted = false

const scanStatusText = computed(() => {
  if (searching.value) return '正在搜索附近设备...'
  if (devices.value.length) return `搜索完成，发现 ${devices.value.length} 台设备`
  return '未发现附近设备'
})

const deviceListTitle = computed(() => {
  if (searching.value) return '搜索到的设备'
  return devices.value.length ? '请选择要绑定的设备' : '附近设备'
})

const canBind = computed(() => !!selectedDevice.value && !searching.value)

const bindLabel = computed(() => {
  if (searching.value) return '搜索中...'
  if (!selectedDevice.value) return '请选择设备'
  return '绑定设备'
})

const inferType = (name = '') => {
  if (/血糖|BS|sugar/i.test(name)) return 'blood_sugar'
  if (/手环|band|watch|WB/i.test(name)) return 'wristband'
  return 'blood_pressure'
}

const getDeviceBg = (dev) => {
  const type = inferType(dev.name || dev.localName || '')
  const map = { blood_pressure: '#2979FF', blood_sugar: '#FF6B00', wristband: '#1DB954' }
  return map[type] || '#6366F1'
}

const extractSn = (dev) => {
  const name = dev.name || dev.localName || ''
  const match = name.match(/([A-Z]{2}\d{3,}|[A-Z0-9-]{6,})/i)
  return match ? match[1] : dev.deviceId.replace(/:/g, '').slice(-12).toUpperCase()
}

const getDeviceName = (dev) => dev.name || dev.localName || '未知设备'

const formatMac = (deviceId = '') => {
  const raw = deviceId.replace(/:/g, '').toUpperCase()
  if (raw.length >= 12) {
    return raw.match(/.{1,2}/g).slice(0, 6).join(':')
  }
  return deviceId.slice(0, 17)
}

const formatRssi = (rssi) => {
  if (rssi == null || rssi === '') return '--'
  return `${rssi} dBm`
}

onLoad(() => {
  if (!checkLogin()) return
  const pages = getCurrentPages()
  const page = pages[pages.length - 1]
  eventChannel = page.getOpenerEventChannel?.()
  startSearch()
})

onUnmounted(() => {
  stopSearch()
})

const stopSearch = () => {
  if (discoveryStarted) {
    uni.stopBluetoothDevicesDiscovery({ complete: () => {} })
    discoveryStarted = false
  }
  uni.offBluetoothDeviceFound?.()
}

const startSearch = () => {
  if (searching.value) return
  if (typeof uni.openBluetoothAdapter !== 'function') {
    searching.value = false
    showToast('当前环境不支持蓝牙搜索，请使用手动输入设备码')
    return
  }
  devices.value = []
  selectedDevice.value = null
  searching.value = true

  uni.openBluetoothAdapter({
    success: () => {
      uni.onBluetoothDeviceFound((res) => {
        res.devices.forEach((dev) => {
          if (!dev.deviceId) return
          const name = dev.name || dev.localName
          if (!name) return
          const idx = devices.value.findIndex((d) => d.deviceId === dev.deviceId)
          if (idx > -1) {
            devices.value[idx] = { ...devices.value[idx], ...dev, RSSI: dev.RSSI }
          } else {
            devices.value.push(dev)
          }
        })
      })
      uni.startBluetoothDevicesDiscovery({
        allowDuplicatesKey: true,
        success: () => {
          discoveryStarted = true
        },
        fail: () => {
          searching.value = false
          showToast('蓝牙搜索失败，请使用手动输入设备码')
        },
      })
      setTimeout(() => {
        searching.value = false
        stopSearch()
      }, 8000)
    },
    fail: () => {
      searching.value = false
      showToast('请开启手机蓝牙，或使用手动输入设备码')
    },
  })
}

const selectDevice = (dev) => {
  selectedDevice.value = dev
}

const goManualBind = () => {
  stopSearch()
  if (eventChannel) {
    eventChannel.emit('manualBind')
  }
  uni.navigateBack()
}

const submitBind = async () => {
  if (!canBind.value || binding.value) return
  const dev = selectedDevice.value
  if (!dev) return

  binding.value = true
  stopSearch()

  const payload = {
    sn: extractSn(dev),
    type: inferType(dev.name || dev.localName || ''),
  }

  try {
    const res = await apiBindDevice(payload)
    if (res.code === 0) {
      showToast('绑定成功', 'success')
      if (eventChannel) {
        eventChannel.emit('deviceBound', {
          sn: payload.sn,
          type: payload.type,
          name: getDeviceName(dev),
        })
      }
      setTimeout(() => uni.navigateBack(), 800)
    } else {
      showToast(res.msg || '绑定失败，请检查设备码')
    }
  } catch (e) {
    showToast('网络异常，请重试')
  } finally {
    binding.value = false
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.ble-page {
  height: 100vh;
  min-height: 100vh;
  background: $sqx-bg-page;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-sizing: border-box;
}

.ble-scroll {
  flex: 1;
  height: 0;
  min-height: 0;
}

/* block: scan-status · 对齐 device/index card 间距 */
.block-scan-status {
  :deep(.sqx-card) {
    overflow: visible;
  }
}

.scan-status {
  display: flex;
  align-items: center;
  gap: 20rpx;
  transition: opacity 0.2s;

  &:not(.scan-status--searching):active {
    opacity: 0.85;
  }

  &--searching {
    background: rgba($sqx-brand, 0.04);
    margin: -$sqx-padding-card;
    padding: $sqx-padding-card;
    border-radius: $sqx-radius-lg;
  }
}

.scan-status__text-wrap {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.scan-status__title {
  font-size: 30rpx;
  font-weight: bold;
  color: $sqx-text-primary;
}

.scan-status__hint {
  font-size: 26rpx;
  color: $sqx-text-placeholder;
}

.scan-radar {
  position: relative;
  width: 96rpx;
  height: 96rpx;
  flex-shrink: 0;
}

.scan-radar__ring {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  border: 2rpx solid rgba($sqx-brand, 0.35);
  animation: radar-pulse 2s ease-out infinite;

  &--2 {
    animation-delay: 1s;
  }
}

.scan-radar__dot {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 52rpx;
  height: 52rpx;
  border-radius: 50%;
  background: $sqx-brand-gradient;
  display: flex;
  align-items: center;
  justify-content: center;
}

.scan-done-icon {
  width: 96rpx;
  height: 96rpx;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

@keyframes radar-pulse {
  0% {
    transform: scale(0.55);
    opacity: 0.9;
  }
  100% {
    transform: scale(1.15);
    opacity: 0;
  }
}

/* block: device-list · 对齐 device/index section-title-row + card */
.block-device-list {
  padding-top: 8rpx;
}

.section-title-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 16rpx $sqx-gap-page 12rpx;
  font-size: 30rpx;
  font-weight: bold;
  color: $sqx-text-primary;
}

.device-cards {
  padding-bottom: 8rpx;
}

.device-card {
  transition: border-color 0.2s, background 0.2s, box-shadow 0.2s;

  &--active {
    background: $sqx-brand-light;
    box-shadow: 0 0 0 2rpx $sqx-brand inset;
  }
}

.device-card__body {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.device-card__icon {
  width: 96rpx;
  height: 96rpx;
  border-radius: $sqx-radius-xl;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.device-card__info {
  flex: 1;
  min-width: 0;
}

.device-card__name {
  font-size: 30rpx;
  font-weight: bold;
  color: $sqx-text-primary;
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.device-card__mac {
  font-size: 26rpx;
  color: $sqx-text-placeholder;
  margin-top: 8rpx;
  display: block;
}

.device-card__rssi {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  flex-shrink: 0;
  gap: 6rpx;
}

.device-card__rssi-badge {
  font-size: 26rpx;
  font-weight: 600;
  color: $sqx-brand;
  background: $sqx-brand-light;
  padding: 4rpx 12rpx;
  border-radius: $sqx-radius-sm;
}

.device-card__rssi-label {
  font-size: 20rpx;
  color: $sqx-text-placeholder;
}

.device-card__check {
  flex-shrink: 0;
}

.device-empty {
  padding: 0 $sqx-gap-page 24rpx;
}

/* block: manual · 对齐 consultation/index history-link */
.block-manual {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  padding: 12rpx $sqx-gap-page 8rpx;
  transition: opacity 0.2s;

  &:active {
    opacity: 0.75;
  }
}

.manual-link {
  font-size: 28rpx;
  color: $sqx-brand;
  font-weight: 600;
}

.bottom-spacer {
  height: calc(136rpx + constant(safe-area-inset-bottom));
  height: calc(136rpx + env(safe-area-inset-bottom));
}

/* block: bind-btn · 对齐 consultation/index submit-bar */
.submit-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 99;
  padding: 20rpx 32rpx;
  padding-bottom: calc(20rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
  background: $sqx-bg-card;
  border-top: 1rpx solid $sqx-border;
  box-shadow: $sqx-shadow-footer;
}

.submit-btn {
  height: 96rpx;
  background: $sqx-brand-gradient;
  color: #fff;
  font-size: 32rpx;
  font-weight: 700;
  border-radius: $sqx-radius-pill;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  transition: opacity 0.2s;

  &--disabled {
    opacity: 0.6;
  }

  &:active:not(.submit-btn--disabled) {
    opacity: 0.9;
  }
}
</style>

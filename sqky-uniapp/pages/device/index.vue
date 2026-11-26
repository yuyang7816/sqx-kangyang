<template>
  <view class="device-page">
    <view class="device-main">
  <sqx-nav-bar title="智能设备" />

    <scroll-view
      scroll-y
      class="device-scroll"
      refresher-enabled
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <!-- 已绑定设备 · 对齐原型 05_智能设备 -->
      <view class="block-device-list">
        <view class="section-title-row">
          <u-icon name="wifi" color="#1DB954" size="36" />
          <text>已绑定设备</text>
        </view>

        <view v-if="deviceList.length" class="device-cards">
          <view
            v-for="item in deviceList"
            :key="item.id"
            :class="['device-card', !item.online && 'device-card--offline']"
          >
            <view class="device-card__top">
              <view class="device-card__icon" :style="{ background: getDeviceBg(item.type) }">
                <sqx-uicon :name="getDeviceIcon(item.type)" :color="getDeviceIconColor(item.type, item.online)" size="44" />
              </view>
              <view class="device-card__info">
                <view class="device-card__name-row">
                  <text class="device-card__name">{{ getModelName(item) }}</text>
                  <view :class="['status-tag', item.online ? 'status-tag--online' : 'status-tag--offline']">
                    {{ item.online ? '在线' : '离线' }}
                  </view>
                </view>
                <text class="device-card__bind">绑定时间：{{ formatBindTime(item.bindTime) }}</text>
              </view>
              <view class="device-card__unbind" @click.stop="confirmUnbind(item)">解绑</view>
            </view>
            <view class="device-card__bottom">
              <template v-if="item.online && item.lastMeasureTime">
                <text class="device-card__measure-label">最近测量：{{ formatMeasureTime(item.lastMeasureTime) }}</text>
                <text class="device-card__measure-val">数值：{{ item.lastMeasureValue || '--' }}</text>
                <view
                  v-if="item.lastStatus"
                  :class="['measure-status', item.lastStatus === 'high' ? 'measure-status--high' : 'measure-status--normal']"
                >
                  {{ item.lastStatus === 'high' ? '偏高' : '正常' }}
                </view>
              </template>
              <template v-else>
                <text class="device-card__sync-muted">最近同步：{{ getLastSyncTime(item) }}</text>
                <text class="device-card__sync-muted">暂未更新</text>
              </template>
            </view>
          </view>
        </view>

        <view v-else class="device-empty">
          <sqx-empty compact use-uicon icon="wifi" text="暂未绑定任何设备" />
        </view>
      </view>

      <!-- 预警记录 -->
      <view class="block-alerts">
        <view class="section-title-row">
          <u-icon name="warning-fill" color="#FF6B00" size="36" />
          <text>预警记录</text>
        </view>

        <view v-if="alertList.length" class="alert-list">
          <view
            v-for="alert in alertList"
            :key="alert.id"
            class="alert-card"
            @click="showAlertTip(alert)"
          >
            <view class="alert-card__icon">
              <u-icon name="error-circle-fill" color="#FF6B00" size="40" />
            </view>
            <view class="alert-card__content">
              <text class="alert-card__time">{{ alert.time }}</text>
              <text class="alert-card__desc">{{ getAlertType(alert) }}</text>
            </view>
          </view>
        </view>

        <view v-else class="alert-empty">
          <sqx-empty compact text="暂无预警记录" icon="⚠️" />
        </view>
      </view>

      <view class="bottom-spacer" />
    </scroll-view>

    <view class="submit-bar">
      <view class="submit-btn" @click="showBindSheet">
        <u-icon name="plus" color="#fff" size="36" />
        <text>绑定新设备</text>
      </view>
    </view>
    </view>

    <!-- 手动输入SN弹窗（须放在 flex 主列外，避免 u-popup 默认 flex:1 抢占列表高度） -->
    <u-popup v-model:show="showSnPopup" mode="bottom" :round="20">
      <view class="popup-content">
        <view class="popup-header">
          <text class="popup-title">手动输入设备SN码</text>
          <u-icon name="close" color="#999" size="40" @click="showSnPopup = false" />
        </view>
        <view class="form-item">
          <text class="form-label">设备SN码</text>
          <u-input
            v-model="snCode"
            placeholder="请输入设备背面的SN码"
            border="surround"
            class="form-input"
          />
        </view>
        <view class="form-item">
          <text class="form-label">设备类型</text>
          <view class="device-type-group">
            <view
              v-for="dt in deviceTypes"
              :key="dt.key"
              :class="['type-item', selectedDeviceType === dt.key && 'type-item-active']"
              @click="selectedDeviceType = dt.key"
            >{{ dt.label }}</view>
          </view>
        </view>
        <view class="popup-footer">
          <view class="popup-btn-primary" @click="bindDevice">确认绑定</view>
        </view>
      </view>
    </u-popup>

    <!-- 解绑确认弹窗 -->
    <u-modal
      v-model:show="showUnbindModal"
      title="确认解绑"
      :content="`确定要解绑「${unbindTarget?.name}」吗？解绑后数据将不再同步。`"
      showCancelButton
      @confirm="doUnbind"
      @cancel="showUnbindModal = false"
    />
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { apiDeviceList, apiBindDevice, apiUnbindDevice, apiAlertList } from '@/api/index.js'
import { checkLogin, showToast } from '@/utils/index.js'
import SqxCard from '@/components/sqx-card/sqx-card.vue'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'
import SqxUicon from '@/components/sqx-uicon/sqx-uicon.vue'

const deviceList = ref([])
const alertList = ref([])
const refreshing = ref(false)
const isFirstShow = ref(true)
const showSnPopup = ref(false)
const showUnbindModal = ref(false)
const snCode = ref('')
const selectedDeviceType = ref('blood_pressure')
const unbindTarget = ref(null)

const deviceTypes = [
  { key: 'blood_pressure', label: '智能血压计' },
  { key: 'blood_sugar', label: '智能血糖仪' },
  { key: 'wristband', label: '智能手环' },
]

const getAlertType = (alert) => alert.description || '健康预警'

const getDeviceIcon = (type) => {
  const map = { blood_pressure: 'grid-fill', blood_sugar: 'heart-fill', wristband: 'clock-fill' }
  return map[type] || 'wifi'
}

const getDeviceBg = (type) => {
  const map = { blood_pressure: 'rgba(41, 121, 255, 0.12)', blood_sugar: 'rgba(29, 185, 84, 0.12)', wristband: '#F0F2F5' }
  return map[type] || 'rgba(99, 102, 241, 0.12)'
}

const getDeviceIconColor = (type, online) => {
  if (!online) return '#ccc'
  const map = { blood_pressure: '#2979FF', blood_sugar: '#1DB954', wristband: '#999' }
  return map[type] || '#6366F1'
}

const formatBindTime = (t) => {
  if (!t) return '--'
  const s = String(t)
  return s.length >= 10 ? s.slice(0, 10) : s
}

const formatMeasureTime = (t) => {
  if (!t) return '--'
  const s = String(t)
  const m = s.match(/(\d{2}):(\d{2})/)
  if (m) return `${m[1]}:${m[2]}`
  return s.length > 11 ? s.slice(11, 16) : s
}

const getModelName = (item) => {
  if (item.name) return item.name
  const map = { blood_pressure: '智能血压计', blood_sugar: '智能血糖仪', wristband: '智能手环' }
  return map[item.type] || '未知设备'
}

const getLastSyncTime = (item) => item.lastMeasureTime || '3天前'

const loadDevices = async () => {
  try {
    const [devRes, alertRes] = await Promise.all([apiDeviceList(), apiAlertList()])
    if (devRes.code === 0) deviceList.value = devRes.data || []
    else {
      deviceList.value = []
      showToast(devRes.msg || '设备列表加载失败')
    }
    if (alertRes.code === 0) alertList.value = alertRes.data?.list || []
    else alertList.value = []
  } catch (e) {
    showToast('网络异常，请重试')
  }
}

const onRefresh = async () => {
  refreshing.value = true
  await loadDevices()
  refreshing.value = false
}

const showBindSheet = () => {
  uni.showActionSheet({
    itemList: ['扫码添加', '蓝牙搜索', '手动输入SN'],
    success: ({ tapIndex }) => {
      if (tapIndex === 0) {
        uni.scanCode({ success: (r) => { snCode.value = r.result; showSnPopup.value = true } })
      } else if (tapIndex === 1) {
        uni.navigateTo({
          url: '/pages/device/ble',
          events: {
            deviceBound: () => {
              loadDevices()
            },
            deviceSelected: (data) => {
              snCode.value = data.sn
              selectedDeviceType.value = data.type || 'blood_pressure'
              showSnPopup.value = true
            },
            manualBind: () => {
              showSnPopup.value = true
            },
          }
        })
      } else {
        showSnPopup.value = true
      }
    }
  })
}

const bindDevice = async () => {
  if (!snCode.value.trim()) return showToast('请输入SN码')
  try {
    const res = await apiBindDevice({ sn: snCode.value.trim(), type: selectedDeviceType.value })
    if (res.code === 0) {
      showToast('绑定成功', 'success')
      showSnPopup.value = false
      snCode.value = ''
      loadDevices()
    } else {
      showToast(res.msg || '绑定失败，请检查SN码')
    }
  } catch (e) {
    showToast('网络异常，请重试')
  }
}

const confirmUnbind = (item) => {
  unbindTarget.value = item
  showUnbindModal.value = true
}

const doUnbind = async () => {
  if (!unbindTarget.value) return
  try {
    const res = await apiUnbindDevice(unbindTarget.value.id)
    if (res.code === 0) {
      showToast('已解绑', 'success')
      showUnbindModal.value = false
      loadDevices()
    } else {
      showToast(res.msg || '解绑失败')
    }
  } catch (e) {
    showToast('网络异常，请重试')
  }
}

const showAlertTip = (alert) => {
  uni.showModal({
    title: '健康预警',
    content: alert.description || '指标异常，请咨询医生了解详细情况',
    showCancel: false,
  })
}

onMounted(() => {
  if (!checkLogin()) return
  loadDevices()
})

onShow(() => {
  const pending = uni.getStorageSync('pendingBleDevice')
  if (pending?.sn) {
    snCode.value = pending.sn
    selectedDeviceType.value = pending.type || 'blood_pressure'
    showSnPopup.value = true
    uni.removeStorageSync('pendingBleDevice')
    return
  }
  if (isFirstShow.value) {
    isFirstShow.value = false
    return
  }
  loadDevices()
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.device-page {
  height: 100vh;
  min-height: 100vh;
  background: $sqx-bg-page;
  overflow: hidden;
  box-sizing: border-box;
}

.device-main {
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-sizing: border-box;
}

.device-scroll {
  flex: 1;
  height: 0;
  min-height: 0;
}

/* block: device-list */
.block-device-list {
  padding-top: 4rpx;
}

.section-title-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 20rpx $sqx-gap-page 12rpx;
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
}

.device-cards {
  padding: 0 $sqx-gap-page 8rpx;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.device-card {
  background: $sqx-bg-card;
  border-radius: 20rpx;
  border: 1rpx solid $sqx-border;
  padding: 24rpx;
  box-sizing: border-box;
}

.device-card--offline {
  opacity: 0.72;
}

.device-card__top {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
}

.device-card__icon {
  width: 88rpx;
  height: 88rpx;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.device-card__info {
  flex: 1;
  min-width: 0;
}

.device-card__name-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 8rpx;
  flex-wrap: wrap;
}

.device-card__name {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
}

.status-tag {
  font-size: 20rpx;
  font-weight: 600;
  padding: 4rpx 12rpx;
  border-radius: 8rpx;
  flex-shrink: 0;
}

.status-tag--online {
  background: $sqx-brand-light;
  color: $sqx-brand;
}

.status-tag--offline {
  background: $sqx-bg-page;
  color: $sqx-text-secondary;
}

.device-card__bind {
  font-size: 24rpx;
  color: $sqx-text-placeholder;
  display: block;
}

.device-card__unbind {
  flex-shrink: 0;
  color: $sqx-danger;
  font-size: 26rpx;
  font-weight: 500;
  padding-top: 4rpx;
}

.device-card__bottom {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 16rpx;
  margin-top: 20rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid $sqx-border;
}

.device-card__measure-label,
.device-card__sync-muted {
  font-size: 24rpx;
  color: $sqx-text-secondary;
}

.device-card__measure-val {
  font-size: 24rpx;
  color: $sqx-text-body;
}

.measure-status {
  font-size: 22rpx;
  padding: 4rpx 12rpx;
  border-radius: 8rpx;
  margin-left: auto;
}

.measure-status--normal {
  background: $sqx-brand-light;
  color: $sqx-brand;
}

.measure-status--high {
  background: #FFF8E6;
  color: #E6A000;
}

.device-empty {
  padding: 0 $sqx-gap-page 24rpx;
}

.block-alerts {
  padding-top: 8rpx;
}

.alert-list {
  padding: 0 $sqx-gap-page 8rpx;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.alert-card {
  background: #FFF8F0;
  border-radius: 16rpx;
  padding: 24rpx;
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  box-sizing: border-box;

  &:active {
    opacity: 0.88;
  }
}

.alert-card__icon {
  flex-shrink: 0;
  padding-top: 4rpx;
}

.alert-card__content {
  flex: 1;
  min-width: 0;
}

.alert-card__time {
  font-size: 26rpx;
  color: #B45309;
  display: block;
  margin-bottom: 8rpx;
}

.alert-card__desc {
  font-size: 28rpx;
  color: $sqx-orange;
  font-weight: 500;
  line-height: 1.45;
  display: block;
}

.alert-empty {
  padding: 0 $sqx-gap-page 24rpx;
}

.bottom-spacer {
  height: calc(136rpx + constant(safe-area-inset-bottom));
  height: calc(136rpx + env(safe-area-inset-bottom));
}

/* block: add-btn · 对齐 consultation/index submit-bar */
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

  &:active {
    opacity: 0.9;
  }
}

/* popup · 对齐 ble/consultation 表单 */
.popup-content {
  padding: 32rpx;
  padding-bottom: calc(32rpx + env(safe-area-inset-bottom));
}

.popup-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32rpx;
}

.popup-title {
  font-size: 32rpx;
  font-weight: 700;
  color: $sqx-text-primary;
}

.form-item {
  margin-bottom: 24rpx;
}

.form-label {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  margin-bottom: 12rpx;
  display: block;
}

.form-input {
  margin-top: 12rpx;

  :deep(.u-input) {
    background: $sqx-bg-page;
    border-radius: $sqx-radius-md;
  }

  :deep(.u-input__content) {
    background: $sqx-bg-page;
  }
}

.device-type-group {
  display: flex;
  gap: 16rpx;
  flex-wrap: wrap;
  margin-top: 12rpx;
}

.type-item {
  padding: 12rpx 28rpx;
  border-radius: $sqx-radius-pill;
  border: 2rpx solid $sqx-divider;
  color: $sqx-text-secondary;
  font-size: 26rpx;
  transition: border-color 0.2s, color 0.2s, background 0.2s;
}

.type-item-active {
  border-color: $sqx-brand;
  color: $sqx-brand;
  background: $sqx-brand-light;
}

.popup-footer {
  padding: 16rpx 0 0;
}

.popup-btn-primary {
  background: $sqx-brand-gradient;
  color: #fff;
  font-size: 32rpx;
  font-weight: 700;
  height: 96rpx;
  border-radius: $sqx-radius-pill;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>

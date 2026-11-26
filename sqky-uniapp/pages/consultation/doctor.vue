<template>
  <view class="doctor-page">
  <sqx-nav-bar title="预约医生" />

    <!-- 加载中 -->
    <view v-if="loading" class="load-tip">
      <u-loading-icon text="加载中..." color="var(--sqx-brand)" />
    </view>

    <!-- 空态 -->
    <view v-else-if="!doctors.length" class="load-tip">
      <sqx-empty text="暂无可预约医生" btn-text="返回" @action="goBack" />
    </view>

    <template v-else>
      <scroll-view scroll-y class="doctor-scroll">
        <!-- block: date-picker · calendar -->
        <sqx-card padding="lg" :radius="20" margin="20rpx 24rpx 0" class="block-date-picker">
          <sqx-section-header title="选择日期" />
          <scroll-view scroll-x class="date-scroll" :show-scrollbar="false">
            <view class="date-list">
              <view
                v-for="(d, idx) in dates"
                :key="idx"
                class="date-item"
                :class="{ 'date-item--active': selectedDate === d.value }"
                @click="selectDate(d.value)"
              >
                <text class="date-week">{{ d.week }}</text>
                <text class="date-day">{{ d.day }}</text>
              </view>
            </view>
          </scroll-view>
        </sqx-card>

        <!-- block: doctor-list · doctor-card-list -->
        <view class="block-doctor-list">
          <sqx-section-header title="选择医生" />
          <view class="doctor-cards">
            <sqx-card
              v-for="doc in doctors"
              :key="doc.id"
              padding="md"
              :radius="20"
              margin="0 24rpx 16rpx"
              :class="['doctor-card', selectedDoctor?.id === doc.id && 'doctor-card--active', doc.restDay && 'doctor-card--rest']"
              @click="selectDoctor(doc)"
            >
              <view class="doctor-card__body">
                <view class="doctor-card__avatar">
                  <sqx-image
                    :src="doc.avatar || defaultAvatar"
                    mode="aspectFill"
                  />
                </view>
                <view class="doctor-card__info">
                  <view class="doctor-card__name-row">
                    <text class="doctor-card__name">{{ doc.name }}</text>
                    <text v-if="doc.restDay" class="doctor-card__rest-tag">休息</text>
                  </view>
                  <text class="doctor-card__title">
                    {{ doc.title || '全科医师' }} · {{ doc.dept || doc.department || '社区健康中心' }}
                  </text>
                  <text v-if="doc.restDay" class="doctor-card__rest-reason">
                    {{ doc.restReason || '今日休息/停诊' }}
                  </text>
                  <text v-else-if="doc.specialty" class="doctor-card__specialty">
                    擅长：{{ doc.specialty }}
                  </text>
                  <text class="doctor-card__fee">{{ feeLabel(doc) }}</text>
                </view>
                <view v-if="selectedDoctor?.id === doc.id" class="doctor-card__check">
                  <u-icon name="checkmark-circle-fill" color="var(--sqx-brand)" size="40" />
                </view>
              </view>
            </sqx-card>
          </view>
        </view>

        <!-- block: slots · time-slots -->
        <sqx-card padding="lg" :radius="20" margin="0 24rpx 16rpx" class="block-slots">
          <sqx-section-header title="选择时段" />
          <view v-if="!selectedDoctor" class="slots-hint">
            <text>请先选择医生</text>
          </view>
          <view v-else-if="selectedDoctor.restDay" class="slots-hint">
            <sqx-empty compact :text="selectedDoctor.restReason || '今日休息/停诊，暂不可预约'" />
          </view>
          <view v-else-if="refreshingSlots" class="slots-hint">
            <text>时段加载中…</text>
          </view>
          <view v-else-if="!availableSlots.length" class="slots-hint">
            <sqx-empty compact text="暂无可预约时段" />
          </view>
          <view v-else class="slot-list">
            <view
              v-for="slot in availableSlots"
              :key="slotKey(slot)"
              class="slot-chip"
              :class="slotChipClass(slot)"
              @click="onSlotClick(slot)"
            >
              <text class="slot-chip__time">{{ slot.time }}</text>
              <text class="slot-chip__tag">{{ slotTagText(slot) }}</text>
            </view>
          </view>
        </sqx-card>

        <view class="bottom-spacer" />
      </scroll-view>

      <!-- block: book-btn · primary-button fixed-bottom -->
      <view class="book-bar">
        <view class="book-bar__fee" v-if="selectedDoctor">
          <text class="book-bar__fee-label">挂号费</text>
          <text class="book-bar__fee-value">{{ feeLabel(selectedDoctor) }}</text>
        </view>
        <view
          class="book-btn"
          :class="{ 'book-btn--disabled': !canSubmit || booking }"
          @click="submitBook"
        >
          <u-loading-icon v-if="booking" size="28" color="#fff" />
          <text v-else>{{ submitLabel }}</text>
        </view>
      </view>
    </template>

    <u-action-sheet
      :show="paySheetShow"
      :actions="payActions"
      title="选择支付方式"
      cancelText="取消"
      @close="paySheetShow = false"
      @select="onPaySelect"
    />
  </view>
</template>

<script setup>
import { useDefaultAvatar } from '@/composables/useDefaultAvatar.js'
import { useCommunityBind } from '@/composables/useCommunityBind.js'
import { ref, computed, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiDoctorList, apiDoctorBook } from '@/api/index.js'
import { checkLogin, showToast } from '@/utils/index.js'
import { showApiError } from '@/common/mock.js'
import {
  requestWxPay,
  requestAliPay,
  requestWalletPay,
  isMpWeixin,
  isH5,
} from '@/utils/pay.js'
import SqxCard from '@/components/sqx-card/sqx-card.vue'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'
import SqxSectionHeader from '@/components/sqx-section-header/sqx-section-header.vue'

const { communityId } = useCommunityBind()
const defaultAvatar = useDefaultAvatar()

const doctors = ref([])
const loading = ref(true)
const refreshingSlots = ref(false)
const dates = ref([])
const selectedDate = ref('')
const selectedDoctor = ref(null)
const selectedSlot = ref(null)
const booking = ref(false)
const paySheetShow = ref(false)
const pendingOrderId = ref('')
let consultId = ''
let firstLoaded = false

const availableSlots = computed(() => {
  if (!selectedDoctor.value) return []
  return selectedDoctor.value.slots || []
})

const canSubmit = computed(() => {
  return !!(selectedDoctor.value && selectedSlot.value && slotKey(selectedSlot.value))
})

const submitLabel = computed(() => {
  if (!selectedDoctor.value) return '请选择医生'
  if (!selectedSlot.value) return '请选择时段'
  const fee = feeLabel(selectedDoctor.value)
  return fee === '免费' ? '确认预约（免费）' : `确认预约（${fee}）`
})

const payActions = computed(() => {
  const list = []
  if (isMpWeixin()) {
    list.push({ name: '微信支付', value: 'wx' })
  }
  if (isH5()) {
    list.push({ name: '支付宝', value: 'ali' })
  }
  list.push({ name: '零钱支付', value: 'wallet' })
  return list
})

const feeLabel = (doc) => {
  const fee = Number(doc?.consultFee)
  if (!Number.isFinite(fee) || fee <= 0) return '免费'
  return `¥${fee % 1 === 0 ? fee.toFixed(0) : fee.toFixed(2)}`
}

const successUrl = '/pages/consultation/mylist'

function generateDates(days) {
  const now = new Date()
  return Array.from({ length: days }, (_, i) => {
    const d = new Date(now)
    d.setDate(now.getDate() + i)
    const value = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    const week =
      i === 0 ? '今天' : i === 1 ? '明天' : i === 2 ? '后天' : `周${['日', '一', '二', '三', '四', '五', '六'][d.getDay()]}`
    return { week, day: `${d.getMonth() + 1}/${d.getDate()}`, value }
  })
}

async function loadDoctors() {
  if (!selectedDate.value) return
  if (firstLoaded) refreshingSlots.value = true
  else loading.value = true
  try {
    const res = await apiDoctorList(selectedDate.value, communityId.value)
    if (res.code === 0 && res.data?.length) {
      const prevId = selectedDoctor.value?.id
      doctors.value = res.data
      if (prevId) {
        selectedDoctor.value = doctors.value.find((d) => d.id === prevId) || null
      } else if (doctors.value.length === 1) {
        selectedDoctor.value = doctors.value[0]
      }
      selectedSlot.value = null
    } else {
      doctors.value = []
      selectedDoctor.value = null
      selectedSlot.value = null
      if (res.code !== 0) showApiError(res.msg || '医生列表加载失败')
    }
  } catch (e) {
    showApiError('医生列表加载失败')
  } finally {
    loading.value = false
    refreshingSlots.value = false
    firstLoaded = true
  }
}

function selectDate(val) {
  if (selectedDate.value === val) return
  selectedDate.value = val
  selectedSlot.value = null
  loadDoctors()
}

function selectDoctor(doc) {
  if (selectedDoctor.value?.id === doc.id) return
  selectedDoctor.value = doc
  selectedSlot.value = null
}

/** 时段唯一键：优先 code，兼容仅有 time 的旧接口 */
function slotKey(slot) {
  if (!slot) return ''
  return String(slot.code || slot.time || '').trim()
}

function isSlotSelected(slot) {
  const cur = slotKey(selectedSlot.value)
  const key = slotKey(slot)
  return !!cur && !!key && cur === key
}

function isSlotPast(slot) {
  const dateStr = slot?.date || selectedDate.value
  const code = String(slot?.code || '').trim()
  if (!dateStr || !code) return false
  const hour = Number(code.split(':')[0])
  if (Number.isNaN(hour)) return false
  const end = new Date(`${dateStr.replace(/-/g, '/')} ${String(hour + 1).padStart(2, '0')}:00:00`)
  return Date.now() >= end.getTime()
}

function isSlotUnavailable(slot) {
  return !!(slot?.full || slot?.rest || isSlotPast(slot))
}

function unavailableLabel(slot) {
  if (slot?.rest) return '休息'
  if (isSlotPast(slot)) return '已过'
  return '已约'
}

/** 第二行始终占位，避免选中后高度跳动 */
function slotTagText(slot) {
  if (isSlotSelected(slot)) return '已选'
  if (slot?.rest) return '休息'
  if (isSlotUnavailable(slot)) return unavailableLabel(slot)
  return '可选'
}

function slotChipClass(slot) {
  if (isSlotSelected(slot)) return 'slot-chip--active'
  if (slot?.rest) return 'slot-chip--rest'
  if (isSlotUnavailable(slot)) return 'slot-chip--disabled'
  return 'slot-chip--idle'
}

function onSlotClick(slot) {
  if (!slot || isSlotUnavailable(slot)) return
  // 存一份干净快照，避免后续列表刷新丢引用
  selectedSlot.value = {
    code: slot.code || String(slot.time || '').slice(0, 5),
    time: slot.time,
    date: slot.date || selectedDate.value,
    full: false,
    rest: false,
  }
}

function goBack() {
  uni.navigateBack()
}

onLoad((opts) => {
  consultId = opts?.consultId || ''
})

onMounted(async () => {
  if (!checkLogin()) {
    loading.value = false
    return
  }
  dates.value = generateDates(7)
  selectedDate.value = dates.value[0]?.value || ''
  await loadDoctors()
})

const submitBook = async () => {
  if (!canSubmit.value || booking.value) return
  booking.value = true
  try {
    const res = await apiDoctorBook({
      doctorId: selectedDoctor.value.id,
      date: selectedDate.value,
      startTime: selectedSlot.value.code || String(selectedSlot.value.time || '').slice(0, 5),
      consultId: consultId || undefined,
    })
    if (res.code !== 0) {
      showToast(res.msg || '预约失败')
      return
    }
    const data = res.data || {}
    if (data.needPay && data.orderId) {
      pendingOrderId.value = data.orderId
      paySheetShow.value = true
      return
    }
    showToast('预约成功', 'success')
    setTimeout(() => uni.reLaunch({ url: successUrl }), 1200)
  } catch (e) {
    showApiError('预约失败，请重试')
  } finally {
    booking.value = false
  }
}

const onPaySelect = async (action) => {
  paySheetShow.value = false
  const orderId = pendingOrderId.value
  if (!orderId) return
  const method = action?.value || action?.name
  if (method === 'wx' || method === '微信支付') {
    await requestWxPay(orderId, { successUrl, cancelUrl: successUrl })
  } else if (method === 'ali' || method === '支付宝') {
    await requestAliPay(orderId, { successUrl })
  } else {
    await requestWalletPay(orderId, { successUrl })
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

/* 对齐 service/booking 页壳：100vh + flex scroll */
.doctor-page {
  height: 100vh;
  min-height: 100vh;
  background: $sqx-bg-page;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.load-tip {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
}

.doctor-scroll {
  flex: 1;
  height: 0;
  min-height: 0;
}

.block-date-picker {
  :deep(.sqx-section-header) {
    padding: 0 0 20rpx;
  }
}

.date-scroll {
  white-space: nowrap;
}

.date-list {
  display: inline-flex;
  gap: 16rpx;
  padding-right: 16rpx;
  box-sizing: border-box;
}

.date-item {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 110rpx;
  height: 110rpx;
  border-radius: $sqx-radius-md;
  background: #f5f5f5;
  flex-shrink: 0;
  transition: background 0.2s;

  .date-week {
    font-size: 26rpx;
    color: $sqx-text-secondary;
  }

  .date-day {
    font-size: 26rpx;
    color: $sqx-text-body;
    font-weight: 600;
    margin-top: 4rpx;
  }

  &--active {
    background: $sqx-brand;

    .date-week,
    .date-day {
      color: #fff;
    }
  }
}

.block-doctor-list {
  :deep(.sqx-section-header) {
    padding-bottom: 12rpx;
  }
}

.doctor-cards {
  display: flex;
  flex-direction: column;
  gap: 0;
}

.doctor-card {
  border: 2rpx solid $sqx-border;
  box-sizing: border-box;
  transition: border-color 0.2s, background 0.2s;

  &--active {
    border-color: $sqx-brand;
    background: rgba(29, 185, 84, 0.06);
  }
}

.doctor-card__body {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.doctor-card__avatar {
  width: 100rpx;
  height: 100rpx;
  border-radius: $sqx-radius-round;
  background: #f5f5f5;
  flex-shrink: 0;
  overflow: hidden;
}

.doctor-card--active .doctor-card__avatar {
  box-shadow: 0 0 0 2rpx rgba(29, 185, 84, 0.35);
}

.doctor-card__info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.doctor-card__name-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.doctor-card__name {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  line-height: 1.3;
}

.doctor-card__rest-tag {
  font-size: 22rpx;
  color: #c27a1a;
  background: rgba(245, 166, 35, 0.15);
  padding: 2rpx 12rpx;
  border-radius: 8rpx;
  flex-shrink: 0;
}

.doctor-card__title {
  font-size: 28rpx;
  color: $sqx-text-secondary;
  line-height: 1.4;
}

.doctor-card__specialty {
  font-size: 26rpx;
  color: $sqx-text-placeholder;
  line-height: 1.4;
}

.doctor-card__fee {
  margin-top: 6rpx;
  font-size: 26rpx;
  color: $sqx-brand;
  font-weight: 600;
}

.doctor-card__rest-reason {
  font-size: 26rpx;
  color: #c27a1a;
  line-height: 1.4;
}

.doctor-card--rest {
  opacity: 0.92;
}

.doctor-card__check {
  flex-shrink: 0;
}

.block-slots {
  :deep(.sqx-section-header) {
    padding: 0 0 20rpx;
  }
}

.slots-hint {
  padding: 32rpx 0;
  text-align: center;
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.slot-list {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.slot-chip {
  width: calc((100% - 32rpx) / 3);
  height: 100rpx;
  box-sizing: border-box;
  border-radius: 12rpx;
  padding: 12rpx 8rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4rpx;
  border: 2rpx solid transparent;
}

.slot-chip__time {
  font-size: 26rpx;
  line-height: 36rpx;
  height: 36rpx;
  font-weight: 600;
}

.slot-chip__tag {
  font-size: 20rpx;
  line-height: 28rpx;
  height: 28rpx;
}

/* 可选：浅底深字，和日期未选一致 */
.slot-chip--idle {
  background: #f5f7f9;
  border-color: #e8ebef;

  .slot-chip__time {
    color: #333333;
  }

  .slot-chip__tag {
    color: #999999;
  }
}

/* 已选：实心绿 + 白字，和「今天」日期选中一致 */
.slot-chip--active {
  background: #1db954;
  border-color: #1db954;
  box-shadow: 0 6rpx 16rpx rgba(29, 185, 84, 0.28);

  .slot-chip__time,
  .slot-chip__tag {
    color: #ffffff;
  }
}

/* 不可约：灰底灰字，保证「08:00」等仍清晰可见 */
.slot-chip--disabled {
  background: #eef0f3;
  border-color: #e4e6ea;

  .slot-chip__time {
    color: #8a8f98;
  }

  .slot-chip__tag {
    color: #a0a5ad;
  }
}

.slot-chip--rest {
  background: #fff7e8;
  border-color: #f0d9a8;

  .slot-chip__time {
    color: #a56a12;
  }

  .slot-chip__tag {
    color: #c27a1a;
  }
}

.bottom-spacer {
  height: calc(136rpx + constant(safe-area-inset-bottom));
  height: calc(136rpx + env(safe-area-inset-bottom));
}

/* 对齐 consultation/result footer-bar + confirm-order pay-bar */
.book-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 99;
  padding: 20rpx 32rpx;
  padding-bottom: calc(20rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
  background: $sqx-bg-card;
  border-top: 1rpx solid $sqx-border;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.06);
  display: flex;
  align-items: center;
  gap: 24rpx;
}

.book-bar__fee {
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.book-bar__fee-label {
  font-size: 22rpx;
  color: $sqx-text-secondary;
}

.book-bar__fee-value {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-brand;
}

.book-btn {
  flex: 1;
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

  &--disabled {
    opacity: 0.6;
  }
}
</style>

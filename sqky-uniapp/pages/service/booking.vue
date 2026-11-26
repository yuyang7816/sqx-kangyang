<template>
  <view class="booking-page">
    <!-- custom nav · pages.json navigationStyle: custom -->
    <sqx-safe-top bg="#FFFFFF" :capsule-padding="true">
      <view class="nav-row">
        <view class="nav-back" @click="goBack">
          <u-icon name="arrow-left" color="#333" size="20" />
        </view>
        <text class="nav-title">上门服务</text>
        <view class="nav-action" />
      </view>
    </sqx-safe-top>

    <view v-if="loading" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载'..</text>
    </view>

    <view v-else-if="!serviceItems.length" class="page-error">
      <sqx-empty text="暂无可预约服务项目" btn-text="返回" @action="goBack" />
    </view>

    <template v-else>
      <scroll-view scroll-y class="booking-scroll">
        <view class="booking-body">
        <!-- block: service-info · service-header -->
        <sqx-card padding="lg" :radius="20" margin="0" class="block-service-info section-card">
          <view v-if="selectedService" class="service-header">
            <image
              v-if="selectedService.icon"
              class="service-header__icon"
              :src="selectedService.icon"
              mode="aspectFit"
            />
            <view class="service-header__body">
              <text class="service-header__name">{{ selectedService.name }}</text>
              <view class="service-header__price-row">
                <text class="service-header__price">¥{{ formatPrice(selectedService.price) }}</text>
                <text class="service-header__unit">/{{ unitLabel(selectedService) }}</text>
                <text v-if="selectedService.unit === 'h'" class="service-header__tip">小时时段计费</text>
              </view>
            </view>
          </view>
          <sqx-section-header :title="selectedService ? '更换服务' : '选择服务'" />
          <view class="service-grid">
            <view
              v-for="item in serviceItems"
              :key="item.id"
              class="service-item"
              :class="{ 'service-item--active': selectedService?.id === item.id }"
              @click="selectService(item)"
            >
              <image
                v-if="item.icon"
                class="service-item__icon"
                :src="item.icon"
                mode="aspectFit"
              />
              <text class="service-item__name">{{ item.name }}</text>
              <text class="service-item__price">¥{{ formatPrice(item.price) }}/{{ unitLabel(item) }}</text>
            </view>
          </view>
        </sqx-card>

        <!-- block: date-picker · calendar -->
        <sqx-card padding="lg" :radius="20" margin="0" class="block-date-picker section-card">
          <sqx-section-header title="预约日期" />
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

        <!-- block: time-slots -->
        <sqx-card padding="lg" :radius="20" margin="0" class="block-time-slots section-card">
          <sqx-section-header title="可选时段" />
          <view v-if="!selectedService" class="slots-hint">
            <text>请先选择服务项目</text>
          </view>
          <view v-else-if="!slots.length" class="slots-hint">
            <sqx-empty compact text="该日期暂无可预约时段" />
          </view>
          <view v-else class="slot-list">
            <view
              v-for="slot in slots"
              :key="slot.id"
              class="slot-chip"
              :class="{
                'slot-chip--active': selectedSlot?.id === slot.id,
                'slot-chip--disabled': slot.full,
              }"
              @click="!slot.full && selectSlot(slot)"
            >
              <text class="slot-chip__time">{{ slot.time }}</text>
              <text v-if="slot.full" class="slot-chip__full">已满</text>
            </view>
          </view>
        </sqx-card>

        <!-- block: address · address-card -->
        <sqx-card
          padding="md"
          :radius="20"
          margin="0"
          class="block-address section-card"
          @click="selectAddress"
        >
          <sqx-section-header title="服务地址" />
          <view v-if="address" class="addr-row">
            <view class="addr-icon">
              <u-icon name="map-fill" color="var(--sqx-brand)" size="22" />
            </view>
            <view class="addr-info">
              <view class="addr-name-phone">
                <text class="addr-name">{{ address.name }}</text>
                <text class="addr-phone">{{ address.phone }}</text>
              </view>
              <view class="addr-detail">{{ address.fullAddress }}</view>
            </view>
            <u-icon name="arrow-right" color="var(--sqx-text-placeholder, #bbb)" size="36" />
          </view>
          <view v-else class="addr-empty">
            <view class="addr-icon">
              <u-icon name="map-fill" color="var(--sqx-brand)" size="22" />
            </view>
            <text class="addr-empty-text">添加服务地址</text>
            <u-icon name="arrow-right" color="var(--sqx-text-placeholder, #bbb)" size="36" />
          </view>
        </sqx-card>

        <!-- block: remark · textarea -->
        <sqx-card padding="md" :radius="20" margin="0" class="block-remark section-card">
          <sqx-section-header title="备注" />
          <u-textarea
            v-model="remark"
            placeholder="选填，请输入特殊要求或备注"
            :maxlength="200"
            border="none"
            class="remark-textarea"
          />
        </sqx-card>

        <view class="bottom-spacer" />
        </view>
      </scroll-view>

      <!-- block: book-btn · primary-button fixed-bottom -->
      <view class="book-bar">
        <view
          class="book-btn"
          :class="{ 'book-btn--disabled': !canSubmit || submitting }"
          @click="submitBook"
        >
          <u-loading-icon v-if="submitting" size="28" color="#fff" />
          <text v-else>{{ submitLabel }}</text>
        </view>
      </view>
    </template>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { useCommunityBind } from '@/composables/useCommunityBind.js'
import {
  apiServiceItems,
  apiServiceSlots,
  apiServiceBook,
  apiAddressDefault,
} from '@/api/index.js'
import { checkLogin, checkRealname, showToast, formatPrice } from '@/utils/index.js'
import {
  formatAddressVo,
  consumeOrderAddressPick,
  consumeAddressDefaultRevision,
} from '@/utils/user.js'
import { showApiError } from '@/common/mock.js'
import { requestWxPay } from '@/utils/pay.js'
import SqxCard from '@/components/sqx-card/sqx-card.vue'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'
import SqxSectionHeader from '@/components/sqx-section-header/sqx-section-header.vue'
import SqxSafeTop from '@/components/sqx-safe-top/sqx-safe-top.vue'

const { communityId } = useCommunityBind()

const loading = ref(true)
const serviceItems = ref([])
const selectedService = ref(null)
const dates = ref([])
const selectedDate = ref('')
const slots = ref([])
const selectedSlot = ref(null)
const address = ref(null)
const remark = ref('')
const submitting = ref(false)
const presetType = ref('')
let addressTouched = false
let lastDefaultRev = 0

const canSubmit = computed(() => {
  return (
    selectedService.value &&
    selectedDate.value &&
    selectedSlot.value &&
    !selectedSlot.value.full &&
    address.value &&
    !submitting.value
  )
})

const submitLabel = computed(() => {
  if (!selectedService.value) return '请选择服务项目'
  if (!selectedDate.value) return '请选择预约日期'
  if (!selectedSlot.value) return '请选择服务时段'
  if (!address.value) return '请选择服务地址'
  return '确认预约'
})

function unitLabel(item) {
  if (!item) return ''
  return item.unit === 'h' ? '小时' : '次'
}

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

function goBack() {
  uni.navigateBack({ fail: () => uni.switchTab({ url: '/pages/service/index' }) })
}

function selectService(item) {
  if (selectedService.value?.id === item.id) return
  selectedService.value = item
  selectedSlot.value = null
  loadSlots()
}

function selectDate(val) {
  selectedDate.value = val
  selectedSlot.value = null
  loadSlots()
}

function selectSlot(slot) {
  selectedSlot.value = slot
}

function selectAddress() {
  const sid = address.value?.id ? `&selectedId=${encodeURIComponent(address.value.id)}` : ''
  uni.navigateTo({
    url: `/pages/address/index?from=order${sid}`,
    events: {
      selectAddr: (addr) => {
        address.value = formatAddressVo(addr)
        addressTouched = true
      },
    },
  })
}

onShow(async () => {
  const picked = consumeOrderAddressPick()
  if (picked) {
    address.value = picked
    addressTouched = true
    return
  }
  if (addressTouched) return
  const { changed, rev } = consumeAddressDefaultRevision(lastDefaultRev)
  if (!changed) return
  lastDefaultRev = rev
  try {
    const res = await apiAddressDefault()
    if (res?.code === 0 && res.data) address.value = formatAddressVo(res.data)
  } catch (e) {}
})

async function loadSlots() {
  if (!selectedDate.value || !selectedService.value) {
    slots.value = []
    return
  }
  try {
    const res = await apiServiceSlots(selectedService.value.id, selectedDate.value)
    if (res.code === 0) {
      slots.value = res.data || []
    } else {
      slots.value = []
      showApiError(res.msg || '时段加载失败')
    }
  } catch (e) {
    slots.value = []
    showApiError('时段加载失败')
  }
}

async function loadDefaultAddress() {
  try {
    const res = await apiAddressDefault()
    if (res.code === 0 && res.data) {
      address.value = formatAddressVo(res.data)
    }
  } catch (e) {
    /* 无默认地址时允许用户手动选择 */
  }
}

async function submitBook() {
  if (!checkLogin() || !checkRealname()) return
  if (!canSubmit.value || submitting.value) return

  submitting.value = true
  try {
    const res = await apiServiceBook({
      serviceId: selectedService.value.id,
      slotId: selectedSlot.value.id,
      bookDate: selectedDate.value,
      addressId: address.value.id,
      remark: remark.value,
    })
    if (res.code === 0 && res.data?.orderId) {
      await requestWxPay(res.data.orderId)
    } else {
      showToast(res.msg || '预约失败')
    }
  } catch (e) {
    showApiError('预约失败，请重试')
  } finally {
    submitting.value = false
  }
}

onLoad((options) => {
  presetType.value = options?.type || options?.serviceId || ''
})

onMounted(async () => {
  if (!checkLogin()) {
    loading.value = false
    return
  }
  dates.value = generateDates(7)
  selectedDate.value = dates.value[0]?.value || ''
  await loadDefaultAddress()
  try {
    const res = await apiServiceItems(communityId.value)
    if (res.code === 0) {
      serviceItems.value = res.data || []
      if (presetType.value && serviceItems.value.length) {
        const matched = serviceItems.value.find(
          (s) => s.serviceCode === presetType.value || String(s.id) === presetType.value
        )
        if (matched) selectedService.value = matched
      }
      if (!selectedService.value && serviceItems.value.length === 1) {
        selectedService.value = serviceItems.value[0]
      }
    } else {
      showApiError(res.msg || '服务列表加载失败')
    }
  } catch (e) {
    showApiError('服务列表加载失败')
  } finally {
    loading.value = false
  }
  await loadSlots()
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.booking-page {
  height: 100vh;
  min-height: 100vh;
  background: $sqx-bg-page;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.nav-row {
  display: flex;
  align-items: center;
  height: 88rpx;
  padding: 0 24rpx;
}

.nav-back {
  width: 72rpx;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: flex-start;
  flex-shrink: 0;
}

.nav-title {
  flex: 1;
  text-align: center;
  font-size: 34rpx;
  font-weight: 700;
  color: $sqx-text-primary;
}

.nav-action {
  width: 72rpx;
  flex-shrink: 0;
}

.page-loading,
.page-error {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 50vh;
  gap: 16rpx;
}

.page-loading__text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.booking-scroll {
  flex: 1;
  height: 0;
  min-height: 0;
}

/* 对齐 confirm-order form-body · 卡片间距 Token */
.booking-body {
  padding: 16rpx $sqx-gap-page $sqx-gap-page;
  display: flex;
  flex-direction: column;
  gap: $sqx-gap-section;
  box-sizing: border-box;
}

.section-card {
  margin: 0;
  width: 100%;
  box-sizing: border-box;
}

.block-service-info,
.block-date-picker,
.block-time-slots,
.block-address,
.block-remark {
  :deep(.sqx-section-header) {
    padding: 0 0 20rpx;
  }
}

.service-header {
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding-bottom: 20rpx;
  margin-bottom: 8rpx;
  border-bottom: 1rpx solid $sqx-border;
}

.service-header__icon {
  width: 96rpx;
  height: 96rpx;
  border-radius: $sqx-radius-md;
  background: $sqx-brand-light;
  flex-shrink: 0;
}

.service-header__body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.service-header__name {
  font-size: 32rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  line-height: 1.3;
}

.service-header__price-row {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 8rpx;
}

.service-header__price {
  font-size: 36rpx;
  font-weight: 700;
  color: $sqx-orange;
}

.service-header__unit {
  font-size: 28rpx;
  color: $sqx-text-secondary;
}

.service-header__tip {
  font-size: 26rpx;
  color: $sqx-text-placeholder;
}

.service-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: $sqx-gap-section;
}

.service-item {
  min-width: 0;
  box-sizing: border-box;
  border: 2rpx solid $sqx-border;
  border-radius: $sqx-radius-md;
  padding: 20rpx 16rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
  background: $sqx-bg-card;
  transition: border-color 0.2s, background 0.2s;

  &--active {
    border-color: $sqx-brand;
    background: rgba(29, 185, 84, 0.06);
  }
}

.service-item__icon {
  width: 72rpx;
  height: 72rpx;
}

.service-item__name {
  font-size: 26rpx;
  color: $sqx-text-body;
  font-weight: 600;
  text-align: center;
  line-height: 1.4;
}

.service-item__price {
  font-size: 26rpx;
  color: $sqx-orange;
  line-height: 1.2;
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
  transition: background 0.2s, box-shadow 0.2s;

  .date-week {
    font-size: 26rpx;
    color: $sqx-text-secondary;
    line-height: 1.2;
  }

  .date-day {
    font-size: 26rpx;
    color: $sqx-text-body;
    font-weight: 600;
    margin-top: 6rpx;
    line-height: 1.2;
  }

  &--active {
    background: $sqx-brand;
    box-shadow: 0 4rpx 12rpx rgba(29, 185, 84, 0.35);

    .date-week,
    .date-day {
      color: #fff;
    }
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
  border: 2rpx solid $sqx-border;
  border-radius: 12rpx;
  padding: 16rpx 28rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4rpx;
  background: $sqx-bg-card;
  transition: border-color 0.2s, background 0.2s;

  &__time {
    font-size: 26rpx;
    color: $sqx-text-body;
  }

  &__full {
    font-size: 20rpx;
    color: $sqx-text-secondary;
  }

  &--active {
    border-color: $sqx-brand;
    background: rgba(29, 185, 84, 0.08);

    .slot-chip__time {
      color: $sqx-brand;
      font-weight: 600;
    }
  }

  &--disabled {
    opacity: 0.4;
    background: #f5f5f5;
  }
}

.addr-row,
.addr-empty {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
}

.addr-icon {
  width: 56rpx;
  height: 56rpx;
  background: $sqx-brand-light;
  border-radius: $sqx-radius-round;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-top: 4rpx;
}

.addr-info {
  flex: 1;
  min-width: 0;
}

.addr-name-phone {
  display: flex;
  gap: 16rpx;
  align-items: center;
  margin-bottom: 8rpx;
}

.addr-name {
  font-size: 28rpx;
  font-weight: 700;
  color: $sqx-text-primary;
}

.addr-phone {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.addr-detail {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  overflow-wrap: anywhere;
  word-break: break-word;
}

.addr-empty-text {
  flex: 1;
  font-size: 28rpx;
  color: $sqx-text-body;
}

.remark-textarea {
  background: $sqx-bg-page;
  border: 2rpx solid $sqx-border;
  border-radius: $sqx-radius-md;
  padding: 16rpx;
  box-sizing: border-box;

  :deep(.u-textarea__field) {
    font-size: 26rpx;
    color: $sqx-text-body;
    line-height: 1.6;
  }

  :deep(.u-textarea__count) {
    font-size: 26rpx;
    color: $sqx-text-secondary;
  }
}

.bottom-spacer {
  height: calc(136rpx + constant(safe-area-inset-bottom));
  height: calc(136rpx + env(safe-area-inset-bottom));
}

/* 对齐 consultation/doctor · result submit-bar */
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
  box-shadow: $sqx-shadow-footer;
}

.book-btn {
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

  &:active:not(.book-btn--disabled) {
    opacity: 0.9;
  }
}
</style>

<template>
  <view class="records-page">
    <!-- custom nav · pages.json navigationStyle: custom -->
    <sqx-safe-top bg="#FFFFFF" :capsule-padding="true">
      <view class="nav-row">
        <view class="nav-back" @click="goBack">
          <u-icon name="arrow-left" color="#333" size="20" />
        </view>
        <text class="nav-title">兑换记录</text>
      </view>
    </sqx-safe-top>

    <!-- block: tabs · 全部/待自提/已完成 -->
    <view class="block-tabs">
      <u-tabs
        :list="tabs"
        :current="curTab"
        v-bind="tabProps"
        :inactiveStyle="tabInactiveStyle"
        lineHeight="4"
        lineWidth="40"
        :scrollable="false"
        @change="onTabChange"
      />
    </view>

    <view v-if="loading && !records.length" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载中...</text>
    </view>

    <!-- block: empty · empty-state -->
    <view v-else-if="!records.length" class="block-empty">
      <sqx-empty use-uicon icon="gift" text="暂无兑换记录" btn-text="去兑换" @action="goPointsMall" />
    </view>

    <!-- block: record-list · record-card-list -->
    <view v-else class="block-record-list">
      <sqx-card
        v-for="record in records"
        :key="record.id"
        padding="md"
        :radius="20"
        class="record-card"
      >
        <view class="record-card__header">
          <text class="record-card__time">{{ record.exchangeTime }}</text>
          <sqx-tag
            :text="statusLabel(record.status)"
            :type="statusTagType(record.status)"
            size="md"
          />
        </view>

        <view class="record-card__body">
          <view class="record-card__img">
            <sqx-image :src="record.productImage || DEFAULT_PLACEHOLDER" mode="aspectFill" />
          </view>
          <view class="record-card__info">
            <text class="record-card__name">{{ record.productName }}</text>
            <view class="record-card__points-row">
              <view class="points-icon-wrap">
                <u-icon name="star-fill" color="var(--sqx-orange)" size="14" />
              </view>
              <text class="record-card__points">{{ record.pointsCost }}</text>
              <text class="record-card__points-unit">积分</text>
            </view>
            <view
              v-if="record.pickupCode && record.status === 'pending'"
              class="record-card__code-wrap"
            >
              <text class="record-card__code-label">核销码</text>
              <text class="record-card__code">{{ record.pickupCode }}</text>
            </view>
          </view>
        </view>
      </sqx-card>

      <view class="loadmore-wrap">
        <u-loadmore :status="loadStatus" />
      </view>
    </view>
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { ref, onMounted } from 'vue'
import { onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiExchangeRecords } from '@/api/index.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import { checkLogin } from '@/utils/index.js'
import { showApiError } from '@/common/mock.js'
import { UVIEW_TAB_PROPS } from '@/styles/shell-tokens.js'
import SqxCard from '@/components/sqx-card/sqx-card.vue'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'
import SqxTag from '@/components/sqx-tag/sqx-tag.vue'

const tabProps = UVIEW_TAB_PROPS
const tabInactiveStyle = 'color:var(--sqx-text-secondary);font-size:28rpx'

/** layoutSpec: 全部/待自提/已完成 */
const tabs = [{ name: '全部' }, { name: '待自提' }, { name: '已完成' }]
const tabStatusMap = ['', 'pending', 'done']

const curTab = ref(0)
const records = ref([])
const page = ref(1)
const loading = ref(false)
const loadStatus = ref('loadmore')
const isFirstShow = ref(true)

function mapRecordItem(item) {
  return {
    id: item.id,
    productName: item.productName || '',
    productImage: item.productImage || item.image || '',
    pointsCost: item.points ?? item.pointsCost ?? 0,
    status: item.status || 'pending',
    exchangeTime: item.createTime ?? item.exchangeTime ?? '',
    pickupCode: item.pickupCode || '',
  }
}

function matchTabStatus(record) {
  const filter = tabStatusMap[curTab.value]
  if (!filter) return true
  return record.status === filter
}

async function loadRecords(reset = false) {
  if (loading.value) return
  if (!reset && loadStatus.value !== 'loadmore') return
  if (reset) {
    page.value = 1
    records.value = []
    loadStatus.value = 'loadmore'
  }
  loading.value = true
  try {
    await withListLoading(async () => {
      const res = await apiExchangeRecords(page.value, PAGE_LIMIT)
      const rawList = (res && res.code === 0 && res.data?.list) ? res.data.list : []
      const mapped = rawList.map(mapRecordItem).filter(matchTabStatus)
      if (reset) {
        records.value = mapped
      } else {
        records.value.push(...mapped)
      }
      if (rawList.length < PAGE_LIMIT) {
        loadStatus.value = 'nomore'
      } else {
        loadStatus.value = 'loadmore'
        page.value++
      }
      if (res && res.code !== 0) showApiError(res.msg || '记录加载失败')
    })
  } catch (e) {
    showApiError('记录加载失败')
  } finally {
    loading.value = false
  }
}

function onTabChange(e) {
  curTab.value = typeof e === 'object' ? e.index : e
  loadRecords(true)
}

function statusLabel(status) {
  const map = { pending: '待自提', done: '已完成', expired: '已过期' }
  return map[status] || '未知'
}

function statusTagType(status) {
  return ({ pending: 'green', done: 'blue', expired: 'red' }[status] || 'gray')
}

function goBack() {
  uni.navigateBack({
    fail: () => uni.navigateTo({ url: '/pages/points/index' }),
  })
}

function goPointsMall() {
  uni.navigateTo({ url: '/pages/points/index' })
}

onMounted(() => {
  if (!checkLogin()) return
  loadRecords(true)
})

/** 从兑换页返回时刷新兑换记录（首屏仍由 onMounted 加载） */
onShow(() => {
  if (isFirstShow.value) {
    isFirstShow.value = false
    return
  }
  if (!checkLogin()) return
  loadRecords(true)
})

onPullDownRefresh(() => {
  loadRecords(true)
})

onReachBottom(() => {
  if (loadStatus.value === 'loadmore') loadRecords(false)
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.records-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;
  padding-bottom: calc(40rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
}

.nav-row {
  display: flex;
  align-items: center;
  width: 100%;
  height: 100%;
  position: relative;
}

.nav-back {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: opacity 0.2s;

  &:active {
    opacity: 0.75;
  }
}

.nav-title {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  font-size: 34rpx;
  font-weight: 700;
  color: $sqx-text-body;
  white-space: nowrap;
}

/* block: tabs · pass-2 对齐 order/index u-tabs 指示条 + message/index 顶区 */
.block-tabs {
  background: $sqx-bg-card;
  padding: 0 $sqx-gap-page;
  border-bottom: 1rpx solid $sqx-border;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}

.page-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx $sqx-gap-page;
  gap: 16rpx;
  box-sizing: border-box;
}

.page-loading__text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.block-empty {
  min-height: 60vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 80rpx $sqx-gap-page;
}

/* block: record-list · pass-2 对齐 order/index order-card-list 间距 + points/index 积分行 Token */
.block-record-list {
  display: flex;
  flex-direction: column;
  gap: $sqx-gap-section;
  padding: $sqx-gap-section $sqx-gap-page;
  box-sizing: border-box;
}

.record-card {
  width: 100%;
  transition: opacity 0.2s;

  &:active {
    opacity: 0.96;
  }
}

.record-card__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16rpx;
  padding-bottom: 16rpx;
  margin-bottom: 16rpx;
  border-bottom: 1rpx solid $sqx-border;
}

.record-card__time {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.4;
}

.record-card__body {
  display: flex;
  gap: 16rpx;
  align-items: flex-start;
}

.record-card__img {
  width: 120rpx;
  height: 120rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
  overflow: hidden;
  background: $sqx-bg-page;
}

.record-card__info {
  flex: 1;
  min-width: 0;
  min-height: 120rpx;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.record-card__name {
  font-size: 32rpx;
  font-weight: 600;
  color: $sqx-text-primary;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 10rpx;
}

.record-card__points-row {
  display: flex;
  align-items: center;
  gap: 6rpx;
  margin: 10rpx 0 8rpx;
}

.points-icon-wrap {
  width: 28rpx;
  height: 28rpx;
  border-radius: $sqx-radius-round;
  background: $sqx-orange-light;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.record-card__points {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-orange;
  line-height: 1.2;
}

.record-card__points-unit {
  font-size: 26rpx;
  color: $sqx-orange;
  line-height: 1.2;
}

/* 核销码 · pass-2 对齐 exchange pickup-tip brand-light 提示区 */
.record-card__code-wrap {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-top: 4rpx;
  padding: 12rpx 16rpx;
  background: $sqx-brand-light;
  border-radius: $sqx-radius-md;
}

.record-card__code-label {
  flex-shrink: 0;
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.4;
}

.record-card__code {
  flex: 1;
  min-width: 0;
  font-size: 26rpx;
  font-weight: 700;
  color: $sqx-brand;
  line-height: 1.4;
  letter-spacing: 2rpx;
  overflow-wrap: anywhere;
}

.loadmore-wrap {
  padding: 8rpx 0 0;
}
</style>

<template>
  <view class="wallet-page">
    <sqx-nav-bar title="钱包余额" />

    <view class="hero-card">
      <text class="hero-card__label">钱包余额</text>
      <view class="hero-card__amount-row">
        <text class="hero-card__currency">¥</text>
        <text class="hero-card__amount">{{ balanceText }}</text>
      </view>
      <view class="hero-card__actions">
        <view class="hero-btn hero-btn--solid" @click="goRecharge">充值</view>
        <view class="hero-btn hero-btn--ghost" @click="goWithdraw">提现</view>
      </view>
      <text class="hero-card__tip">零钱可用于支付订单/食堂订餐，未消费余额可申请提现</text>
    </view>

    <view class="block-tabs">
      <u-tabs
        :list="tabs"
        :current="curTab"
        v-bind="tabProps"
        :inactiveStyle="tabInactiveStyle"
        lineHeight="4"
        lineWidth="48"
        :scrollable="false"
        @change="onTabChange"
      />
    </view>

    <view v-if="loading && !list.length" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载中...</text>
    </view>

    <view v-else-if="!list.length" class="block-empty">
      <sqx-empty use-uicon icon="rmb-circle" text="暂无账单记录" />
    </view>

    <view v-else class="tx-list">
      <view v-for="item in list" :key="item.id" class="tx-item">
        <view class="tx-item__icon" :class="item.direction === 1 ? 'is-in' : 'is-out'">
          <u-icon :name="item.direction === 1 ? 'plus-circle-fill' : 'minus-circle-fill'" size="22" :color="item.direction === 1 ? '#1DB954' : '#FF6B00'" />
        </view>
        <view class="tx-item__main">
          <text class="tx-item__title">{{ item.title || typeLabel(item.transactionType) }}</text>
          <text class="tx-item__sub">{{ itemSub(item) }}</text>
        </view>
        <text
          class="tx-item__amount"
          :class="item.direction === 1 ? 'is-plus' : 'is-minus'"
        >{{ formatSigned(item) }}</text>
      </view>
      <view class="loadmore-wrap">
        <u-loadmore :status="loadStatus" />
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiWalletBalance, apiWalletTransactions } from '@/api/index.js'
import { formatPrice, checkLogin } from '@/utils/index.js'
import { showApiError } from '@/common/mock.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import { UVIEW_TAB_PROPS } from '@/styles/shell-tokens.js'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'

const tabProps = UVIEW_TAB_PROPS
const tabInactiveStyle = 'color:var(--sqx-text-secondary);font-size:28rpx'
const tabs = [{ name: '支付明细' }, { name: '提现记录' }]

const balance = ref(0)
const curTab = ref(0)
const list = ref([])
const page = ref(1)
const loading = ref(false)
const loadStatus = ref('loadmore')

const balanceText = computed(() => formatPrice(balance.value))

function typeLabel(t) {
  return ({ 1: '在线充值', 2: '订单支付', 3: '订单退款', 4: '零钱提现', 5: '系统调整' })[t] || '零钱变动'
}

function itemSub(item) {
  const bits = []
  if (item.extraData) bits.push(String(item.extraData))
  if (item.description) bits.push(item.description)
  if (item.createTime) bits.push(item.createTime)
  return bits.filter(Boolean).slice(0, 2).join(' · ') || '--'
}

function formatSigned(item) {
  const n = Number(item.amount) || 0
  const sign = item.direction === 1 ? '+' : '-'
  return `${sign}${formatPrice(n)}`
}

async function loadBalance() {
  try {
    const res = await apiWalletBalance()
    if (res?.code === 0) {
      balance.value = Number(res.data?.amount) || 0
    }
  } catch (e) {
    /* ignore */
  }
}

async function loadList(reset = false) {
  if (loading.value) return
  if (!reset && loadStatus.value !== 'loadmore') return
  if (reset) {
    page.value = 1
    list.value = []
    loadStatus.value = 'loadmore'
  }
  loading.value = true
  try {
    await withListLoading(async () => {
      const body = { page: page.value, limit: PAGE_LIMIT }
      if (curTab.value === 1) body.transactionType = 4
      const res = await apiWalletTransactions(body)
      if (res?.code !== 0) {
        showApiError(res?.msg || '加载失败')
        return
      }
      const rows = res.data?.records || res.data?.list || []
      list.value = reset ? rows : list.value.concat(rows)
      if (rows.length < PAGE_LIMIT) loadStatus.value = 'nomore'
      else {
        loadStatus.value = 'loadmore'
        page.value += 1
      }
    })
  } catch (e) {
    showApiError('加载失败')
  } finally {
    loading.value = false
  }
}

function onTabChange(e) {
  curTab.value = typeof e === 'number' ? e : e?.index ?? 0
  loadList(true)
}

function goRecharge() {
  uni.navigateTo({ url: '/pages/wallet/recharge' })
}

function goWithdraw() {
  uni.navigateTo({ url: '/pages/wallet/withdraw' })
}

onShow(() => {
  if (!checkLogin()) return
  loadBalance()
  loadList(true)
})

onPullDownRefresh(async () => {
  await Promise.all([loadBalance(), loadList(true)])
})

onReachBottom(() => loadList(false))
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.wallet-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  padding: 24rpx 24rpx 48rpx;
  box-sizing: border-box;
}

.hero-card {
  background: $sqx-brand-gradient;
  border-radius: 28rpx;
  padding: 40rpx 36rpx 32rpx;
  box-shadow: 0 16rpx 40rpx rgba(29, 185, 84, 0.28);
  color: #fff;
}

.hero-card__label {
  font-size: 26rpx;
  opacity: 0.88;
}

.hero-card__amount-row {
  display: flex;
  align-items: baseline;
  margin-top: 12rpx;
  gap: 6rpx;
}

.hero-card__currency {
  font-size: 36rpx;
  font-weight: 600;
}

.hero-card__amount {
  font-size: 64rpx;
  font-weight: 700;
  letter-spacing: 1rpx;
  line-height: 1.1;
}

.hero-card__actions {
  display: flex;
  gap: 20rpx;
  margin-top: 36rpx;
}

.hero-btn {
  flex: 1;
  height: 76rpx;
  border-radius: 999rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30rpx;
  font-weight: 600;

  &--solid {
    background: #fff;
    color: $sqx-brand-dark;
  }

  &--ghost {
    background: rgba(255, 255, 255, 0.18);
    color: #fff;
    border: 2rpx solid rgba(255, 255, 255, 0.55);
  }

  &:active {
    opacity: 0.88;
  }
}

.hero-card__tip {
  display: block;
  margin-top: 24rpx;
  font-size: 22rpx;
  line-height: 1.5;
  opacity: 0.78;
}

.block-tabs {
  margin-top: 28rpx;
  background: #fff;
  border-radius: 20rpx 20rpx 0 0;
  overflow: hidden;
}

.page-loading,
.block-empty {
  padding: 80rpx 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
}

.page-loading__text {
  color: $sqx-text-secondary;
  font-size: 26rpx;
}

.tx-list {
  background: #fff;
  border-radius: 0 0 20rpx 20rpx;
  padding: 8rpx 24rpx 24rpx;
}

.tx-item {
  display: flex;
  align-items: flex-start;
  gap: 20rpx;
  padding: 28rpx 0;
  border-bottom: 1rpx solid $sqx-border;

  &:last-child {
    border-bottom: none;
  }
}

.tx-item__icon {
  width: 72rpx;
  height: 72rpx;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;

  &.is-in {
    background: $sqx-brand-light;
  }

  &.is-out {
    background: $sqx-orange-light;
  }
}

.tx-item__main {
  flex: 1;
  min-width: 0;
}

.tx-item__title {
  display: block;
  font-size: 30rpx;
  font-weight: 600;
  color: $sqx-text-primary;
}

.tx-item__sub {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: $sqx-text-secondary;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.tx-item__amount {
  flex-shrink: 0;
  font-size: 32rpx;
  font-weight: 700;
  margin-top: 4rpx;

  &.is-plus {
    color: $sqx-brand;
  }

  &.is-minus {
    color: $sqx-text-body;
  }
}

.loadmore-wrap {
  padding: 16rpx 0 8rpx;
}
</style>

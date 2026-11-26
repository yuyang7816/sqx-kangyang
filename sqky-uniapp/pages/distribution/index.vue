<template>
  <view class="distribution-page">
  <sqx-nav-bar title="分销中心" />

    <scroll-view
      scroll-y
      class="distribution-scroll"
      refresher-enabled
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <view v-if="loading" class="page-loading">
        <u-loading-icon size="48" color="var(--sqx-brand)" />
        <text class="page-loading__text">加载中...</text>
      </view>

      <template v-else>
        <!-- block: income-card · gradient-card -->
        <view class="block-income-card">
          <view class="income-card">
            <text class="income-card__label">可提现金额（元）</text>
            <text class="income-card__amount">{{ formatPrice(availableAmount) }}</text>
            <view class="income-card__btn" @click="goWithdraw">立即提现</view>
            <view class="income-stats">
              <view class="income-stat">
                <text class="income-stat__num">¥{{ formatPrice(totalCommission) }}</text>
                <text class="income-stat__label">累计总佣金</text>
              </view>
              <view class="income-stat-divider" />
              <view class="income-stat">
                <text class="income-stat__num">¥{{ formatPrice(pendingAmount) }}</text>
                <text class="income-stat__label">待结算</text>
              </view>
              <view class="income-stat-divider" />
              <view class="income-stat">
                <text class="income-stat__num">{{ inviteCount }}</text>
                <text class="income-stat__label">推广人数</text>
              </view>
            </view>
          </view>
        </view>

        <!-- block: order-summary · 推广订单摘要最近 2 条 -->
        <sqx-card padding="lg" :radius="20" margin="0 24rpx 20rpx" class="block-order-summary">
          <sqx-section-header title="推广订单" more-text="全部订单" @more="goOrders" />
          <view v-if="recentOrders.length" class="order-summary">
            <view
              v-for="order in recentOrders"
              :key="order.id"
              class="order-summary__item"
              @click="goOrders"
            >
              <view class="order-summary__img">
                <sqx-image :src="order.image || DEFAULT_PLACEHOLDER" mode="aspectFill" />
              </view>
              <view class="order-summary__info">
                <text class="order-summary__name">{{ order.productName }}</text>
                <text class="order-summary__meta">{{ order.createdAt }} · {{ statusLabel(order.status) }}</text>
              </view>
              <text class="order-summary__commission">+¥{{ formatPrice(order.commission) }}</text>
            </view>
          </view>
          <view v-else class="order-summary__empty">暂无推广订单</view>
        </sqx-card>

        <!-- block: menu-grid · grid-menu -->
        <sqx-card padding="lg" :radius="20" margin="0 24rpx 20rpx" class="block-menu-grid">
          <view class="menu-grid">
            <view
              v-for="item in menuItems"
              :key="item.key"
              class="menu-item"
              @click="item.action"
            >
              <view class="menu-item__icon" :style="{ background: item.bg }">
                <sqx-uicon :name="item.icon" :color="item.color" size="40" />
              </view>
              <text class="menu-item__label">{{ item.label }}</text>
            </view>
          </view>
        </sqx-card>

        <!-- block: rules · text-block -->
        <sqx-card padding="lg" :radius="20" margin="0 24rpx 20rpx" class="block-rules">
          <view class="rules-header">
            <u-icon name="info-circle" color="var(--sqx-brand)" size="32" />
            <text class="rules-header__title">分销规则说明</text>
          </view>
          <view v-if="ruleList.length" class="rules-list">
            <view v-for="(rule, idx) in ruleList" :key="idx" class="rules-item">
              <text class="rules-item__index">{{ idx + 1 }}</text>
              <text class="rules-item__text">{{ rule }}</text>
            </view>
          </view>
          <view v-else class="rules-empty">暂无规则说明</view>
        </sqx-card>
      </template>

      <view class="bottom-spacer" />
    </scroll-view>
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { apiDistributionInfo, apiDistributionOrders } from '@/api/index.js'
import { formatPrice, checkLogin } from '@/utils/index.js'
import { showApiError } from '@/common/mock.js'
import SqxUicon from '@/components/sqx-uicon/sqx-uicon.vue'

const info = ref(null)
const recentOrders = ref([])
const ruleList = ref([])
const loading = ref(true)
const refreshing = ref(false)
const pageReady = ref(false)

const totalCommission = computed(() => Number(info.value?.totalCommission) || 0)
const availableAmount = computed(() => Number(info.value?.withdrawable) || 0)
const pendingAmount = computed(() => {
  const pending = totalCommission.value - availableAmount.value
  return pending > 0 ? pending : 0
})
const inviteCount = computed(() => info.value?.inviteCount || 0)

/** 宫格图标色对齐 shell-tokens（brand/orange/purple） */
const menuItems = [
  {
    key: 'invite',
    label: '邀请好友',
    icon: 'share',
    bg: '#E8F9EF',
    color: '#1DB954',
    action: () => goQrCode(),
  },
  {
    key: 'team',
    label: '我的团队',
    icon: 'man-add',
    bg: '#FFF3E8',
    color: '#FF6B00',
    action: () => goTeam(),
  },
  {
    key: 'earnings',
    label: '我的收益',
    icon: 'rmb-circle',
    bg: '#F3EFFE',
    color: '#7C3AED',
    action: () => goEarnings(),
  },
  {
    key: 'orders',
    label: '推广订单',
    icon: 'order',
    bg: '#E8F9EF',
    color: '#1DB954',
    action: () => goOrders(),
  },
  {
    key: 'withdraw',
    label: '提现',
    icon: 'red-packet',
    bg: '#FFF3E8',
    color: '#FF6B00',
    action: () => goWithdraw(),
  },
]

/** 从分销 info 响应映射规则文案（兼容 rules / benefits 字段） */
function normalizeRules(data) {
  if (!data) return []
  if (Array.isArray(data.rules) && data.rules.length) {
    return data.rules.map((item) => String(item).trim()).filter(Boolean)
  }
  if (Array.isArray(data.benefits) && data.benefits.length) {
    return data.benefits
      .map((item) => (typeof item === 'string' ? item : item.title || item.name || item.desc || ''))
      .map((item) => String(item).trim())
      .filter(Boolean)
  }
  return []
}

async function loadInfo(showPageLoading = false) {
  if (showPageLoading) loading.value = true
  try {
    const [infoRes, orderRes] = await Promise.all([
      apiDistributionInfo(),
      apiDistributionOrders(1),
    ])
    if (infoRes?.code === 0) {
      info.value = infoRes.data
      ruleList.value = normalizeRules(infoRes.data)
    } else {
      showApiError(infoRes?.msg || '分销信息加载失败')
    }
    if (orderRes?.code === 0) {
      recentOrders.value = (orderRes.data?.list || []).slice(0, 2)
    }
  } catch (e) {
    showApiError('分销信息加载失败')
  } finally {
    if (showPageLoading) loading.value = false
  }
}

/** onShow 刷新：提现/推广码返回后佣金与规则同步最新 */
onShow(async () => {
  if (!checkLogin()) return
  await loadInfo(!pageReady.value)
  pageReady.value = true
})

async function onRefresh() {
  refreshing.value = true
  await loadInfo()
  refreshing.value = false
}

const goWithdraw = () => uni.navigateTo({ url: '/pages/distribution/withdraw' })
const goOrders = () => uni.navigateTo({ url: '/pages/distribution/orders' })
const goQrCode = () => uni.navigateTo({ url: '/pages/distribution/qrcode' })
const goTeam = () => uni.navigateTo({ url: '/pages/distribution/team' })
const goEarnings = () => uni.navigateTo({ url: '/pages/distribution/earnings' })
const statusLabel = (s) => ({ settled: '已结算', pending: '待结算', expired: '已失效' }[s] || s)
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.distribution-page {
  min-height: 100vh;
  background: $sqx-bg-page;
}

.distribution-scroll {
  height: 100vh;
  box-sizing: border-box;
}

.page-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 0;
  gap: 16rpx;
}

.page-loading__text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

/* block: income-card · 对齐 points/index banner + my/index 品牌绿渐变 */
.block-income-card {
  padding: $sqx-gap-page $sqx-gap-page 0;
}

.income-card {
  background: $sqx-brand-gradient;
  border-radius: $sqx-radius-xl;
  padding: 40rpx 32rpx 36rpx;
  box-shadow: $sqx-shadow-float;
}

.income-card__label {
  display: block;
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 12rpx;
}

.income-card__amount {
  display: block;
  font-size: 72rpx;
  font-weight: 700;
  color: #fff;
  line-height: 1.1;
  margin-bottom: 24rpx;
}

.income-card__btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  color: $sqx-brand;
  padding: 16rpx 40rpx;
  border-radius: $sqx-radius-pill;
  font-size: 28rpx;
  font-weight: 600;
  margin-bottom: 36rpx;
  transition: opacity 0.2s;

  &:active {
    opacity: 0.88;
  }
}

.income-stats {
  display: flex;
  align-items: center;
  padding-top: $sqx-gap-section;
  border-top: 1rpx solid rgba(255, 255, 255, 0.25);
}

.income-stat {
  flex: 1;
  text-align: center;
}

.income-stat__num {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  color: #fff;
  margin-bottom: 8rpx;
}

.income-stat__label {
  display: block;
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.7);
}

.income-stat-divider {
  width: 1rpx;
  height: 56rpx;
  background: rgba(255, 255, 255, 0.3);
  flex-shrink: 0;
}

/* block: menu-grid · 对齐 my/index benefits-card 圆形容器 */
.menu-grid {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-start;
  align-items: flex-start;
  row-gap: 28rpx;
}

.menu-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 33.33%;
  transition: opacity 0.2s;

  &:active {
    opacity: 0.75;
  }
}

.menu-item__icon {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12rpx;
}

.menu-item__label {
  font-size: 28rpx;
  color: $sqx-text-body;
  font-weight: 500;
  text-align: center;
  line-height: 1.3;
}

/* block: order-summary · 对齐 distribution/orders 卡片 */
.block-order-summary {
  :deep(.sqx-section-header) {
    padding: 0 0 $sqx-gap-section;
  }

  :deep(.sqx-section-header__title) {
    font-size: 30rpx;
  }
}

.order-summary {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.order-summary__item {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 12rpx 0;
  border-bottom: 1rpx solid $sqx-border;

  &:last-child {
    border-bottom: none;
    padding-bottom: 0;
  }

  &:active {
    opacity: 0.85;
  }
}

.order-summary__img {
  width: 88rpx;
  height: 88rpx;
  border-radius: $sqx-radius-md;
  flex-shrink: 0;
  overflow: hidden;
  background: $sqx-bg-page;
}

.order-summary__info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.order-summary__name {
  font-size: 26rpx;
  font-weight: 600;
  color: $sqx-text-primary;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.order-summary__meta {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.order-summary__commission {
  flex-shrink: 0;
  font-size: 26rpx;
  font-weight: 700;
  color: $sqx-orange;
}

.order-summary__empty {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  text-align: center;
  padding: 24rpx 0 8rpx;
}

/* block: rules · 对齐 my/index func-list 卡片 typography */
.rules-header {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: $sqx-gap-section;
}

.rules-header__title {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
}

.rules-list {
  display: flex;
  flex-direction: column;
  gap: $sqx-gap-section;
}

.rules-item {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
}

.rules-item__index {
  flex-shrink: 0;
  width: 36rpx;
  height: 36rpx;
  line-height: 36rpx;
  text-align: center;
  background: $sqx-brand-light;
  color: $sqx-brand;
  font-size: 26rpx;
  font-weight: 700;
  border-radius: $sqx-radius-round;
}

.rules-item__text {
  flex: 1;
  font-size: 26rpx;
  color: $sqx-text-body;
  line-height: 1.6;
}

.rules-empty {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  text-align: center;
  padding: 8rpx 0 16rpx;
}

.bottom-spacer {
  height: $sqx-gap-page;
}
</style>

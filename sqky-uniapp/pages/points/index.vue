<template>
  <view class="points-page">
    <!-- block: points-header · custom-nav-green -->
    <view class="block-points-header">
      <sqx-safe-top bg="transparent" :fixed="false" :placeholder="true" :capsule-padding="true">
        <view class="nav-row">
          <view class="nav-back" @click="goBack">
            <u-icon name="arrow-left" color="#fff" size="20" />
          </view>
          <text class="nav-title">积分商城</text>
          <!-- block: nav-links · text-links -->
          <text class="nav-action" @click="goRecords">兑换记录</text>
        </view>
      </sqx-safe-top>
      <view class="points-header__body">
        <text class="points-header__label">当前可用积分</text>
        <text class="points-header__num" @click="goLedger">{{ totalPoints }}</text>
        <text class="points-header__hint" @click="goLedger">查看积分明细 ›</text>
      </view>
    </view>

    <!-- block: product-grid · points-product-grid -->
    <view class="product-body">
      <view v-if="loading && products.length === 0" class="page-loading">
        <u-loading-icon size="48" color="var(--sqx-brand)" />
        <text class="page-loading__text">加载中...</text>
      </view>

      <view v-else-if="products.length === 0" class="block-empty">
        <sqx-empty text="暂无商品" icon="🎁" />
      </view>

      <view v-else class="product-grid">
        <sqx-card
          v-for="product in products"
          :key="product.id"
          padding="sm"
          :radius="20"
          class="product-card"
          @click="goExchange(product)"
        >
          <view class="product-img-wrap">
            <sqx-image
              class="product-img"
              :src="product.image || DEFAULT_PLACEHOLDER"
              mode="aspectFill"
            />
          </view>
          <view class="product-info">
            <text class="product-name">{{ product.name }}</text>
            <view class="product-price-row">
              <view class="points-icon-wrap">
                <u-icon name="star-fill" color="var(--sqx-orange)" size="14" />
              </view>
              <text class="product-points">{{ product.pointsPrice }}</text>
              <text class="points-unit">积分</text>
            </view>
            <text v-if="product.stock != null" class="product-stock">库存{{ product.stock }}</text>
          </view>
        </sqx-card>
      </view>

      <view v-if="loading && products.length > 0" class="loading-tip">
        <u-loading-icon size="36" color="var(--sqx-brand)" />
      </view>
      <view v-if="noMore && products.length > 0" class="no-more">已全部加载</view>

      <view class="bottom-spacer" />
    </view>
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { ref, onMounted } from 'vue'
import { onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiMemberInfo, apiPointsProducts } from '@/api/index.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import { checkLogin } from '@/utils/index.js'
import { showApiError } from '@/common/mock.js'

const totalPoints = ref(0)
const products = ref([])
const page = ref(1)
const loading = ref(false)
const noMore = ref(false)
const isFirstShow = ref(true)

function mapProductItem(item) {
  return {
    id: item.id,
    name: item.name || '',
    image: item.image || item.cover || '',
    pointsPrice: item.pointsPrice ?? item.points ?? item.pointsCost ?? 0,
    stock: item.stock,
  }
}

async function loadMemberPoints() {
  try {
    const res = await apiMemberInfo()
    if (res && res.data) {
      totalPoints.value = res.data.memberInfo?.points ?? res.data.points ?? 0
    }
  } catch (e) {}
}

async function loadProducts(isRefresh = false) {
  if (loading.value) return
  if (!isRefresh && noMore.value) return
  if (isRefresh) {
    page.value = 1
    noMore.value = false
    products.value = []
  }
  loading.value = true
  try {
    await withListLoading(async () => {
      const res = await apiPointsProducts(page.value, '', PAGE_LIMIT)
      const list = (res && res.code === 0 && res.data?.list)
        ? res.data.list.map(mapProductItem)
        : []
      if (isRefresh) {
        products.value = list
      } else {
        products.value.push(...list)
      }
      if (list.length < PAGE_LIMIT) noMore.value = true
      else page.value++
      if (res && res.code !== 0) showApiError(res.msg || '商品加载失败')
    })
  } catch (e) {
    showApiError('商品加载失败')
  } finally {
    loading.value = false
  }
}

onReachBottom(() => {
  if (!noMore.value) loadProducts(false)
})

async function onRefresh() {
  await Promise.all([loadMemberPoints(), loadProducts(true)])
}

function goExchange(product) {
  uni.navigateTo({ url: `/pages/points/exchange?id=${product.id}` })
}

function goRecords() {
  uni.navigateTo({ url: '/pages/points/records' })
}

function goLedger() {
  uni.navigateTo({ url: '/pages/points/ledger' })
}

function goBack() {
  uni.navigateBack({
    fail: () => uni.switchTab({ url: '/pages/my/index' }),
  })
}

onMounted(async () => {
  if (!checkLogin()) return
  await loadMemberPoints()
  loadProducts(true)
})

/** 从兑换页返回时刷新积分余额（首屏仍由 onMounted 加载） */
onShow(async () => {
  if (isFirstShow.value) {
    isFirstShow.value = false
    return
  }
  if (!checkLogin()) return
  await loadMemberPoints()
})

onPullDownRefresh(async () => {
  await onRefresh()
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.points-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;
}

/* block: points-header · custom-nav-green · 对齐 distribution income-card Token */
.block-points-header {
  background: $sqx-brand-gradient;
  padding-bottom: calc(#{$sqx-gap-section} + 12rpx);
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
  color: #fff;
  white-space: nowrap;
}

.nav-action {
  position: absolute;
  right: 0;
  font-size: 26rpx;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.92);
  padding: 8rpx 0;
  transition: opacity 0.2s;

  &:active {
    opacity: 0.75;
  }
}

.points-header__body {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 8rpx $sqx-gap-page 0;
}

.points-header__label {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 12rpx;
}

.points-header__num {
  font-size: 72rpx;
  font-weight: 700;
  color: #fff;
  line-height: 1.1;
  margin-bottom: 12rpx;
}

.points-header__hint {
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.7);
}

.product-body {
  margin-top: -12rpx;
  border-radius: $sqx-radius-xl $sqx-radius-xl 0 0;
  background: $sqx-bg-page;
  box-sizing: border-box;
}

/* block: product-grid · points-product-grid */
.product-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: $sqx-gap-section;
  padding: $sqx-gap-section $sqx-gap-page 0;
  box-sizing: border-box;
}

.product-card {
  position: relative;
  min-width: 0;
  overflow: hidden;
  box-sizing: border-box;
  transition: opacity 0.2s;

  &:active {
    opacity: 0.92;
  }
}

.product-img-wrap {
  border-radius: $sqx-radius-md;
  overflow: hidden;
  height: 280rpx;
  background: $sqx-bg-page;
}

.product-img {
  width: 100%;
  height: 100%;
  display: block;
}

.product-info {
  padding: 16rpx 0 0;
  min-width: 0;
  min-height: 120rpx;
  box-sizing: border-box;
}

.product-name {
  font-size: 32rpx;
  font-weight: 600;
  color: $sqx-text-primary;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
  min-height: 72rpx;
}

.product-price-row {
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

.product-points {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-orange;
  line-height: 1.2;
}

.points-unit {
  font-size: 26rpx;
  color: $sqx-orange;
  line-height: 1.2;
}

.product-stock {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.page-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
  padding: 120rpx $sqx-gap-page;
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

.loading-tip {
  display: flex;
  justify-content: center;
  padding: 24rpx 0;
}

.no-more {
  text-align: center;
  font-size: 28rpx;
  color: $sqx-text-placeholder;
  padding: 24rpx $sqx-gap-page 8rpx;
}

.bottom-spacer {
  height: calc(40rpx + constant(safe-area-inset-bottom));
  height: calc(40rpx + env(safe-area-inset-bottom));
}
</style>

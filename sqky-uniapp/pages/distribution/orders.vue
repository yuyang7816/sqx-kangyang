<template>
  <view class="distribution-orders-page">
  <sqx-nav-bar title="推广订单" />

    <!-- block: tabs · u-tabs 全部/已结算/待结算 -->
    <view class="block-tabs">
      <u-tabs
        :list="tabs"
        :current="curTab"
        v-bind="tabProps"
        :inactiveStyle="tabInactiveStyle"
        :scrollable="false"
        @change="onTabChange"
      />
    </view>

    <view v-if="loading && list.length === 0" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载中...</text>
    </view>

    <!-- block: empty · empty-state -->
    <view v-else-if="list.length === 0" class="block-empty">
      <sqx-empty use-uicon icon="order" text="暂无推广订单" />
    </view>

    <!-- block: order-list · order-card-list -->
    <view v-else class="block-order-list">
      <sqx-card
        v-for="order in list"
        :key="order.id"
        padding="md"
        :radius="20"
        class="order-card"
      >
        <view class="order-card__header">
          <text class="order-card__no">订单号：{{ order.orderId }}</text>
          <sqx-tag
            :text="statusLabel(order.status)"
            :type="statusTagType(order.status)"
            size="md"
          />
        </view>
        <view class="order-card__body">
          <view class="order-card__img">
            <sqx-image :src="order.image || DEFAULT_PLACEHOLDER" mode="aspectFill" />
          </view>
          <view class="order-card__info">
            <text class="order-card__name">{{ order.productName }}</text>
            <text class="order-card__time">{{ order.createdAt }}</text>
          </view>
        </view>
        <view class="order-card__footer">
          <text class="order-card__amount">订单金额 ¥{{ formatPrice(order.amount) }}</text>
          <text class="order-card__commission">佣金 ¥{{ formatPrice(order.commission) }}</text>
        </view>
      </sqx-card>

      <view class="loadmore-wrap">
        <u-loadmore :status="loadStatus" />
      </view>
    </view>

    <view class="bottom-spacer" />
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { ref } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiDistributionOrders } from '@/api/index.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import { formatPrice, checkLogin } from '@/utils/index.js'
import { showApiError } from '@/common/mock.js'
import { UVIEW_TAB_PROPS } from '@/styles/shell-tokens.js'
import SqxCard from '@/components/sqx-card/sqx-card.vue'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'
import SqxTag from '@/components/sqx-tag/sqx-tag.vue'

/** layoutSpec: 全部/已结算/待结算 · 对齐 shell UVIEW_TAB_PROPS */
const tabProps = UVIEW_TAB_PROPS
const tabInactiveStyle = 'color:var(--sqx-text-secondary);font-size:28rpx'
const tabs = [{ name: '全部' }, { name: '已结算' }, { name: '待结算' }]

const curTab = ref(0)
const list = ref([])
const page = ref(1)
const loading = ref(false)
const loadStatus = ref('loadmore')

const loadData = async (reset = false) => {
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
      const res = await apiDistributionOrders(page.value, PAGE_LIMIT)
      if (res.code === 0) {
        let items = res.data?.list || []
        if (curTab.value === 1) items = items.filter(i => i.status === 'settled')
        if (curTab.value === 2) items = items.filter(i => i.status === 'pending')
        list.value = reset ? items : [...list.value, ...items]
        if (items.length < PAGE_LIMIT) loadStatus.value = 'nomore'
        else {
          loadStatus.value = 'loadmore'
          page.value++
        }
      } else {
        showApiError(res.msg || '推广订单加载失败')
      }
    })
  } catch (e) {
    showApiError('推广订单加载失败')
  } finally {
    loading.value = false
  }
}

onLoad(() => {
  if (!checkLogin()) return
  loadData(true)
})

onPullDownRefresh(() => loadData(true))
onReachBottom(() => {
  if (loadStatus.value === 'loadmore') loadData()
})

const onTabChange = (e) => {
  curTab.value = typeof e === 'object' ? e.index : e
  loadData(true)
}

const statusLabel = (s) => ({ settled: '已结算', pending: '待结算', expired: '已失效' }[s] || s)
const statusTagType = (s) => ({ settled: 'green', pending: 'gray', expired: 'red' }[s] || 'gray')
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.distribution-orders-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;
}

/* block: tabs · 对齐 order/index top-region + canteen block-meal-type */
.block-tabs {
  position: sticky;
  top: 0;
  z-index: 10;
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
  padding: 120rpx 0;
  gap: 16rpx;
}

.page-loading__text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

/* block: empty · 对齐 activity/mylist load-tip 垂直居中 */
.block-empty {
  min-height: 60vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 80rpx $sqx-gap-page;
}

/* block: order-list · 对齐 order/index 卡片间距与 typography */
.block-order-list {
  display: flex;
  flex-direction: column;
  gap: $sqx-gap-section;
  padding: $sqx-gap-section $sqx-gap-page;
  padding-bottom: calc(40rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
}

.order-card {
  width: 100%;
}

.order-card__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 16rpx;
}

.order-card__no {
  flex: 1;
  min-width: 0;
  font-size: 26rpx;
  color: $sqx-text-secondary;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.4;
}

.order-card__body {
  display: flex;
  gap: 16rpx;
  margin-bottom: 16rpx;
}

.order-card__img {
  width: 120rpx;
  height: 120rpx;
  border-radius: $sqx-radius-md;
  flex-shrink: 0;
  overflow: hidden;
  background: $sqx-bg-page;
}

.order-card__info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.order-card__name {
  font-size: 26rpx;
  font-weight: 600;
  color: $sqx-text-primary;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.order-card__time {
  font-size: 26rpx;
  color: $sqx-text-placeholder;
  line-height: 1.4;
}

.order-card__footer {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: 8rpx 16rpx;
  padding: 12rpx 0 0;
  border-top: 1rpx solid $sqx-border;
}

.order-card__amount {
  font-size: 26rpx;
  color: $sqx-text-body;
}

.order-card__commission {
  margin-left: auto;
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-orange;
  line-height: 1.2;
}

.loadmore-wrap {
  padding: 8rpx 0 0;
}

.bottom-spacer {
  height: 40rpx;
}
</style>

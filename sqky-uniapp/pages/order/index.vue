<template>
  <view class="order-page">
  <sqx-nav-bar title="我的订单" />

    <!-- block: tabs · u-tabs 全部/待付款/待发货/待收货/售后 -->
    <view class="block-tabs">
      <u-tabs
        :list="tabs"
        :current="curTab"
        v-bind="tabProps"
        :inactiveStyle="tabInactiveStyle"
        lineHeight="4"
        lineWidth="40"
        :scrollable="true"
        @change="onTabChange"
      />
    </view>

    <view v-if="loading && !list.length" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载中...</text>
    </view>

    <!-- block: empty · empty-state -->
    <view v-else-if="!list.length" class="block-empty">
      <sqx-empty
        use-uicon
        icon="order"
        text="暂无订单"
        btn-text="去购物"
        @action="goMall"
      />
    </view>

    <!-- block: order-list · order-card-list -->
    <view v-else class="block-order-list">
      <sqx-card
        v-for="order in list"
        :key="order.orderId"
        padding="md"
        :radius="20"
        class="order-card"
        @click="goDetail(order.orderId)"
      >
          <view class="order-card__header">
            <view class="order-card__no-wrap" @click.stop="copyText(order.orderId)">
              <text class="order-card__no">订单号：{{ order.orderId }}</text>
              <u-icon name="file-text" size="28" color="var(--sqx-text-placeholder)" />
            </view>
            <sqx-tag
              :text="statusLabel(order.status)"
              :type="statusTagType(order.status)"
              size="md"
            />
          </view>

          <view class="order-card__items">
            <view
              v-for="item in order.items"
              :key="item.id || item.productId"
              class="order-card__item"
            >
              <view class="order-card__img">
                <sqx-image :src="item.image || DEFAULT_PLACEHOLDER" mode="aspectFill" />
              </view>
              <view class="order-card__info">
                <text class="order-card__name">{{ item.name }}</text>
                <text v-if="item.sku" class="order-card__sku">{{ item.sku }}</text>
                <view class="order-card__price-row">
                  <text class="order-card__price">¥{{ formatPrice(item.price) }}</text>
                  <text class="order-card__qty">x{{ item.quantity }}</text>
                </view>
              </view>
            </view>
          </view>

          <view class="order-card__total">
            <text class="order-card__total-label">
              共 {{ itemCount(order) }} 件商品，合计：
            </text>
            <text class="order-card__total-amount">¥{{ formatPrice(order.totalAmount) }}</text>
          </view>
          <view v-if="order.rewardPoints > 0 && (order.status === 3 || order.status === 4)" class="order-card__points">
            <text>{{ order.status === 4 ? '已获积分' : '确认收货可获' }} +{{ order.rewardPoints }}</text>
          </view>

          <!-- 操作按钮区 -->
          <view v-if="hasActions(order)" class="order-card__actions">
            <template v-if="order.status === 1">
              <view class="order-action order-action--ghost" @click.stop="cancelOrder(order)">
                取消订单
              </view>
              <view class="order-action order-action--primary" @click.stop="payOrder(order)">
                去支付
              </view>
            </template>
            <template v-if="order.status === 2 && order.orderType === 'canteen' && order.canCancel">
              <view class="order-action order-action--ghost" @click.stop="cancelOrder(order)">
                取消订单
              </view>
            </template>
            <template v-if="order.status === 3">
              <view class="order-action order-action--ghost" @click.stop="goLogistics(order.orderId)">
                查看物流
              </view>
              <view class="order-action order-action--primary" @click.stop="confirmReceive(order)">
                确认收货
              </view>
            </template>
            <template v-if="order.status === 4">
              <view class="order-action order-action--ghost" @click.stop="goAftersale(order.orderId)">
                申请售后
              </view>
              <view class="order-action order-action--primary" @click.stop="buyAgain(order)">
                再次购买
              </view>
            </template>
            <template v-if="order.status === 5">
              <view
                v-if="order.canCancel"
                class="order-action order-action--ghost"
                @click.stop="cancelOrder(order)"
              >
                取消订单
              </view>
              <view
                v-if="isServiceOrder(order) && !order.reviewed"
                class="order-action order-action--primary"
                @click.stop="goServiceReview(order.orderId)"
              >
                去评价
              </view>
              <view
                v-else-if="!isServiceOrder(order)"
                class="order-action order-action--primary"
                @click.stop="goVoucher(order.orderId)"
              >
                查看凭证
              </view>
            </template>
            <template v-if="order.status === 4 && isServiceOrder(order) && !order.reviewed">
              <view
                class="order-action order-action--primary"
                @click.stop="goServiceReview(order.orderId)"
              >
                去评价
              </view>
            </template>
          </view>
        </sqx-card>

      <view class="loadmore-wrap">
        <u-loadmore :status="loadStatus" />
      </view>
    </view>

    <view class="bottom-spacer" />

    <u-modal
      v-model:show="confirmModal.show"
      :title="confirmModal.title"
      :content="confirmModal.content"
      showCancelButton
      @confirm="confirmModal.action"
      @cancel="confirmModal.show = false"
    />
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { ref, reactive } from 'vue'
import { onLoad, onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiOrderList, apiConfirmReceive, apiCancelOrder } from '@/api/index.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import { formatPrice, showToast, copyText } from '@/utils/index.js'
import { mapOrderListItem, extractPageList } from '@/utils/mallOrder.js'
import { showApiError } from '@/common/mock.js'
import { UVIEW_TAB_PROPS } from '@/styles/shell-tokens.js'
import SqxCard from '@/components/sqx-card/sqx-card.vue'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'
import SqxTag from '@/components/sqx-tag/sqx-tag.vue'

const tabProps = UVIEW_TAB_PROPS
const tabInactiveStyle = 'color:var(--sqx-text-secondary);font-size:28rpx'

/** layoutSpec: 全部/待付款/待发货/待收货/售后 */
const tabs = [{ name: '全部' }, { name: '待付款' }, { name: '待发货' }, { name: '待收货' }, { name: '售后' }]
/** Tab 索引 → 订单 status；售后 Tab 展示已完成订单（可申请售后） */
const tabStatusMap = ['', 1, 2, 3, 4]

const statusMap = { 0: '已取消', 1: '待付款', 2: '待发货', 3: '待收货', 4: '已完成', 5: '待使用' }

const curTab = ref(0)
const list = ref([])
const page = ref(1)
const loading = ref(false)
const loadStatus = ref('loadmore')

const confirmModal = reactive({ show: false, title: '', content: '', action: null })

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
      const status = tabStatusMap[curTab.value] ?? ''
      const res = await apiOrderList(status, page.value, PAGE_LIMIT)
      if (res.code === 0) {
        const items = extractPageList(res.data).map(mapOrderListItem)
        list.value = reset ? items : [...list.value, ...items]
        if (items.length < PAGE_LIMIT) loadStatus.value = 'nomore'
        else {
          loadStatus.value = 'loadmore'
          page.value++
        }
      } else {
        showApiError(res.msg || '加载失败')
      }
    })
  } catch (e) {
    showApiError('订单加载失败')
  } finally {
    loading.value = false
  }
}

onLoad(({ status }) => {
  if (status != null && status !== '') {
    const idx = tabStatusMap.findIndex((s) => String(s) === String(status))
    if (idx >= 0) curTab.value = idx
  }
  loadData(true)
})

onShow(() => loadData(true))

onPullDownRefresh(() => loadData(true))
onReachBottom(() => {
  if (loadStatus.value === 'loadmore') loadData()
})

const onTabChange = (e) => {
  curTab.value = typeof e === 'object' ? e.index : e
  loadData(true)
}

const statusLabel = (s) => statusMap[s] || ''
const statusTagType = (s) =>
  ({ 1: 'orange', 2: 'blue', 3: 'green', 4: 'blue', 5: 'green', 0: 'red' }[s] || 'gray')

const hasActions = (order) => {
  const status = typeof order === 'object' ? order.status : order
  if ([1, 3, 4, 5].includes(status)) return true
  if (status === 2 && order?.orderType === 'canteen' && order?.canCancel) return true
  return false
}

const isServiceOrder = (order) =>
  order.orderType === 'service' || (order.orderId || '').startsWith('SV')

const goServiceReview = (id) =>
  uni.navigateTo({ url: `/pages/service/review?orderId=${id}` })

const itemCount = (order) =>
  (order.items || []).reduce((sum, i) => sum + (Number(i.quantity) || 0), 0) || 1

const goDetail = (id) => uni.navigateTo({ url: `/pages/order/detail?orderId=${id}` })
const goLogistics = (id) => uni.navigateTo({ url: `/pages/order/logistics?orderId=${id}` })
const goAftersale = (id) => uni.navigateTo({ url: `/pages/aftersale/index?orderId=${id}` })
const goVoucher = (id) => uni.navigateTo({ url: `/pages/order/voucher?orderId=${id}` })
const goMall = () => uni.switchTab({ url: '/pages/mall/index' })

const cancelOrder = (order) => {
  const isCanteenPaid = order.orderType === 'canteen' && (order.status === 5 || order.status === 2)
  confirmModal.title = '取消订单'
  confirmModal.content = isCanteenPaid
    ? '确定取消该食堂订单？取消后将退款（履约前可取消）。'
    : '确定要取消该订单吗？'
  confirmModal.action = async () => {
    confirmModal.show = false
    try {
      const res = await apiCancelOrder(order.orderId)
      if (res.code === 0) {
        showToast('已取消', 'success')
        loadData(true)
      } else {
        showToast(res.msg || '取消失败')
      }
    } catch (e) {
      showToast('取消失败')
    }
  }
  confirmModal.show = true
}

const payOrder = (order) => {
  uni.navigateTo({ url: `/pages/confirm-order/index?orderId=${order.orderId}&type=repay` })
}

const confirmReceive = (order) => {
  confirmModal.title = '确认收货'
  const pts = Number(order.rewardPoints) || 0
  confirmModal.content = pts > 0
    ? `确认您已收到商品？完成后可获得 ${pts} 积分`
    : '确认您已收到商品？'
  confirmModal.action = async () => {
    confirmModal.show = false
    const res = await apiConfirmReceive(order.orderId)
    if (res.code === 0) {
      showToast(pts > 0 ? `已确认收货，+${pts}积分` : '已确认收货', 'success')
      loadData(true)
    } else showToast(res.msg || '操作失败')
  }
  confirmModal.show = true
}

const buyAgain = (order) => {
  const item = order.items?.[0]
  if (item) uni.navigateTo({ url: `/pages/mall/product?id=${item.productId}` })
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.order-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;
}

/* block: tabs · pass-2 对齐 message/index u-tabs 指示条 + distribution/orders 顶区 */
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

.block-empty {
  min-height: 60vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 80rpx $sqx-gap-page;
}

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

  &:active {
    opacity: 0.96;
  }
}

.order-card__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 16rpx;
}

.order-card__no-wrap {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 8rpx;

  &:active {
    opacity: 0.72;
  }
}

.order-card__no {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.4;
}

/* block: order-list · pass-2 商品清单对齐 mall/cart + order/detail order-item */
.order-card__items {
  width: 100%;
}

.order-card__item {
  display: flex;
  gap: 16rpx;
  padding: 16rpx 0;
  border-bottom: 1rpx solid $sqx-border;

  &:first-of-type {
    padding-top: 0;
  }

  &:last-of-type {
    border-bottom: none;
    padding-bottom: 0;
  }
}

.order-card__img {
  width: 120rpx;
  height: 120rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
  overflow: hidden;
  background: $sqx-bg-page;
}

.order-card__info {
  flex: 1;
  min-width: 0;
  min-height: 120rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.order-card__name {
  font-size: 26rpx;
  font-weight: bold;
  color: $sqx-text-primary;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 8rpx;
}

.order-card__sku {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.4;
  margin-bottom: 12rpx;
}

.order-card__price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12rpx;
}

.order-card__price {
  font-size: 28rpx;
  font-weight: bold;
  color: $sqx-orange;
}

.order-card__qty {
  font-size: 28rpx;
  color: $sqx-text-secondary;
}

.order-card__total {
  display: flex;
  justify-content: flex-end;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 4rpx 8rpx;
  margin-top: 12rpx;
  padding-top: 20rpx;
  border-top: 2rpx solid $sqx-border;
}

.order-card__total-label {
  font-size: 26rpx;
  color: $sqx-text-body;
}

.order-card__total-amount {
  font-size: 34rpx;
  font-weight: bold;
  color: $sqx-orange;
  line-height: 1.2;
}

.order-card__points {
  margin-top: 8rpx;
  text-align: right;
  font-size: 24rpx;
  color: var(--sqx-brand, #1db954);
}

.order-card__actions {
  display: flex;
  justify-content: flex-end;
  flex-wrap: wrap;
  gap: 16rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid $sqx-border;
}

/* 操作按钮 · 对齐全局 md 规格 */
.order-action {
  min-width: $sqx-btn-min-md;
  height: $sqx-btn-h-md;
  padding: 0 $sqx-btn-px-md;
  border-radius: $sqx-radius-round;
  font-size: $sqx-btn-fs-md;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  transition: opacity 0.2s;
  white-space: nowrap;

  &--ghost {
    border: 2rpx solid $sqx-divider;
    color: $sqx-text-body;
    background: $sqx-bg-card;

    &:active {
      background: rgba(0, 0, 0, 0.03);
    }
  }

  &--primary {
    background: $sqx-brand;
    color: #fff;

    &:active {
      opacity: 0.9;
    }
  }
}

.loadmore-wrap {
  padding: 8rpx 0 0;
}

.bottom-spacer {
  height: 40rpx;
}
</style>

<template>
  <view class="page-container" :class="{ 'has-fixed-footer': hasActions }">
  <sqx-nav-bar title="订单详情" />

    <view v-if="loading" class="load-tip">
      <u-loading-icon text="加载'.." color="var(--sqx-brand)" />
    </view>

    <view v-else-if="loadError" class="load-tip">
      <sqx-empty use-uicon icon="warning" :text="loadError" btn-text="返回" @action="goBack" />
    </view>

    <template v-else-if="detail">
      <!-- block: status · status-banner -->
      <view class="block-status status-banner" :style="{ background: statusBg }">
        <view class="status-banner__text">
          <view class="status-banner__title">{{ statusLabel }}</view>
          <view v-if="statusDesc" class="status-banner__desc">{{ statusDesc }}</view>
        </view>
        <view class="status-banner__icon">
          <sqx-uicon :name="statusIcon" size="40" color="rgba(255,255,255,0.45)" fallback="order" />
        </view>
      </view>

      <view class="detail-body">
        <!-- 物流摘要（发'完成态） -->
        <sqx-card
          v-if="detail.logistics"
          padding="md"
          :radius="20"
          class="section-card block-logistics"
          @click="goLogistics"
        >
          <view class="logistics-row">
            <view class="logistics-icon">
              <u-icon name="car" color="var(--sqx-brand)" size="44" />
            </view>
            <view class="logistics-info">
              <view class="logistics-desc">{{ detail.logistics.latestDesc }}</view>
              <view v-if="detail.logistics.latestTime" class="logistics-time">
                {{ detail.logistics.latestTime }}
              </view>
            </view>
            <u-icon name="arrow-right" color="var(--sqx-text-placeholder, #bbb)" size="36" />
          </view>
        </sqx-card>

        <!-- block: address · address-card -->
        <sqx-card
          v-if="showAddress"
          padding="md"
          :radius="20"
          class="section-card block-address"
        >
          <view class="addr-row">
            <view class="addr-icon">
              <u-icon name="map-fill" color="var(--sqx-brand)" size="22" />
            </view>
            <view class="addr-info">
              <view class="addr-name-phone">
                <text class="addr-name">{{ detail.receiverName }}</text>
                <text class="addr-phone">{{ maskPhone(detail.receiverPhone) }}</text>
              </view>
              <view class="addr-detail">{{ detail.receiverAddress }}</view>
            </view>
          </view>
        </sqx-card>

        <!-- block: items · order-item-list -->
        <sqx-card padding="md" :radius="20" class="section-card block-items">
          <view class="block-title">商品清单</view>
          <view
            v-for="item in detail.items"
            :key="item.id"
            class="order-item"
            @click="goProduct(item.productId)"
          >
            <view class="item-img">
              <sqx-image :src="item.image || DEFAULT_PLACEHOLDER" mode="aspectFill" />
            </view>
            <view class="item-info">
              <view class="item-name">{{ item.name }}</view>
              <view v-if="item.sku" class="item-sku">{{ item.sku }}</view>
              <view class="item-pq">
                <text class="item-price">¥{{ formatPrice(item.price) }}</text>
                <text class="item-qty">x{{ item.quantity }}</text>
              </view>
            </view>
          </view>
        </sqx-card>

        <!-- block: price · price-breakdown -->
        <sqx-card padding="md" :radius="20" class="section-card block-price">
          <view class="price-row">
            <text class="price-label">商品合计</text>
            <text class="price-val">¥{{ formatPrice(goodsTotal) }}</text>
          </view>
          <view v-if="detail.orderType !== 'canteen'" class="price-row">
            <text class="price-label">运费</text>
            <text class="price-val">¥{{ formatPrice(shippingAmount) }}</text>
          </view>
          <view class="price-row">
            <text class="price-label">订单</text>
            <view class="price-val price-val--copy" @click="copyText(detail.orderId)">
              <text>{{ detail.orderId }}</text>
              <u-icon name="file-text" size="28" color="var(--sqx-text-placeholder, #bbb)" />
            </view>
          </view>
          <view class="price-row">
            <text class="price-label">下单时间</text>
            <text class="price-val">{{ detail.createdAt }}</text>
          </view>
          <view class="price-row">
            <text class="price-label">支付方式</text>
            <text class="price-val">{{ detail.payMethod || '微信支付' }}</text>
          </view>
          <view v-if="detail.remark" class="price-row">
            <text class="price-label">备注</text>
            <text class="price-val price-val--remark">{{ detail.remark }}</text>
          </view>
          <view class="price-row price-row--total">
            <text class="price-label price-label--bold">实付</text>
            <text class="total-price">¥{{ formatPrice(payTotal) }}</text>
          </view>
          <view v-if="rewardPoints > 0" class="price-row">
            <text class="price-label">{{ rewardPointsLabel }}</text>
            <text class="price-val price-val--points">+{{ rewardPoints }} 积分</text>
          </view>
        </sqx-card>

        <view class="footer-placeholder" />
      </view>

      <!-- block: actions · button-group fixed-bottom -->
      <view v-if="hasActions" class="footer-bar block-actions">
        <template v-if="detail.status === 1">
          <view class="footer-btn footer-btn--ghost" @click="cancelOrder">取消订单</view>
          <view class="footer-btn footer-btn--primary" @click="payOrder">去支付</view>
        </template>
        <template v-if="detail.status === 3">
          <view class="footer-btn footer-btn--ghost" @click="goLogistics">查看物流</view>
          <view class="footer-btn footer-btn--primary" @click="confirmReceive">确认收货</view>
        </template>
        <template v-if="detail.status === 4">
          <view
            v-if="isServiceOrder && !detail.reviewed"
            class="footer-btn footer-btn--primary"
            @click="goServiceReview"
          >
            去评'
          </view>
          <template v-else>
            <view class="footer-btn footer-btn--ghost" @click="goAftersale">申请售后</view>
            <view class="footer-btn footer-btn--primary" @click="buyAgain">再次购买</view>
          </template>
        </template>
        <template v-if="detail.status === 2 && detail.orderType === 'canteen'">
          <view
            v-if="detail.canCancel"
            class="footer-btn footer-btn--ghost"
            @click="cancelOrder"
          >
            取消订单
          </view>
        </template>
        <template v-if="detail.status === 5">
          <view
            v-if="detail.canCancel"
            class="footer-btn footer-btn--ghost"
            @click="cancelOrder"
          >
            取消订单
          </view>
          <view
            v-if="isServiceOrder && !detail.reviewed"
            class="footer-btn footer-btn--primary"
            @click="goServiceReview"
          >
            去评价
          </view>
          <view
            v-else-if="showVoucherBtn"
            class="footer-btn footer-btn--primary"
            :class="{ 'footer-btn--full': !detail.canCancel }"
            @click="goVoucher"
          >
            查看凭证
          </view>
        </template>
      </view>
    </template>

    <u-modal
      v-model:show="confirmShow"
      :title="confirmTitle"
      :content="confirmContent"
      showCancelButton
      @confirm="confirmAction"
      @cancel="confirmShow = false"
    />
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { ref, computed } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { apiOrderDetail, apiConfirmReceive, apiCancelOrder, apiLogistics } from '@/api/index.js'
import { formatPrice, showToast, maskPhone, copyText } from '@/utils/index.js'
import { mapOrderDetail } from '@/utils/mallOrder.js'
import SqxCard from '@/components/sqx-card/sqx-card.vue'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'
import SqxUicon from '@/components/sqx-uicon/sqx-uicon.vue'

const detail = ref(null)
const loading = ref(true)
const loadError = ref('')
const confirmShow = ref(false)
const confirmTitle = ref('')
const confirmContent = ref('')
let confirmAction = () => {}
let orderId = ''

const loadDetail = async (showLoading = true) => {
  if (!orderId) return
  if (showLoading) {
    loading.value = true
    loadError.value = ''
  }
  try {
    const res = await apiOrderDetail(orderId)
    if (res.code === 0 && res.data) {
      detail.value = mapOrderDetail(res.data)
      if (detail.value.status === 3 || detail.value.status === 4) {
        try {
          const logRes = await apiLogistics(orderId)
          if (logRes.code === 0 && logRes.data?.latestDesc) {
            detail.value.logistics = {
              latestDesc: logRes.data.latestDesc,
              latestTime: logRes.data.timeline?.[0]?.time || '',
            }
          }
        } catch (e) {
          /* 物流可'*/
        }
      }
    } else if (showLoading) {
      loadError.value = res.msg || '加载失败'
    }
  } catch (e) {
    if (showLoading) loadError.value = '加载失败'
  } finally {
    if (showLoading) loading.value = false
  }
}

const goBack = () => {
  uni.navigateBack({ fail: () => uni.switchTab({ url: '/pages/my/index' }) })
}

onLoad(async ({ orderId: id }) => {
  if (!id) {
    loadError.value = '订单不存'
    loading.value = false
    return
  }
  orderId = id
  await loadDetail(true)
})

onShow(() => {
  if (orderId) loadDetail(false)
})

const showAddress = computed(() => {
  const d = detail.value
  return !!(d?.receiverName || d?.receiverPhone || d?.receiverAddress)
})

const goodsTotal = computed(() => {
  const d = detail.value
  if (d?.goodsAmount != null) return d.goodsAmount
  return (d?.items || []).reduce(
    (sum, i) => sum + (Number(i.price) || 0) * (Number(i.quantity) || 0),
    0
  )
})

const shippingAmount = computed(() => detail.value?.shippingAmount ?? 0)
const payTotal = computed(() =>
  detail.value?.payAmount ?? detail.value?.totalAmount ?? goodsTotal.value
)

const rewardPoints = computed(() => Number(detail.value?.rewardPoints) || 0)
const rewardPointsLabel = computed(() =>
  detail.value?.status === 4 ? '确认收货已获' : '确认收货可获'
)

const hasActions = computed(() => {
  const s = detail.value?.status
  if ([1, 3, 4, 5].includes(s)) return true
  // 食堂送餐：待配送可取消
  if (s === 2 && detail.value?.orderType === 'canteen' && detail.value?.canCancel) return true
  return false
})

const isCanteenDelivery = computed(
  () => detail.value?.orderType === 'canteen' && detail.value?.canteenFulfillType === 'delivery'
)

const showVoucherBtn = computed(
  () =>
    detail.value?.orderType === 'canteen' &&
    detail.value?.canteenFulfillType !== 'delivery' &&
    !!detail.value?.voucher
)

const statusBg = computed(() => {
  const map = {
    1: '#FF6B00',
    2: '#2979FF',
    3: '#1DB954',
    4: '#999999',
    5: '#7C3AED',
  }
  return map[detail.value?.status] || '#1DB954'
})

const statusLabel = computed(() => {
  if (detail.value?.statusName) return detail.value.statusName
  return (
    {
      1: '等待买家付款',
      2: '商家正在备货',
      3: '商品已发',
      4: '交易完成',
      5: '待使',
    }[detail.value?.status] || ''
  )
})

const statusDesc = computed(() => {
  if (isCanteenDelivery.value && detail.value?.status === 2) {
    return '食堂备餐中，随后为您送餐上门'
  }
  if (detail.value?.orderType === 'canteen' && detail.value?.status === 5) {
    return '请到食堂出示核销码取餐'
  }
  return (
    {
      1: '请在有效期内完成支付',
      2: '耐心等待，即将为您发货',
      3: '快递正在配送中',
      4: '感谢您的购买',
      5: '请到门店使用凭证',
    }[detail.value?.status] || ''
  )
})

const statusIcon = computed(
  () =>
    ({
      1: 'clock',
      2: 'bag',
      3: 'car',
      4: 'checkmark-circle',
      5: 'scan',
    }[detail.value?.status] || 'order')
)

const goLogistics = () => uni.navigateTo({ url: `/pages/order/logistics?orderId=${orderId}` })
const goProduct = (id) => {
  if (id) uni.navigateTo({ url: `/pages/mall/product?id=${id}` })
}
const goAftersale = () => uni.navigateTo({ url: `/pages/aftersale/index?orderId=${orderId}` })
const goVoucher = () => uni.navigateTo({ url: `/pages/order/voucher?orderId=${orderId}` })
const goServiceReview = () =>
  uni.navigateTo({ url: `/pages/service/review?orderId=${orderId}` })

const isServiceOrder = computed(
  () =>
    detail.value?.orderType === 'service' ||
    String(detail.value?.orderId || '').startsWith('SV')
)

const buyAgain = () => {
  const item = detail.value?.items?.[0]
  if (item?.productId) {
    uni.navigateTo({ url: `/pages/mall/product?id=${item.productId}` })
  } else {
    uni.switchTab({ url: '/pages/mall/index' })
  }
}

const cancelOrder = () => {
  const isCanteenPaid =
    detail.value?.orderType === 'canteen' &&
    (detail.value?.status === 5 || detail.value?.status === 2)
  confirmTitle.value = '取消订单'
  confirmContent.value = isCanteenPaid
    ? '确定取消该食堂订单？取消后将退款（履约前可取消）'
    : '确定取消此订单？'
  confirmAction = async () => {
    confirmShow.value = false
    try {
      const res = await apiCancelOrder(orderId)
      if (res.code === 0) {
        showToast('已取', 'success')
        uni.navigateBack()
      } else {
        showToast(res.msg || '取消失败')
      }
    } catch (e) {
      showToast('取消失败')
    }
  }
  confirmShow.value = true
}

const payOrder = () =>
  uni.navigateTo({ url: `/pages/confirm-order/index?orderId=${orderId}&type=repay` })

const confirmReceive = () => {
  confirmTitle.value = '确认收货'
  const pts = rewardPoints.value
  confirmContent.value = pts > 0
    ? `确认您已收到商品？完成后可获得 ${pts} 积分`
    : '确认您已收到商品？'
  confirmAction = async () => {
    confirmShow.value = false
    const res = await apiConfirmReceive(orderId)
    if (res.code === 0) {
      showToast(pts > 0 ? `已确认收货，+${pts}积分` : '已确认收货', 'success')
      await loadDetail(false)
    } else {
      showToast(res.msg || '操作失败')
    }
  }
  confirmShow.value = true
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.page-container {
  min-height: 100vh;
  box-sizing: border-box;
  background: $sqx-bg-page;
}

.load-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  padding: $sqx-gap-page;
}

.detail-body {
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

/* block: status-banner */
.status-banner {
  padding: 28rpx $sqx-gap-page;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 24rpx;
  box-sizing: border-box;

  &__text {
    flex: 1;
    min-width: 0;
  }

  &__title {
    font-size: 34rpx;
    font-weight: bold;
    color: #fff;
    margin-bottom: 6rpx;
    line-height: 1.3;
  }

  &__desc {
    font-size: 26rpx;
    color: rgba(255, 255, 255, 0.85);
    line-height: 1.4;
  }

  &__icon {
    width: 72rpx;
    height: 72rpx;
    flex-shrink: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    overflow: hidden;
  }
}

.block-title {
  font-size: 28rpx;
  font-weight: bold;
  color: $sqx-text-primary;
  margin-bottom: 16rpx;
  line-height: 1.4;
}

/* logistics */
.logistics-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.logistics-icon {
  width: 64rpx;
  height: 64rpx;
  background: $sqx-brand-light;
  border-radius: $sqx-radius-round;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.logistics-info {
  flex: 1;
  min-width: 0;
}

.logistics-desc {
  font-size: 26rpx;
  color: $sqx-text-body;
  line-height: 1.4;
}

.logistics-time {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  margin-top: 4rpx;
}

/* address-card */
.addr-row {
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
  font-weight: bold;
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

/* order-item-list */
.order-item {
  display: flex;
  gap: 16rpx;
  padding: 16rpx 0;
  border-bottom: 1rpx solid $sqx-border;

  &:last-child {
    border-bottom: none;
    padding-bottom: 0;
  }

  &:first-of-type {
    padding-top: 0;
  }
}

.item-img {
  width: 120rpx;
  height: 120rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
  overflow: hidden;
  background: $sqx-bg-page;
}

.item-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.item-name {
  font-size: 26rpx;
  font-weight: bold;
  color: $sqx-text-primary;
  margin-bottom: 8rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.item-sku {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  margin-bottom: 12rpx;
}

.item-pq {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item-price {
  font-size: 28rpx;
  font-weight: bold;
  color: $sqx-orange;
}

.item-qty {
  font-size: 28rpx;
  color: $sqx-text-secondary;
}

/* price-breakdown */
.price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12rpx 0;
}

.price-row--total {
  border-top: 2rpx solid $sqx-border;
  margin-top: 12rpx;
  padding-top: 20rpx;
}

.price-label {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  flex-shrink: 0;

  &--bold {
    font-weight: bold;
    color: $sqx-text-body;
  }
}

.price-val {
  font-size: 26rpx;
  color: $sqx-text-body;
  text-align: right;
  min-width: 0;
  word-break: break-all;

  &--discount {
    color: $sqx-brand;
  }

  &--points {
    color: $sqx-brand;
    font-weight: 600;
  }

  &--copy {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    gap: 8rpx;
  }

  &--remark {
    max-width: 420rpx;
  }
}

.total-price {
  font-size: 34rpx;
  font-weight: bold;
  color: $sqx-orange;
}

.footer-placeholder {
  height: calc(128rpx + constant(safe-area-inset-bottom));
  height: calc(128rpx + env(safe-area-inset-bottom));
  flex-shrink: 0;
}

.has-fixed-footer {
  padding-bottom: 0;
}

/* block: actions · footer-bar */
.footer-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 99;
  background: $sqx-bg-card;
  border-top: 1rpx solid $sqx-border;
  padding: 16rpx 32rpx;
  padding-bottom: calc(16rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.06);
  display: flex;
  align-items: center;
  gap: 16rpx;
  box-sizing: border-box;
}

.footer-btn {
  height: 88rpx;
  border-radius: 50rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  font-weight: bold;
  transition: opacity 0.2s;

  &--ghost {
    flex: 1;
    border: 2rpx solid $sqx-divider;
    background: $sqx-bg-card;
    color: $sqx-text-body;

    &:active {
      background: rgba(0, 0, 0, 0.03);
    }
  }

  &--primary {
    flex: 2;
    background: $sqx-brand;
    color: #fff;

    &:active {
      opacity: 0.9;
    }
  }

  &--full {
    flex: 1;
  }
}
</style>

<template>
  <view class="page-container">
  <sqx-nav-bar title="使用凭证" />

    <!-- 加载中 -->
    <view v-if="loading" class="load-tip">
      <u-loading-icon text="加载凭证..." color="var(--sqx-brand)" />
    </view>

    <!-- 加载失败 / 缺少订单号 -->
    <view v-else-if="loadFailed" class="load-tip">
      <sqx-empty
        use-uicon
        icon="warning"
        :text="loadErrorText"
        btn-text="返回"
        @action="goBack"
      />
    </view>

    <!-- 无凭证 -->
    <view v-else-if="!voucher" class="load-tip">
      <sqx-empty
        use-uicon
        icon="scan"
        text="暂无凭证信息"
        btn-text="返回"
        @action="goBack"
      />
    </view>

    <view v-else class="voucher-body">
      <!-- block: qrcode · qrcode-display -->
      <view class="block-qrcode">
        <sqx-card padding="lg" :radius="20" class="section-card">
          <view class="qrcode-display">
            <view class="qrcode-display__badge">{{ voucher.orderTypeName || '使用凭证' }}</view>
            <view class="qrcode-display__img-wrap">
              <image
                v-if="voucher.qrCode"
                :src="voucher.qrCode"
                mode="aspectFit"
                class="qrcode-display__img"
              />
              <up-qrcode
                v-else-if="voucher.verifyCode"
                :val="voucher.verifyCode"
                :size="qrSizePx"
                foreground="#222222"
                background="#ffffff"
                :show-loading="true"
                loading-text="生成中..."
              />
              <view v-else class="qrcode-display__placeholder">
                <u-icon name="scan" size="80" color="var(--sqx-brand)" />
                <text class="qrcode-display__placeholder-text">暂无核销码</text>
              </view>
            </view>

            <view v-if="voucher.verifyCode" class="qrcode-display__code" @click="copyVerifyCode">
              <text class="qrcode-display__code-label">核销码</text>
              <text class="qrcode-display__code-value">{{ voucher.verifyCode }}</text>
              <view class="qrcode-display__copy">
                <u-icon name="file-text" color="var(--sqx-brand)" size="32" />
                <text class="qrcode-display__copy-text">复制</text>
              </view>
            </view>

            <view v-if="voucher.orderNo" class="qrcode-display__order" @click="copyOrderNo">
              <text class="qrcode-display__order-label">订单号</text>
              <view class="qrcode-display__order-copy">
                <text class="qrcode-display__order-value">{{ voucher.orderNo }}</text>
                <u-icon name="file-text" size="28" color="var(--sqx-text-placeholder, #bbb)" />
              </view>
            </view>
          </view>
        </sqx-card>
      </view>

      <!-- block: order-info · card -->
      <view class="block-order-info">
        <sqx-card padding="md" :radius="20" class="section-card">
          <view class="block-title">订单信息</view>
          <view class="info-row">
            <text class="info-label">订单类型</text>
            <text class="info-val">{{ voucher.orderTypeName || orderTypeLabel }}</text>
          </view>
          <view v-if="voucher.productName" class="info-row">
            <text class="info-label">服务内容</text>
            <text class="info-val">{{ voucher.productName }}</text>
          </view>
          <view v-if="voucher.validTime" class="info-row">
            <text class="info-label">有效期至</text>
            <text class="info-val info-val--brand">{{ voucher.validTime }}</text>
          </view>
          <view v-if="items.length" class="items-section">
            <view class="items-title">商品明细</view>
            <view v-for="(item, idx) in items" :key="idx" class="order-item">
              <image
                :src="item.image || DEFAULT_PLACEHOLDER"
                class="item-img"
                mode="aspectFill"
              />
              <view class="item-info">
                <view class="item-name">{{ item.name }}</view>
                <view v-if="item.sku" class="item-sku">{{ item.sku }}</view>
                <view class="item-qty">x{{ item.quantity || 1 }}</view>
              </view>
            </view>
          </view>
        </sqx-card>
      </view>

      <!-- block: tips · info-text -->
      <view class="block-tips">
        <sqx-card padding="lg" :radius="20" class="section-card">
          <view class="tips-header">
            <u-icon name="info-circle" color="var(--sqx-brand)" size="32" />
            <text class="tips-header__text">{{ tipText }}</text>
          </view>
        </sqx-card>
      </view>

      <view class="bottom-spacer" />
    </view>
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiOrderVoucher, apiOrderDetail } from '@/api/index.js'
import { formatDate, showToast, copyText } from '@/utils/index.js'
import { showApiError } from '@/common/mock.js'

const loading = ref(true)
const loadFailed = ref(false)
const loadErrorText = ref('凭证加载失败')
const voucher = ref(null)
const items = ref([])
const orderType = ref('')

const ORDER_TYPE_MAP = {
  canteen: '食堂订餐',
  service: '上门服务',
}

const tipText = computed(() => {
  if (orderType.value === 'service') return '请向服务人员出示此预约凭证'
  return '向工作人员出示核销'
})

const orderTypeLabel = computed(() => ORDER_TYPE_MAP[orderType.value] || '服务凭证')

/** 320rpx → px，供 up-qrcode 使用 */
const qrSizePx = computed(() => {
  try {
    return Math.floor(uni.upx2px(320))
  } catch {
    return 160
  }
})

function formatDateTime(val) {
  if (!val) return ''
  return formatDate(val, 'YYYY-MM-DD HH:mm')
}

function normalizeItems(rawItems = []) {
  return rawItems.map((item) => ({
    name: item.name || item.productName || '—',
    sku: item.sku || item.specLabel || '',
    quantity: item.quantity || 1,
    image: item.image || item.productImage || '',
  }))
}

function buildVoucherFromDetail(data = {}) {
  const base = {
    orderNo: data.orderId || data.orderNo || '',
    orderType: data.orderType || '',
    items: normalizeItems(data.items),
  }
  if (data.voucher?.voucherNo || data.voucher?.verifyCode) {
    const v = data.voucher
    return {
      ...base,
      verifyCode: v.voucherNo || v.verifyCode,
      orderTypeName: v.typeName || ORDER_TYPE_MAP[data.orderType] || '使用凭证',
      productName: v.productName || '',
      validTime: formatDateTime(v.validUntil || v.validTime),
      qrCode: v.qrCode || '',
    }
  }
  const item = data.items?.[0]
  const productName = item?.productName || item?.name || '服务订单'
  if (data.orderType === 'service') {
    return {
      ...base,
      verifyCode: data.orderId,
      orderTypeName: '上门服务凭证',
      productName,
      validTime: formatDateTime(data.payTime || data.createTime),
    }
  }
  if (data.orderType === 'canteen') {
    return {
      ...base,
      verifyCode: data.orderId,
      orderTypeName: '食堂取餐凭证',
      productName,
      validTime: formatDateTime(data.payTime || data.createTime),
    }
  }
  return null
}

function normalizeVoucherResponse(data = {}) {
  if (!data) return null
  const verifyCode = data.verifyCode || data.voucherNo
  if (!verifyCode && !data.orderNo) return null
  return {
    verifyCode,
    orderNo: data.orderNo || data.orderId || '',
    orderType: data.orderType || '',
    orderTypeName: data.orderTypeName || data.typeName || ORDER_TYPE_MAP[data.orderType] || '使用凭证',
    productName: data.productName || '',
    validTime: formatDateTime(data.validTime || data.validUntil),
    qrCode: data.qrCode || '',
    items: normalizeItems(data.items),
  }
}

async function loadVoucher(orderId) {
  try {
    const res = await apiOrderVoucher(orderId)
    if (res.code === 0 && res.data) {
      const parsed = normalizeVoucherResponse(res.data)
      if (parsed) return parsed
    }
  } catch {
    /* 服务端未提供 /app/order/voucher 时回退订单详情 */
  }

  const detailRes = await apiOrderDetail(orderId)
  if (detailRes.code !== 0) {
    throw new Error(detailRes.msg || '凭证加载失败')
  }
  orderType.value = detailRes.data?.orderType || ''
  return buildVoucherFromDetail(detailRes.data)
}

onLoad(async ({ orderId }) => {
  if (!orderId) {
    loading.value = false
    loadFailed.value = true
    loadErrorText.value = '缺少订单号'
    return
  }
  try {
    const data = await loadVoucher(orderId)
    if (data) {
      voucher.value = data
      orderType.value = data.orderType || orderType.value
      items.value = data.items?.length ? data.items : []
    }
  } catch (e) {
    loadFailed.value = true
    loadErrorText.value = e.message || '凭证加载失败'
    showApiError(loadErrorText.value)
  } finally {
    loading.value = false
  }
})

const goBack = () => {
  uni.navigateBack({ fail: () => uni.switchTab({ url: '/pages/my/index' }) })
}

const copyVerifyCode = () => {
  const code = voucher.value?.verifyCode
  if (!code) return showToast('暂无核销码')
  copyText(code)
}

const copyOrderNo = () => {
  const no = voucher.value?.orderNo
  if (!no) return showToast('暂无订单号')
  copyText(no)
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

.voucher-body {
  padding-bottom: $sqx-gap-page;
  box-sizing: border-box;
}

.section-card {
  margin: 0;
  width: 100%;
  box-sizing: border-box;
}

.block-title {
  font-size: 28rpx;
  font-weight: bold;
  color: $sqx-text-primary;
  margin-bottom: 16rpx;
  line-height: 1.4;
}

/* block: qrcode · 对齐 distribution/qrcode block padding + qrcode-display */
.block-qrcode {
  padding: $sqx-gap-page $sqx-gap-page 0;
}

.qrcode-display {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.qrcode-display__badge {
  font-size: 28rpx;
  font-weight: 700;
  color: $sqx-brand;
  margin-bottom: $sqx-gap-section;
  line-height: 1.4;
}

.qrcode-display__img-wrap {
  width: 360rpx;
  height: 360rpx;
  padding: 20rpx;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: center;
  background: $sqx-bg-page;
  border: 2rpx solid $sqx-border;
  border-radius: $sqx-radius-lg;
  box-shadow: $sqx-shadow-card;
  margin-bottom: $sqx-gap-section;
}

.qrcode-display__img {
  width: 320rpx;
  height: 320rpx;
}

.qrcode-display__placeholder {
  width: 320rpx;
  height: 320rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
}

.qrcode-display__placeholder-text {
  font-size: 28rpx;
  color: $sqx-text-secondary;
}

.qrcode-display__code {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
  width: 100%;
  min-height: 88rpx;
  padding: 20rpx 32rpx;
  box-sizing: border-box;
  background: $sqx-brand-light;
  border-radius: $sqx-radius-pill;
  margin-bottom: 16rpx;
  transition: opacity 0.2s;

  &:active {
    opacity: 0.88;
  }
}

.qrcode-display__code-label {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  flex-shrink: 0;
  line-height: 1.4;
}

.qrcode-display__code-value {
  font-size: 36rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  letter-spacing: 4rpx;
  line-height: 1.2;
}

.qrcode-display__copy {
  display: flex;
  align-items: center;
  gap: 6rpx;
  flex-shrink: 0;
  margin-left: 8rpx;
}

.qrcode-display__copy-text {
  font-size: 28rpx;
  color: $sqx-brand;
  font-weight: 500;
}

.qrcode-display__order {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
  width: 100%;
  padding: 12rpx 0 0;
  transition: opacity 0.2s;

  &:active {
    opacity: 0.88;
  }
}

.qrcode-display__order-label {
  font-size: 28rpx;
  color: $sqx-text-secondary;
  flex-shrink: 0;
}

.qrcode-display__order-copy {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  min-width: 0;
}

.qrcode-display__order-value {
  font-size: 28rpx;
  color: $sqx-text-body;
  letter-spacing: 1rpx;
  word-break: break-all;
}

/* block: order-info · 对齐 order/logistics info-row */
.block-order-info {
  padding: 0 $sqx-gap-page;
  margin-top: $sqx-gap-section;
}

.info-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24rpx;
  padding: 16rpx 0;
  border-bottom: 1rpx solid $sqx-border;

  &:last-of-type {
    border-bottom: none;
  }
}

.info-label {
  font-size: 28rpx;
  color: $sqx-text-secondary;
  flex-shrink: 0;
  line-height: 1.5;
}

.info-val {
  font-size: 26rpx;
  color: $sqx-text-body;
  text-align: right;
  line-height: 1.5;
  flex: 1;
  min-width: 0;
  word-break: break-word;

  &--brand {
    color: $sqx-brand;
    font-weight: 600;
  }
}

.items-section {
  margin-top: 16rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid $sqx-border;
}

.items-title {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  margin-bottom: 16rpx;
}

/* order-item-list · 对齐 order/detail 120rpx 缩略图 */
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
  background: $sqx-bg-page;
}

.item-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.item-name {
  font-size: 26rpx;
  font-weight: bold;
  color: $sqx-text-primary;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.item-sku {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  margin-top: 8rpx;
}

.item-qty {
  font-size: 28rpx;
  color: $sqx-text-secondary;
  margin-top: 12rpx;
}

/* block: tips · 对齐 distribution/qrcode tips-header */
.block-tips {
  padding: 0 $sqx-gap-page;
  margin-top: $sqx-gap-section;
}

.tips-header {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
}

.tips-header__text {
  font-size: 26rpx;
  color: $sqx-text-body;
  line-height: 1.6;
  font-weight: 500;
}

.bottom-spacer {
  height: calc(#{$sqx-gap-page} + constant(safe-area-inset-bottom));
  height: calc(#{$sqx-gap-page} + env(safe-area-inset-bottom));
}
</style>

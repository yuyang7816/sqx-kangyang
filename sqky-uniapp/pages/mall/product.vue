<template>
  <view class="product-page" :class="{ 'product-page--has-footer': detail.id }">
    <!-- block: nav -->
    <sqx-safe-top bg="transparent" overlay :capsule-padding="true">
      <view class="nav-row">
        <view class="nav-chip" @click="goBack">
          <sqx-glyph name="back" :size="34" />
        </view>
        <view class="nav-spacer" />
        <view class="nav-cluster">
          <view class="nav-cluster__btn" @click="onShare">
            <sqx-glyph name="share" :size="40" />
          </view>
          <view class="nav-cluster__divider" />
          <view class="nav-cluster__btn" @click="toggleFavorite">
            <sqx-glyph :name="isFavorite ? 'heart-fill' : 'heart'" :size="40" />
          </view>
        </view>
      </view>
    </sqx-safe-top>

    <view v-if="loading" class="load-tip">
      <u-loading-icon text="加载中..." color="var(--sqx-brand)"></u-loading-icon>
    </view>

    <view v-else-if="!detail.id" class="load-tip">
      <sqx-empty text="商品不存在或加载失败" btn-text="返回" @action="goBack" />
    </view>

    <template v-else>
      <scroll-view scroll-y class="product-scroll">
        <!-- block: cover -->
        <view class="block-swiper">
          <sqx-cover-gallery v-if="coverUrls.length" :urls="coverUrls" />
          <view v-else class="swiper-placeholder-wrap">
            <sqx-image
              class="swiper-placeholder"
              :src="DEFAULT_PLACEHOLDER"
              mode="widthFix"
              :preview="false"
            />
          </view>
        </view>

        <view class="detail-body">
          <!-- block: info -->
          <view class="info-panel">
            <view class="price-band">
              <view class="price-main">
                <text class="price-symbol">¥</text>
                <text class="current-price">{{ formatPriceParts(displayPrice).int }}</text>
                <text v-if="formatPriceParts(displayPrice).dec" class="price-dec"
                  >.{{ formatPriceParts(displayPrice).dec }}</text
                >
                <text v-if="detail.originPrice" class="origin-price">
                  ¥{{ formatPrice(detail.originPrice) }}
                </text>
              </view>
              <text class="sold-count">已售 {{ formatSold(detail.sold) }}</text>
            </view>
            <text class="product-name">{{ detail.name }}</text>
            <view v-if="assuranceList.length" class="assurance-row">
              <view v-for="item in assuranceList" :key="item" class="assurance-item">
                <sqx-glyph name="check" :size="22" />
                <text>{{ item }}</text>
              </view>
            </view>
          </view>

          <!-- block: sku -->
          <view class="panel sku-panel">
            <view v-if="detail.specs?.length" class="spec-section">
              <view v-for="spec in detail.specs" :key="spec.name" class="spec-group">
                <view class="row-label">
                  <text class="section-title">{{ spec.name || '规格' }}</text>
                </view>
                <view class="spec-options">
                  <view
                    v-for="opt in spec.options"
                    :key="opt.value"
                    class="spec-option"
                    :class="{
                      active: selectedSpecs[spec.name] === opt.value,
                      disabled: opt.available === false,
                    }"
                    @click="opt.available !== false && selectSpec(spec.name, opt.value)"
                  >
                    {{ opt.label }}
                  </view>
                </view>
              </view>
            </view>
            <view class="quantity-row" :class="{ 'quantity-row--split': detail.specs?.length }">
              <text class="section-title">数量</text>
              <view class="quantity-stepper">
                <view class="step-btn" :class="{ disabled: qty <= 1 }" @click="decreaseQty">
                  <u-icon name="minus" color="#333" size="12" />
                </view>
                <text class="step-num">{{ qty }}</text>
                <view
                  class="step-btn step-btn--plus"
                  :class="{ disabled: qty >= maxStock }"
                  @click="increaseQty"
                >
                  <u-icon
                    name="plus"
                    :color="qty >= maxStock ? '#ccc' : '#fff'"
                    size="12"
                  />
                </view>
              </view>
            </view>
          </view>

          <!-- block: detail -->
          <view class="panel detail-panel">
            <view class="detail-head">
              <view class="detail-head__bar" />
              <text class="section-title">商品详情</text>
            </view>
            <u-parse class="rich-content" :content="descriptionContent" />
          </view>

          <view class="footer-placeholder" />
        </view>
      </scroll-view>

      <!-- block: footer -->
      <view class="footer-bar">
        <view class="footer-icon" @click="goCart">
          <view class="footer-icon__well">
            <sqx-glyph name="cart" :size="44" />
            <view v-if="cartCount > 0" class="cart-badge">{{
              cartCount > 99 ? '99+' : cartCount
            }}</view>
          </view>
          <text class="footer-icon__label">购物车</text>
        </view>
        <view class="footer-ctas">
          <view class="add-cart-btn" :class="{ disabled: submitting }" @click="addToCart">
            加入购物车
          </view>
          <view class="buy-btn" :class="{ disabled: submitting }" @click="buyNow">立即购买</view>
        </view>
      </view>
    </template>
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { ref, reactive, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import {
  apiProductDetail,
  apiAddCart,
  apiCartList,
  apiToggleFavorite,
  apiFavoriteCheck,
} from '@/api/index.js'
import { checkLogin, showToast, formatPrice } from '@/utils/index.js'
import { openShareLink } from '@/utils/shareLink.js'
import { cartTotalQty } from '@/utils/mallOrder.js'
import { useStore, setCartCount } from '@/store/index.js'
import { showApiError } from '@/common/mock.js'

const store = useStore()
const detail = ref({})
const loading = ref(true)
const submitting = ref(false)
const favoriting = ref(false)
const isFavorite = ref(false)
const selectedSpecs = reactive({})
const qty = ref(1)
let productId = ''

const DEFAULT_ASSURANCES = ['正品保证', '7天无理由', '社区极速配送']

const assuranceList = computed(() => {
  const list = detail.value?.assurances
  if (Array.isArray(list) && list.length) {
    return list.map((s) => String(s || '').trim()).filter(Boolean)
  }
  return DEFAULT_ASSURANCES
})

const cartCount = computed(() => store.cartCount || 0)

const coverImages = computed(() => {
  const imgs = detail.value.images || []
  if (imgs.length) {
    return imgs.map((url) => (typeof url === 'string' ? { url } : url))
  }
  const cover = detail.value.coverImage || detail.value.image
  return cover ? [{ url: cover }] : []
})

const coverUrls = computed(() => coverImages.value.map((i) => i.url).filter(Boolean))

const displayPrice = computed(() => {
  const specPrice = selectedSku.value?.price
  return specPrice != null ? specPrice : detail.value.price
})

const selectedSku = computed(() => {
  const specs = detail.value.specs
  if (!specs?.length || !detail.value.skus?.length) return null
  const key = Object.values(selectedSpecs).join(',')
  if (!key) return null
  return detail.value.skus.find((s) => (s.skuKey || s.key) === key) || null
})

const maxStock = computed(() => selectedSku.value?.stock ?? detail.value.stock ?? 99)

const descriptionContent = computed(
  () => detail.value.detail || detail.value.description || detail.value.detailHtml || ''
)

onLoad((options) => {
  productId = options?.id || ''
  loadDetail()
  refreshCartCount()
})

function formatPriceParts(price) {
  const raw = formatPrice(price)
  const [intPart, decPart] = String(raw).split('.')
  return { int: intPart || '0', dec: decPart || '' }
}

function formatSold(sold) {
  const n = Number(sold) || 0
  if (n >= 10000) return `${(n / 10000).toFixed(1).replace(/\.0$/, '')}万+`
  if (n >= 100) return `${n}+`
  return String(n)
}

function initSpecs(data) {
  Object.keys(selectedSpecs).forEach((k) => delete selectedSpecs[k])
  if (!data.specs?.length) return
  data.specs.forEach((spec) => {
    const first = spec.options?.find((o) => o.available !== false) || spec.options?.[0]
    if (first) selectedSpecs[spec.name] = first.value
  })
}

async function loadFavoriteStatus() {
  if (!store.token || !productId) return
  try {
    const res = await apiFavoriteCheck('product', productId)
    if (res.code === 0) {
      isFavorite.value = !!res.data?.favorited
    }
  } catch (e) {
    /* ignore */
  }
}

async function loadDetail() {
  loading.value = true
  if (!productId) {
    loading.value = false
    showApiError('商品参数缺失')
    return
  }
  try {
    const res = await apiProductDetail(productId)
    if (res.code === 0 && res.data) {
      const data = res.data
      if (!data.images?.length && (data.coverImage || data.image)) {
        data.images = [data.coverImage || data.image]
      }
      detail.value = data
      isFavorite.value = !!(data.isFavorite || data.isFavorited)
      initSpecs(data)
      loadFavoriteStatus()
    } else {
      detail.value = {}
      showApiError(res.msg || '商品详情加载失败')
    }
  } catch (e) {
    detail.value = {}
    showApiError('商品详情加载失败')
  } finally {
    loading.value = false
  }
}

async function refreshCartCount() {
  if (!store.token) return
  try {
    const res = await apiCartList()
    if (res.code === 0) setCartCount(cartTotalQty(res.data || []))
  } catch (e) {
    /* ignore */
  }
}

function selectSpec(name, val) {
  selectedSpecs[name] = val
}

function decreaseQty() {
  if (qty.value <= 1) return
  qty.value--
}

function increaseQty() {
  if (qty.value >= maxStock.value) return showToast('库存不足')
  qty.value++
}

function validateSku() {
  if (!detail.value.specs?.length) return true
  if (!selectedSku.value) {
    showToast('请选择规格')
    return false
  }
  return true
}

function goBack() {
  uni.navigateBack({ fail: () => uni.switchTab({ url: '/pages/mall/index' }) })
}

function goCart() {
  if (!checkLogin()) return
  uni.navigateTo({ url: '/pages/mall/cart' })
}

async function toggleFavorite() {
  if (!checkLogin() || !detail.value.id || favoriting.value) return
  favoriting.value = true
  try {
    const cover = coverUrls.value[0] || detail.value.coverImage || detail.value.image
    const res = await apiToggleFavorite('product', detail.value.id, {
      targetTitle: detail.value.name,
      targetImage: cover,
    })
    if (res.code === 0) {
      isFavorite.value = res.data?.favorited ?? !isFavorite.value
      showToast(isFavorite.value ? '已收藏' : '已取消收藏', 'success')
    } else {
      showToast(res.msg || '操作失败')
    }
  } catch (e) {
    showApiError('收藏操作失败')
  } finally {
    favoriting.value = false
  }
}

async function addToCart() {
  if (!checkLogin() || !detail.value.id || submitting.value) return
  if (!validateSku()) return
  submitting.value = true
  try {
    await apiAddCart({
      productId: detail.value.id,
      skuId: selectedSku.value?.id,
      qty: qty.value,
    })
    await refreshCartCount()
    showToast('已加入购物车')
  } catch (e) {
    showToast('添加失败')
  } finally {
    submitting.value = false
  }
}

function buyNow() {
  if (!checkLogin() || !detail.value.id || submitting.value) return
  if (!validateSku()) return
  const skuId = selectedSku.value?.id || ''
  uni.navigateTo({
    url: `/pages/confirm-order/index?type=mall&productId=${detail.value.id}&skuId=${skuId}&qty=${qty.value}`,
  })
}

function onShare() {
  if (!detail.value?.id) return showToast('商品信息未加载')
  openShareLink({
    path: '/pages/mall/product',
    query: { id: detail.value.id },
  })
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.product-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;
}

.product-page--has-footer {
  padding-bottom: calc(128rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(128rpx + env(safe-area-inset-bottom));
}

.nav-row {
  flex: 1;
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0;
}

.nav-spacer {
  flex: 1;
}

.nav-chip,
.nav-cluster {
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.94);
  box-shadow: 0 4rpx 16rpx rgba(15, 23, 42, 0.1);
  backdrop-filter: blur(12px);
  flex-shrink: 0;
}

.nav-chip {
  width: 64rpx;
  border-radius: 50%;

  &:active {
    opacity: 0.88;
    transform: scale(0.95);
  }
}

.nav-cluster {
  border-radius: 999rpx;
  padding: 0 6rpx;
  gap: 0;
}

.nav-cluster__btn {
  width: 60rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;

  &:active {
    opacity: 0.72;
  }
}

.nav-cluster__divider {
  width: 2rpx;
  height: 28rpx;
  background: rgba(0, 0, 0, 0.08);
  border-radius: 2rpx;
}

.load-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  padding: $sqx-gap-page;
}

.product-scroll {
  background: $sqx-bg-page;
  height: 100vh;
}

.block-swiper {
  position: relative;
  width: 100%;
  background: #f0f2f5;
  flex-shrink: 0;
}

.swiper-placeholder-wrap {
  width: 100%;
  background: #f0f2f5;
}

.swiper-placeholder {
  width: 100%;
  display: block;
}

.detail-body {
  padding: 0 $sqx-gap-page $sqx-gap-page;
  margin-top: -28rpx;
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  gap: $sqx-gap-section;
}

.info-panel,
.panel {
  background: $sqx-bg-card;
  border-radius: 28rpx;
  padding: 28rpx 28rpx 24rpx;
  box-shadow: 0 8rpx 28rpx rgba(15, 23, 42, 0.04);
}

.price-band {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16rpx;
  margin-bottom: 18rpx;
}

.price-main {
  display: flex;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 4rpx;
  min-width: 0;
}

.price-symbol {
  font-size: 28rpx;
  color: $sqx-orange;
  font-weight: 700;
  line-height: 1.2;
  padding-bottom: 6rpx;
}

.current-price {
  font-size: 56rpx;
  color: $sqx-orange;
  font-weight: 800;
  line-height: 1;
  letter-spacing: -1rpx;
}

.price-dec {
  font-size: 30rpx;
  color: $sqx-orange;
  font-weight: 700;
  line-height: 1.2;
  padding-bottom: 4rpx;
}

.origin-price {
  font-size: 24rpx;
  color: $sqx-text-placeholder;
  text-decoration: line-through;
  margin-left: 10rpx;
  padding-bottom: 6rpx;
}

.sold-count {
  font-size: 24rpx;
  color: $sqx-text-secondary;
  flex-shrink: 0;
  padding-bottom: 6rpx;
}

.product-name {
  font-size: 34rpx;
  color: $sqx-text-primary;
  font-weight: 700;
  display: block;
  line-height: 1.45;
  margin-bottom: 20rpx;
}

.assurance-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx 20rpx;
  padding-top: 4rpx;
}

.assurance-item {
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
  font-size: 22rpx;
  color: $sqx-text-secondary;
  line-height: 1;
}

.section-title {
  font-size: 28rpx;
  font-weight: 700;
  color: $sqx-text-body;
  line-height: 1.4;
}

.spec-section {
  margin-bottom: 8rpx;
}

.spec-group + .spec-group {
  margin-top: 24rpx;
}

.row-label {
  margin-bottom: 16rpx;
}

.spec-options {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.spec-option {
  min-width: 120rpx;
  padding: 14rpx 28rpx;
  border-radius: $sqx-radius-round;
  font-size: 26rpx;
  color: $sqx-text-body;
  background: #f4f6f8;
  text-align: center;
  box-sizing: border-box;
  transition: all 0.15s ease;

  &.active {
    background: $sqx-brand-light;
    color: $sqx-brand-dark;
    font-weight: 600;
    box-shadow: inset 0 0 0 2rpx rgba(29, 185, 84, 0.45);
  }

  &.disabled {
    opacity: 0.35;
  }

  &:active:not(.disabled) {
    transform: scale(0.97);
  }
}

.quantity-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.quantity-row--split {
  margin-top: 8rpx;
  padding-top: 24rpx;
  border-top: 1rpx solid $sqx-border;
}

.quantity-stepper {
  display: flex;
  align-items: center;
  gap: 12rpx;
  background: #f4f6f8;
  border-radius: $sqx-radius-round;
  padding: 4rpx;
}

.step-btn {
  width: 44rpx;
  height: 44rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  box-shadow: 0 1rpx 4rpx rgba(0, 0, 0, 0.04);

  &--plus:not(.disabled) {
    background: $sqx-brand;
  }

  &.disabled {
    opacity: 0.55;
  }
}

.step-num {
  font-size: 28rpx;
  font-weight: 700;
  color: $sqx-text-body;
  min-width: 36rpx;
  text-align: center;
  line-height: 1;
}

.detail-head {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 20rpx;
}

.detail-head__bar {
  width: 8rpx;
  height: 28rpx;
  border-radius: 8rpx;
  background: $sqx-brand;
}

.rich-content {
  display: block;
  max-width: 100%;
  overflow: hidden;
  overflow-wrap: anywhere;
  word-break: break-word;
  font-size: 28rpx;
  color: $sqx-text-body;
  line-height: 1.7;
}

.rich-content :deep(img),
.rich-content :deep(image),
.rich-content :deep(table) {
  max-width: 100% !important;
  height: auto !important;
}

.footer-placeholder {
  height: calc(128rpx + constant(safe-area-inset-bottom));
  height: calc(128rpx + env(safe-area-inset-bottom));
}

.footer-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(255, 255, 255, 0.96);
  display: flex;
  align-items: center;
  padding: 14rpx 24rpx;
  padding-bottom: calc(14rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(14rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
  gap: 12rpx;
  border-top: 1rpx solid rgba(0, 0, 0, 0.04);
  box-shadow: 0 -8rpx 28rpx rgba(15, 23, 42, 0.06);
  z-index: 99;
  backdrop-filter: blur(12px);
}

.footer-icon {
  width: 112rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4rpx;
  flex-shrink: 0;

  &:active {
    opacity: 0.78;
    transform: scale(0.96);
  }
}

.footer-icon__well {
  position: relative;
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background: #f3f5f7;
  display: flex;
  align-items: center;
  justify-content: center;
}

.footer-icon__label {
  font-size: 22rpx;
  color: $sqx-text-secondary;
  line-height: 1.2;
}

.cart-badge {
  position: absolute;
  top: -6rpx;
  right: -8rpx;
  min-width: 32rpx;
  height: 32rpx;
  background: $sqx-danger;
  border-radius: $sqx-radius-md;
  font-size: 18rpx;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 6rpx;
  border: 2rpx solid #fff;
  box-sizing: border-box;
}

.footer-ctas {
  flex: 1;
  min-width: 0;
  display: flex;
  height: 84rpx;
  border-radius: $sqx-radius-round;
  overflow: hidden;
}

.add-cart-btn,
.buy-btn {
  flex: 1;
  height: 100%;
  color: #fff;
  font-size: 28rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;

  &.disabled {
    opacity: 0.6;
  }

  &:active:not(.disabled) {
    opacity: 0.9;
  }
}

.add-cart-btn {
  background: linear-gradient(135deg, #ff9a3c 0%, #ff6b00 100%);
}

.buy-btn {
  background: linear-gradient(135deg, #2fd16a 0%, #1db954 100%);
}
</style>

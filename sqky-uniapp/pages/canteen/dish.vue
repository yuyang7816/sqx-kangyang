<template>
  <view class="dish-page" :class="{ 'dish-page--has-footer': detail.id && !isStaffView }">
    <!-- 员工查看用普通顶栏，避免悬浮按钮挡住内容 -->
    <sqx-nav-bar v-if="isStaffView" title="菜品详情" />
    <sqx-safe-top v-else bg="transparent" overlay :capsule-padding="true">
      <view class="nav-row">
        <view class="nav-chip" @click="goBack">
          <sqx-glyph name="back" :size="44" />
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

    <!-- 加载中 -->
    <view v-if="loading" class="load-tip">
      <u-loading-icon text="加载中..." color="var(--sqx-brand)"></u-loading-icon>
    </view>

    <!-- 加载失败空态 -->
    <view v-else-if="!detail.id" class="load-tip">
      <sqx-empty text="菜品不存在或加载失败" btn-text="返回" @action="goBack" />
    </view>

    <template v-else>
      <scroll-view scroll-y class="dish-scroll">
        <!-- block: cover · 完整展示菜品图 -->
        <view class="cover-wrap">
          <sqx-cover-gallery v-if="coverUrls.length" :urls="coverUrls" />
          <view v-else class="cover-placeholder-wrap">
            <sqx-image
              class="cover-image"
              :src="DEFAULT_DISH"
              mode="widthFix"
              :preview="false"
            />
          </view>
        </view>

        <view class="detail-body">
          <!-- 价格 + 名称 + 标签合并为一块，减少卡片碎片感 -->
          <view class="info-panel">
            <view class="price-band">
              <view class="price-main">
                <text class="price-symbol">¥</text>
                <text class="current-price">{{ formatPrice(displayPrice) }}</text>
                <text v-if="detail.originPrice" class="origin-price">
                  ¥{{ formatPrice(detail.originPrice) }}
                </text>
              </view>
            </view>
            <text class="dish-name">{{ detail.name }}</text>
            <text v-if="detail.subtitle" class="dish-subtitle">{{ detail.subtitle }}</text>
            <view v-if="detail.tags?.length" class="tag-row">
              <sqx-tag
                v-for="tag in detail.tags"
                :key="tag"
                :text="tag"
                type="green"
                size="sm"
              />
            </view>
          </view>

          <!-- block: spec · spec-selector + quantity -->
          <view class="panel">
            <view v-if="detail.specs?.length" class="spec-section">
              <view class="section-title">选择规格</view>
              <view v-for="spec in detail.specs" :key="spec.name" class="spec-group">
                <text class="spec-group-name">{{ spec.name }}</text>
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
                  <u-icon name="minus" color="#333" size="16" />
                </view>
                <text class="step-num">{{ qty }}</text>
                <view class="step-btn step-btn--plus" @click="increaseQty">
                  <u-icon name="plus" color="#fff" size="14" />
                </view>
              </view>
            </view>
          </view>

          <!-- block: nutrition -->
          <view v-if="detail.nutrition?.length" class="panel">
            <view class="section-title">营养成分</view>
            <view class="nut-grid">
              <view v-for="nut in detail.nutrition" :key="nut.name" class="nut-item">
                <view class="nut-top">
                  <text class="nut-value">{{ nut.value }}</text>
                  <text class="nut-unit">{{ nut.unit }}</text>
                </view>
                <text class="nut-name">{{ nut.name }}</text>
              </view>
            </view>
          </view>

          <!-- block: desc -->
          <view class="panel">
            <view class="desc-head">
              <view class="desc-head__bar" />
              <text class="section-title">菜品详情</text>
            </view>
            <u-parse
              class="rich-content"
              :content="detail.detail || detail.description || ''"
            />
          </view>

          <view class="footer-placeholder" />
        </view>
      </scroll-view>

      <!-- block: footer · 餐单角标 + 加入餐单 + 立即下单 -->
      <view v-if="!isStaffView" class="footer-bar">
        <view class="footer-icon" @click="openCartPopup">
          <view class="footer-icon__well">
            <sqx-glyph name="cart" :size="60" />
            <view v-if="cartCount > 0" class="footer-icon__badge">{{ cartCount > 99 ? '99+' : cartCount }}</view>
          </view>
          <text class="footer-icon__label">餐单</text>
        </view>
        <view class="footer-ctas">
          <view class="add-meal-btn" :class="{ disabled: submitting }" @click="addToMeal">
            加入餐单
          </view>
          <view class="buy-btn" :class="{ disabled: submitting }" @click="submitOrder">
            {{ submitting ? '提交中...' : '立即下单' }}
          </view>
        </view>
      </view>

      <u-popup v-model:show="showCartPopup" mode="bottom" :safe-area-inset-bottom="true" border-radius="24">
        <view class="cart-popup">
          <view class="cart-popup-header">
            <text class="cart-popup-title">已选餐品</text>
            <text class="cart-popup-clear" @click="clearDishCart">清空</text>
          </view>
          <scroll-view scroll-y class="cart-popup-list">
            <view
              v-for="item in cartList"
              :key="`${item.id}-${item.mealType}-${item.specLabel || ''}`"
              class="cart-popup-item"
            >
              <sqx-image class="cart-popup-img" :src="item.image || DEFAULT_DISH" mode="aspectFill" />
              <view class="cart-popup-info">
                <text class="cart-popup-name">{{ item.name }}</text>
                <text v-if="mealLabelOf(item)" class="cart-popup-meal">{{ mealLabelOf(item) }}</text>
                <text class="cart-popup-price">¥{{ formatPrice(item.price) }}</text>
              </view>
              <view class="cart-popup-stepper">
                <view class="step-btn" @click="decreaseCartItem(item)">
                  <u-icon name="minus" size="16" :color="item.qty <= 1 ? '#ccc' : '#333'" />
                </view>
                <text class="step-num">{{ item.qty }}</text>
                <view class="step-btn" @click="increaseCartItem(item)">
                  <u-icon name="plus" size="16" color="var(--sqx-brand)" />
                </view>
              </view>
            </view>
            <view v-if="!cartList.length" class="cart-popup-empty">餐单是空的</view>
          </scroll-view>
          <view v-if="cartList.length" class="cart-popup-footer">
            <text class="cart-popup-total">
              合计：<text class="price-highlight">¥{{ formatPrice(cartTotal) }}</text>
            </text>
            <view class="cart-popup-confirm" @click="checkoutFromPopup">去结算</view>
          </view>
        </view>
      </u-popup>

      <u-popup v-model:show="showSettlePopup" mode="bottom" :safe-area-inset-bottom="true" border-radius="28">
        <view class="settle-popup">
          <view class="settle-popup__head">
            <text class="settle-popup__title">确认结算</text>
            <text class="settle-popup__sub">食堂按餐次出单，可勾选多餐一次提交</text>
          </view>
          <view
            v-for="opt in settleOptions"
            :key="opt.mealType"
            class="settle-row"
            :class="{ 'settle-row--on': settleSelected[opt.mealType] }"
            @click="toggleSettleMeal(opt.mealType)"
          >
            <view class="settle-row__check">
              <u-icon
                :name="settleSelected[opt.mealType] ? 'checkmark-circle-fill' : 'checkmark-circle'"
                :color="settleSelected[opt.mealType] ? 'var(--sqx-brand)' : '#ccc'"
                size="24"
              />
            </view>
            <view class="settle-row__body">
              <text class="settle-row__name">{{ opt.label }}</text>
              <text class="settle-row__meta">{{ opt.count }}份</text>
            </view>
            <text class="settle-row__price">¥{{ formatPrice(opt.amount) }}</text>
          </view>
          <view class="settle-popup__foot">
            <view class="settle-popup__sum" @click="toggleSettleAll">
              <u-icon
                :name="settleAllSelected ? 'checkmark-circle-fill' : 'checkmark-circle'"
                :color="settleAllSelected ? 'var(--sqx-brand)' : '#ccc'"
                size="22"
              />
              <text class="settle-popup__all">全选</text>
              <text class="settle-popup__total">
                合计 <text class="settle-popup__yen">¥{{ formatPrice(settleSelectedAmount) }}</text>
              </text>
            </view>
            <view
              class="settle-popup__btn"
              :class="{ 'settle-popup__btn--disabled': !settleSelectedAmount }"
              @click="confirmSettle"
            >
              {{ settleAllSelected && settleOptions.length > 1 ? '全部结算' : '去结算' }}
            </view>
          </view>
        </view>
      </u-popup>
    </template>
  </view>
</template>

<script setup>
import { DEFAULT_DISH } from '@/common/assets'
import { resolveMediaUrls } from '@/utils/staff.js'
import { ref, reactive, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiDishDetail, apiToggleFavorite } from '@/api/index.js'
import { checkLogin, checkRealname, showToast, formatPrice } from '@/utils/index.js'
import { openShareLink } from '@/utils/shareLink.js'
import { showApiError } from '@/common/mock.js'
import {
  getCartItems,
  mergeCanteenCartItem,
  writeCanteenCheckout,
  itemMatchKey,
  countCanteenCartItems,
  saveCanteenCart,
  clearCanteenCart,
  buildMealSettleOptions,
  MEAL_TYPE_LABEL,
} from '@/utils/canteenCart.js'

const detail = ref({})
const loading = ref(true)
const isFavorite = ref(false)
const qty = ref(1)
const submitting = ref(false)
const selectedSpecs = reactive({})
const mealDate = ref('')
const isStaffView = ref(false)
const mealType = ref('lunch')
const cartCount = ref(0)
const cartList = ref([])
const showCartPopup = ref(false)
const showSettlePopup = ref(false)
const settleOptions = ref([])
const settleSelected = ref({})
let dishId = ''

const cartTotal = computed(() =>
  cartList.value.reduce((sum, i) => sum + (Number(i.price) || 0) * (i.qty || 0), 0),
)

const settleAllSelected = computed(() => {
  const opts = settleOptions.value
  return opts.length > 0 && opts.every((o) => settleSelected.value[o.mealType])
})

const settleSelectedAmount = computed(() =>
  settleOptions.value.reduce(
    (sum, o) => (settleSelected.value[o.mealType] ? sum + o.amount : sum),
    0,
  ),
)

function refreshCart() {
  cartList.value = getCartItems(mealDate.value)
  cartCount.value = countCanteenCartItems(mealDate.value)
}

function mealLabelOf(item) {
  return MEAL_TYPE_LABEL[item?.mealType] || ''
}

const coverImages = computed(() => {
  const urls = resolveMediaUrls(detail.value)
  return urls.map((url) => ({ url }))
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

onLoad((options) => {
  dishId = options?.id || ''
  mealDate.value = options?.mealDate || formatToday()
  mealType.value = options?.mealType || 'lunch'
  isStaffView.value = options?.from === 'staff'
  refreshCart()
  loadDetail()
})

function formatToday() {
  const d = new Date()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${d.getFullYear()}-${m}-${day}`
}

function initSpecs(data) {
  Object.keys(selectedSpecs).forEach((k) => delete selectedSpecs[k])
  if (!data.specs?.length) return
  data.specs.forEach((spec) => {
    const first = spec.options?.find((o) => o.available !== false) || spec.options?.[0]
    if (first) selectedSpecs[spec.name] = first.value
  })
}

async function loadDetail() {
  loading.value = true
  if (!dishId) {
    loading.value = false
    showApiError('菜品参数缺失')
    return
  }
  try {
    const res = await apiDishDetail(dishId)
    if (res.code === 0 && res.data) {
      const data = res.data
      if (!data.images?.length && (data.coverImage || data.image)) {
        data.images = [data.coverImage || data.image]
      }
      // images 若仍是 JSON 字符串，归一成数组，避免详情图不展示
      if (typeof data.images === 'string') {
        data.images = resolveMediaUrls({ images: data.images, coverImage: data.coverImage, image: data.image })
      }
      detail.value = data
      isFavorite.value = data.isFavorite || false
      initSpecs(data)
    } else {
      detail.value = {}
      showApiError(res.msg || '菜品详情加载失败')
    }
  } catch (e) {
    detail.value = {}
    showApiError('菜品详情加载失败')
  } finally {
    loading.value = false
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
  qty.value++
}

function buildCheckoutItem() {
  return {
    id: detail.value.id,
    name: detail.value.name,
    image: coverImages.value[0]?.url || detail.value.coverImage || detail.value.image,
    price: displayPrice.value,
    qty: qty.value,
    specLabel: Object.values(selectedSpecs).join(' / ') || undefined,
    skuId: selectedSku.value?.id,
    mealType: mealType.value,
  }
}

/** 加入餐单：写入当日餐单并刷新角标，留在当前页 */
function addToMeal() {
  if (!checkLogin() || !checkRealname()) return
  if (!detail.value.id || submitting.value) return
  mergeCanteenCartItem(mealDate.value, mealType.value, buildCheckoutItem())
  refreshCart()
  showToast('已加入餐单')
}

/** 点餐单：本页弹层，不跳转 */
function openCartPopup() {
  refreshCart()
  showCartPopup.value = true
}

function persistDishCart() {
  saveCanteenCart(mealDate.value, cartList.value)
  cartCount.value = cartList.value.reduce((sum, i) => sum + (i.qty || 0), 0)
}

function increaseCartItem(item) {
  item.qty++
  persistDishCart()
}

function decreaseCartItem(item) {
  if (item.qty <= 1) {
    const key = itemMatchKey(item)
    cartList.value = cartList.value.filter((i) => itemMatchKey(i) !== key)
    if (!cartList.value.length) showCartPopup.value = false
    persistDishCart()
    return
  }
  item.qty--
  persistDishCart()
}

function clearDishCart() {
  cartList.value = []
  showCartPopup.value = false
  clearCanteenCart(mealDate.value)
  cartCount.value = 0
}

function toggleSettleMeal(mealType) {
  settleSelected.value = {
    ...settleSelected.value,
    [mealType]: !settleSelected.value[mealType],
  }
}

function toggleSettleAll() {
  const on = !settleAllSelected.value
  const next = {}
  settleOptions.value.forEach((o) => {
    next[o.mealType] = on
  })
  settleSelected.value = next
}

function checkoutFromPopup() {
  const opts = buildMealSettleOptions(cartList.value, mealType.value)
  if (!opts.length) return
  if (opts.length === 1) {
    showCartPopup.value = false
    writeCanteenCheckout(mealDate.value, opts[0].mealType, opts[0].items)
    uni.navigateTo({ url: '/pages/confirm-order/index?orderType=canteen' })
    return
  }
  settleOptions.value = opts
  const selected = {}
  opts.forEach((o) => {
    selected[o.mealType] = true
  })
  settleSelected.value = selected
  showCartPopup.value = false
  showSettlePopup.value = true
}

function confirmSettle() {
  const batches = settleOptions.value
    .filter((o) => settleSelected.value[o.mealType])
    .map((o) => ({ mealType: o.mealType, items: o.items }))
  if (!batches.length) {
    showToast('请至少选择一个餐次')
    return
  }
  showSettlePopup.value = false
  writeCanteenCheckout(mealDate.value, batches)
  uni.navigateTo({ url: '/pages/confirm-order/index?orderType=canteen' })
}

function goBack() {
  uni.navigateBack({ fail: () => uni.switchTab({ url: '/pages/service/index' }) })
}

async function toggleFavorite() {
  if (!checkLogin() || !detail.value.id) return
  try {
    const res = await apiToggleFavorite('dish', detail.value.id, {
      targetTitle: detail.value.name,
      targetImage: coverImages.value[0]?.url || detail.value.coverImage,
    })
    if (res.code === 0) {
      isFavorite.value = res.data?.favorited ?? !isFavorite.value
      showToast(isFavorite.value ? '已收藏' : '已取消收藏')
    } else {
      showToast(res.msg || '操作失败')
    }
  } catch (e) {
    showApiError('收藏操作失败')
  }
}

function onShare() {
  if (!detail.value?.id) return showToast('菜品信息未加载')
  openShareLink({
    path: '/pages/canteen/dish',
    query: {
      id: detail.value.id,
      mealDate: mealDate.value || undefined,
      mealType: mealType.value || undefined,
    },
  })
}

/**
 * 立即下单：只结当前这道菜，直接进确认订单（不改动餐单里的其他菜）
 * 加入餐单 / 餐单角标：继续选菜后一起结算
 */
function submitOrder() {
  if (!checkLogin() || !checkRealname()) return
  if (!detail.value.id || submitting.value) return

  submitting.value = true
  try {
    const item = buildCheckoutItem()
    writeCanteenCheckout(mealDate.value, mealType.value, [item])
    uni.navigateTo({ url: '/pages/confirm-order/index?orderType=canteen' })
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.dish-page {
  min-height: 100vh;
  background: $sqx-bg-page;
}

.dish-page--has-footer {
  padding-bottom: calc(120rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(120rpx + env(safe-area-inset-bottom));
}

/* nav · 对齐 mall/product，右侧贴边 */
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
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.94);
  box-shadow: 0 6rpx 20rpx rgba(15, 23, 42, 0.12);
  backdrop-filter: blur(12px);
  flex-shrink: 0;
}
.nav-chip {
  width: 72rpx;
  border-radius: 50%;

  &:active {
    opacity: 0.88;
    transform: scale(0.95);
  }
}
.nav-cluster {
  border-radius: 999rpx;
  padding: 0 6rpx;
  /* 无角标：抵消 contentRight 里的 BADGE_OVERHANG，再贴右一些 */
  margin-right: -10px;
}
.nav-cluster__btn {
  width: 64rpx;
  height: 60rpx;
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

.dish-scroll {
  background: $sqx-bg-page;
  height: 100vh;
}

/* cover · 宽度撑满，高度随图，完整展示 */
.cover-wrap {
  position: relative;
  width: 100%;
  min-height: 280rpx;
  background: #f0f2f5;
  flex-shrink: 0;
}
.cover-placeholder-wrap {
  width: 100%;
  min-height: 280rpx;
  background: #f0f2f5;
}
.cover-image {
  width: 100%;
  display: block;
}

.detail-body {
  padding: $sqx-gap-page;
  margin-top: -24rpx;
  position: relative;
  z-index: 1;
  background: transparent;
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
  margin-bottom: 16rpx;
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
  padding-bottom: 4rpx;
}

.current-price {
  font-size: 52rpx;
  color: $sqx-orange;
  font-weight: 800;
  line-height: 1;
  letter-spacing: -1rpx;
}

.origin-price {
  font-size: 24rpx;
  color: $sqx-text-placeholder;
  text-decoration: line-through;
  margin-left: 10rpx;
  padding-bottom: 6rpx;
}

.dish-name {
  display: block;
  font-size: 34rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  line-height: 1.4;
}

.dish-subtitle {
  display: block;
  margin-top: 10rpx;
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.45;
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: 18rpx;
}

/* spec */
.section-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-body;
  line-height: 1.4;
}
.spec-section {
  margin-bottom: 24rpx;
}
.spec-section .section-title {
  margin-bottom: 20rpx;
}
.spec-group {
  margin-bottom: 20rpx;
}
.spec-group-name {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  display: block;
  margin-bottom: 12rpx;
}
.spec-options {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}
.spec-option {
  padding: 12rpx 28rpx;
  border: 2rpx solid $sqx-border;
  border-radius: 12rpx;
  font-size: 26rpx;
  color: $sqx-text-body;
  background: #f9f9f9;
  &.active {
    border-color: $sqx-brand;
    background: rgba(29, 185, 84, 0.08);
    color: $sqx-brand;
  }
  &.disabled {
    opacity: 0.4;
  }
}
.quantity-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.quantity-row--split {
  margin-top: 4rpx;
  padding-top: 24rpx;
  border-top: 1rpx solid $sqx-border;
}
.quantity-stepper {
  display: flex;
  align-items: center;
  gap: 16rpx;
  background: #f4f6f8;
  border-radius: $sqx-radius-round;
  padding: 4rpx;
}
.step-btn {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);

  &--plus {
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
}

/* nutrition */
.panel > .section-title {
  margin-bottom: 20rpx;
}

.nut-grid {
  display: flex;
  gap: 16rpx;
}

.nut-item {
  flex: 1;
  min-width: 0;
  background: $sqx-brand-light;
  border-radius: 16rpx;
  padding: 20rpx 12rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6rpx;
}

.nut-top {
  display: flex;
  align-items: baseline;
  gap: 4rpx;
}

.nut-value {
  font-size: 32rpx;
  font-weight: 700;
  color: $sqx-brand;
  line-height: 1.1;
}

.nut-unit {
  font-size: 22rpx;
  color: $sqx-text-secondary;
}

.nut-name {
  font-size: 24rpx;
  color: $sqx-text-secondary;
}

.desc-head {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 20rpx;
}

.desc-head__bar {
  width: 8rpx;
  height: 28rpx;
  border-radius: 8rpx;
  background: $sqx-brand;
  flex-shrink: 0;
}

.rich-content {
  display: block;
  max-width: 100%;
  overflow: hidden;
  overflow-wrap: anywhere;
  word-break: break-word;
  font-size: 28rpx;
  color: $sqx-text-body;
  line-height: 1.65;
}
.rich-content :deep(img),
.rich-content :deep(image),
.rich-content :deep(table) {
  max-width: 100% !important;
  height: auto !important;
}

.footer-placeholder {
  height: calc(120rpx + constant(safe-area-inset-bottom));
  height: calc(120rpx + env(safe-area-inset-bottom));
}

/* footer · 对齐商城详情：浅底购物车 + 主次胶囊 */
.footer-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(255, 255, 255, 0.96);
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 14rpx $sqx-gap-page;
  padding-bottom: calc(14rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(14rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
  border-top: 1rpx solid rgba(0, 0, 0, 0.04);
  box-shadow: 0 -8rpx 28rpx rgba(15, 23, 42, 0.06);
  z-index: 99;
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
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: #f3f5f7;
  display: flex;
  align-items: center;
  justify-content: center;
}

.footer-icon__badge {
  position: absolute;
  top: -6rpx;
  right: -8rpx;
  min-width: 32rpx;
  height: 32rpx;
  padding: 0 6rpx;
  border-radius: $sqx-radius-md;
  background: $sqx-danger;
  color: #fff;
  font-size: 18rpx;
  font-weight: 600;
  line-height: 32rpx;
  text-align: center;
  border: 2rpx solid #fff;
  box-sizing: border-box;
}

.footer-icon__label {
  font-size: 22rpx;
  color: $sqx-text-secondary;
  line-height: 1.2;
}

.footer-ctas {
  flex: 1;
  min-width: 0;
  display: flex;
  height: 84rpx;
  border-radius: $sqx-radius-round;
  overflow: hidden;
}

.add-meal-btn,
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

.add-meal-btn {
  background: linear-gradient(135deg, #ff9a3c 0%, #ff6b00 100%);
}

.buy-btn {
  flex: 1.15;
  background: linear-gradient(135deg, #2fd16a 0%, #1db954 100%);
}

.cart-popup {
  background: $sqx-bg-card;
  border-radius: $sqx-radius-xl $sqx-radius-xl 0 0;
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
}

.cart-popup-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: $sqx-padding-card $sqx-padding-card 20rpx;
}

.cart-popup-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
}

.cart-popup-clear {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.cart-popup-list {
  max-height: 600rpx;
}

.cart-popup-empty {
  padding: 48rpx;
  text-align: center;
  font-size: 26rpx;
  color: $sqx-text-placeholder;
}

.cart-popup-item {
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 16rpx $sqx-padding-card;
}

.cart-popup-img {
  width: 96rpx;
  height: 96rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
}

.cart-popup-info {
  flex: 1;
  min-width: 0;
}

.cart-popup-name {
  font-size: 28rpx;
  color: $sqx-text-body;
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.cart-popup-meal {
  font-size: 22rpx;
  color: $sqx-text-secondary;
  display: block;
  margin-top: 4rpx;
}

.cart-popup-price {
  font-size: 28rpx;
  color: $sqx-orange;
  font-weight: 600;
  display: block;
  margin-top: 6rpx;
}

.cart-popup-stepper {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.cart-popup-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx $sqx-padding-card;
  border-top: 1rpx solid $sqx-border;
}

.cart-popup-total {
  font-size: 28rpx;
  color: $sqx-text-body;
}

.price-highlight {
  color: $sqx-orange;
  font-weight: 700;
}

.cart-popup-confirm {
  background: $sqx-brand-gradient;
  color: #fff;
  font-size: 28rpx;
  font-weight: 600;
  padding: 16rpx 40rpx;
  border-radius: 50rpx;
}

.settle-popup {
  background: $sqx-bg-card;
  border-radius: 28rpx 28rpx 0 0;
  padding: 32rpx $sqx-gap-page 24rpx;
  padding-bottom: calc(24rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
}

.settle-popup__head {
  margin-bottom: 24rpx;
}

.settle-popup__title {
  display: block;
  font-size: 34rpx;
  font-weight: 800;
  color: $sqx-text-primary;
  margin-bottom: 8rpx;
}

.settle-popup__sub {
  display: block;
  font-size: 24rpx;
  color: $sqx-text-secondary;
  line-height: 1.4;
}

.settle-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 24rpx 20rpx;
  margin-bottom: 12rpx;
  border-radius: 20rpx;
  background: #f5f7f9;
  border: 2rpx solid transparent;
  box-sizing: border-box;

  &--on {
    background: $sqx-brand-light;
    border-color: rgba(29, 185, 84, 0.35);
  }
}

.settle-row__check {
  flex-shrink: 0;
  width: 48rpx;
  height: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;

  :deep(.u-icon),
  :deep(.u-icon__icon) {
    font-size: 44rpx !important;
    line-height: 1 !important;
  }
}

.settle-row__body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.settle-row__name {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
}

.settle-row__meta {
  font-size: 24rpx;
  color: $sqx-text-secondary;
}

.settle-row__price {
  font-size: 32rpx;
  font-weight: 700;
  color: $sqx-orange;
  flex-shrink: 0;
}

.settle-popup__foot {
  margin-top: 20rpx;
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.settle-popup__sum {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 8rpx;

  :deep(.u-icon),
  :deep(.u-icon__icon) {
    font-size: 40rpx !important;
    line-height: 1 !important;
  }
}

.settle-popup__all {
  font-size: 26rpx;
  color: $sqx-text-body;
  font-weight: 600;
}

.settle-popup__total {
  margin-left: 8rpx;
  font-size: 24rpx;
  color: $sqx-text-secondary;
}

.settle-popup__yen {
  font-size: 32rpx;
  font-weight: 800;
  color: $sqx-orange;
}

.settle-popup__btn {
  flex-shrink: 0;
  height: 88rpx;
  padding: 0 44rpx;
  border-radius: 50rpx;
  background: $sqx-brand-gradient;
  color: #fff;
  font-size: 28rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;

  &--disabled {
    opacity: 0.45;
  }
}
</style>

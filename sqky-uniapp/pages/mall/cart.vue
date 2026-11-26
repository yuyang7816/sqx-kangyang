<template>
  <view class="page-container">
    <sqx-nav-bar title="购物车" bg="#effaf3">
      <template v-if="cartList.length" #right>
        <view class="nav-edit-btn" @click.stop="toggleEditMode">{{ editMode ? '完成' : '编辑' }}</view>
      </template>
    </sqx-nav-bar>

    <!-- block: empty -->
    <view v-if="!cartList.length" class="block-empty">
      <view class="empty-panel">
        <view class="empty-icon-well">
          <sqx-glyph name="cart" :size="72" />
        </view>
        <text class="empty-title">购物车还是空的</text>
        <text class="empty-desc">去商城挑点喜欢的吧</text>
        <view class="empty-btn" @click="goMall">去逛逛</view>
      </view>
    </view>

    <view v-else class="cart-body">
      <!-- meta -->
      <view class="list-meta">
        <text class="list-meta__count">共 {{ cartList.length }} 件商品</text>
        <text v-if="invalidItems.length" class="list-meta__hint"
          >含 {{ invalidItems.length }} 件失效</text
        >
      </view>

      <!-- block: cart-list -->
      <view v-if="validItems.length" class="cart-panel">
        <view
          v-for="(item, index) in validItems"
          :key="item.id"
          class="cart-row"
          :class="{ 'cart-row--last': index === validItems.length - 1 }"
        >
          <view class="check-hit" @click="toggleCheck(item)">
            <view class="check-dot" :class="{ 'check-dot--on': item.checked }">
              <u-icon v-if="item.checked" name="checkmark" color="#fff" size="14" />
            </view>
          </view>

          <view class="prod-thumb" @click="goProduct(item)">
            <sqx-image :src="item.image || DEFAULT_PLACEHOLDER" mode="aspectFill" />
          </view>

          <view class="prod-main">
            <text class="prod-name" @click="goProduct(item)">{{ item.name }}</text>
            <view v-if="item.sku" class="sku-chip">
              <text class="sku-chip__text">{{ item.sku }}</text>
            </view>
            <view class="prod-foot">
              <view class="price-wrap">
                <text class="price-symbol">¥</text>
                <text class="price-int">{{ priceParts(item.price).int }}</text>
                <text v-if="priceParts(item.price).dec" class="price-dec"
                  >.{{ priceParts(item.price).dec }}</text
                >
              </view>
              <view class="qty-stepper">
                <view
                  class="qty-btn"
                  :class="{ disabled: item.quantity <= 1 }"
                  @click="decreaseQty(item)"
                >
                  <u-icon name="minus" color="#333" size="12" />
                </view>
                <text class="qty-num">{{ item.quantity }}</text>
                <view class="qty-btn qty-btn--plus" @click="increaseQty(item)">
                  <u-icon name="plus" color="#fff" size="12" />
                </view>
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- block: invalid-list -->
      <view v-if="invalidItems.length" class="invalid-block">
        <view class="invalid-head">
          <view class="invalid-head__left">
            <view class="invalid-bar" />
            <text class="invalid-title">失效商品</text>
          </view>
          <text class="invalid-clear" @click="clearInvalid">清空</text>
        </view>

        <view class="cart-panel cart-panel--muted">
          <view
            v-for="(item, index) in invalidItems"
            :key="item.id"
            class="cart-row cart-row--invalid"
            :class="{ 'cart-row--last': index === invalidItems.length - 1 }"
          >
            <view v-if="editMode" class="check-hit" @click="toggleCheck(item)">
              <view class="check-dot" :class="{ 'check-dot--on': item.checked }">
                <u-icon v-if="item.checked" name="checkmark" color="#fff" size="14" />
              </view>
            </view>
            <view v-else class="check-hit check-hit--ghost" />

            <view class="prod-thumb prod-thumb--dim">
              <sqx-image :src="item.image || DEFAULT_PLACEHOLDER" mode="aspectFill" />
              <view class="invalid-badge">
                <text class="invalid-badge__text">{{ item.invalidReason || '失效' }}</text>
              </view>
            </view>

            <view class="prod-main">
              <text class="prod-name prod-name--dim">{{ item.name }}</text>
              <view v-if="item.sku" class="sku-chip sku-chip--dim">
                <text class="sku-chip__text">{{ item.sku }}</text>
              </view>
              <view class="prod-foot">
                <view class="price-wrap price-wrap--dim">
                  <text class="price-symbol">¥</text>
                  <text class="price-int">{{ priceParts(item.price).int }}</text>
                  <text v-if="priceParts(item.price).dec" class="price-dec"
                    >.{{ priceParts(item.price).dec }}</text
                  >
                </view>
                <text class="invalid-tip">{{ item.invalidReason || '商品失效' }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view class="footer-spacer" />
    </view>

    <!-- block: checkout bar -->
    <view v-if="showPayBar" class="checkout-bar">
      <view class="checkout-bar__select" @click="toggleAll">
        <view class="check-dot" :class="{ 'check-dot--on': allChecked }">
          <u-icon v-if="allChecked" name="checkmark" color="#fff" size="14" />
        </view>
        <text class="checkout-bar__all">全选</text>
      </view>

      <template v-if="!editMode && validItems.length">
        <view class="checkout-bar__total">
          <text class="checkout-bar__label">合计</text>
          <view class="checkout-bar__price">
            <text class="checkout-bar__symbol">¥</text>
            <text class="checkout-bar__int">{{ totalParts.int }}</text>
            <text v-if="totalParts.dec" class="checkout-bar__dec">.{{ totalParts.dec }}</text>
          </view>
        </view>
        <view
          class="checkout-bar__cta"
          :class="{ 'checkout-bar__cta--disabled': !checkedCount }"
          @click="goCheckout"
        >
          去结算{{ checkedCount ? `(${checkedCount})` : '' }}
        </view>
      </template>

      <view
        v-else-if="editMode"
        class="checkout-bar__cta checkout-bar__cta--danger"
        :class="{ 'checkout-bar__cta--disabled': !hasChecked }"
        @click="deleteSelected"
      >
        删除选中{{ hasChecked ? `(${editCheckedItems.length})` : '' }}
      </view>
    </view>
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { apiCartList, apiUpdateCart, apiDeleteCart } from '@/api/index.js'
import { formatPrice, showToast, checkLogin } from '@/utils/index.js'
import { cartTotalQty, mapCartItem } from '@/utils/mallOrder.js'
import { setCartCount } from '@/store/index.js'

const cartList = ref([])
const editMode = ref(false)

const validItems = computed(() => cartList.value.filter((i) => !i.invalid))
const invalidItems = computed(() => cartList.value.filter((i) => i.invalid))

const selectableItems = computed(() => (editMode.value ? cartList.value : validItems.value))

const allChecked = computed(() => {
  const items = selectableItems.value
  return items.length > 0 && items.every((i) => i.checked)
})

const checkedItems = computed(() => validItems.value.filter((i) => i.checked))
const editCheckedItems = computed(() => cartList.value.filter((i) => i.checked))
const hasChecked = computed(() => editCheckedItems.value.length > 0)

const checkedCount = computed(() => checkedItems.value.reduce((a, b) => a + b.quantity, 0))

const totalPrice = computed(() =>
  checkedItems.value.reduce((a, b) => a + b.price * b.quantity, 0).toFixed(2)
)

const totalParts = computed(() => priceParts(totalPrice.value))

const showPayBar = computed(() => {
  if (!cartList.value.length) return false
  if (editMode.value) return true
  return validItems.value.length > 0
})

function priceParts(price) {
  const [int, dec] = formatPrice(price).split('.')
  return { int, dec }
}

const loadCart = async () => {
  if (!checkLogin()) return
  try {
    const res = await apiCartList()
    if (res.code === 0) {
      cartList.value = (res.data || []).map(mapCartItem)
      setCartCount(cartTotalQty(cartList.value))
    }
  } catch (e) {
    showToast('加载购物车失败')
  }
}

onShow(loadCart)

const toggleEditMode = () => {
  editMode.value = !editMode.value
  if (!editMode.value) {
    cartList.value.forEach((i) => {
      if (i.invalid) i.checked = false
    })
  }
}

const toggleCheck = (item) => {
  if (!editMode.value && item.invalid) return
  item.checked = !item.checked
}

const toggleAll = () => {
  const newVal = !allChecked.value
  selectableItems.value.forEach((i) => {
    i.checked = newVal
  })
}

const decreaseQty = async (item) => {
  if (item.invalid || item.quantity <= 1) return
  item.quantity--
  try {
    await apiUpdateCart(item.id, item.quantity)
    setCartCount(cartTotalQty(cartList.value))
  } catch (e) {
    item.quantity++
    showToast('更新失败')
  }
}

const increaseQty = async (item) => {
  if (item.invalid) return
  item.quantity++
  try {
    await apiUpdateCart(item.id, item.quantity)
    setCartCount(cartTotalQty(cartList.value))
  } catch (e) {
    item.quantity--
    showToast('更新失败')
  }
}

const deleteSelected = async () => {
  const ids = editCheckedItems.value.map((i) => i.id)
  if (!ids.length) return showToast('请先选中商品')
  try {
    const res = await apiDeleteCart(ids)
    if (res.code === 0) {
      cartList.value = cartList.value.filter((i) => !i.checked)
      setCartCount(cartTotalQty(cartList.value))
      showToast('删除成功', 'success')
      if (!cartList.value.length) editMode.value = false
    } else {
      showToast(res.msg || '删除失败')
    }
  } catch (e) {
    showToast('删除失败')
  }
}

const clearInvalid = async () => {
  const ids = invalidItems.value.map((i) => i.id)
  if (!ids.length) return
  try {
    const res = await apiDeleteCart(ids)
    if (res.code === 0) {
      cartList.value = cartList.value.filter((i) => !i.invalid)
      setCartCount(cartTotalQty(cartList.value))
      showToast('已清空失效商品', 'success')
    } else {
      showToast(res.msg || '操作失败')
    }
  } catch (e) {
    showToast('操作失败')
  }
}

const goCheckout = () => {
  if (!checkLogin()) return
  if (!checkedItems.value.length) return showToast('请选择商品')
  const cartIds = checkedItems.value.map((i) => i.id).join(',')
  uni.navigateTo({ url: `/pages/confirm-order/index?type=cart&cartIds=${cartIds}` })
}

const goMall = () => {
  uni.switchTab({ url: '/pages/mall/index' })
}

const goProduct = (item) => {
  const id = item.productId || item.goodsId
  if (!id) return
  uni.navigateTo({ url: `/pages/mall/product?id=${id}` })
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.page-container {
  min-height: 100vh;
  box-sizing: border-box;
  background: $sqx-bg-page;

  :deep(.sqx-nav-bar__side--right) {
    width: auto;
    min-width: 120rpx;
    height: 100%;
    padding-right: 0;
    align-items: center;
  }
}

.nav-edit-btn {
  /* 无角标：抵消 contentRight 里的 BADGE_OVERHANG，再贴右一些 */
  margin-right: -10px;
  /* 与标题光学对齐，略往下 */
  margin-top: 6rpx;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  height: $sqx-btn-h-md;
  padding: 0 $sqx-btn-px-md;
  border-radius: $sqx-radius-round;
  background: $sqx-brand-light;
  color: $sqx-brand-dark;
  border: 1rpx solid rgba(29, 185, 84, 0.22);
  font-size: $sqx-btn-fs-md;
  font-weight: 600;
  line-height: 1;
  white-space: nowrap;
  flex-shrink: 0;

  &:active {
    opacity: 0.85;
  }
}

.block-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 70vh;
  padding: 80rpx $sqx-gap-page;
}

.empty-panel {
  width: 100%;
  max-width: 560rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 64rpx 40rpx 56rpx;
  background: $sqx-bg-card;
  border-radius: 32rpx;
  box-shadow: 0 8rpx 28rpx rgba(15, 23, 42, 0.04);
}

.empty-icon-well {
  width: 128rpx;
  height: 128rpx;
  border-radius: 50%;
  background: $sqx-brand-light;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 28rpx;
}

.empty-title {
  font-size: 32rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  line-height: 1.3;
}

.empty-desc {
  margin-top: 12rpx;
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.4;
}

.empty-btn {
  margin-top: 40rpx;
  min-width: 240rpx;
  height: $sqx-btn-h-lg;
  padding: 0 48rpx;
  border-radius: $sqx-radius-round;
  background: linear-gradient(135deg, #2fd16a 0%, #1db954 100%);
  color: #fff;
  font-size: 30rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10rpx 24rpx rgba(29, 185, 84, 0.28);

  &:active {
    opacity: 0.9;
    transform: scale(0.98);
  }
}

.cart-body {
  padding-bottom: 8rpx;
}

.list-meta {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  padding: 20rpx 32rpx 12rpx;
}

.list-meta__count {
  font-size: 24rpx;
  color: $sqx-text-secondary;
  letter-spacing: 0.5rpx;
}

.list-meta__hint {
  font-size: 22rpx;
  color: $sqx-text-placeholder;
}

.cart-panel {
  margin: 0 $sqx-gap-page;
  background: $sqx-bg-card;
  border-radius: 28rpx;
  padding: 8rpx 0;
  box-shadow: 0 8rpx 28rpx rgba(15, 23, 42, 0.04);
  overflow: hidden;

  &--muted {
    opacity: 0.96;
  }
}

.cart-row {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  padding: 24rpx 24rpx 24rpx 12rpx;
  position: relative;

  &:not(.cart-row--last)::after {
    content: '';
    position: absolute;
    left: 84rpx;
    right: 24rpx;
    bottom: 0;
    height: 1rpx;
    background: rgba(0, 0, 0, 0.04);
  }

  &--invalid {
    opacity: 0.92;
  }
}

.check-hit {
  width: 64rpx;
  height: 160rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;

  &--ghost {
    pointer-events: none;
  }
}

.check-dot {
  width: 32rpx;
  height: 32rpx;
  border-radius: 50%;
  border: 2rpx solid #c8ccd4;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  transition: background 0.15s ease, border-color 0.15s ease;

  &--on {
    background: $sqx-brand;
    border-color: $sqx-brand;
    box-shadow: 0 2rpx 6rpx rgba(29, 185, 84, 0.18);
  }
}

.prod-thumb {
  position: relative;
  width: 160rpx;
  height: 160rpx;
  border-radius: 20rpx;
  overflow: hidden;
  flex-shrink: 0;
  background: #f0f2f5;

  &--dim {
    opacity: 0.55;
  }
}

.invalid-badge {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 8rpx 0;
  background: rgba(34, 34, 34, 0.55);
  display: flex;
  align-items: center;
  justify-content: center;
}

.invalid-badge__text {
  font-size: 20rpx;
  color: #fff;
  font-weight: 600;
}

.prod-main {
  flex: 1;
  min-width: 0;
  min-height: 160rpx;
  display: flex;
  flex-direction: column;
  padding-top: 2rpx;
}

.prod-name {
  font-size: 28rpx;
  font-weight: 600;
  color: $sqx-text-primary;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;

  &--dim {
    color: $sqx-text-secondary;
    font-weight: 500;
  }
}

.sku-chip {
  align-self: flex-start;
  margin-top: 12rpx;
  max-width: 100%;
  padding: 6rpx 14rpx;
  border-radius: $sqx-radius-round;
  background: #f4f6f8;

  &--dim {
    background: #f0f0f0;
  }
}

.sku-chip__text {
  font-size: 22rpx;
  color: $sqx-text-secondary;
  line-height: 1.2;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 320rpx;
  display: block;
}

.prod-foot {
  margin-top: auto;
  padding-top: 16rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12rpx;
}

.price-wrap {
  display: flex;
  align-items: flex-end;
  min-width: 0;

  &--dim {
    opacity: 0.55;

    .price-symbol,
    .price-int,
    .price-dec {
      color: $sqx-text-secondary;
      text-decoration: line-through;
    }
  }
}

.price-symbol {
  font-size: 22rpx;
  font-weight: 700;
  color: $sqx-orange;
  line-height: 1.2;
  padding-bottom: 4rpx;
}

.price-int {
  font-size: 36rpx;
  font-weight: 800;
  color: $sqx-orange;
  line-height: 1;
  letter-spacing: -0.5rpx;
}

.price-dec {
  font-size: 22rpx;
  font-weight: 700;
  color: $sqx-orange;
  line-height: 1.2;
  padding-bottom: 4rpx;
}

.qty-stepper {
  display: flex;
  align-items: center;
  gap: 8rpx;
  background: #f4f6f8;
  border-radius: $sqx-radius-round;
  padding: 4rpx;
  flex-shrink: 0;
}

.qty-btn {
  width: 40rpx;
  height: 40rpx;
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

  &:active:not(.disabled) {
    transform: scale(0.94);
  }
}

.qty-num {
  min-width: 32rpx;
  text-align: center;
  font-size: 26rpx;
  font-weight: 700;
  color: $sqx-text-body;
  line-height: 1;
}

.invalid-block {
  margin-top: 28rpx;
}

.invalid-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32rpx 16rpx;
}

.invalid-head__left {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.invalid-bar {
  width: 6rpx;
  height: 24rpx;
  border-radius: 6rpx;
  background: #c5c8ce;
}

.invalid-title {
  font-size: 28rpx;
  font-weight: 700;
  color: $sqx-text-body;
}

.invalid-clear {
  font-size: 24rpx;
  color: $sqx-text-secondary;
  padding: 8rpx 0 8rpx 16rpx;
}

.invalid-tip {
  font-size: 22rpx;
  color: $sqx-text-placeholder;
  flex-shrink: 0;
}

.footer-spacer {
  height: calc(140rpx + constant(safe-area-inset-bottom));
  height: calc(140rpx + env(safe-area-inset-bottom));
}

.checkout-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 99;
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 14rpx 24rpx;
  padding-bottom: calc(14rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(14rpx + env(safe-area-inset-bottom));
  background: rgba(255, 255, 255, 0.96);
  border-top: 1rpx solid rgba(0, 0, 0, 0.04);
  box-shadow: 0 -8rpx 28rpx rgba(15, 23, 42, 0.06);
  backdrop-filter: blur(12px);
  box-sizing: border-box;
}

.checkout-bar__select {
  display: flex;
  align-items: center;
  gap: 10rpx;
  flex-shrink: 0;
  padding: 8rpx 4rpx;
}

.checkout-bar__all {
  font-size: 26rpx;
  color: $sqx-text-body;
  font-weight: 500;
}

.checkout-bar__total {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: center;
  gap: 2rpx;
  padding-right: 4rpx;
}

.checkout-bar__label {
  font-size: 22rpx;
  color: $sqx-text-secondary;
  line-height: 1.2;
}

.checkout-bar__price {
  display: flex;
  align-items: flex-end;
}

.checkout-bar__symbol {
  font-size: 22rpx;
  font-weight: 700;
  color: $sqx-orange;
  line-height: 1.2;
  padding-bottom: 4rpx;
}

.checkout-bar__int {
  font-size: 40rpx;
  font-weight: 800;
  color: $sqx-orange;
  line-height: 1;
  letter-spacing: -1rpx;
}

.checkout-bar__dec {
  font-size: 22rpx;
  font-weight: 700;
  color: $sqx-orange;
  line-height: 1.2;
  padding-bottom: 4rpx;
}

.checkout-bar__cta {
  min-width: 220rpx;
  height: 84rpx;
  padding: 0 28rpx;
  border-radius: $sqx-radius-round;
  background: linear-gradient(135deg, #2fd16a 0%, #1db954 100%);
  color: #fff;
  font-size: 28rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 8rpx 20rpx rgba(29, 185, 84, 0.28);

  &:active:not(.checkout-bar__cta--disabled) {
    opacity: 0.92;
    transform: scale(0.98);
  }

  &--danger {
    flex: 1;
    min-width: 0;
    background: linear-gradient(135deg, #ff6b6b 0%, #ff4444 100%);
    box-shadow: 0 8rpx 20rpx rgba(255, 68, 68, 0.22);
  }

  &--disabled {
    opacity: 0.45;
    box-shadow: none;
  }
}
</style>

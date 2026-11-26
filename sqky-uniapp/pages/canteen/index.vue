<template>
  <view class="canteen-page">
  <sqx-nav-bar title="食堂订餐" />

    <!-- block: date-tabs · date-selector -->
    <view class="block-date-tabs">
      <scroll-view scroll-x class="date-scroll" :scroll-left="dateScrollLeft" :show-scrollbar="false">
        <view class="date-list">
          <view
            v-for="(item, idx) in dates"
            :key="idx"
            class="date-item"
            :class="{ 'date-item--active': selectedDate === item.value }"
            @click="selectDate(item.value)"
          >
            <text class="date-week">{{ item.week }}</text>
            <text class="date-day">{{ item.day }}</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- block: meal-type · segment -->
    <view class="block-meal-type">
      <u-tabs
        :list="mealTabList"
        :current="mealTabIndex"
        v-bind="tabProps"
        :scrollable="false"
        @change="onMealTabChange"
      />
    </view>

    <view class="block-pickup-tip">
      <text class="pickup-tip-text">下单后请到食堂出示核销码取餐</text>
    </view>

    <!-- block: category-chips · 全部/热菜/凉菜/主食/汤品 -->
    <view class="block-category">
      <sqx-chip-scroll
        :items="categoryList"
        :active-key="selectedCategory"
        label-key="name"
        value-key="id"
        @change="onCategoryChange"
      />
    </view>

    <!-- block: menu-list · dish-card-list -->
    <view
      class="block-menu-list"
      :class="{ 'block-menu-list--has-cart': cart.length > 0 }"
    >
      <view v-if="dishes.length === 0 && !loading" class="menu-empty">
        <sqx-empty text="暂无菜品" icon="🍽️" />
      </view>
      <view v-else class="dish-grid">
        <view
          v-for="dish in dishes"
          :key="dish.id"
          class="dish-card-wrap"
          @click="goDishDetail(dish.id)"
        >
          <sqx-card padding="sm" :radius="20" :shadow="true" class="dish-card">
            <view class="dish-img-wrap">
              <sqx-image class="dish-img" :src="dish.image || DEFAULT_DISH" mode="aspectFit" />
              <view v-if="dish.soldOut" class="dish-sold-mask">
                <sqx-tag text="已售罄" type="gray" size="sm" />
              </view>
            </view>
            <view class="dish-info">
              <text class="dish-name">{{ dish.name }}</text>
              <view v-if="dish.tags?.length" class="dish-tags">
                <sqx-tag
                  v-for="tag in dish.tags"
                  :key="tag"
                  :text="tag"
                  type="green"
                  size="sm"
                />
              </view>
              <text class="dish-price">¥{{ formatPrice(dish.price) }}</text>
            </view>
            <view
              class="dish-add-btn"
              :class="{ 'dish-add-btn--disabled': dish.soldOut }"
              @click.stop="!dish.soldOut && addToCart(dish)"
            >
              <image
                class="dish-add-btn__icon"
                src="/static/icons/add-cart.png"
                mode="aspectFit"
              />
            </view>
          </sqx-card>
        </view>
      </view>
      <view v-if="loading" class="loading-tip">
        <u-loading-icon color="var(--sqx-brand)"></u-loading-icon>
      </view>
      <view v-if="noMore && dishes.length > 0" class="no-more">已加载全部</view>
      <view class="scroll-bottom-spacer"></view>
    </view>

    <!-- block: cart-bar · mini-cart -->
    <view v-if="cart.length > 0" class="block-cart-bar">
      <view class="cart-left" @click="showCartPopup = true">
        <view class="cart-icon-wrap">
          <u-icon name="shopping-cart" color="#fff" size="48"></u-icon>
          <view class="cart-badge">{{ totalCount }}</view>
        </view>
        <view class="cart-info">
          <text class="cart-count">已选{{ totalCount }}份</text>
          <text class="cart-total">
            合计<text class="cart-price">¥{{ formatPrice(totalPrice) }}</text>
          </text>
        </view>
      </view>
      <view class="cart-btn" @click="goConfirmOrder">去结算</view>
    </view>

    <!-- 购物车弹出层 -->
    <u-popup v-model:show="showCartPopup" mode="bottom" :safe-area-inset-bottom="true" border-radius="24">
      <view class="cart-popup">
        <view class="cart-popup-header">
          <text class="cart-popup-title">已选餐品</text>
          <text class="cart-popup-clear" @click="clearCart">清空</text>
        </view>
        <scroll-view scroll-y class="cart-popup-list">
          <view v-for="item in cart" :key="`${item.id}-${item.mealType}-${item.specLabel || ''}`" class="cart-popup-item">
            <sqx-image class="cart-popup-img" :src="item.image" mode="aspectFill" />
            <view class="cart-popup-info">
              <text class="cart-popup-name">{{ item.name }}</text>
              <text v-if="mealLabelOf(item)" class="cart-popup-meal">{{ mealLabelOf(item) }}</text>
              <text class="cart-popup-price">¥{{ formatPrice(item.price) }}</text>
            </view>
            <view class="cart-popup-stepper">
              <view class="step-btn" @click="decreaseCart(item)">
                <u-icon name="minus" size="16" :color="item.qty <= 1 ? '#ccc' : '#333'"></u-icon>
              </view>
              <text class="step-num">{{ item.qty }}</text>
              <view class="step-btn" @click="increaseCart(item)">
                <u-icon name="plus" size="16" color="var(--sqx-brand)"></u-icon>
              </view>
            </view>
          </view>
        </scroll-view>
        <view class="cart-popup-footer">
          <text class="cart-popup-total">
            合计：<text class="price-highlight">¥{{ formatPrice(totalPrice) }}</text>
          </text>
          <view class="cart-popup-confirm" @click="goConfirmOrder">去结算</view>
        </view>
      </view>
    </u-popup>

    <!-- 结算餐次选择：支持多选 / 全部结算 -->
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
  </view>
</template>

<script setup>
import { DEFAULT_DISH } from '@/common/assets'
import { ref, computed } from 'vue'
import { onPullDownRefresh, onReachBottom, onShow } from '@dcloudio/uni-app'
import { useCommunityBind } from '@/composables/useCommunityBind.js'
import { apiCanteenMenu } from '@/api/index.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import { showToast, formatPrice } from '@/utils/index.js'
import { UVIEW_TAB_PROPS } from '@/styles/shell-tokens.js'
import {
  loadCanteenCart,
  saveCanteenCart,
  clearCanteenCart,
  writeCanteenCheckout,
  buildMealSettleOptions,
  MEAL_TYPE_LABEL,
  itemMatchKey,
} from '@/utils/canteenCart.js'

const { communityId } = useCommunityBind()
const tabProps = UVIEW_TAB_PROPS

function generateDates(days) {
  const result = []
  const weeks = ['日', '一', '二', '三', '四', '五', '六']
  const now = new Date()
  for (let i = 0; i < days; i++) {
    const d = new Date(now)
    d.setDate(now.getDate() + i)
    const month = d.getMonth() + 1
    const day = d.getDate()
    const week = weeks[d.getDay()]
    const value = `${d.getFullYear()}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`
    result.push({
      week: i === 0 ? '今天' : `周${week}`,
      day: `${month}/${day}`,
      value,
    })
  }
  return result
}

const dates = ref(generateDates(7))
const selectedDate = ref(dates.value[0]?.value || '')
const dateScrollLeft = ref(0)

/**
 * 餐次 Tab（canteenTabsStatic=true）
 * GET /app/canteen/menu 按 date+meal 查每日排菜；meal 对齐 canteen_daily_menu.meal_type / canteen_dish.meal_type。
 */
const CANTEEN_MEAL_TABS_STATIC = [
  { label: '早餐', value: 'breakfast' },
  { label: '午餐', value: 'lunch' },
  { label: '晚餐', value: 'dinner' },
]
const mealTabList = CANTEEN_MEAL_TABS_STATIC.map((t) => ({ name: t.label }))
const mealValues = CANTEEN_MEAL_TABS_STATIC.map((t) => t.value)
/** 默认午餐（主用餐次） */
const mealTabIndex = ref(1)
const selectedMeal = ref('lunch')

/** 分类 Chip；筛选值对齐 canteen_dish.category（hot/cold/staple/soup） */
const categoryList = [
  { id: '', name: '全部' },
  { id: 'hot', name: '热菜' },
  { id: 'cold', name: '凉菜' },
  { id: 'staple', name: '主食' },
  { id: 'soup', name: '汤品' },
]
const selectedCategory = ref('')

const dishes = ref([])
const loading = ref(false)
const noMore = ref(false)
const page = ref(1)
const pageSize = PAGE_LIMIT

const cart = ref([])
const showCartPopup = ref(false)
const showSettlePopup = ref(false)
const settleOptions = ref([])
const settleSelected = ref({})

const totalCount = computed(() => cart.value.reduce((sum, i) => sum + i.qty, 0))
const totalPrice = computed(() => cart.value.reduce((sum, i) => sum + i.price * i.qty, 0))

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

async function loadDishes(reset = false) {
  if (loading.value || (!reset && noMore.value)) return
  loading.value = true
  try {
    await withListLoading(async () => {
      const res = await apiCanteenMenu({
        date: selectedDate.value,
        meal: selectedMeal.value,
        category: selectedCategory.value || undefined,
        page: page.value,
        limit: pageSize,
        pageSize,
        communityId: communityId.value,
      })
      const list = res.data?.list || []
      if (reset) {
        dishes.value = list
      } else {
        dishes.value.push(...list)
      }
      if (list.length < pageSize) noMore.value = true
      page.value++
    })
  } catch (e) {
    showToast('加载失败')
  } finally {
    loading.value = false
  }
}

function selectDate(val) {
  if (selectedDate.value === val) return
  selectedDate.value = val
  showCartPopup.value = false
  syncCartFromStorage()
  resetAndLoad()
}

function onMealTabChange(e) {
  const idx = typeof e === 'object' ? e.index : e
  if (mealTabIndex.value === idx) return
  mealTabIndex.value = idx
  selectedMeal.value = mealValues[idx]
  // 餐单按日统一，切换早/午/晚不改购物车内容
  resetAndLoad()
}

function onCategoryChange(e) {
  selectedCategory.value = e.value ?? ''
  resetAndLoad()
}

function persistCart() {
  saveCanteenCart(selectedDate.value, cart.value)
}

function syncCartFromStorage() {
  const stored = loadCanteenCart(selectedDate.value)
  cart.value = (stored.items || []).map((i) => ({ ...i }))
}

/** 清空当日整份餐单 */
function clearCartSilent() {
  cart.value = []
  showCartPopup.value = false
  clearCanteenCart(selectedDate.value)
}

function resetAndLoad() {
  page.value = 1
  noMore.value = false
  loadDishes(true)
}

onReachBottom(() => {
  loadDishes()
})

async function onRefresh() {
  page.value = 1
  noMore.value = false
  await loadDishes(true)
}

function goDishDetail(id) {
  uni.navigateTo({
    url: `/pages/canteen/dish?id=${id}&mealDate=${selectedDate.value}&mealType=${selectedMeal.value}`,
  })
}

function addToCart(dish) {
  const line = { ...dish, qty: 1, mealType: selectedMeal.value }
  const key = itemMatchKey(line)
  const exist = cart.value.find((i) => itemMatchKey(i) === key)
  if (exist) {
    exist.qty++
  } else {
    cart.value.push(line)
  }
  persistCart()
  showToast('已加入餐单')
}

function increaseCart(item) {
  item.qty++
  persistCart()
}

function decreaseCart(item) {
  if (item.qty <= 1) {
    const key = itemMatchKey(item)
    cart.value = cart.value.filter((i) => itemMatchKey(i) !== key)
    if (cart.value.length === 0) showCartPopup.value = false
    persistCart()
    return
  }
  item.qty--
  persistCart()
}

function clearCart() {
  clearCartSilent()
}

function mealLabelOf(item) {
  return MEAL_TYPE_LABEL[item?.mealType] || ''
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

function openSettlePopup(items) {
  const opts = buildMealSettleOptions(items, selectedMeal.value)
  if (!opts.length) {
    showToast('请先选择菜品')
    return
  }
  if (opts.length === 1) {
    writeCanteenCheckout(selectedDate.value, opts[0].mealType, opts[0].items)
    showCartPopup.value = false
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
  writeCanteenCheckout(selectedDate.value, batches)
  uni.navigateTo({ url: '/pages/confirm-order/index?orderType=canteen' })
}

/** 去结算：单餐直接确认；多餐弹出勾选（可全部结算） */
function goConfirmOrder() {
  if (!cart.value.length) {
    showToast('请先选择菜品')
    return
  }
  openSettlePopup(cart.value)
}

onShow(() => {
  // 确保日期已就绪（避免部分端 onShow 早于初始化导致首屏不请求）
  if (!selectedDate.value) {
    dates.value = generateDates(7)
    selectedDate.value = dates.value[0].value
  }
  syncCartFromStorage()
  resetAndLoad()
})

onPullDownRefresh(() => {
  onRefresh()
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.canteen-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;
}

/* block: date-tabs · 对齐 mall category-wrap */
.block-date-tabs {
  position: sticky;
  top: 0;
  z-index: 10;
  background: $sqx-bg-card;
  padding: 16rpx 0;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}

.date-scroll {
  white-space: nowrap;
  width: 100%;
}

.date-list {
  display: inline-flex;
  padding: 0 $sqx-gap-page;
  gap: 16rpx;
}

.date-item {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 96rpx;
  height: 96rpx;
  border-radius: $sqx-radius-lg;
  background: #f5f5f5;
  transition: background 0.2s, color 0.2s;

  .date-week {
    font-size: 26rpx;
    color: $sqx-text-secondary;
    line-height: 1.2;
  }

  .date-day {
    font-size: 26rpx;
    color: $sqx-text-body;
    font-weight: 600;
    margin-top: 6rpx;
    line-height: 1.2;
  }

  &--active {
    background: $sqx-brand;
    box-shadow: 0 4rpx 12rpx rgba(29, 185, 84, 0.35);

    .date-week,
    .date-day {
      color: #fff;
    }
  }
}

/* block: meal-type · 对齐 shell UVIEW_TAB_PROPS */
.block-meal-type {
  background: $sqx-bg-card;
  padding: 0 $sqx-gap-page;
}

.block-pickup-tip {
  padding: 12rpx $sqx-gap-page 4rpx;
  background: $sqx-bg-card;
}

.pickup-tip-text {
  display: block;
  font-size: 22rpx;
  color: $sqx-text-secondary;
  line-height: 1.4;
}

.block-category {
  padding: 16rpx 0;
  background: $sqx-bg-card;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}

/* block: menu-list · 对齐 mall product-scroll */
.block-menu-list {
  box-sizing: border-box;
  margin-top: 16rpx;
}

.block-menu-list--has-cart {
  padding-bottom: calc(120rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(120rpx + env(safe-area-inset-bottom));
}

.menu-empty {
  padding: 80rpx $sqx-gap-page;
}

.dish-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: $sqx-gap-section;
  padding: $sqx-gap-section $sqx-gap-page;
}

.dish-card-wrap {
  min-width: 0;
  height: 100%;
  display: flex;
}

.dish-card {
  position: relative;
  overflow: hidden;
  flex: 1;
  width: 100%;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
}

.dish-img-wrap {
  position: relative;
  border-radius: $sqx-radius-md;
  overflow: hidden;
  height: 280rpx;
  background: #f0f2f5;
  flex-shrink: 0;
}

.dish-img {
  width: 100%;
  height: 100%;
  display: block;
}

.dish-sold-mask {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
}

.dish-info {
  padding: 16rpx 0 12rpx;
  min-height: 0;
  box-sizing: border-box;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.dish-name {
  font-size: 26rpx;
  color: $sqx-text-body;
  font-weight: 600;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
  min-height: 0;
}

.dish-price {
  font-size: 30rpx;
  color: $sqx-orange;
  font-weight: 700;
  display: block;
  margin-top: auto;
  padding-top: 12rpx;
  line-height: 1.2;
}

.dish-tags {
  display: flex;
  flex-wrap: nowrap;
  align-items: center;
  gap: 6rpx;
  margin-top: 10rpx;
  overflow: hidden;
  box-sizing: border-box;

  :deep(.sqx-tag--sm) {
    height: 36rpx;
    padding: 0 10rpx;
    font-size: 20rpx;
    flex-shrink: 1;
    min-width: 0;
    overflow: hidden;
  }
}

.dish-add-btn {
  position: absolute;
  right: 8rpx;
  bottom: 8rpx;
  width: 72rpx;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;

  &:active:not(.dish-add-btn--disabled) {
    opacity: 0.82;
  }

  &__icon {
    width: 56rpx;
    height: 56rpx;
    display: block;
  }

  &--disabled {
    opacity: 0.38;
    pointer-events: none;
  }
}

.loading-tip {
  display: flex;
  justify-content: center;
  padding: 30rpx;
}

.no-more {
  text-align: center;
  font-size: 28rpx;
  color: $sqx-text-placeholder;
  padding: 30rpx;
}

.scroll-bottom-spacer {
  height: 40rpx;
}

/* block: cart-bar · 主色底栏 */
.block-cart-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: calc(120rpx + constant(safe-area-inset-bottom));
  height: calc(120rpx + env(safe-area-inset-bottom));
  background: $sqx-brand-gradient;
  display: flex;
  align-items: center;
  padding: 0 $sqx-gap-page;
  z-index: 100;
  box-sizing: border-box;
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
  box-shadow: $sqx-shadow-footer;
}

.cart-left {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.cart-icon-wrap {
  position: relative;
  width: 80rpx;
  height: 80rpx;
  background: rgba(255, 255, 255, 0.25);
  border-radius: $sqx-radius-round;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cart-badge {
  position: absolute;
  top: -8rpx;
  right: -8rpx;
  min-width: 36rpx;
  height: 36rpx;
  background: $sqx-danger;
  border-radius: 18rpx;
  font-size: 20rpx;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 6rpx;
}

.cart-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.cart-count {
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.85);
}

.cart-total {
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.85);
}

.cart-price {
  font-size: 34rpx;
  color: #fff;
  font-weight: 700;
}

.cart-btn {
  background: #fff;
  color: $sqx-brand;
  font-size: 28rpx;
  font-weight: 600;
  padding: 20rpx 44rpx;
  border-radius: 50rpx;
  flex-shrink: 0;
  line-height: 1.2;
}

/* 购物车弹出层 · 对齐 confirm-order / dish 步进器 */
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
  line-height: 1.4;
}

.cart-popup-clear {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.cart-popup-list {
  max-height: 600rpx;
}

.cart-popup-item {
  display: flex;
  align-items: center;
  padding: 20rpx $sqx-padding-card;
  border-bottom: 1rpx solid $sqx-border;
}

.cart-popup-img {
  width: 80rpx;
  height: 80rpx;
  border-radius: $sqx-radius-md;
  margin-right: 20rpx;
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

.step-btn {
  width: 44rpx;
  height: 44rpx;
  border: 1rpx solid $sqx-border;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.step-num {
  font-size: 32rpx;
  color: $sqx-text-body;
  font-weight: 700;
  min-width: 48rpx;
  text-align: center;
}

.cart-popup-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx $sqx-padding-card;
  border-top: 1rpx solid $sqx-border;
  gap: 16rpx;
}

.cart-popup-total {
  font-size: 28rpx;
  color: $sqx-text-body;
}

.price-highlight {
  color: $sqx-orange;
  font-weight: 700;
  font-size: 34rpx;
}

.cart-popup-confirm {
  background: $sqx-brand;
  color: #fff;
  font-size: 28rpx;
  font-weight: 600;
  height: 88rpx;
  padding: 0 40rpx;
  border-radius: 50rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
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

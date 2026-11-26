<template>
  <view class="mall-page">
    <!-- block: search + cart · 工具型顶栏；balancePadding 左右留白均分，搜索+购物车整体居中 -->
    <sqx-safe-top bg="var(--sqx-brand)" :padding-left="12" balance-padding>
      <view class="nav-inner">
        <sqx-nav-search
          variant="on-green"
          placeholder="搜索商品..."
          @click="goSearch"
        />
        <sqx-nav-cart
          variant="on-green"
          :count="cartCount"
          :bump="cartBump"
          @click="goCart"
        />
      </view>
    </sqx-safe-top>

    <view class="scroll-body">
      <!-- block: groupbuy-banner · green-banner（拼团模块暂隐藏） -->
      <view v-if="GROUPBUY_MODULE_ENABLED" class="block-groupbuy">
        <sqx-green-banner
          title="拼团特惠"
          subtitle="多人拼团，超低折扣"
          btn-text="去拼团"
          @click="goGroupBuy"
        />
      </view>

      <!-- block: category-chips · horizontal-chips -->
      <view class="block-category">
        <sqx-chip-scroll
          :items="categories"
          :active-key="selectedCategory"
          label-key="name"
          value-key="id"
          @change="onCategoryChange"
        />
      </view>

      <!-- block: product-grid · waterfall-grid -->
      <view v-if="loading && products.length === 0" class="page-loading">
        <u-loading-icon size="48" color="var(--sqx-brand)" />
        <text class="page-loading__text">加载中...</text>
      </view>

      <view v-else-if="products.length === 0" class="block-empty">
        <sqx-empty text="暂无商品" icon="🛒" />
      </view>

      <view v-else class="product-grid">
        <sqx-card
          v-for="product in products"
          :key="product.id"
          padding="none"
          :radius="20"
          class="product-card"
          @click="goProduct(product.id)"
        >
          <view class="product-img-wrap">
            <sqx-image
              class="product-img"
              :src="product.image || DEFAULT_PLACEHOLDER"
              mode="aspectFill"
              :preview="false"
            />
          </view>
          <view class="product-info">
            <text class="product-name">{{ product.name }}</text>
            <view class="product-price-row">
              <text class="current-price">¥{{ formatPrice(product.price) }}</text>
              <text v-if="product.originPrice" class="origin-price">¥{{ formatPrice(product.originPrice) }}</text>
            </view>
            <view class="product-footer">
              <text class="product-sold">已售{{ product.sold || 0 }}</text>
              <view
                class="add-cart-btn"
                :class="{ 'add-cart-btn--busy': addingId === product.id }"
                @click.stop="addCart(product)"
              >
                <image
                  class="add-cart-btn__icon"
                  src="/static/icons/add-cart.png"
                  mode="aspectFit"
                />
              </view>
            </view>
          </view>
        </sqx-card>
      </view>

      <view v-if="loading && products.length > 0" class="loading-tip">
        <u-loading-icon size="36" color="var(--sqx-brand)" />
      </view>
      <view v-if="noMore && products.length >= pageSize" class="no-more">已全部加载</view>

      <view class="bottom-spacer" />
    </view>
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { ref, computed, onMounted } from 'vue'
import { onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiProductCategories, apiProductList, apiAddCart, apiCartList } from '@/api/index.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import { showToast, formatPrice, checkLogin } from '@/utils/index.js'
import { mapProductItem, cartTotalQty, extractPageList } from '@/utils/mallOrder.js'
import { useStore, setCartCount } from '@/store/index.js'
import { syncTabBarUnreadBadge } from '@/composables/useShellGate.js'
import { GROUPBUY_MODULE_ENABLED } from '@/utils/jumpRoute.js'

const store = useStore()
const categories = ref([{ id: '', name: '全部' }])
const selectedCategory = ref('')
const products = ref([])
const loading = ref(false)
const noMore = ref(false)
const page = ref(1)
const pageSize = PAGE_LIMIT
const addingId = ref(null)
const cartBump = ref(false)
let bumpTimer = null

const cartCount = computed(() => store.cartCount || 0)

function goSearch() {
  uni.navigateTo({ url: '/pages/mall/search' })
}

function goGroupBuy() {
  if (!GROUPBUY_MODULE_ENABLED) {
    uni.showToast({ title: '拼团功能暂未开放', icon: 'none' })
    return
  }
  uni.navigateTo({ url: '/pages/groupbuy/index' })
}

function goCart() {
  if (!checkLogin()) return
  uni.navigateTo({ url: '/pages/mall/cart' })
}

function goProduct(id) {
  uni.navigateTo({ url: `/pages/mall/product?id=${id}` })
}

function triggerCartBump() {
  cartBump.value = false
  // 下一帧再开，保证重复加购也能重播动画
  setTimeout(() => {
    cartBump.value = true
    if (bumpTimer) clearTimeout(bumpTimer)
    bumpTimer = setTimeout(() => {
      cartBump.value = false
    }, 450)
  }, 16)
}

async function refreshCartCount() {
  try {
    const cartRes = await apiCartList()
    if (cartRes.code === 0) setCartCount(cartTotalQty(cartRes.data || []))
  } catch (e) {}
}

function onCategoryChange({ value }) {
  selectedCategory.value = value
  page.value = 1
  noMore.value = false
  loadProducts(true)
}

async function loadProducts(reset = false) {
  if (loading.value) return
  if (!reset && noMore.value) return
  loading.value = true
  try {
    await withListLoading(async () => {
      const params = { page: page.value, limit: PAGE_LIMIT }
      if (selectedCategory.value) params.category = selectedCategory.value
      const res = await apiProductList(params)
      const list = extractPageList(res.data).map(mapProductItem)
      if (reset) products.value = list
      else products.value.push(...list)
      if (list.length < pageSize) noMore.value = true
      else page.value++
    })
  } catch (e) {
    showToast('加载失败')
  } finally {
    loading.value = false
  }
}

onReachBottom(() => {
  loadProducts()
})

onPullDownRefresh(async () => {
  page.value = 1
  noMore.value = false
  await loadProducts(true)
})

async function addCart(product) {
  if (!checkLogin() || addingId.value === product.id) return
  addingId.value = product.id
  try {
    await apiAddCart({ productId: product.id, qty: 1 })
    await refreshCartCount()
    triggerCartBump()
    showToast('已加入购物车')
  } catch (e) {
    showToast('添加失败')
  } finally {
    addingId.value = null
  }
}

async function loadCategories() {
  try {
    const res = await apiProductCategories()
    const cats = (res.data || []).map(c => ({
      id: c.categoryCode || c.id || '',
      name: c.categoryName || c.name || '',
    }))
    categories.value = [{ id: '', name: '全部' }, ...cats]
  } catch (e) {}
}

onMounted(async () => {
  await loadCategories()
  await loadProducts(true)
})

onShow(() => {
  syncTabBarUnreadBadge()
  refreshCartCount()
  if (products.value.length === 0 && !loading.value) {
    loadProducts(true)
  }
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.mall-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;
}

/* block: search + cart */
.nav-inner {
  flex: 1;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: flex-start;
  gap: 16rpx;
  overflow: visible;
  min-width: 0;
}

.scroll-body {
  box-sizing: border-box;
}

/* block: groupbuy-banner · green-banner */
.block-groupbuy {
  padding: $sqx-gap-page $sqx-gap-page 0;
}

/* block: category-chips · horizontal-chips */
.block-category {
  position: sticky;
  top: 0;
  z-index: 10;
  margin-top: 0;
  padding: 16rpx 0 20rpx;
  background: $sqx-bg-card;
  border-bottom: 1rpx solid $sqx-border;
}

/* block: product-grid · waterfall-grid */
.product-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: $sqx-gap-section;
  padding: $sqx-gap-section $sqx-gap-page 0;
  box-sizing: border-box;
}

.product-card {
  position: relative;
  overflow: hidden;
  box-sizing: border-box;
  min-width: 0;
}

.product-img-wrap {
  width: 100%;
  height: 280rpx;
  overflow: hidden;
  background: #f0f2f5;
}

.product-img {
  width: 100%;
  height: 100%;
  display: block;
}

.product-info {
  padding: 16rpx;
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
  align-items: flex-end;
  gap: 8rpx;
  margin: 10rpx 0 8rpx;
}

.current-price {
  font-size: 32rpx;
  color: $sqx-orange;
  font-weight: 700;
  line-height: 1.2;
}

.origin-price {
  font-size: 22rpx;
  color: $sqx-text-placeholder;
  text-decoration: line-through;
  line-height: 1.2;
  padding-bottom: 2rpx;
}

.product-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8rpx;
}

.product-sold {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.add-cart-btn {
  flex-shrink: 0;
  width: 56rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 120ms ease, opacity 120ms ease;

  &:active {
    transform: scale(0.88);
    opacity: 0.82;
  }

  &--busy {
    opacity: 0.55;
    pointer-events: none;
  }

  &__icon {
    width: 48rpx;
    height: 48rpx;
    display: block;
  }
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
  height: calc(120rpx + constant(safe-area-inset-bottom));
  height: calc(120rpx + env(safe-area-inset-bottom));
}
</style>

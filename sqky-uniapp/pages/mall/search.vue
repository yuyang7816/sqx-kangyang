<template>
  <view class="search-page">
    <sqx-safe-top bg="#fff">
      <view class="search-bar">
        <view class="search-back" @click="goBack">
          <u-icon name="arrow-left" color="#333" size="20" />
        </view>
        <view class="input-wrap">
          <u-icon name="search" size="32" color="#999" />
          <input
            v-model="keyword"
            placeholder="搜索商品名称"
            class="search-input"
            confirm-type="search"
            @confirm="doSearch"
            :focus="true"
          />
          <view v-if="keyword" class="clear-btn" @click="keyword = ''">
            <u-icon name="close-circle-fill" size="32" color="#ccc" />
          </view>
        </view>
        <text class="search-confirm" @click="doSearch">搜索</text>
      </view>
    </sqx-safe-top>

    <!-- 未搜索：历史 -->
    <view v-if="!hasSearched" class="discover">
      <view v-if="history.length" class="section">
        <view class="section-head">
          <text class="section-title">历史搜索</text>
          <view class="section-action" @click="clearHistory">
            <u-icon name="trash" size="32" color="#bbb" />
          </view>
        </view>
        <view class="tag-wrap">
          <view v-for="h in history" :key="h" class="chip chip--gray" @click="quickSearch(h)">
            {{ h }}
          </view>
        </view>
      </view>
    </view>

    <!-- 搜索结果 -->
    <view v-else class="result-area">
      <view v-if="resultList.length || !loading" class="result-meta">
        <text class="result-meta__text">
          <template v-if="loading && !resultList.length">正在搜索…</template>
          <template v-else-if="resultList.length"
            >找到 <text class="result-meta__num">{{ resultList.length }}{{ noMore ? '' : '+' }}</text> 件相关商品</template
          >
          <template v-else>暂无匹配商品</template>
        </text>
      </view>

      <view v-if="loading && !resultList.length" class="state-box">
        <u-loading-icon size="48" color="var(--sqx-brand)" />
        <text class="state-text">搜索中...</text>
      </view>

      <view v-else-if="!resultList.length" class="state-box">
        <sqx-empty
          use-uicon
          icon="search"
          :text="`未找到「${searchKeyword}」相关商品`"
          btn-text="换个词试试"
          @action="resetSearch"
        />
      </view>

      <view v-else class="product-grid">
        <view
          v-for="item in resultList"
          :key="item.id"
          class="product-card"
          @click="goProduct(item.id)"
        >
          <view class="product-img-wrap">
            <sqx-image
              class="product-img"
              :src="item.image || DEFAULT_PLACEHOLDER"
              mode="aspectFill"
              :preview="false"
            />
          </view>
          <view class="product-info">
            <text class="product-name">{{ item.name }}</text>
            <view class="product-price-row">
              <view class="price-wrap">
                <text class="price-symbol">¥</text>
                <text class="current-price">{{ formatPrice(item.price) }}</text>
              </view>
              <text v-if="item.originPrice" class="origin-price"
                >¥{{ formatPrice(item.originPrice) }}</text
              >
            </view>
            <view class="product-footer">
              <text class="product-sold">已售{{ item.sold || 0 }}</text>
              <view
                class="add-cart-btn"
                :class="{ 'add-cart-btn--busy': addingId === item.id }"
                @click.stop="addCart(item)"
              >
                <image
                  class="add-cart-btn__icon"
                  src="/static/icons/add-cart.png"
                  mode="aspectFit"
                />
              </view>
            </view>
          </view>
        </view>
      </view>

      <view v-if="loading && resultList.length > 0" class="loading-tip">
        <u-loading-icon size="36" color="var(--sqx-brand)" />
      </view>
      <view v-if="noMore && resultList.length >= pageSize" class="no-more">已全部加载</view>
    </view>
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { ref } from 'vue'
import { onReachBottom, onPullDownRefresh } from '@dcloudio/uni-app'
import { apiProductList, apiAddCart, apiCartList } from '@/api/index.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import { formatPrice, showToast, checkLogin } from '@/utils/index.js'
import { mapProductItem, extractPageList, cartTotalQty } from '@/utils/mallOrder.js'
import { useStore, setCartCount } from '@/store/index.js'

const store = useStore()
const keyword = ref('')
const hasSearched = ref(false)
const loading = ref(false)
const resultList = ref([])
const history = ref(uni.getStorageSync('mallSearchHistory') || [])
const page = ref(1)
const pageSize = PAGE_LIMIT
const noMore = ref(false)
const searchKeyword = ref('')
const addingId = ref(null)

const fetchResults = async (reset) => {
  if (loading.value) return
  if (!reset && noMore.value) return
  loading.value = true
  try {
    await withListLoading(async () => {
      const res = await apiProductList({
        keyword: searchKeyword.value,
        page: page.value,
        limit: PAGE_LIMIT,
      })
      if (res.code === 0) {
        const list = extractPageList(res.data).map(mapProductItem)
        if (reset) resultList.value = list
        else resultList.value.push(...list)
        if (list.length < pageSize) noMore.value = true
        else page.value++
      } else {
        if (reset) resultList.value = []
        showToast(res.msg || '搜索失败')
      }
    })
  } catch (e) {
    if (reset) resultList.value = []
    showToast('搜索失败')
  } finally {
    loading.value = false
  }
}

const doSearch = async () => {
  const kw = keyword.value.trim()
  if (!kw) return
  hasSearched.value = true
  searchKeyword.value = kw
  page.value = 1
  noMore.value = false
  const h = history.value.filter((i) => i !== kw)
  h.unshift(kw)
  history.value = h.slice(0, 10)
  uni.setStorageSync('mallSearchHistory', history.value)
  await fetchResults(true)
}

const loadMore = () => {
  if (!hasSearched.value) return
  fetchResults(false)
}

onReachBottom(loadMore)
onPullDownRefresh(async () => {
  if (!hasSearched.value) {
    try {
      uni.stopPullDownRefresh()
    } catch (e) {}
    return
  }
  page.value = 1
  noMore.value = false
  await fetchResults(true)
})

const quickSearch = (w) => {
  keyword.value = w
  doSearch()
}

const clearHistory = () => {
  history.value = []
  uni.removeStorageSync('mallSearchHistory')
}

const resetSearch = () => {
  hasSearched.value = false
  resultList.value = []
  searchKeyword.value = ''
  keyword.value = ''
  noMore.value = false
  page.value = 1
}

const goBack = () => {
  uni.navigateBack({ fail: () => uni.switchTab({ url: '/pages/mall/index' }) })
}

const goProduct = (id) => uni.navigateTo({ url: `/pages/mall/product?id=${id}` })

async function refreshCartCount() {
  if (!store.token) return
  try {
    const cartRes = await apiCartList()
    if (cartRes.code === 0) setCartCount(cartTotalQty(cartRes.data || []))
  } catch (e) {}
}

async function addCart(product) {
  if (!checkLogin() || addingId.value === product.id) return
  addingId.value = product.id
  try {
    await apiAddCart({ productId: product.id, qty: 1 })
    await refreshCartCount()
    showToast('已加入购物车')
  } catch (e) {
    showToast('添加失败')
  } finally {
    addingId.value = null
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.search-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;
}

.search-bar {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 8rpx 24rpx 16rpx;
  background: #fff;
}

.search-back {
  width: 56rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-left: -8rpx;
}

.input-wrap {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  background: #f3f5f7;
  border-radius: $sqx-radius-round;
  padding: 0 20rpx;
  height: 72rpx;
  gap: 10rpx;
  box-sizing: border-box;
}

.search-input {
  flex: 1;
  min-width: 0;
  font-size: 28rpx;
  color: $sqx-text-body;
  border: none;
  background: transparent;
}

.clear-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 4rpx;
}

.search-confirm {
  font-size: 28rpx;
  color: $sqx-brand;
  font-weight: 600;
  flex-shrink: 0;
  padding: 12rpx 4rpx 12rpx 8rpx;
}

.discover {
  padding-top: 8rpx;
}

.section {
  padding: 28rpx 28rpx 8rpx;
}

.section-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
}

.section-action {
  width: 56rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.tag-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.chip {
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
  max-width: 100%;
  padding: 14rpx 24rpx;
  border-radius: $sqx-radius-round;
  font-size: 26rpx;
  line-height: 1;
  box-sizing: border-box;

  &:active {
    opacity: 0.82;
  }

  &--gray {
    background: #eef1f4;
    color: #5a6270;
  }
}

.result-area {
  padding-bottom: 40rpx;
}

.result-meta {
  padding: 20rpx 28rpx 8rpx;
}

.result-meta__text {
  font-size: 24rpx;
  color: $sqx-text-secondary;
}

.result-meta__num {
  color: $sqx-brand;
  font-weight: 700;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: $sqx-gap-section;
  padding: 12rpx $sqx-gap-page 0;
  box-sizing: border-box;
}

.product-card {
  background: $sqx-bg-card;
  border-radius: 20rpx;
  overflow: hidden;
  box-shadow: 0 4rpx 20rpx rgba(15, 23, 42, 0.04);
  min-width: 0;

  &:active {
    opacity: 0.92;
  }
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
  padding: 16rpx 18rpx 18rpx;
  box-sizing: border-box;
}

.product-name {
  font-size: 26rpx;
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
  margin: 12rpx 0 10rpx;
}

.price-wrap {
  display: flex;
  align-items: flex-end;
}

.price-symbol {
  font-size: 22rpx;
  color: $sqx-orange;
  font-weight: 700;
  line-height: 1.2;
  padding-bottom: 2rpx;
}

.current-price {
  font-size: 34rpx;
  color: $sqx-orange;
  font-weight: 800;
  line-height: 1.1;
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
  font-size: 22rpx;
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

.state-box {
  min-height: 50vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
  padding: 40rpx $sqx-gap-page;
}

.state-text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.loading-tip {
  display: flex;
  justify-content: center;
  padding: 24rpx 0;
}

.no-more {
  text-align: center;
  font-size: 24rpx;
  color: $sqx-text-placeholder;
  padding: 16rpx $sqx-gap-page 8rpx;
}
</style>

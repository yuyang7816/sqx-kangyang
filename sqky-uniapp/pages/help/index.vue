<template>
  <view class="page-container">
  <sqx-nav-bar title="帮助中心" />

    <!-- 搜索框 -->
    <view class="search-wrap">
      <view class="search-box">
        <u-icon name="search" color="#999" size="32" />
        <input v-model="keyword" placeholder="输入您遇到的问题" class="search-input" confirm-type="search" @confirm="doSearch" />
        <text v-if="keyword" class="clear-btn" @click="keyword=''; searching=false">清除</text>
      </view>
    </view>

    <!-- 搜索结果 -->
    <view v-if="searching">
      <view v-if="searchResult.length === 0 && !searchLoading" class="empty-box"><view class="empty-icon">🔍</view><text>未找到相关问题</text></view>
      <view v-for="item in searchResult" :key="item.id" class="help-item" @click="goDetail(item.id)">
        <text class="help-title">{{ item.title }}</text>
        <u-icon name="arrow-right" color="#ccc" size="32" />
      </view>
      <u-loadmore v-if="searchResult.length > 0" :status="searchNoMore ? 'nomore' : (searchLoading ? 'loading' : 'loadmore')" />
    </view>

    <!-- 默认内容 -->
    <template v-else>
      <view class="section-header">
        <text class="section-title">常见问题分类</text>
      </view>
      <!-- 分类（图标按设计图 static/help/*.png） -->
      <view class="category-grid">
        <view
          v-for="cat in categories"
          :key="cat.id"
          class="cat-item"
          hover-class="none"
          :hover-start-time="99999"
          @click="goCategory(cat)"
        >
          <view class="cat-card">
            <image class="cat-img" :src="cat.iconSrc" mode="aspectFit" :lazy-load="false" />
            <text class="cat-name">{{ cat.name }}</text>
          </view>
        </view>
      </view>

      <!-- 热门问题 -->
      <view class="section-header">
        <text class="section-title">热门 FAQ</text>
      </view>
      <view class="help-list card mx-24">
        <view
          v-for="item in hotFaqs"
          :key="item.id"
          class="help-item"
          hover-class="none"
          :hover-start-time="99999"
          @click="goDetail(item)"
        >
          <text class="help-title">{{ item.title }}</text>
          <u-icon name="arrow-right" color="#ccc" size="32" />
        </view>
      </view>
    </template>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onReachBottom } from '@dcloudio/uni-app'
import { apiHelpCategories, apiHotFaqs, apiHelpList } from '@/api/index.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'

/** 设计图分类图标与文案（与截图一致，勿随意改） */
const HELP_ICON_BY_CODE = {
  account: '/static/help/account.png',
  pay: '/static/help/pay.png',
  order: '/static/help/order.png',
  health: '/static/help/health.png',
  activity: '/static/help/activity.png',
  other: '/static/help/other.png',
}
const HELP_NAME_BY_CODE = {
  account: '账户问题',
  pay: '支付/退款',
  order: '订单/物流',
  health: '健康数据',
  activity: '活动/预约',
  other: '其他问题',
}

const resolveHelpIcon = (c) => {
  const code = String(c.categoryCode || c.category_code || '').trim()
  if (HELP_ICON_BY_CODE[code]) return HELP_ICON_BY_CODE[code]
  const icon = String(c.icon || '').trim()
  if (icon.startsWith('/static/') || icon.startsWith('http://') || icon.startsWith('https://')) return icon
  return HELP_ICON_BY_CODE.other
}

const keyword = ref('')
const searching = ref(false)
const searchResult = ref([])
const categories = ref([])
const hotFaqs = ref([])
const categoriesLoading = ref(true)
const searchPage = ref(1)
const searchLoading = ref(false)
const searchNoMore = ref(false)

onMounted(async () => {
  categoriesLoading.value = true
  try {
    const [catRes, faqRes] = await Promise.all([apiHelpCategories(), apiHotFaqs()])
    if (catRes.code === 0 && catRes.data?.length) {
      categories.value = catRes.data.map(c => {
        const code = c.categoryCode || c.category_code
        return {
          id: c.id,
          name: HELP_NAME_BY_CODE[code] || c.name,
          categoryCode: code,
          iconSrc: resolveHelpIcon(c),
          color: c.color || '#1DB954',
        }
      })
    } else {
      categories.value = []
    }
    if (faqRes.code === 0 && faqRes.data?.length) {
      hotFaqs.value = faqRes.data
    } else {
      hotFaqs.value = []
    }
  } catch (e) {
    categories.value = []
    hotFaqs.value = []
  } finally {
    categoriesLoading.value = false
  }
})

const loadSearch = async (reset = false) => {
  if (!keyword.value.trim()) return
  if (searchLoading.value) return
  if (!reset && searchNoMore.value) return

  if (reset) {
    searchPage.value = 1
    searchResult.value = []
    searchNoMore.value = false
  }

  searchLoading.value = true
  try {
    await withListLoading(async () => {
      const res = await apiHelpList(null, keyword.value.trim(), searchPage.value, PAGE_LIMIT)
      if (res.code === 0) {
        const items = res.data?.list || []
        searchResult.value = reset ? items : [...searchResult.value, ...items]
        if (items.length < PAGE_LIMIT) searchNoMore.value = true
        else searchPage.value++
      } else if (reset) {
        searchResult.value = []
        searchNoMore.value = true
      }
    })
  } catch (e) {
    if (reset) {
      searchResult.value = []
      searchNoMore.value = true
    }
  } finally {
    searchLoading.value = false
  }
}

const doSearch = async () => {
  if (!keyword.value.trim()) return
  searching.value = true
  await loadSearch(true)
}

onReachBottom(() => {
  if (searching.value) loadSearch()
})

const goCategory = (cat) => {
  const title = encodeURIComponent(cat.name || '')
  uni.navigateTo({ url: `/pages/help/detail?type=category&id=${cat.id}&title=${title}` })
}
const goDetail = (item) => {
  const id = typeof item === 'object' ? item.id : item
  uni.navigateTo({ url: `/pages/help/detail?id=${id}` })
}
</script>

<style lang="scss" scoped>
.help-page,
.page-container {
  width: 100%;
  box-sizing: border-box;
  overflow-x: hidden;
}
.search-wrap { padding: 16rpx 24rpx; background: #fff; box-sizing: border-box; }
.search-box { display: flex; align-items: center; background: #F5F7F9; border-radius: 32rpx; padding: 0 24rpx; height: 72rpx; gap: 12rpx; box-sizing: border-box; }
.search-input { flex: 1; min-width: 0; font-size: 28rpx; border: none; background: transparent; }
.clear-btn { font-size: 28rpx; color: #999; flex-shrink: 0; }
.category-grid { display: flex; flex-wrap: wrap; padding: 16rpx 20rpx 8rpx; gap: 16rpx; box-sizing: border-box; width: 100%; }
.cat-item {
  width: calc((100% - 32rpx) / 3);
  box-sizing: border-box;
  min-width: 0;
  -webkit-tap-highlight-color: transparent;
}
.cat-card {
  background: #fff;
  border-radius: 16rpx;
  border: 1rpx solid #EEF0F3;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 28rpx 8rpx 24rpx;
  box-sizing: border-box;
  -webkit-tap-highlight-color: transparent;
}
.cat-img {
  width: 56rpx;
  height: 56rpx;
  margin-bottom: 16rpx;
  flex-shrink: 0;
  display: block;
  pointer-events: none;
  background: transparent;
}
.cat-name { font-size: 26rpx; color: #333; max-width: 100%; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; text-align: center; }
.section-header { padding: 8rpx 24rpx 8rpx; }
.section-title { font-size: 30rpx; font-weight: bold; color: #222; }
.mx-24 { margin: 0 24rpx; }
.help-list { padding: 0; }
.help-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 28rpx 24rpx;
  border-bottom: 1rpx solid #f0f0f0;
  -webkit-tap-highlight-color: transparent;
}
.help-item:last-child { border-bottom: none; }
.help-title { font-size: 28rpx; color: #333; flex: 1; padding-right: 16rpx; }
</style>

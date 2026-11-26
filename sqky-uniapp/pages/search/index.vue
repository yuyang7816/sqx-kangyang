<template>
  <view class="search-page">
    <sqx-safe-top bg="#fff">
      <view class="search-bar-inner">
        <view class="search-back" @click="goBack">
          <u-icon name="arrow-left" color="#333" size="20" />
        </view>
        <view class="input-wrap">
          <u-icon name="search" size="32" color="#999" />
          <input
            v-model="keyword"
            :placeholder="placeholder"
            class="search-input"
            confirm-type="search"
            @confirm="doSearch"
            :focus="true"
          />
          <u-icon v-if="keyword" name="close-circle-fill" size="32" color="#ccc" @click="keyword=''" />
        </view>
        <text class="search-confirm" @click="doSearch">搜索</text>
      </view>
    </sqx-safe-top>

    <view v-if="!hasSearched">
      <view v-if="history.length" class="section">
        <view class="section-head">
          <text class="section-title">历史搜索</text>
          <u-icon name="trash" size="22" color="#bbb" @click="clearHistory" />
        </view>
        <view class="tag-wrap">
          <view v-for="h in history" :key="h" class="chip chip--gray" @click="quickSearch(h)">{{ h }}</view>
        </view>
      </view>
      <view v-if="showHotSearch" class="section">
        <view class="section-head"><text class="section-title">热门搜索</text></view>
        <view class="tag-wrap">
          <view
            v-for="(h, i) in hotWords"
            :key="i"
            class="chip chip--hot"
            @click="quickSearch(h)"
          >
            <text class="chip-rank">{{ i + 1 }}</text>
            {{ h }}
          </view>
        </view>
      </view>
    </view>

    <view v-else>
      <view v-if="filterTabs.length > 1" class="filter-tabs">
        <view
          v-for="tab in filterTabs"
          :key="tab.value"
          :class="['filter-tab', activeFilter === tab.value ? 'active' : '']"
          @click="activeFilter = tab.value"
        >{{ tab.label }}</view>
      </view>

      <view v-if="searchLoading && resultList.length === 0" class="empty-box">
        <u-loading-icon />
      </view>

      <view v-else-if="filteredList.length === 0" class="empty-box">
        <view class="empty-icon">🔍</view>
        <text>未找到"{{ keyword }}"相关结果</text>
      </view>

      <view v-for="item in filteredList" :key="item.id + item.type" class="result-item card" @click="goItem(item)">
        <view class="result-img">
          <sqx-image :src="item.cover || item.image || DEFAULT_PLACEHOLDER" mode="aspectFill" />
        </view>
        <view class="result-info">
          <view class="result-name">{{ item.title || item.name }}</view>
          <view class="result-type tag" :class="typeTagClass(item.type)">{{ typeLabel(item.type) }}</view>
          <view v-if="item.summary" class="result-summary">{{ item.summary }}</view>
        </view>
      </view>
      <u-loadmore v-if="resultList.length > 0" :status="loadStatus" />
    </view>
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { ref, computed } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiSearch } from '@/api/index.js'
import { showApiError } from '@/common/mock.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import { getCommunityId } from '@/composables/useCommunityBind.js'
import { useStore } from '@/store/index.js'

const store = useStore()
const HISTORY_KEY_HOME = 'searchHistoryHome'
const HISTORY_KEY_COMMUNITY = 'searchHistoryCommunity'
const HISTORY_KEY_SERVICE = 'searchHistoryService'
/** 仅首页展示热门搜索；社区/服务入口不展示 */
const FIXED_HOT_WORDS = ['社区活动', '健康资讯', '志愿服务']

const fromSource = ref('home')
const keyword = ref('')
const hasSearched = ref(false)
const resultList = ref([])
const activeFilter = ref('all')
const searchLoading = ref(false)
const history = ref([])
const hotWords = ref([...FIXED_HOT_WORDS])
const page = ref(1)
const loadStatus = ref('loadmore')

const isCommunityScope = computed(() => fromSource.value === 'community')
const isServiceScope = computed(() => fromSource.value === 'service')
const showHotSearch = computed(() => fromSource.value === 'home')

const placeholder = computed(() => {
  if (isCommunityScope.value) return '搜索社区活动、志愿活动'
  if (isServiceScope.value) return '搜索食堂菜品、志愿活动'
  return '搜索活动、健康资讯、志愿服务'
})

const searchScope = computed(() => {
  if (isCommunityScope.value) return 'activity'
  if (isServiceScope.value) return 'service'
  return 'all'
})

function resolveHistoryKey(source) {
  if (source === 'community') return HISTORY_KEY_COMMUNITY
  if (source === 'service') return HISTORY_KEY_SERVICE
  return HISTORY_KEY_HOME
}

const historyKey = computed(() => resolveHistoryKey(fromSource.value))

const filterTabs = computed(() => {
  if (isCommunityScope.value || isServiceScope.value) {
    return []
  }
  return [
    { label: '全部', value: 'all' },
    { label: '活动', value: 'activity' },
    { label: '资讯', value: 'news' },
    { label: '志愿服务', value: 'volunteer' },
  ]
})

const filteredList = computed(() => {
  if (!filterTabs.value.length || activeFilter.value === 'all') return resultList.value
  return resultList.value.filter((i) => i.type === activeFilter.value)
})

onLoad((options) => {
  const from = options?.from
  const source = from === 'community' || from === 'service' ? from : 'home'
  fromSource.value = source
  activeFilter.value = 'all'
  // 首页/社区/服务历史分 key 存储，互不共用；兼容旧首页 key
  const key = resolveHistoryKey(source)
  let list = uni.getStorageSync(key)
  if (source === 'home' && (!list || !list.length)) {
    list = uni.getStorageSync('searchHistory') || []
    if (list.length) uni.setStorageSync(HISTORY_KEY_HOME, list)
  }
  history.value = Array.isArray(list) ? [...list] : []
  // 社区/服务不再展示热门词；清掉此前点热门写入的重复历史
  if (!showHotSearch.value && history.value.length) {
    const hotSet = new Set(FIXED_HOT_WORDS)
    history.value = history.value.filter((h) => !hotSet.has(h))
    uni.setStorageSync(key, history.value)
  }
})

const loadResults = async (reset = false) => {
  if (!keyword.value.trim()) return
  if (searchLoading.value) return
  if (!reset && loadStatus.value !== 'loadmore') return

  if (reset) {
    page.value = 1
    resultList.value = []
    loadStatus.value = 'loadmore'
  }

  searchLoading.value = true
  try {
    await withListLoading(async () => {
      const res = await apiSearch(
        keyword.value.trim(),
        page.value,
        PAGE_LIMIT,
        searchScope.value,
        getCommunityId(store.userInfo),
      )
      if (res.code === 0) {
        const items = res.data?.list || []
        resultList.value = reset ? items : [...resultList.value, ...items]
        if (items.length < PAGE_LIMIT) loadStatus.value = 'nomore'
        else {
          loadStatus.value = 'loadmore'
          page.value++
        }
      } else {
        if (reset) resultList.value = []
        loadStatus.value = 'nomore'
        showApiError(res.msg || '搜索失败')
      }
    })
  } catch (e) {
    if (reset) resultList.value = []
    loadStatus.value = 'nomore'
    showApiError('搜索请求失败')
  } finally {
    searchLoading.value = false
  }
}

const doSearch = async () => {
  if (!keyword.value.trim()) return
  hasSearched.value = true
  const kw = keyword.value.trim()
  // 热门分类词：自动切到对应筛选，避免结果被筛掉
  const scoped = isCommunityScope.value || isServiceScope.value
  if (kw === '健康资讯' || kw === '资讯' || kw === '咨询') {
    activeFilter.value = scoped ? 'all' : 'news'
  } else if (kw === '社区活动' || kw === '活动') {
    activeFilter.value = scoped ? 'all' : 'activity'
  } else if (kw === '志愿服务' || kw === '志愿活动' || kw === '志愿') {
    activeFilter.value = scoped ? 'all' : 'volunteer'
  } else {
    activeFilter.value = 'all'
  }
  const h = history.value.filter((i) => i !== keyword.value)
  h.unshift(keyword.value)
  history.value = h.slice(0, 10)
  uni.setStorageSync(historyKey.value, history.value)
  await loadResults(true)
}

const quickSearch = (w) => {
  keyword.value = w
  doSearch()
}
const clearHistory = () => {
  history.value = []
  uni.removeStorageSync(historyKey.value)
}

onPullDownRefresh(() => {
  if (hasSearched.value) loadResults(true)
  else {
    try {
      uni.stopPullDownRefresh()
    } catch (e) {}
  }
})

onReachBottom(() => {
  if (hasSearched.value && loadStatus.value === 'loadmore') loadResults()
})

const typeLabel = (t) =>
  ({
    activity: '社区活动',
    volunteer: '志愿活动',
    news: '资讯',
    help: '帮助',
    dish: '食堂菜品',
  }[t] || t)
const typeTagClass = (t) =>
  ({
    activity: 'tag-green',
    volunteer: 'tag-orange',
    news: 'tag-blue',
    help: 'tag-gray',
    dish: 'tag-orange',
  }[t] || 'tag-gray')

const goItem = (item) => {
  if (item.type === 'activity') uni.navigateTo({ url: `/pages/activity/detail?id=${item.id}` })
  else if (item.type === 'volunteer') uni.navigateTo({ url: `/pages/volunteer/detail?id=${item.id}` })
  else if (item.type === 'news') uni.navigateTo({ url: `/pages/news/detail?id=${item.id}` })
  else if (item.type === 'help') uni.navigateTo({ url: `/pages/help/detail?id=${item.id}` })
  else if (item.type === 'dish') uni.navigateTo({ url: `/pages/canteen/dish?id=${item.id}` })
}

const goBack = () => uni.navigateBack()
</script>

<style lang="scss" scoped>
.search-page { background: #F5F7F9; min-height: 100vh; }
.search-bar-inner {
  flex: 1;
  height: 100%;
  display: flex;
  align-items: center;
  gap: 16rpx;
}
.search-back { width: 64rpx; height: 64rpx; display: flex; align-items: center; justify-content: center; flex-shrink: 0; margin-left: -8rpx; }
.input-wrap { flex: 1; display: flex; align-items: center; background: #F5F7F9; border-radius: 32rpx; padding: 0 20rpx; height: 72rpx; gap: 12rpx; }
.search-input { flex: 1; font-size: 28rpx; border: none; background: transparent; }
.search-confirm { font-size: 28rpx; color: #1DB954; font-weight: 600; flex-shrink: 0; padding: 12rpx 0; }
.section { padding: 28rpx 28rpx 8rpx; }
.section-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20rpx; }
.section-title { font-size: 30rpx; font-weight: 700; color: #333; }
.tag-wrap { display: flex; flex-wrap: wrap; gap: 16rpx; }
.chip {
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
  max-width: 100%;
  padding: 14rpx 24rpx;
  border-radius: 999rpx;
  font-size: 26rpx;
  line-height: 1;
  box-sizing: border-box;
}
.chip--gray { background: #eef1f4; color: #5a6270; }
.chip--hot {
  background: #fff;
  color: #333;
  box-shadow: 0 2rpx 12rpx rgba(15, 23, 42, 0.04);
}
.chip-rank {
  width: 28rpx;
  height: 28rpx;
  border-radius: 8rpx;
  background: linear-gradient(135deg, #ff9a3c, #ff6b00);
  color: #fff;
  font-size: 18rpx;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
.tag { padding: 10rpx 24rpx; border-radius: 24rpx; font-size: 28rpx; }
.tag-gray { background: #f0f0f0; color: #666; }
.tag-orange { background: #FFF3E8; color: #FF6B00; }
.tag-green { background: #E8F9EF; color: #1DB954; }
.tag-blue { background: #E8F4FF; color: #2979FF; }
.filter-tabs { display: flex; gap: 16rpx; padding: 16rpx 24rpx; background: #fff; flex-wrap: wrap; }
.filter-tab { padding: 10rpx 24rpx; border-radius: 24rpx; font-size: 26rpx; color: #666; background: #f5f5f5; }
.filter-tab.active { background: #E8F9EF; color: #1DB954; font-weight: 600; }
.empty-box { text-align: center; padding: 120rpx 0; color: #999; font-size: 28rpx; }
.empty-icon { font-size: 80rpx; margin-bottom: 16rpx; }
.result-item { display: flex; gap: 20rpx; margin: 16rpx 24rpx 0; padding: 20rpx; }
.result-img { width: 120rpx; height: 120rpx; border-radius: 12rpx; flex-shrink: 0; overflow: hidden; background: #f0f0f0; }
.result-info { flex: 1; }
.result-name { font-size: 28rpx; font-weight: bold; color: #222; margin-bottom: 8rpx; }
.result-summary { font-size: 28rpx; color: #999; margin-top: 6rpx; }
</style>

<template>
  <view class="page-container">
    <sqx-nav-bar title="健康资讯" />

    <u-tabs
      class="top-region"
      :list="categories"
      :current="curCatIdx"
      lineColor="#1DB954"
      activeStyle="color:#1DB954;font-weight:bold"
      @change="onCatChange"
    />

    <view v-if="list.length === 0 && !loading" class="empty-box">
      <view class="empty-icon">📰</view>
      <text>暂无资讯</text>
    </view>

    <view v-else class="list-wrap">
      <view
        v-for="item in list"
        :key="item.id"
        class="news-card card"
        @click="goDetail(item.id)"
      >
        <view class="cover">
          <sqx-image :src="item.cover || DEFAULT_PLACEHOLDER" mode="aspectFill" />
        </view>
        <view class="content">
          <view class="title">{{ item.title }}</view>
          <view class="desc">{{ item.summary }}</view>
          <view class="meta">
            <text class="meta-date">{{ item.publishDate }}</text>
            <view class="meta-views">
              <u-icon name="eye" size="14" color="#bbbbbb" />
              <text>{{ item.views }}</text>
            </view>
          </view>
        </view>
      </view>

      <view v-if="list.length > 0" class="loadmore-wrap">
        <u-loadmore :status="loadStatus" :margin-top="0" :margin-bottom="0" />
      </view>
    </view>
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { ref } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { useCommunityBind } from '@/composables/useCommunityBind.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import { apiNewsList, apiNewsCategories } from '@/api/index.js'
import { normalizeNewsCategories } from '@/utils/communityLife.js'

const { communityId } = useCommunityBind()
const categories = ref([{ name: '推荐', value: 'recommend' }])
const curCatIdx = ref(0)
const list = ref([])
const page = ref(1)
const loading = ref(false)
const loadStatus = ref('loadmore')

const loadData = async (reset = false) => {
  if (loading.value) return
  if (!reset && loadStatus.value !== 'loadmore') return
  if (reset) { page.value = 1; list.value = []; loadStatus.value = 'loadmore' }
  loading.value = true
  try {
    await withListLoading(async () => {
      const cat = categories.value[curCatIdx.value]?.value || categories.value[curCatIdx.value]?.name || 'recommend'
      const res = await apiNewsList(cat, page.value, communityId.value, PAGE_LIMIT)
      if (res.code === 0) {
        const newItems = res.data?.list || []
        list.value = reset ? newItems : [...list.value, ...newItems]
        if (newItems.length < PAGE_LIMIT) loadStatus.value = 'nomore'
        else { loadStatus.value = 'loadmore'; page.value++ }
      }
    })
  } finally {
    loading.value = false
  }
}

apiNewsCategories().then(res => {
  if (res.code === 0 && res.data?.length) {
    // 分类完全以后端配置为准（推荐/养生/饮食/运动/科普），避免前端再拼一次「推荐」导致重复
    categories.value = normalizeNewsCategories(res.data)
  }
})

onLoad(() => loadData(true))

onPullDownRefresh(() => loadData(true))
onReachBottom(() => { if (loadStatus.value === 'loadmore') loadData() })

const onCatChange = (item) => {
  curCatIdx.value = typeof item === 'number' ? item : (item?.index ?? 0)
  loadData(true)
}
const goDetail = (id) => {
  // 详情接口会 +1 阅读；列表先乐观更新，返回时无需整表刷新
  const hit = list.value.find((item) => String(item.id) === String(id))
  if (hit) hit.views = (Number(hit.views) || 0) + 1
  uni.navigateTo({ url: `/pages/news/detail?id=${id}` })
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.page-container {
  min-height: 100vh;
  box-sizing: border-box;
}

.top-region {
  position: sticky;
  top: 0;
  z-index: 10;
  background: $sqx-bg-card;
}

.list-wrap {
  padding: 16rpx $sqx-gap-page;
  padding-bottom: calc(32rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(32rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
}

.news-card {
  display: flex;
  align-items: stretch;
  gap: 20rpx;
  width: 100%;
  margin: 0 0 16rpx;
  box-sizing: border-box;
}

.cover {
  width: 200rpx;
  height: 140rpx;
  border-radius: $sqx-radius-md;
  flex-shrink: 0;
  overflow: hidden;
  background: $sqx-bg-page;
}

.content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 4rpx 0;
}

.title {
  font-size: 28rpx;
  font-weight: bold;
  color: $sqx-text-primary;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.desc {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  margin-top: 8rpx;
}

.meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12rpx;
  min-width: 0;
  margin-top: 12rpx;
  font-size: 24rpx;
  color: $sqx-text-placeholder;
}

.meta-date {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.meta-views {
  display: flex;
  align-items: center;
  gap: 6rpx;
  flex-shrink: 0;
}

.loadmore-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  padding: 8rpx 0 0;
  box-sizing: border-box;

  :deep(.u-loadmore) {
    flex: none;
    width: 100%;
    justify-content: center;
  }
}

.empty-box {
  min-height: 60vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
  color: $sqx-text-secondary;
  font-size: 28rpx;
}

.empty-icon {
  font-size: 64rpx;
  line-height: 1;
}
</style>

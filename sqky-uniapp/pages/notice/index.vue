<template>
  <view class="page-container">
    <sqx-nav-bar title="社区公告" />

    <view v-if="list.length === 0 && !loading" class="empty-box">
      <view class="empty-icon">📢</view>
      <text>暂无社区公告</text>
    </view>

    <view v-else class="list-wrap">
      <view
        v-for="item in list"
        :key="item.id"
        class="notice-card card"
        @click="goDetail(item.id)"
      >
        <view class="content">
          <view class="title">{{ item.title }}</view>
          <view v-if="item.summary" class="desc">{{ item.summary }}</view>
          <view class="meta">
            <text class="meta-date">{{ item.publishDate || '' }}</text>
          </view>
        </view>
        <u-icon name="arrow-right" color="#c2cbc6" size="26" />
      </view>

      <view v-if="list.length > 0" class="loadmore-wrap">
        <u-loadmore :status="loadStatus" :margin-top="0" :margin-bottom="0" />
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { useCommunityBind } from '@/composables/useCommunityBind.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import { apiNewsList } from '@/api/index.js'

const { communityId, checkCommunityGate } = useCommunityBind()
const list = ref([])
const page = ref(1)
const loading = ref(false)
const loadStatus = ref('loadmore')

const loadData = async (reset = false) => {
  if (loading.value) return
  if (!reset && loadStatus.value !== 'loadmore') return
  if (reset) {
    page.value = 1
    list.value = []
    loadStatus.value = 'loadmore'
  }
  loading.value = true
  try {
    await withListLoading(async () => {
      const res = await apiNewsList('notice', page.value, communityId.value, PAGE_LIMIT)
      if (res.code === 0) {
        const newItems = res.data?.list || []
        list.value = reset ? newItems : [...list.value, ...newItems]
        if (newItems.length < PAGE_LIMIT) loadStatus.value = 'nomore'
        else {
          loadStatus.value = 'loadmore'
          page.value++
        }
      }
    })
  } finally {
    loading.value = false
  }
}

onLoad(() => {
  if (!checkCommunityGate({ tip: '绑定社区后可查看本社区公告' })) return
  loadData(true)
})

onPullDownRefresh(() => loadData(true))
onReachBottom(() => {
  if (loadStatus.value === 'loadmore') loadData()
})

const goDetail = (id) => {
  uni.navigateTo({ url: `/pages/news/detail?id=${id}` })
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.page-container {
  min-height: 100vh;
  box-sizing: border-box;
}

.list-wrap {
  padding: 16rpx $sqx-gap-page;
  padding-bottom: calc(32rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
}

.notice-card {
  display: flex;
  align-items: center;
  gap: 16rpx;
  width: 100%;
  margin: 0 0 16rpx;
  padding: 28rpx 24rpx;
  box-sizing: border-box;
}

.content {
  flex: 1;
  min-width: 0;
}

.title {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  line-height: 1.4;
}

.desc {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.45;
  margin-top: 10rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.meta {
  margin-top: 12rpx;
  font-size: 24rpx;
  color: $sqx-text-placeholder;
}

.loadmore-wrap {
  display: flex;
  justify-content: center;
  padding: 8rpx 0 0;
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

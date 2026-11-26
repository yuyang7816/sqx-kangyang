<template>
  <view class="service-page" :class="{ 'service-page--elder': elderMode }">
    <!-- block: nav-search · 工具型顶栏；balancePadding 使搜索右移居中且宽度不变 -->
    <sqx-safe-top bg="var(--sqx-brand)" :padding-left="12" balance-padding>
      <sqx-nav-search
        variant="on-green"
        placeholder="搜索食堂菜品、志愿活动"
        @click="goSearch"
      />
    </sqx-safe-top>

    <scroll-view
      scroll-y
      class="scroll-area"
      refresher-enabled
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <!-- block: service-grid · grid-menu（食堂/邻里/报修/志愿） -->
      <sqx-card v-if="serviceEntries.length" class="block-service-grid" padding="lg" :radius="24" margin="20rpx 24rpx 0">
        <view class="entry-grid">
          <view
            v-for="entry in serviceEntries"
            :key="entry.id"
            class="entry-item"
            @click="goEntryRoute(entry)"
          >
            <view class="entry-icon-box">
              <image class="entry-icon" :src="entry.icon" mode="aspectFit" />
            </view>
            <text class="entry-name">{{ entry.name }}</text>
          </view>
        </view>
      </sqx-card>
      <view v-else-if="!loading && !entriesOk" class="block-empty entries-empty">
        <sqx-empty compact text="服务入口加载失败" btn-text="重试" @action="loadData" />
      </view>

      <!-- block: canteen-preview · dish-preview-list -->
      <view class="block-canteen-preview">
        <sqx-section-header title="今日食堂推荐" more-text="查看更多 >" @more="goCanteen" />

        <view v-if="loading && !todayMenu.length" class="block-empty page-loading">
          <u-loading-icon size="48" color="var(--sqx-brand)" />
          <text class="page-loading__text">加载中...</text>
        </view>

        <view v-else-if="!todayMenu.length" class="block-empty preview-empty">
          <sqx-empty compact text="今日暂无菜品" icon="🍽️" />
        </view>

        <scroll-view v-else scroll-x class="dish-preview-scroll" :show-scrollbar="false">
          <view class="dish-preview-list">
            <view
              v-for="dish in todayMenu"
              :key="dish.id"
              class="dish-preview-item"
              @click="goDishDetail(dish.id)"
            >
              <sqx-card padding="sm" :radius="20" :shadow="true" class="dish-preview-card">
                <view class="dish-img-wrap">
                  <sqx-image
                    class="dish-img"
                    :src="dish.image || DEFAULT_DISH"
                    mode="aspectFit"
                  />
                  <view v-if="dish.soldOut" class="dish-sold-mask">
                    <sqx-tag text="已售罄" type="gray" size="sm" />
                  </view>
                </view>
                <view class="dish-info">
                  <text class="dish-name">{{ dish.name }}</text>
                  <text class="dish-price">¥{{ formatPrice(dish.price) }}</text>
                </view>
              </sqx-card>
            </view>
          </view>
        </scroll-view>
      </view>

      <!-- block: more-link · text-link -->
      <view class="block-more-link" @click="goCanteen">
        <text class="more-link-text">进入社区食堂，查看完整菜单</text>
        <u-icon name="arrow-right" color="var(--sqx-brand)" size="28" />
      </view>

      <view class="bottom-spacer" />
    </scroll-view>
  </view>
</template>

<script setup>
import { DEFAULT_DISH } from '@/common/assets'
import { ref, computed } from 'vue'
import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { apiCanteenMenu, apiServiceEntries } from '@/api/index.js'
import { loadServiceEntries, navigateServiceEntry } from '@/utils/serviceEntries.js'
import { isServiceStaff } from '@/utils/user.js'
import { useStore } from '@/store/index.js'
import { syncTabBarUnreadBadge } from '@/composables/useShellGate.js'

const store = useStore()
const elderMode = computed(() => !!store.elderMode)

const todayMenu = ref([])
const serviceEntries = ref([])
const loading = ref(false)
const refreshing = ref(false)
const entriesOk = ref(true)

function formatPrice(v) {
  if (v == null || v === '') return '0.00'
  const n = Number(v)
  return Number.isFinite(n) ? n.toFixed(2) : String(v)
}

function goSearch() {
  uni.navigateTo({ url: '/pages/search/index?from=service' })
}

function goCanteen() {
  uni.navigateTo({ url: '/pages/canteen/index' })
}

function goDishDetail(id) {
  if (!id) return
  uni.navigateTo({ url: `/pages/canteen/dish?id=${id}` })
}

function goEntryRoute(entry) {
  const route = String(entry?.route || '')
  if (isServiceStaff(store.userInfo) && route.includes('/pages/repair/')) {
    uni.navigateTo({ url: '/pages/staff/repair' })
    return
  }
  navigateServiceEntry(entry)
}

async function loadData() {
  loading.value = true
  entriesOk.value = true
  try {
    serviceEntries.value = await loadServiceEntries(apiServiceEntries)
    if (!serviceEntries.value.length) {
      entriesOk.value = false
    }
    const res = await apiCanteenMenu({
      date: new Date().toISOString().slice(0, 10),
      meal: 'lunch',
      page: 1,
      pageSize: 8,
      communityId: store.userInfo?.communityId,
    })
    todayMenu.value = res.data?.list || []
  } catch (_) {
    entriesOk.value = false
    serviceEntries.value = []
    todayMenu.value = []
    uni.showToast({ title: '加载失败，请下拉重试', icon: 'none' })
  } finally {
    loading.value = false
  }
}

async function onRefresh() {
  refreshing.value = true
  await loadData()
  refreshing.value = false
}

onShow(() => {
  syncTabBarUnreadBadge()
  loadData()
})

onPullDownRefresh(async () => {
  await loadData()
  uni.stopPullDownRefresh()
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.service-page {
  min-height: 100vh;
  height: 100vh;
  background: $sqx-bg-page;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
  width: 100%;
  overflow-x: hidden;
}

.scroll-area {
  flex: 1;
  height: 0;
  min-height: 0;
  box-sizing: border-box;
}

/* block: service-grid · grid-menu（对齐 index/index grid-wrap） */
.block-service-grid {
  flex-shrink: 0;
}

.entry-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: $sqx-gap-section;
  align-items: start;
  justify-items: center;
}

.entry-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-start;
  width: 100%;
  min-height: 0;
  box-sizing: border-box;
  transition: opacity 0.2s;

  &:active {
    opacity: 0.75;
  }
}

.entry-icon-box {
  width: 108rpx;
  height: 108rpx;
  flex: 0 0 108rpx;
  background: transparent;
}

.entry-icon {
  width: 100%;
  height: 100%;
  display: block;
}

.entry-name {
  display: block;
  width: 100%;
  margin-top: 12rpx;
  min-height: 34rpx;
  font-size: 28rpx;
  font-weight: 500;
  color: $sqx-text-body;
  line-height: 34rpx;
  text-align: center;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.service-page--elder {
  .entry-name {
    min-height: 64rpx;
    font-size: 26rpx;
    line-height: 32rpx;
    white-space: normal;
    text-overflow: clip;
    display: -webkit-box;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
    overflow: hidden;
    word-break: break-all;
  }
}

/* block: canteen-preview · dish-preview-list（对齐 index hot-activity + canteen dish-card） */
.block-canteen-preview {
  margin-top: $sqx-gap-section;
  flex-shrink: 0;
}

.block-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.page-loading {
  gap: 16rpx;
  padding: 80rpx $sqx-gap-page;
}

.page-loading__text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.preview-empty {
  min-height: 40vh;
  padding: 48rpx $sqx-gap-page;
}

.entries-empty {
  min-height: 200rpx;
  padding: 48rpx $sqx-gap-page;
  margin: 20rpx 24rpx 0;
}

.dish-preview-scroll {
  white-space: nowrap;
  padding-bottom: $sqx-gap-section;
}

.dish-preview-list {
  display: inline-flex;
  gap: $sqx-gap-section;
  padding: 0 $sqx-gap-page;
  box-sizing: border-box;
}

.dish-preview-item {
  display: inline-block;
  width: 220rpx;
  vertical-align: top;
  transition: opacity 0.2s;

  &:active {
    opacity: 0.88;
  }
}

.dish-preview-card {
  width: 100%;
  position: relative;
  overflow: hidden;
  box-sizing: border-box;
}

.dish-img-wrap {
  position: relative;
  width: 100%;
  height: 160rpx;
  border-radius: $sqx-radius-md;
  overflow: hidden;
  background: $sqx-bg-page;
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
  padding: 16rpx 0 0;
  min-height: 88rpx;
  box-sizing: border-box;
}

.dish-name {
  font-size: 26rpx;
  font-weight: 600;
  color: $sqx-text-primary;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.4;
}

.dish-price {
  display: block;
  margin-top: 8rpx;
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-orange;
  line-height: 1.2;
}

/* block: more-link · text-link（品牌浅色 CTA 卡片） */
.block-more-link {
  margin: $sqx-gap-section $sqx-gap-page 0;
  padding: 28rpx $sqx-padding-card;
  background: $sqx-brand-light;
  border: 2rpx solid rgba(29, 185, 84, 0.12);
  border-radius: $sqx-radius-xl;
  box-shadow: $sqx-shadow-card;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  transition: opacity 0.2s;

  &:active {
    opacity: 0.85;
  }
}

.more-link-text {
  flex: 1;
  font-size: 28rpx;
  color: $sqx-brand;
  font-weight: 600;
  line-height: 1.4;
}

.bottom-spacer {
  height: calc(120rpx + constant(safe-area-inset-bottom));
  height: calc(120rpx + env(safe-area-inset-bottom));
}
</style>

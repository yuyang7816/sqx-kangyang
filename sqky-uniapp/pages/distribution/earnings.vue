<template>
  <view class="earnings-page">
    <sqx-nav-bar title="我的收益" />

    <scroll-view
      scroll-y
      class="earnings-scroll"
      refresher-enabled
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
      @scrolltolower="loadMore"
    >
      <view v-if="loading" class="page-loading">
        <u-loading-icon size="48" color="var(--sqx-brand)" />
        <text class="page-loading__text">加载中...</text>
      </view>

      <template v-else>
        <!-- 收益概览 -->
        <view class="hero-wrap">
          <view class="hero-card">
            <view class="hero-card__badge">
              <text class="hero-card__badge-text">收益概览</text>
            </view>
            <text class="hero-card__desc">清晰区分团队贡献结构，便于快速查看返佣来源</text>

            <view class="hero-stats hero-stats--triple">
              <view class="hero-stats__item">
                <text class="hero-stats__num">{{ formatMoney(summary.totalEarnings) }}</text>
                <text class="hero-stats__label">总收益</text>
              </view>
              <view class="hero-stats__divider" />
              <view class="hero-stats__item">
                <text class="hero-stats__num">{{ formatMoney(summary.level1Earnings) }}</text>
                <text class="hero-stats__label">一级收益</text>
              </view>
              <view class="hero-stats__divider" />
              <view class="hero-stats__item">
                <text class="hero-stats__num">{{ formatMoney(summary.level2Earnings) }}</text>
                <text class="hero-stats__label">二级收益</text>
              </view>
            </view>
          </view>
        </view>

        <!-- Level tabs -->
        <view class="level-tabs-wrap">
          <view class="level-tabs">
            <view
              v-for="tab in levelTabs"
              :key="tab.level"
              :class="['level-tabs__item', activeLevel === tab.level && 'level-tabs__item--active']"
              @click="switchLevel(tab.level)"
            >
              <text>{{ tab.label }}</text>
            </view>
          </view>
        </view>

        <!-- 收益明细 -->
        <view class="detail-card">
          <view class="detail-card__head">
            <text class="detail-card__title">收益明细</text>
            <text class="detail-card__sub">按邀请层级查看好友带来的奖励</text>
          </view>

          <view class="detail-table__head">
            <text class="col-index">编号</text>
            <text class="col-avatar">头像</text>
            <text class="col-name">昵称</text>
            <text class="col-reward">奖励</text>
          </view>

          <view v-if="listLoading && list.length === 0" class="list-loading">
            <u-loading-icon size="36" color="var(--sqx-brand)" />
          </view>

          <view v-else-if="list.length === 0" class="list-empty">
            <sqx-empty use-uicon icon="rmb-circle" text="暂无数据" compact />
          </view>

          <view v-else class="detail-list">
            <view
              v-for="item in list"
              :key="item.id || item.index"
              class="detail-row"
            >
              <text class="col-index">{{ item.index }}</text>
              <view class="col-avatar">
                <image
                  class="detail-row__avatar"
                  :src="item.avatar || defaultAvatar"
                  mode="aspectFill"
                />
              </view>
              <text class="col-name">{{ item.nickname || '用户' }}</text>
              <text class="col-reward">+{{ formatMoney(item.reward) }}</text>
            </view>
            <view v-if="listLoading" class="list-more">加载中...</view>
            <view v-else-if="!hasMore && list.length > 0" class="list-more">没有更多了</view>
          </view>
        </view>
      </template>

      <view class="bottom-spacer" />
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import {
  apiDistributionEarningsSummary,
  apiDistributionEarningsList,
} from '@/api/index.js'
import { checkLogin, formatPrice } from '@/utils/index.js'
import { showApiError } from '@/common/mock.js'
import { useDefaultAvatar } from '@/composables/useDefaultAvatar.js'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'

const defaultAvatar = useDefaultAvatar()

const loading = ref(true)
const listLoading = ref(false)
const refreshing = ref(false)
const pageReady = ref(false)
const summary = ref({})
const activeLevel = ref(1)
const list = ref([])
const page = ref(1)
const hasMore = ref(true)
const limit = 10

const levelTabs = computed(() => [
  { level: 1, label: `一级 (${summary.value?.level1Count || 0})` },
  { level: 2, label: `二级 (${summary.value?.level2Count || 0})` },
])

const formatMoney = (v) => {
  const n = Number(v)
  if (Number.isNaN(n)) return '0.00'
  return formatPrice ? formatPrice(n) : n.toFixed(2)
}

async function loadSummary() {
  const res = await apiDistributionEarningsSummary()
  if (res?.code === 0) {
    summary.value = res.data || {}
  } else {
    showApiError(res?.msg || '收益概览加载失败')
  }
}

async function loadList(reset = false) {
  if (listLoading.value) return
  if (reset) {
    page.value = 1
    hasMore.value = true
    list.value = []
  }
  if (!hasMore.value && !reset) return

  listLoading.value = true
  try {
    const res = await apiDistributionEarningsList(activeLevel.value, page.value, limit)
    if (res?.code === 0) {
      const rows = res.data?.list || []
      const total = Number(res.data?.total || 0)
      list.value = reset ? rows : list.value.concat(rows)
      hasMore.value = list.value.length < total
      if (rows.length) page.value += 1
    } else {
      showApiError(res?.msg || '收益明细加载失败')
    }
  } catch (e) {
    showApiError('收益明细加载失败')
  } finally {
    listLoading.value = false
  }
}

async function bootstrap(showPageLoading = false) {
  if (showPageLoading) loading.value = true
  try {
    await loadSummary()
    await loadList(true)
  } finally {
    if (showPageLoading) loading.value = false
  }
}

onShow(async () => {
  if (!checkLogin()) return
  await bootstrap(!pageReady.value)
  pageReady.value = true
})

async function onRefresh() {
  refreshing.value = true
  await bootstrap()
  refreshing.value = false
}

function switchLevel(level) {
  if (activeLevel.value === level) return
  activeLevel.value = level
  loadList(true)
}

function loadMore() {
  loadList(false)
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.earnings-page {
  min-height: 100vh;
  background: $sqx-bg-page;
}

.earnings-scroll {
  height: 100vh;
  box-sizing: border-box;
}

.page-loading,
.list-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 0;
  gap: 16rpx;
}

.page-loading__text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.hero-wrap {
  padding: $sqx-gap-page $sqx-gap-page 0;
}

.hero-card {
  background: $sqx-brand-gradient;
  border-radius: 28rpx;
  padding: 28rpx 28rpx 32rpx;
  box-shadow: 0 12rpx 36rpx rgba(29, 185, 84, 0.28);
}

.hero-card__badge {
  display: inline-flex;
  padding: 8rpx 22rpx;
  border-radius: $sqx-radius-pill;
  background: #fff;
  margin-bottom: 16rpx;
}

.hero-card__badge-text {
  font-size: 24rpx;
  font-weight: 700;
  color: $sqx-brand;
}

.hero-card__desc {
  display: block;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.88);
  line-height: 1.5;
  margin-bottom: 24rpx;
}

.hero-stats {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 20rpx;
  padding: 28rpx 12rpx;
}

.hero-stats__item {
  flex: 1;
  text-align: center;
  min-width: 0;
}

.hero-stats__num {
  display: block;
  font-size: 36rpx;
  font-weight: 800;
  color: $sqx-brand;
  line-height: 1.15;
  margin-bottom: 8rpx;
}

.hero-stats--triple .hero-stats__num {
  font-size: 32rpx;
}

.hero-stats__label {
  display: block;
  font-size: 24rpx;
  color: $sqx-text-secondary;
}

.hero-stats__divider {
  width: 1rpx;
  height: 64rpx;
  background: $sqx-border;
  flex-shrink: 0;
}

.level-tabs-wrap {
  padding: 28rpx $sqx-gap-page 0;
}

.level-tabs {
  display: flex;
  width: 100%;
  box-sizing: border-box;
  padding: 8rpx;
  background: #fff;
  border-radius: $sqx-radius-pill;
  box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.06);
}

.level-tabs__item {
  flex: 1;
  height: 64rpx;
  border-radius: $sqx-radius-pill;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  font-weight: 600;
  color: $sqx-text-secondary;
  transition: background 0.2s, color 0.2s;

  &--active {
    background: $sqx-brand;
    color: #fff;
  }
}

.detail-card {
  margin: 28rpx $sqx-gap-page 0;
  background: #fff;
  border-radius: 24rpx;
  padding: 28rpx 24rpx 16rpx;
  box-shadow: $sqx-shadow-card;
}

.detail-card__head {
  margin-bottom: 20rpx;
}

.detail-card__title {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  margin-bottom: 8rpx;
}

.detail-card__sub {
  display: block;
  font-size: 24rpx;
  color: $sqx-text-secondary;
  line-height: 1.4;
}

.detail-table__head,
.detail-row {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.detail-table__head {
  background: rgba(29, 185, 84, 0.08);
  border-radius: 12rpx;
  padding: 16rpx 12rpx;
  margin-bottom: 8rpx;

  text {
    font-size: 24rpx;
    font-weight: 600;
    color: $sqx-text-secondary;
    text-align: center;
  }
}

.detail-row {
  padding: 20rpx 12rpx;
  border-bottom: 1rpx solid $sqx-border;

  &:last-child {
    border-bottom: none;
  }
}

.col-index {
  width: 80rpx;
  flex-shrink: 0;
  text-align: center;
  font-size: 26rpx;
  color: $sqx-text-body;
}

.col-avatar {
  width: 100rpx;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.col-name {
  flex: 1;
  min-width: 0;
  text-align: center;
  font-size: 26rpx;
  color: $sqx-text-primary;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.col-reward {
  width: 160rpx;
  flex-shrink: 0;
  text-align: right;
  font-size: 28rpx;
  font-weight: 700;
  color: $sqx-brand;
  padding-right: 8rpx;
  box-sizing: border-box;
}

.detail-row__avatar {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background: $sqx-bg-page;
}

.list-empty {
  padding: 24rpx 0 40rpx;
}

.list-more {
  text-align: center;
  font-size: 24rpx;
  color: $sqx-text-secondary;
  padding: 16rpx 0 8rpx;
}

.bottom-spacer {
  height: calc(48rpx + constant(safe-area-inset-bottom));
  height: calc(48rpx + env(safe-area-inset-bottom));
}
</style>

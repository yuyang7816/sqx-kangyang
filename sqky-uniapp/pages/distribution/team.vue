<template>
  <view class="team-page">
    <sqx-nav-bar title="我的团队" />

    <scroll-view
      scroll-y
      class="team-scroll"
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
        <!-- 团队数据 Hero -->
        <view class="hero-wrap">
          <view class="hero-card">
            <view class="hero-card__badge">
              <text class="hero-card__badge-text">团队数据</text>
            </view>
            <text class="hero-card__desc">邀请好友加入，实时查看团队规模</text>

            <view class="hero-stats">
              <view class="hero-stats__item">
                <text class="hero-stats__num">{{ summary.inviteCount || 0 }}</text>
                <text class="hero-stats__label">邀请好友（人）</text>
              </view>
              <view class="hero-stats__divider" />
              <view class="hero-stats__item">
                <text class="hero-stats__num">{{ formatMoney(summary.totalEarnings) }}</text>
                <text class="hero-stats__label">我的收益</text>
              </view>
            </view>

            <view class="rebate-box">
              <text class="rebate-box__title">返佣说明</text>
              <text
                v-for="(tip, idx) in rebateTips"
                :key="idx"
                class="rebate-box__line"
              >{{ tip }}</text>
            </view>

            <view class="hero-cta" @click="goInvite">邀请好友</view>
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

        <!-- Members -->
        <view class="members-card">
          <view class="members-card__head">
            <text class="members-card__title">团队成员</text>
            <text class="members-card__sub">按邀请层级查看成员加入时间</text>
          </view>

          <view class="members-table__head">
            <text class="col-index">编号</text>
            <text class="col-avatar">头像</text>
            <text class="col-name">昵称</text>
            <text class="col-time">时间</text>
          </view>

          <view v-if="listLoading && list.length === 0" class="list-loading">
            <u-loading-icon size="36" color="var(--sqx-brand)" />
          </view>

          <view v-else-if="list.length === 0" class="list-empty">
            <sqx-empty use-uicon icon="account" text="暂无邀请成员" compact />
          </view>

          <view v-else class="members-list">
            <view
              v-for="item in list"
              :key="item.userId || item.index"
              class="members-row"
            >
              <text class="col-index">{{ item.index }}</text>
              <view class="col-avatar">
                <image
                  class="members-row__avatar"
                  :src="item.avatar || defaultAvatar"
                  mode="aspectFill"
                />
              </view>
              <text class="col-name">{{ item.nickname || '用户' }}</text>
              <text class="col-time">{{ item.joinTime || '--' }}</text>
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
  apiDistributionTeamSummary,
  apiDistributionTeamMembers,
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

const rebateTips = computed(() => {
  const tips = summary.value?.rebateTips
  if (Array.isArray(tips) && tips.length) return tips
  const l1 = summary.value?.level1RateText || '10%'
  const l2 = summary.value?.level2RateText || '5%'
  return [`一级好友消费奖励 ${l1}`, `二级好友消费奖励 ${l2}`]
})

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
  const res = await apiDistributionTeamSummary()
  if (res?.code === 0) {
    summary.value = res.data || {}
  } else {
    showApiError(res?.msg || '团队数据加载失败')
  }
}

async function loadMembers(reset = false) {
  if (listLoading.value) return
  if (reset) {
    page.value = 1
    hasMore.value = true
    list.value = []
  }
  if (!hasMore.value && !reset) return

  listLoading.value = true
  try {
    const res = await apiDistributionTeamMembers(activeLevel.value, page.value, limit)
    if (res?.code === 0) {
      const rows = res.data?.list || []
      const total = Number(res.data?.total || 0)
      list.value = reset ? rows : list.value.concat(rows)
      hasMore.value = list.value.length < total
      if (rows.length) page.value += 1
    } else {
      showApiError(res?.msg || '成员列表加载失败')
    }
  } catch (e) {
    showApiError('成员列表加载失败')
  } finally {
    listLoading.value = false
  }
}

async function bootstrap(showPageLoading = false) {
  if (showPageLoading) loading.value = true
  try {
    await loadSummary()
    await loadMembers(true)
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
  loadMembers(true)
}

function loadMore() {
  loadMembers(false)
}

const goInvite = () => uni.navigateTo({ url: '/pages/distribution/qrcode' })
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.team-page {
  min-height: 100vh;
  background: $sqx-bg-page;
}

.team-scroll {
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
  padding: 28rpx 16rpx;
  margin-bottom: 20rpx;
}

.hero-stats__item {
  flex: 1;
  text-align: center;
}

.hero-stats__num {
  display: block;
  font-size: 44rpx;
  font-weight: 800;
  color: $sqx-brand;
  line-height: 1.15;
  margin-bottom: 8rpx;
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

.rebate-box {
  background: rgba(0, 0, 0, 0.12);
  border-radius: 16rpx;
  padding: 20rpx 24rpx;
  margin-bottom: 24rpx;
}

.rebate-box__title {
  display: block;
  font-size: 26rpx;
  font-weight: 700;
  color: #fff;
  margin-bottom: 10rpx;
}

.rebate-box__line {
  display: block;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.9);
  line-height: 1.6;
}

.hero-cta {
  height: 88rpx;
  border-radius: 20rpx;
  background: #fff;
  color: $sqx-brand;
  font-size: 30rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: opacity 0.2s;

  &:active {
    opacity: 0.88;
  }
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

.members-card {
  margin: 28rpx $sqx-gap-page 0;
  background: #fff;
  border-radius: 24rpx;
  padding: 28rpx 24rpx 16rpx;
  box-shadow: $sqx-shadow-card;
}

.members-card__head {
  margin-bottom: 20rpx;
}

.members-card__title {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  margin-bottom: 8rpx;
}

.members-card__sub {
  display: block;
  font-size: 24rpx;
  color: $sqx-text-secondary;
  line-height: 1.4;
}

.members-table__head,
.members-row {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.members-table__head {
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

.members-row {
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

.col-time {
  width: 180rpx;
  flex-shrink: 0;
  text-align: center;
  font-size: 24rpx;
  color: $sqx-text-secondary;
}

.members-row__avatar {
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

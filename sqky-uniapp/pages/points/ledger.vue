<template>
  <view class="ledger-page">
    <sqx-safe-top bg="#FFFFFF" :capsule-padding="true">
      <view class="nav-row">
        <view class="nav-back" @click="goBack">
          <u-icon name="arrow-left" color="#333" size="20" />
        </view>
        <text class="nav-title">积分明细</text>
        <text class="nav-action" @click="goPointsMall">积分商城</text>
      </view>
    </sqx-safe-top>

    <view class="block-tabs">
      <u-tabs
        :list="tabs"
        :current="curTab"
        v-bind="tabProps"
        :inactiveStyle="tabInactiveStyle"
        lineHeight="4"
        lineWidth="40"
        :scrollable="false"
        @change="onTabChange"
      />
    </view>

    <view v-if="loading && !list.length" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载中...</text>
    </view>

    <view v-else-if="!list.length" class="block-empty">
      <sqx-empty use-uicon icon="star" text="暂无积分明细">
        <text class="empty-hint">参与志愿服务、确认收货等可获得积分</text>
      </sqx-empty>
    </view>

    <view v-else class="block-list">
      <view v-for="item in list" :key="item.id" class="ledger-item">
        <view class="ledger-item__main">
          <text class="ledger-item__title">{{ item.title }}</text>
          <text class="ledger-item__time">{{ item.createTime }}</text>
        </view>
        <view class="ledger-item__right">
          <text
            class="ledger-item__points"
            :class="item.changePoints > 0 ? 'is-plus' : 'is-minus'"
          >{{ formatPoints(item.changePoints) }}</text>
          <text class="ledger-item__balance">余额 {{ item.balanceAfter ?? '-' }}</text>
        </view>
      </view>
      <view class="loadmore-wrap">
        <u-loadmore :status="loadStatus" />
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiPointsLedger } from '@/api/index.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import { checkLogin } from '@/utils/index.js'
import { showApiError } from '@/common/mock.js'
import { UVIEW_TAB_PROPS } from '@/styles/shell-tokens.js'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'

const tabProps = UVIEW_TAB_PROPS
const tabInactiveStyle = 'color:var(--sqx-text-secondary);font-size:28rpx'
const tabs = [{ name: '全部' }, { name: '获得' }, { name: '消耗' }]
/** '' | 1 | 2 */
const tabDirection = [undefined, 1, 2]

const curTab = ref(0)
const list = ref([])
const page = ref(1)
const loading = ref(false)
const loadStatus = ref('loadmore')

function formatPoints(n) {
  const v = Number(n) || 0
  return v > 0 ? `+${v}` : `${v}`
}

async function loadList(reset = false) {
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
      const res = await apiPointsLedger(page.value, PAGE_LIMIT, tabDirection[curTab.value])
      if (res.code !== 0) {
        showApiError(res.msg || '加载失败')
        return
      }
      const rows = res.data?.list || []
      list.value = reset ? rows : list.value.concat(rows)
      if (rows.length < PAGE_LIMIT) loadStatus.value = 'nomore'
      else {
        loadStatus.value = 'loadmore'
        page.value += 1
      }
    })
  } finally {
    loading.value = false
  }
}

function onTabChange(e) {
  curTab.value = typeof e === 'number' ? e : (e?.index ?? 0)
  loadList(true)
}

function goBack() {
  uni.navigateBack({ fail: () => uni.switchTab({ url: '/pages/my/index' }) })
}

function goPointsMall() {
  uni.navigateTo({ url: '/pages/points/index' })
}

onMounted(() => {
  if (!checkLogin()) return
  loadList(true)
})

onPullDownRefresh(() => loadList(true))
onReachBottom(() => {
  if (loadStatus.value === 'loadmore') loadList(false)
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.ledger-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;
}

.nav-row {
  flex: 1;
  height: 100%;
  display: flex;
  align-items: center;
}

.nav-back {
  min-width: 120rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: flex-start;
}

.nav-title {
  flex: 1;
  text-align: center;
  font-size: 34rpx;
  font-weight: 600;
  color: $sqx-text-primary;
}

.nav-action {
  min-width: 120rpx;
  padding: 8rpx 0;
  font-size: 26rpx;
  font-weight: 500;
  color: $sqx-brand;
  line-height: 1;
  text-align: right;
  flex-shrink: 0;

  &:active {
    opacity: 0.75;
  }
}

.block-tabs {
  background: $sqx-bg-card;
  position: sticky;
  top: 0;
  z-index: 2;
}

.page-loading,
.block-empty {
  min-height: 50vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
}

.page-loading__text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.empty-hint {
  margin-top: 16rpx;
  font-size: 24rpx;
  color: $sqx-text-placeholder;
  line-height: 1.5;
  text-align: center;
}

.block-list {
  padding: 16rpx $sqx-gap-page 32rpx;
  box-sizing: border-box;
}

.ledger-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24rpx;
  background: $sqx-bg-card;
  border-radius: $sqx-radius-md;
  padding: 28rpx 24rpx;
  margin-bottom: 16rpx;
  box-sizing: border-box;
}

.ledger-item__main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.ledger-item__title {
  font-size: 28rpx;
  color: $sqx-text-primary;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ledger-item__time {
  font-size: 24rpx;
  color: $sqx-text-placeholder;
}

.ledger-item__right {
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8rpx;
}

.ledger-item__points {
  font-size: 32rpx;
  font-weight: 700;

  &.is-plus {
    color: $sqx-brand;
  }

  &.is-minus {
    color: $sqx-text-primary;
  }
}

.ledger-item__balance {
  font-size: 22rpx;
  color: $sqx-text-placeholder;
}

.loadmore-wrap {
  padding: 16rpx 0 8rpx;
}
</style>

<template>
  <view class="page">
    <sqx-nav-bar title="我的投递" />

    <view v-if="loading && !list.length" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载中...</text>
    </view>

    <view v-else-if="!list.length" class="block-empty">
      <sqx-empty
        use-uicon
        icon="bag"
        text="暂无投递记录"
        btn-text="去看看岗位"
        @action="goJobList"
      />
    </view>

    <view v-else class="list-wrap">
      <view class="list-summary">
        <text class="list-summary__text">共 {{ list.length }}{{ hasMore ? '+' : '' }} 条投递</text>
        <text class="list-summary__hint">点击卡片可查看岗位详情</text>
      </view>

      <view
        v-for="item in list"
        :key="item.id"
        class="apply-card"
        :class="`apply-card--${statusTone(item.status)}`"
        @click="goDetail(item.jobCode)"
      >
        <view class="apply-card__accent" />

        <view class="apply-card__body">
          <view class="apply-card__header">
            <text class="apply-card__title">{{ item.jobTitle || '岗位' }}</text>
            <view class="status-pill" :class="`status-pill--${statusTone(item.status)}`">
              <view class="status-pill__dot" />
              <text class="status-pill__text">{{ statusText(item.status) }}</text>
            </view>
          </view>

          <text class="apply-card__salary">{{ salaryDisplay(item) }}</text>
          <text class="apply-card__tip">{{ statusTip(item.status) }}</text>

          <view class="apply-card__footer">
            <view class="apply-card__time-wrap">
              <u-icon name="clock" size="22" color="#bbbbbb" />
              <text class="apply-card__time">{{ formatApplyTime(item.applyTime) }}</text>
            </view>
            <view class="apply-card__cta" @click.stop="goDetail(item.jobCode)">
              <text class="apply-card__cta-text">查看岗位</text>
              <u-icon name="arrow-right" size="22" color="#fff" />
            </view>
          </view>
        </view>
      </view>

      <view class="loadmore-wrap">
        <u-loadmore :status="loadStatus" />
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiJobMyApplications } from '@/api/index.js'
import { showToast } from '@/utils/index.js'
import { formatJobSalary } from '@/utils/communityLife.js'
import { isServiceStaff } from '@/utils/user.js'
import { useStore } from '@/store/index.js'
import { extractPageList } from '@/utils/mallOrder.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'

const store = useStore()
const list = ref([])
const loading = ref(false)
const page = ref(1)
const hasMore = ref(true)
const isFirstShow = ref(true)

const loadStatus = computed(() => {
  if (loading.value && list.value.length) return 'loading'
  if (!hasMore.value) return 'nomore'
  return 'loadmore'
})

const statusText = (s) =>
  ({ 1: '已投递', 2: '已联系', 3: '已录用', 4: '不合适' }[s] || '已投递')

const statusTone = (s) =>
  ({ 1: 'green', 2: 'blue', 3: 'orange', 4: 'gray' }[s] || 'green')

const statusTip = (s) =>
  ({
    1: '已提交简历，等待招聘方查看',
    2: '招聘方已联系，请留意来电或短信',
    3: '恭喜，该岗位已录用',
    4: '本次未通过，可继续看看其他岗位',
  }[s] || '已提交简历，等待招聘方查看')

const salaryDisplay = (item) => {
  const formatted = formatJobSalary(item.salary, item.salaryUnit, '')
  if (formatted) return formatted
  const raw = item.salaryText || ''
  if (!raw) return '面议'
  const m = String(raw).match(/^(\d+(?:\.\d+)?)\s*(month|mon|day|hour|月|天|时|小时)$/i)
  if (m) return formatJobSalary(m[1], m[2], raw)
  return raw
}

const formatApplyTime = (t) => {
  if (!t) return '投递时间 --'
  const s = String(t).replace('T', ' ')
  // 去掉秒，阅读更干净
  const compact = s.length >= 16 ? s.slice(0, 16) : s
  return `投递于 ${compact}`
}

const load = async (reset = false) => {
  if (loading.value) return
  if (reset) {
    page.value = 1
    hasMore.value = true
    list.value = []
  }
  if (!hasMore.value) return
  loading.value = true
  try {
    await withListLoading(async () => {
      const res = await apiJobMyApplications(page.value)
      if (res.code === 0) {
        const rows = extractPageList(res.data)
        list.value = reset ? rows : list.value.concat(rows)
        if (rows.length < PAGE_LIMIT) hasMore.value = false
        else page.value += 1
      } else {
        showToast(res.msg || '加载失败')
      }
    })
  } catch (e) {
    showToast('加载失败')
  } finally {
    loading.value = false
  }
}

const goDetail = (code) => {
  if (code) uni.navigateTo({ url: `/pages/job/detail?code=${encodeURIComponent(code)}` })
}

const goJobList = () => {
  uni.navigateTo({ url: '/pages/job/index' })
}

onShow(() => {
  if (isServiceStaff(store.userInfo)) {
    uni.redirectTo({ url: '/pages/job/index' })
    return
  }
  if (isFirstShow.value) {
    isFirstShow.value = false
    load(true)
    return
  }
  load(true)
})

onPullDownRefresh(() => load(true))
onReachBottom(() => load(false))
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;
}

.page-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  gap: 16rpx;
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

.list-wrap {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  padding: $sqx-gap-section $sqx-gap-page;
  padding-bottom: calc(40rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
}

.list-summary {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 16rpx;
  padding: 4rpx 4rpx 0;

  &__text {
    font-size: 26rpx;
    font-weight: 700;
    color: $sqx-text-primary;
  }

  &__hint {
    font-size: 22rpx;
    color: $sqx-text-placeholder;
  }
}

.apply-card {
  position: relative;
  display: flex;
  background: $sqx-bg-card;
  border-radius: $sqx-radius-xl;
  overflow: hidden;
  box-shadow: $sqx-shadow-card;
  box-sizing: border-box;

  &:active {
    opacity: 0.96;
  }

  &__accent {
    width: 8rpx;
    flex-shrink: 0;
    background: $sqx-brand;
  }

  &--blue &__accent { background: $sqx-blue; }
  &--orange &__accent { background: $sqx-orange; }
  &--gray &__accent { background: #9aa3af; }

  &__body {
    flex: 1;
    min-width: 0;
    padding: 28rpx 28rpx 24rpx 24rpx;
  }

  &__header {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 16rpx;
  }

  &__title {
    flex: 1;
    min-width: 0;
    font-size: 32rpx;
    font-weight: 700;
    color: $sqx-text-primary;
    line-height: 1.4;
    display: -webkit-box;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
    overflow: hidden;
  }

  &__salary {
    display: block;
    margin-top: 14rpx;
    font-size: 30rpx;
    font-weight: 700;
    color: $sqx-orange;
    line-height: 1.3;
  }

  &__tip {
    display: block;
    margin-top: 10rpx;
    font-size: 24rpx;
    color: $sqx-text-secondary;
    line-height: 1.45;
  }

  &__footer {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16rpx;
    margin-top: 22rpx;
    padding-top: 20rpx;
    border-top: 1rpx solid $sqx-border;
  }

  &__time-wrap {
    flex: 1;
    min-width: 0;
    display: flex;
    align-items: center;
    gap: 8rpx;
  }

  &__time {
    flex: 1;
    min-width: 0;
    font-size: 24rpx;
    color: $sqx-text-placeholder;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__cta {
    flex-shrink: 0;
    height: 56rpx;
    padding: 0 20rpx 0 24rpx;
    border-radius: $sqx-radius-round;
    background: $sqx-brand-gradient;
    display: flex;
    align-items: center;
    gap: 4rpx;
    box-shadow: 0 6rpx 16rpx rgba(29, 185, 84, 0.22);

    &:active {
      opacity: 0.9;
    }
  }

  &__cta-text {
    font-size: 24rpx;
    font-weight: 700;
    color: #fff;
    line-height: 1;
    white-space: nowrap;
  }
}

.status-pill {
  flex-shrink: 0;
  height: 44rpx;
  padding: 0 14rpx;
  border-radius: $sqx-radius-round;
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
  box-sizing: border-box;

  &__dot {
    width: 12rpx;
    height: 12rpx;
    border-radius: 50%;
    background: currentColor;
  }

  &__text {
    font-size: 22rpx;
    font-weight: 600;
    line-height: 1;
    white-space: nowrap;
  }

  &--green {
    background: $sqx-brand-light;
    color: $sqx-brand-dark;
  }
  &--blue {
    background: #E8F0FE;
    color: $sqx-blue;
  }
  &--orange {
    background: $sqx-orange-light;
    color: $sqx-orange;
  }
  &--gray {
    background: #EEF1F4;
    color: #5A6270;
  }
}

.loadmore-wrap {
  padding: 8rpx 0 0;
}
</style>

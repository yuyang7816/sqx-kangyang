<template>
  <view class="page-container">
  <sqx-nav-bar title="我的报名" />

    <!-- 加载中（首屏'-->
    <view class="load-tip" v-if="loading && list.length === 0">
      <u-loading-icon text="加载'.." color="var(--sqx-brand)"></u-loading-icon>
    </view>

    <!-- 空'-->
    <sqx-empty
      v-else-if="!loading && list.length === 0"
      icon="calendar"
      :use-uicon="true"
      text="暂无报名记录"
      btn-text="去报名活动"
      @action="goActivity"
    />

    <!-- 卡片列表 -->
    <view v-else class="list-wrap">
      <sqx-list-card
        v-for="item in list"
        :key="item.id || item.activityId"
        class="mylist-card"
        :image="item.cover || DEFAULT_ACTIVITY"
        :title="item.title || item.activityTitle"
        :status-text="registerStatusText(item)"
        :status-type="registerStatusType(item)"
        :meta-rows="buildMetaRows(item)"
        @click="goDetail(item.activityId || item.id)"
      >
        <template #footer>
          <view class="card-footer">
            <text class="register-time">
              报名时间：{{ formatDate(item.registerTime, 'YYYY-MM-DD') || '--' }}
            </text>
            <view
              v-if="canCancel(item)"
              class="cancel-btn"
              @click.stop="onCancel(item)"
            >取消报名</view>
            <view
              v-else
              class="detail-btn"
              @click.stop="goDetail(item.activityId || item.id)"
            >查看详情</view>
          </view>
        </template>
      </sqx-list-card>

      <view class="loadmore-wrap">
        <u-loadmore :status="loadStatus" />
      </view>
    </view>
  </view>
</template>

<script setup>
import { DEFAULT_ACTIVITY } from '@/common/assets'
import { ref } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiMyActivities } from '@/api/index.js'
import { formatDate, showToast, checkLogin } from '@/utils/index.js'
import { isServiceStaff } from '@/utils/user.js'
import { useStore } from '@/store/index.js'
import { normalizeMyActivities } from '@/utils/communityLife.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'

const store = useStore()
const list = ref([])
const loading = ref(false)
const loadStatus = ref('loadmore')
const page = ref(1)
const pageSize = PAGE_LIMIT

onLoad(() => {
  if (!checkLogin()) return
  if (isServiceStaff(store.userInfo)) {
    uni.redirectTo({ url: '/pages/activity/index' })
    return
  }
  uni.setNavigationBarTitle({ title: '我的报名' })
  loadList(true)
})

onPullDownRefresh(() => {
  loadList(true)
})

onReachBottom(() => {
  if (loadStatus.value === 'loadmore') loadList(false)
})

const loadList = async (isRefresh = false) => {
  if (loading.value) return
  if (!isRefresh && loadStatus.value !== 'loadmore') return
  loading.value = true
  try {
    await withListLoading(async () => {
      const currentPage = isRefresh ? 1 : page.value
      const res = await apiMyActivities(currentPage)
      if (res.code === 0) {
        const data = normalizeMyActivities(res.data?.list || res.data || [])
        if (isRefresh) {
          list.value = data
          page.value = 1
          loadStatus.value = 'loadmore'
        } else {
          list.value = [...list.value, ...data]
        }
        if (data.length < pageSize) {
          loadStatus.value = 'nomore'
        } else {
          loadStatus.value = 'loadmore'
          page.value = currentPage + 1
        }
      } else {
        showToast(res.msg || '加载失败')
      }
    })
  } catch (e) {
    showToast('加载失败，请重试')
  } finally {
    loading.value = false
  }
}

/** 报名状态：待开始 / 进行中 / 已完成 / 已取消 */
const registerStatusText = (item) => {
  if (item._cancelled) return '已取消'
  const now = Date.now()
  const start = new Date(item.startTime || item.activityStartTime).getTime()
  const end = item.endTime ? new Date(item.endTime).getTime() : null
  if (end && now > end) return '已完成'
  if (!isNaN(start) && now >= start) return '进行中'
  return '待开始'
}

const registerStatusType = (item) => {
  const text = registerStatusText(item)
  const map = { 待开始: 'green', 进行中: 'blue', 已完成: 'blue', 已取消: 'red' }
  return map[text] || 'gray'
}

const buildMetaRows = (item) => {
  const rows = []
  const startTime = item.startTime || item.activityStartTime
  if (startTime) {
    rows.push({
      icon: 'clock-fill',
      text: formatDate(startTime, 'YYYY-MM-DD HH:mm'),
    })
  }
  if (item.location) {
    rows.push({ icon: 'map-fill', text: item.location })
  }
  return rows
}

const canCancel = (item) => {
  if (item._cancelled) return false
  const text = registerStatusText(item)
  return text === '待开始' && item.status !== 3
}

const goDetail = (id) => {
  if (!id) return
  uni.navigateTo({ url: `/pages/activity/detail?id=${id}` })
}

const goActivity = () => {
  uni.navigateTo({ url: '/pages/activity/index' })
}

const onCancel = (item) => {
  uni.showModal({
    title: '取消报名',
    content: `确认取消「${item.title || item.activityTitle}」的报名？`,
    success: (res) => {
      if (res.confirm) {
        showToast('已取消报名')
        item._cancelled = true
      }
    },
  })
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.list-wrap {
  padding: $sqx-gap-page;
  padding-bottom: calc(40rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
  display: flex;
  flex-direction: column;
  gap: $sqx-gap-section;
  box-sizing: border-box;
}

/* 对齐 activity/index 列表'typography + sqx-list-card Token */
.mylist-card {
  width: 100%;

  :deep(.sqx-list-card__thumb) {
    width: 176rpx;
    height: 176rpx;
    border-radius: $sqx-radius-md;
  }

  :deep(.sqx-list-card__body) {
    gap: 10rpx;
  }

  :deep(.sqx-list-card__head) {
    align-items: center;
    gap: 16rpx;
  }

  :deep(.sqx-list-card__title) {
    font-size: 30rpx;
    line-height: 1.4;
  }

  :deep(.sqx-list-card__meta) {
    gap: 8rpx;
    font-size: 26rpx;
    line-height: 1.4;
  }

  :deep(.sqx-list-card__meta .u-icon__icon) {
    font-size: 28rpx !important;
  }

  :deep(.sqx-tag) {
    flex-shrink: 0;
  }

  :deep(.sqx-list-card__footer) {
    margin-top: 4rpx;
  }
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  padding-top: 16rpx;
  margin-top: 4rpx;
  border-top: 1rpx solid $sqx-border;
}

.register-time {
  flex: 1;
  min-width: 0;
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.4;
}

/* 对齐 order/index btn-action-gray 次要操作 */
.cancel-btn,
.detail-btn {
  flex-shrink: 0;
  height: $sqx-btn-h-md;
  min-width: $sqx-btn-min-md;
  padding: 0 $sqx-btn-px-md;
  border-radius: $sqx-radius-round;
  border: 1rpx solid $sqx-divider;
  color: $sqx-text-body;
  font-size: $sqx-btn-fs-md;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  white-space: nowrap;
}

.detail-btn {
  color: $sqx-brand-dark;
  border-color: rgba(29, 185, 84, 0.28);
  background: $sqx-brand-light;
}

.loadmore-wrap {
  padding: 8rpx 0 16rpx;
}

.load-tip {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 60vh;
}
</style>

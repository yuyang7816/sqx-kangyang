<template>
  <view class="page">
    <sqx-nav-bar title="我的志愿" />

    <view v-if="loading && !list.length" class="empty">加载中...</view>
    <view v-else-if="!list.length" class="empty">
      <sqx-empty use-uicon icon="account" text="暂无志愿记录" btn-text="去报名" @action="goVolunteer" />
    </view>
    <view
      v-for="item in list"
      :key="item.id"
      class="card"
      @click="goDetail(item.activityCode)"
    >
      <view v-if="item.cover" class="card__thumb" @click.stop>
        <sqx-image
          class="card__thumb-img"
          :src="item.cover"
          :urls="[item.cover]"
          mode="aspectFill"
        />
      </view>
      <view class="card__body">
        <view class="row">
          <text class="title">{{ item.activityTitle || '志愿活动' }}</text>
          <sqx-tag
            :text="item.statusName || '已报名'"
            :type="statusType(item)"
            size="md"
          />
        </view>
        <text v-if="item.checkinCode && item.checkinStatus !== 2" class="code">
          核销码 {{ item.checkinCode }}
        </text>
        <text v-if="item.serviceHours" class="hours">服务时长 {{ item.serviceHours }} 小时</text>
        <text v-if="itemRewardPoints(item)" class="points">
          {{ item.checkinStatus === 2 ? '已获' : '可获' }} {{ itemRewardPoints(item) }} 积分
        </text>
        <text class="tip">{{ tipText(item) }}</text>
        <view class="card__footer">
          <text class="time">报名时间 {{ item.applyTime || '--' }}</text>
          <view class="detail-btn" @click.stop="goDetail(item.activityCode)">查看详情</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiVolunteerMyRecords } from '@/api/index.js'
import { showToast } from '@/utils/index.js'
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

const statusType = (item) => {
  if (item.status === 2) return 'red'
  if (item.checkinStatus === 2) return 'blue'
  if (item.checkinStatus === 1) return 'orange'
  return 'green'
}

const tipText = (item) => {
  if (item.checkinStatus === 2) return '已签退完成，时长与积分已入账'
  if (item.checkinStatus === 1) return '服务进行中，结束后由工作人员签退'
  return '请到现场出示核销码，由工作人员签到开始'
}

const itemRewardPoints = (item) => {
  if (item.rewardPoints != null && Number(item.rewardPoints) > 0) return Number(item.rewardPoints)
  return 0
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
      const res = await apiVolunteerMyRecords(page.value)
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
  if (code) uni.navigateTo({ url: `/pages/volunteer/detail?code=${encodeURIComponent(code)}` })
}

const goVolunteer = () => {
  uni.navigateTo({ url: '/pages/volunteer/index' })
}

onShow(() => {
  if (isServiceStaff(store.userInfo)) {
    uni.redirectTo({ url: '/pages/volunteer/index' })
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

.page { min-height: 100vh; background: #f5f7f9; padding: 24rpx; box-sizing: border-box; }
.empty { text-align: center; color: #999; padding: 80rpx 0; }
.card {
  display: flex;
  gap: 20rpx;
  background: #fff;
  border-radius: 16rpx;
  padding: 28rpx;
  margin-bottom: 20rpx;
  box-sizing: border-box;
}
.card__thumb {
  width: 160rpx;
  height: 160rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
  overflow: hidden;
  background: #f0f2f5;
}
.card__thumb-img {
  width: 100%;
  height: 100%;
  display: block;
}
.card__body { flex: 1; min-width: 0; }
.row { display: flex; justify-content: space-between; align-items: center; gap: 16rpx; }
.title { font-size: 30rpx; font-weight: 600; color: #222; flex: 1; min-width: 0; }
.code { display: block; margin-top: 12rpx; color: #17a648; font-size: 26rpx; font-weight: 600; }
.hours { display: block; margin-top: 8rpx; color: #666; font-size: 26rpx; }
.points { display: block; margin-top: 6rpx; color: #17a648; font-size: 26rpx; }
.tip { display: block; margin-top: 8rpx; color: #999; font-size: 24rpx; }
.card__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 16rpx;
  gap: 16rpx;
}
.time { color: #999; font-size: 24rpx; flex: 1; min-width: 0; }
.detail-btn {
  flex-shrink: 0;
  padding: 8rpx 20rpx;
  border-radius: 999rpx;
  background: #e8f8ee;
  color: #17a648;
  font-size: 24rpx;
  font-weight: 600;
}
</style>

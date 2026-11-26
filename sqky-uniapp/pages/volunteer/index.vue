<template>
  <view class="volunteer-page">
  <sqx-nav-bar title="志愿服务">
    <template v-if="!isStaff" #right>
      <view class="nav-mylist-btn" @click.stop="goMyList">我的志愿</view>
    </template>
  </sqx-nav-bar>

    <!-- 顶部统计 · 对齐原型 33_志愿服务 -->
    <view class="block-stats">
      <view class="stats-card">
        <view class="stats-card__main">
          <view class="stats-card__left">
            <text class="stats-card__label">累计志愿时长</text>
            <view class="stats-card__hours-row">
              <text class="stats-card__number">{{ stats?.totalHours ?? 0 }}</text>
              <text class="stats-card__unit">小时</text>
            </view>
            <text class="stats-card__points-label">可兑换积分</text>
            <text class="stats-card__points">{{ exchangePoints }}</text>
          </view>
          <view class="stats-card__right">
            <view class="stats-card__medal">🏅</view>
            <view class="stats-card__exchange" @click="goExchange">立即兑换</view>
          </view>
        </view>
      </view>
    </view>

    <view class="section-row">
      <text class="section-row__title">招募中活动</text>
      <text class="section-row__count">共 {{ list.length || stats?.activityCount || 0 }} 个活动</text>
    </view>

    <view v-if="loading && list.length === 0" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载'..</text>
    </view>

    <!-- block: activity-list · volunteer-card-list -->
    <view v-else-if="list.length" class="block-activity-list">
      <sqx-card
        v-for="item in list"
        :key="item.activityCode || item.id"
        padding="none"
        :radius="20"
        :shadow="true"
        class="volunteer-card"
        @click="goDetail(item)"
      >
        <view class="volunteer-card__cover" @click.stop="goDetail(item)">
          <sqx-image
            :src="item.cover || DEFAULT_VOLUNTEER"
            mode="aspectFit"
          />
        </view>
        <view class="volunteer-card__body">
          <view class="volunteer-card__header">
            <text class="volunteer-card__title">{{ item.title }}</text>
            <sqx-tag
              v-if="statusMeta(item).text"
              :text="statusMeta(item).text"
              :type="statusMeta(item).type"
            />
          </view>

          <view class="volunteer-card__meta">
            <view class="info-row">
              <view class="info-row__icon">
                <u-icon name="clock" size="14" color="#999999" />
              </view>
              <text class="info-row__text">{{ formatDate(item.startTime, 'MM-DD HH:mm') }}</text>
            </view>
            <view class="info-row">
              <view class="info-row__icon">
                <u-icon name="map" size="15" color="#999999" />
              </view>
              <text class="info-row__text">{{ item.meetingPoint || item.location || '地点待定' }}</text>
            </view>
            <view v-if="item.duration || item.rewardPoints" class="volunteer-card__duration">
              <sqx-tag v-if="item.duration" :text="`${item.duration}小时/次`" type="orange" size="sm" />
              <sqx-tag
                v-if="item.rewardPoints"
                :text="`完成+${item.rewardPoints}积分`"
                type="green"
                size="sm"
              />
            </view>
          </view>

          <view class="volunteer-card__footer">
            <view v-if="item.maxCount" class="quota-progress">
              <view class="quota-progress__meta">
                <text class="quota-progress__text">
                  已报{{ item.appliedCount || 0 }} / {{ item.maxCount }}
                </text>
                <text v-if="isFull(item)" class="quota-progress__full">已满</text>
              </view>
              <view class="quota-progress__bar">
                <view
                  class="quota-progress__fill"
                  :class="{ 'quota-progress__fill--full': quotaPercent(item) >= 100 }"
                  :style="{ width: quotaPercent(item) + '%' }"
                />
              </view>
            </view>

            <view
              v-if="!isStaff"
              class="volunteer-card__apply"
              :class="{
                'volunteer-card__apply--disabled': isApplyDisabled(item),
                'volunteer-card__apply--applied': item.hasApplied,
                'volunteer-card__apply--ended': isEnded(item)
              }"
              @click="onApply(item)"
            >
              <text>{{ getApplyBtnText(item) }}</text>
            </view>
          </view>
        </view>
      </sqx-card>

      <view class="loadmore-wrap">
        <u-loadmore :status="loadStatus" />
      </view>
    </view>

    <!-- block: empty · empty-state -->
    <view v-else class="block-empty">
      <sqx-empty use-uicon icon="account" text="暂无志愿活动" />
    </view>

    <sqx-community-picker
      v-model:show="communityPickerShow"
      @success="onCommunityBindSuccess"
    />

  </view>
</template>

<script setup>
import { DEFAULT_VOLUNTEER } from '@/common/assets'
import { ref, computed } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiVolunteerStats, apiVolunteerActivities, apiVolunteerApply } from '@/api/index.js'
import { formatDate, showToast, checkLogin } from '@/utils/index.js'
import { normalizeVolunteerActivities, normalizeVolunteerStats } from '@/utils/communityLife.js'
import { useCommunityBind } from '@/composables/useCommunityBind.js'
import { useStore } from '@/store/index.js'
import { isServiceStaff } from '@/utils/user.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import SqxCard from '@/components/sqx-card/sqx-card.vue'
import SqxTag from '@/components/sqx-tag/sqx-tag.vue'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'
import SqxSectionHeader from '@/components/sqx-section-header/sqx-section-header.vue'

const store = useStore()
const isStaff = computed(() => isServiceStaff(store.userInfo))
const isStaffUser = () => isStaff.value

const {
  communityId,
  communityPickerShow,
  checkCommunityGate,
} = useCommunityBind()

const stats = ref({ totalHours: 0, activityCount: 0, badges: [] })
const list = ref([])
const loading = ref(false)
const loadStatus = ref('loadmore')
const page = ref(1)
const pageSize = PAGE_LIMIT

const exchangePoints = computed(() => {
  const hours = Number(stats.value?.totalHours) || 0
  const rate = Number(stats.value?.pointsPerHour) || 0
  return rate > 0 ? Math.floor(hours * rate) : 0
})

const isFull = (item) => item.maxCount && (item.appliedCount || 0) >= item.maxCount

const quotaPercent = (item) => {
  if (!item.maxCount) return 0
  return Math.min(100, ((item.appliedCount || 0) / item.maxCount) * 100)
}

const isEnded = (item) => item?.status === 0 || item?.status === 3

const isApplyDisabled = (item) =>
  isStaffUser() || !!item?.hasApplied || isEnded(item) || (isFull(item) && !item.hasApplied)

const statusMeta = (item) => {
  if (item.hasApplied) return { text: '已报名', type: 'green' }
  if (isEnded(item)) return { text: '已结束', type: 'gray' }
  if (isFull(item)) return { text: '已满', type: 'orange' }
  if (item.status === 2) return { text: '名额紧张', type: 'orange' }
  return { text: '招募中', type: 'green' }
}

onLoad(() => {
  uni.setNavigationBarTitle({ title: '志愿服务' })
  if (!checkCommunityGate({ tip: '绑定社区后可查看本社区志愿活动' })) return
  loadStats()
  loadList(true)
})

const onCommunityBindSuccess = () => {
  loadStats()
  loadList(true)
}

onPullDownRefresh(async () => {
  await Promise.all([loadStats(), loadList(true)])
})

onReachBottom(() => {
  if (loadStatus.value === 'loadmore') loadList(false)
})

const loadStats = async () => {
  try {
    const res = await apiVolunteerStats()
    if (res.code === 0) {
      stats.value = normalizeVolunteerStats(res.data || { totalHours: 0, activityCount: 0 })
    }
  } catch (e) {
    stats.value = { totalHours: 0, activityCount: 0, badges: [] }
  }
}

const loadList = async (isRefresh = false) => {
  if (loading.value) return
  if (!isRefresh && loadStatus.value !== 'loadmore') return
  if (!communityId.value) {
    list.value = []
    loadStatus.value = 'nomore'
    return
  }

  loading.value = true
  try {
    await withListLoading(async () => {
      const currentPage = isRefresh ? 1 : page.value
      const res = await apiVolunteerActivities(currentPage, communityId.value)
      if (res.code === 0) {
        const data = normalizeVolunteerActivities(res.data?.list || res.data || [])
        if (isRefresh) {
          list.value = data
          page.value = 1
          loadStatus.value = data.length >= pageSize ? 'loadmore' : 'nomore'
          if (data.length >= pageSize) page.value = 2
        } else {
          list.value = [...list.value, ...data]
          if (data.length >= pageSize) {
            loadStatus.value = 'loadmore'
            page.value++
          } else {
            loadStatus.value = 'nomore'
          }
        }
      }
    })
  } catch (e) {
    showToast('加载失败，请重试')
  } finally {
    loading.value = false
  }
}

const getApplyBtnText = (item) => {
  if (isStaffUser()) return '员工不可报名'
  if (item.hasApplied) return '已申请'
  if (isEnded(item)) return '已结束'
  if (isFull(item)) return '名额已满'
  return '申请参加'
}

const onApply = async (item) => {
  if (isStaffUser()) {
    showToast('社区员工不可报名志愿活动')
    return
  }
  if (item.hasApplied) return
  if (isEnded(item)) {
    showToast('活动已结束')
    return
  }
  if (isFull(item)) {
    showToast('名额已满')
    return
  }
  if (!checkLogin()) return
  if (!checkCommunityGate({ tip: '绑定社区后可报名本社区志愿活动' })) return
  try {
    uni.showLoading({ title: '提交中...' })
    const res = await apiVolunteerApply(item.activityCode || item.id)
    uni.hideLoading()
    if (res.code === 0) {
      showToast('申请成功！志愿活动期待您的参', 'success')
      item.hasApplied = true
      item.appliedCount = (item.appliedCount || 0) + 1
      loadStats()
    } else {
      showToast(res.msg || '申请失败，请重试')
    }
  } catch (e) {
    uni.hideLoading()
    showToast('网络异常，请重试')
  }
}

const goDetail = (item) => {
  const code = item.activityCode || item.id
  uni.navigateTo({ url: `/pages/volunteer/detail?code=${encodeURIComponent(code)}` })
}

const goExchange = () => {
  uni.navigateTo({ url: '/pages/points/index' })
}
const goMyList = () => {
  if (!checkLogin()) return
  if (isStaffUser()) {
    showToast('社区员工不可报名志愿活动')
    return
  }
  uni.navigateTo({ url: '/pages/volunteer/mylist' })
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.volunteer-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;
  padding-bottom: calc(40rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(40rpx + env(safe-area-inset-bottom));

  :deep(.sqx-nav-bar__side--right) {
    width: auto;
    min-width: 120rpx;
    padding-right: 8rpx;
  }
}

.nav-mylist-btn {
  margin-right: 4rpx;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  height: $sqx-btn-h-md;
  padding: 0 $sqx-btn-px-md;
  border-radius: $sqx-radius-round;
  background: $sqx-brand-light;
  color: $sqx-brand-dark;
  border: 1rpx solid rgba(29, 185, 84, 0.22);
  font-size: $sqx-btn-fs-md;
  font-weight: 600;
  line-height: 1;
  white-space: nowrap;
  flex-shrink: 0;

  &:active {
    opacity: 0.85;
  }
}

.section-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 28rpx 12rpx;
}

.section-row__title {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
}

.section-row__count {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.block-stats {
  padding: $sqx-gap-page $sqx-gap-page 0;
}

.stats-card {
  background: $sqx-brand-gradient;
  border-radius: 24rpx;
  padding: 40rpx 32rpx 32rpx;
  box-sizing: border-box;
  box-shadow: $sqx-shadow-float;
  overflow: hidden;

  &__main {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 16rpx;
  }

  &__left {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 8rpx;
  }

  &__label {
    font-size: 26rpx;
    color: rgba(255, 255, 255, 0.85);
    line-height: 1.4;
  }

  &__hours-row {
    display: flex;
    align-items: flex-end;
    gap: 8rpx;
  }

  &__number {
    font-size: 72rpx;
    font-weight: 700;
    color: #fff;
    line-height: 1.1;
  }

  &__unit {
    font-size: 28rpx;
    color: rgba(255, 255, 255, 0.9);
    padding-bottom: 10rpx;
  }

  &__sub {
    font-size: 26rpx;
    color: rgba(255, 255, 255, 0.75);
    line-height: 1.5;
  }

  &__points-label {
    font-size: 26rpx;
    color: rgba(255, 255, 255, 0.85);
    margin-top: 16rpx;
  }

  &__points {
    font-size: 40rpx;
    font-weight: 700;
    color: #fff;
    line-height: 1.2;
  }

  &__right {
    flex-shrink: 0;
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 24rpx;
    padding-top: 8rpx;
  }

  &__medal {
    font-size: 56rpx;
    opacity: 0.85;
  }

  &__exchange {
    height: 64rpx;
    padding: 0 28rpx;
    border-radius: $sqx-radius-pill;
    background: #fff;
    color: $sqx-brand;
    font-size: 26rpx;
    font-weight: 700;
    display: flex;
    align-items: center;

    &:active {
      opacity: 0.9;
    }
  }

  &__badges {
    display: flex;
    flex-wrap: wrap;
    gap: 12rpx;
    margin-top: 24rpx;
    padding-top: 24rpx;
    border-top: 1rpx solid rgba(255, 255, 255, 0.2);
  }

  &__badge {
    display: flex;
    align-items: center;
    gap: 6rpx;
    background: rgba(255, 255, 255, 0.15);
    padding: 6rpx 16rpx;
    border-radius: $sqx-radius-pill;
  }

  &__badge-icon {
    font-size: 26rpx;
  }

  &__badge-name {
    font-size: 26rpx;
    color: #fff;
  }
}

.page-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  padding: 120rpx $sqx-gap-page;
  gap: 16rpx;
}

.page-loading__text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

/* block: activity-list（pass-2 对齐 groupbuy/index 列表 gap + padding + activity/index 封面'*/
.block-activity-list {
  display: flex;
  flex-direction: column;
  gap: $sqx-gap-section;
  padding: $sqx-gap-section $sqx-gap-page;
  padding-bottom: calc(40rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
}

.volunteer-card {
  overflow: hidden;

  &:active {
    opacity: 0.96;
  }

  &__cover {
    width: 100%;
    height: 320rpx;
    display: block;
    overflow: hidden;
  }

  &__body {
    padding: 20rpx 24rpx 24rpx;
    display: flex;
    flex-direction: column;
    gap: 16rpx;
    min-width: 0;
  }

  &__header {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 16rpx;

    :deep(.sqx-tag) {
      flex-shrink: 0;
    }
  }

  &__title {
    flex: 1;
    min-width: 0;
    font-size: 30rpx;
    font-weight: 700;
    color: $sqx-text-primary;
    line-height: 1.4;
    overflow-wrap: anywhere;
  }

  &__meta {
    display: flex;
    flex-direction: column;
    gap: 12rpx;
  }

  &__duration {
    margin-top: 0;
    display: flex;
    flex-wrap: wrap;
    gap: 8rpx;
  }

  &__footer {
    margin-top: 8rpx;
    padding-top: 20rpx;
    border-top: 1rpx solid $sqx-border;
    display: flex;
    flex-direction: column;
    gap: 16rpx;
  }

  &__apply {
    height: $sqx-btn-h-md;
    min-width: $sqx-btn-min-md;
    padding: 0 $sqx-btn-px-md;
    border-radius: $sqx-radius-round;
    background: $sqx-brand-gradient;
    color: #fff;
    font-size: $sqx-btn-fs-md;
    font-weight: 700;
    display: flex;
    align-items: center;
    justify-content: center;
    box-sizing: border-box;
    transition: opacity 0.2s;

    &--disabled,
    &--ended {
      background: #EEF1F4;
      color: #5A6270;
      border: 1rpx solid #D7DCE3;
    }

    &--applied {
      background: $sqx-brand-light;
      color: $sqx-brand-dark;
      border: 1rpx solid rgba(29, 185, 84, 0.22);
    }

    &:active:not(.volunteer-card__apply--applied):not(.volunteer-card__apply--disabled):not(.volunteer-card__apply--ended) {
      opacity: 0.88;
    }
  }
}

.info-row {
  display: flex;
  align-items: center;
  gap: 8rpx;
  min-width: 0;

  &__icon {
    width: 24rpx;
    height: 24rpx;
    flex-shrink: 0;
    display: flex;
    align-items: center;
    justify-content: center;

    :deep(.u-icon) {
      display: flex !important;
      align-items: center;
      justify-content: center;
    }

    :deep(.u-icon__icon) {
      line-height: 1 !important;
    }
  }

  &__text {
    flex: 1;
    min-width: 0;
    font-size: 26rpx;
    color: $sqx-text-secondary;
    line-height: 1.4;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.quota-progress {
  display: flex;
  flex-direction: column;
  gap: 8rpx;

  &__meta {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  &__text {
    font-size: 28rpx;
    color: $sqx-text-secondary;
  }

  &__full {
    font-size: 28rpx;
    color: $sqx-orange;
    font-weight: 600;
  }

  &__bar {
    height: 8rpx;
    background: $sqx-border;
    border-radius: $sqx-radius-sm;
    overflow: hidden;
  }

  &__fill {
    height: 100%;
    background: $sqx-brand-gradient;
    border-radius: $sqx-radius-sm;
    transition: width 0.3s ease;

    &--full {
      background: linear-gradient(90deg, $sqx-orange, #ff8533);
    }
  }
}

.loadmore-wrap {
  padding: 8rpx 0 0;
}

/* block: empty（pass-2 对齐 job/index block-empty*/
.block-empty {
  min-height: 60vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 80rpx $sqx-gap-page;
}
</style>

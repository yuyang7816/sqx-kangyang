<template>
  <view class="page-container" :class="{ 'has-fixed-footer': detail && showApplyFooter }">
  <sqx-nav-bar title="志愿详情" />

    <!-- 加载中 -->
    <view class="load-tip" v-if="loading">
      <u-loading-icon text="加载中..." color="var(--sqx-brand)" />
    </view>

    <!-- 加载失败空态 -->
    <view class="load-tip" v-else-if="!detail">
      <sqx-empty text="活动不存在或已下架" btn-text="返回" @action="goBack" />
    </view>

    <!-- 详情主体 -->
    <template v-else>
      <!-- block: cover · 完整展示封面（始终占位，避免标题被导航裁切） -->
      <view class="cover-wrap">
        <sqx-cover-gallery
          v-if="detail.cover"
          :urls="[detail.cover]"
        />
        <view v-else class="cover-placeholder-wrap">
          <sqx-image
            class="cover-image"
            :src="DEFAULT_VOLUNTEER"
            mode="widthFix"
            :preview="false"
          />
        </view>
      </view>

      <view class="detail-body">
        <sqx-card padding="md" class="info-card">
          <view class="title-block">
            <view class="title-row">
              <text class="detail-title">{{ detail.title }}</text>
              <sqx-tag :text="statusText" :type="statusType" />
            </view>
            <view v-if="serviceHoursText || rewardPointsText" class="title-sub">
              <sqx-tag v-if="serviceHoursText" :text="serviceHoursText" type="orange" size="sm" />
              <sqx-tag v-if="rewardPointsText" :text="rewardPointsText" type="green" size="sm" />
            </view>
          </view>

          <view class="meta-list">
            <view class="meta-row">
              <view class="meta-icon">
                <u-icon name="clock" size="16" color="var(--sqx-brand, #1DB954)" />
              </view>
              <text class="meta-label">活动时间</text>
              <text class="meta-value">{{ timeText }}</text>
            </view>

            <view class="meta-row meta-row--top">
              <view class="meta-icon">
                <u-icon name="map" size="17" color="var(--sqx-brand, #1DB954)" />
              </view>
              <text class="meta-label">活动地点</text>
              <text class="meta-value meta-value--wrap">{{ detail.location || detail.meetingPoint || '待定' }}</text>
            </view>

            <view class="meta-block">
              <view class="meta-row">
                <view class="meta-icon">
                  <u-icon name="account" size="17" color="var(--sqx-brand, #1DB954)" />
                </view>
                <text class="meta-label">名额信息</text>
                <text class="meta-value">
                  {{ isStaffView ? '已参与' : '已报' }}
                  <text class="meta-em">{{ detail.appliedCount || 0 }}</text>
                  / {{ detail.maxCount || '不限' }}
                </text>
              </view>
              <view class="quota" v-if="detail.maxCount">
                <view class="quota__bar">
                  <view
                    class="quota__fill"
                    :class="{ 'quota__fill--full': quotaPercent >= 100 }"
                    :style="{ width: quotaPercent + '%' }"
                  />
                </view>
                <text class="quota__hint">
                  {{ quotaPercent >= 100 ? '名额已满' : `剩余 ${remainQuota} 个名额` }}
                </text>
              </view>
            </view>

            <view v-if="detail.organizer" class="meta-row">
              <view class="meta-icon">
                <u-icon name="bookmark" size="16" color="var(--sqx-brand, #1DB954)" />
              </view>
              <text class="meta-label">组织方</text>
              <text class="meta-value">{{ detail.organizer }}</text>
            </view>
          </view>
        </sqx-card>

        <sqx-card padding="md" class="desc-card">
          <view class="section-head">
            <text class="section-title">活动说明</text>
          </view>
          <u-parse
            v-if="descriptionHtml"
            class="rich-content"
            :content="descriptionHtml"
          />
          <text v-else class="rich-content rich-content--empty">暂无活动说明</text>
          <view v-if="detail.checkinCode" class="checkin-box">
            <text class="checkin-label">{{ checkinLabel }}</text>
            <text class="checkin-code">{{ detail.checkinCode }}</text>
            <text class="checkin-tip">{{ checkinTip }}</text>
          </view>
        </sqx-card>

        <view class="footer-placeholder" />
      </view>

      <view v-if="showApplyFooter" class="footer-bar">
        <view
          class="btn-primary"
          :class="footerBtnClass"
          @click="onApply"
        >
          <text>{{ applying ? '提交中...' : btnText }}</text>
        </view>
      </view>
    </template>
  </view>
</template>

<script setup>
import { DEFAULT_VOLUNTEER } from '@/common/assets'
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiVolunteerDetail, apiVolunteerApply } from '@/api/index.js'
import { formatDate, showToast, checkLogin } from '@/utils/index.js'
import { normalizeVolunteerActivity } from '@/utils/communityLife.js'
import SqxCard from '@/components/sqx-card/sqx-card.vue'
import SqxTag from '@/components/sqx-tag/sqx-tag.vue'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'
import { useStore } from '@/store/index.js'
import { isServiceStaff } from '@/utils/user.js'

const store = useStore()
const detail = ref(null)
const loading = ref(false)
const applying = ref(false)
/** 员工中心进入：隐藏报名相关文案与操作 */
const isStaffView = ref(false)
const isStaffUser = computed(() => isServiceStaff(store.userInfo))
const showApplyFooter = computed(() => !!detail.value && !isStaffView.value && !isStaffUser.value)
let activityCode = ''

const serviceHoursText = computed(() => {
  if (!detail.value) return ''
  const hours = detail.value.serviceHours ?? detail.value.duration
  if (hours == null || hours === '') return ''
  return `${hours}小时/次`
})

const rewardPointsText = computed(() => {
  if (!detail.value) return ''
  const pts = detail.value.rewardPoints
  if (pts == null || Number(pts) <= 0) return ''
  return `完成可获${pts}积分`
})

const statusText = computed(() => {
  if (!detail.value) return ''
  const s = detail.value.status
  if (s === 1) return isStaffView.value ? '进行中' : '报名中'
  if (s === 2) return '已满'
  return '已结束'
})

const statusType = computed(() => {
  if (!detail.value) return 'gray'
  const s = detail.value.status
  if (s === 1) return 'green'
  if (s === 2) return 'orange'
  return 'gray'
})

/** 同日只显示一次日期；起止相同时不重复 */
const timeText = computed(() => {
  if (!detail.value?.startTime) return '待定'
  const startFull = formatDate(detail.value.startTime, 'YYYY-MM-DD HH:mm')
  if (!detail.value.endTime) return startFull
  const endFull = formatDate(detail.value.endTime, 'YYYY-MM-DD HH:mm')
  if (startFull === endFull) return startFull
  const startDay = formatDate(detail.value.startTime, 'YYYY-MM-DD')
  const endDay = formatDate(detail.value.endTime, 'YYYY-MM-DD')
  const endHm = formatDate(detail.value.endTime, 'HH:mm')
  if (startDay === endDay) return `${startFull} ~ ${endHm}`
  return `${startFull} ~ ${endFull}`
})

const descriptionHtml = computed(() => {
  if (!detail.value) return ''
  return detail.value.content || detail.value.description || ''
})

const quotaPercent = computed(() => {
  if (!detail.value?.maxCount) return 0
  const count = detail.value.appliedCount || 0
  return Math.min(100, Math.round((count / detail.value.maxCount) * 100))
})

const remainQuota = computed(() => {
  if (!detail.value?.maxCount) return 0
  return Math.max(0, detail.value.maxCount - (detail.value.appliedCount || 0))
})

const isDisabled = computed(() => {
  if (!detail.value) return true
  const s = detail.value.status
  if (s === 0 || s === 3) return true
  if (detail.value.hasApplied) return true
  if (detail.value.maxCount && detail.value.appliedCount >= detail.value.maxCount) return true
  return false
})

const footerBtnClass = computed(() => {
  if (applying.value) return 'btn-status'
  if (!detail.value) return 'btn-status'
  if (detail.value.hasApplied) {
    if (detail.value.checkinStatus === 2) return 'btn-status btn-status--complete'
    if (detail.value.checkinStatus === 1) return 'btn-status btn-status--ing'
    return 'btn-status btn-status--done'
  }
  const s = detail.value.status
  if (s === 0 || s === 3) return 'btn-status'
  if (detail.value.maxCount && detail.value.appliedCount >= detail.value.maxCount) return 'btn-status'
  return ''
})

const btnText = computed(() => {
  if (!detail.value) return '立即报名'
  if (detail.value.status === 0 || detail.value.status === 3) return '活动已结束'
  if (detail.value.hasApplied) {
    if (detail.value.checkinStatus === 2) return '已完成'
    if (detail.value.checkinStatus === 1) return '服务中'
    return '已报名'
  }
  if (detail.value.maxCount && detail.value.appliedCount >= detail.value.maxCount) return '名额已满'
  return '立即报名'
})

const checkinLabel = computed(() => {
  const s = detail.value?.checkinStatus
  if (s === 2) return '已完成'
  if (s === 1) return '服务中 · 签到码'
  return '签到核销码'
})

const checkinTip = computed(() => {
  const s = detail.value?.checkinStatus
  if (s === 2) return '本活动已签退完成'
  if (s === 1) return '请工作人员再次核销完成签退'
  return '现场出示此码，工作人员第一次签到开始、第二次签退完成'
})

onLoad(async (opts) => {
  activityCode = decodeURIComponent(opts.code || opts.id || '')
  isStaffView.value = opts.from === 'staff'
  uni.setNavigationBarTitle({ title: '志愿活动详情' })
  await loadDetail()
})

const goBack = () => {
  uni.navigateBack({ fail: () => uni.redirectTo({ url: '/pages/volunteer/index' }) })
}

const loadDetail = async () => {
  if (!activityCode) {
    detail.value = null
    return
  }
  loading.value = true
  try {
    const res = await apiVolunteerDetail(activityCode)
    if (res.code === 0 && res.data) {
      detail.value = normalizeVolunteerActivity(res.data)
      activityCode = detail.value.activityCode || activityCode
    } else {
      detail.value = null
      showToast(res.msg || '加载失败')
    }
  } catch (e) {
    detail.value = null
    showToast('加载失败')
  } finally {
    loading.value = false
  }
}

const onApply = async () => {
  if (isStaffUser.value) {
    showToast('社区员工不可报名志愿活动')
    return
  }
  if (isDisabled.value || applying.value) return
  if (!checkLogin()) return
  applying.value = true
  try {
    const res = await apiVolunteerApply(detail.value.activityCode || activityCode)
    if (res.code === 0) {
      showToast('报名成功', 'success')
      detail.value.hasApplied = true
      detail.value.appliedCount = (detail.value.appliedCount || 0) + 1
      if (res.data?.checkinCode) detail.value.checkinCode = res.data.checkinCode
      await loadDetail()
    } else {
      showToast(res.msg || '报名失败')
    }
  } catch (e) {
    showToast(e?.msg || e?.message || '网络异常，请重试')
  } finally {
    applying.value = false
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.page-container {
  min-height: 100vh;
  box-sizing: border-box;
  background: $sqx-bg-page;
}

.page-container.has-fixed-footer {
  padding-bottom: 0;
}

/* block: cover · 对齐 activity/detail */
.cover-wrap {
  position: relative;
  width: 100%;
  min-height: 320rpx;
  overflow: hidden;
  background: #eef1f4;
}

.cover-placeholder-wrap {
  width: 100%;
  min-height: 320rpx;
  background: #eef1f4;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-image {
  width: 100%;
  display: block;
}

.detail-body {
  position: relative;
  z-index: 2;
  margin-top: -28rpx;
  padding: 0 $sqx-gap-page $sqx-gap-page;
  display: flex;
  flex-direction: column;
  gap: $sqx-gap-section;
}

.info-card {
  display: flex;
  flex-direction: column;
}

.title-block {
  padding-bottom: 24rpx;
  margin-bottom: 8rpx;
  border-bottom: 1rpx solid $sqx-border;
}

.title-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16rpx;
}

.title-row :deep(.sqx-tag) {
  flex-shrink: 0;
}

.title-sub {
  margin-top: 12rpx;
  display: flex;
  flex-wrap: wrap;
  gap: 8rpx;
}

.detail-title {
  flex: 1;
  min-width: 0;
  font-size: 36rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  line-height: 1.4;
  overflow-wrap: anywhere;
  word-break: break-word;
}

.meta-list {
  display: flex;
  flex-direction: column;
}

.meta-row {
  display: flex;
  align-items: center;
  gap: 14rpx;
  min-height: 72rpx;
  padding: 14rpx 0;
}

.meta-row--top {
  align-items: flex-start;
}

.meta-row--top .meta-icon {
  margin-top: 4rpx;
}

.meta-block {
  padding: 4rpx 0 8rpx;
}

.meta-icon {
  width: 40rpx;
  height: 40rpx;
  background: $sqx-brand-light;
  border-radius: $sqx-radius-round;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;

  :deep(.u-icon) {
    display: flex !important;
    align-items: center;
    justify-content: center;
  }

  :deep(.u-icon__icon) {
    line-height: 1 !important;
  }
}

.meta-label {
  flex-shrink: 0;
  width: 120rpx;
  font-size: 28rpx;
  color: $sqx-text-secondary;
  line-height: 1.4;
  white-space: nowrap;
}

.meta-value {
  flex: 1;
  min-width: 0;
  font-size: 28rpx;
  color: $sqx-text-body;
  line-height: 1.45;
  font-weight: 500;
  text-align: right;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.meta-value--wrap {
  white-space: normal;
  overflow: visible;
  text-overflow: clip;
  overflow-wrap: anywhere;
  word-break: break-word;
  text-align: right;
}

.meta-em {
  color: $sqx-brand;
  font-weight: 700;
}

.quota {
  margin: 4rpx 0 8rpx 174rpx;
}

.quota__bar {
  height: 12rpx;
  background: #eef2f0;
  border-radius: $sqx-radius-round;
  overflow: hidden;
}

.quota__fill {
  height: 100%;
  background: $sqx-brand-gradient;
  border-radius: $sqx-radius-round;
  transition: width 0.3s ease;

  &--full {
    background: linear-gradient(90deg, $sqx-orange, #ff8533);
  }
}

.quota__hint {
  display: block;
  margin-top: 10rpx;
  font-size: 24rpx;
  color: $sqx-text-secondary;
  line-height: 1.4;
}

.section-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  line-height: 1.4;
}

.desc-card {
  display: flex;
  flex-direction: column;
}

.rich-content {
  max-width: 100%;
  overflow: hidden;
  overflow-wrap: anywhere;
  word-break: break-word;
  font-size: 28rpx;
  color: $sqx-text-body;
  line-height: 1.75;

  &--empty {
    display: block;
    color: $sqx-text-secondary;
  }

  :deep(img),
  :deep(image) {
    max-width: 100% !important;
    height: auto !important;
    border-radius: $sqx-radius-md;
  }

  :deep(p) {
    margin: 0 0 12rpx;
  }
}

.checkin-box {
  margin-top: 24rpx;
  padding: 20rpx 24rpx;
  background: $sqx-brand-light;
  border-radius: $sqx-radius-md;
  border: 1rpx solid rgba(29, 185, 84, 0.12);
}

.checkin-label {
  font-size: 28rpx;
  color: $sqx-text-secondary;
  display: block;
  margin-bottom: 8rpx;
}

.checkin-code {
  font-size: 36rpx;
  font-weight: 700;
  color: $sqx-brand;
  letter-spacing: 4rpx;
  display: block;
}

.checkin-tip {
  margin-top: 10rpx;
  font-size: 24rpx;
  color: $sqx-text-secondary;
  display: block;
  line-height: 1.4;
}

.footer-placeholder {
  height: calc(128rpx + constant(safe-area-inset-bottom));
  height: calc(128rpx + env(safe-area-inset-bottom));
  flex-shrink: 0;
}

.load-tip {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 60vh;
  padding: $sqx-gap-page;
}

.btn-primary.btn-status {
  background: #EEF1F4;
  color: #5A6270;
  border: 1rpx solid #D7DCE3;
  opacity: 1;
}

.btn-primary.btn-status--done {
  background: $sqx-brand-light;
  color: $sqx-brand-dark;
  border: 1rpx solid rgba(29, 185, 84, 0.28);
}

.btn-primary.btn-status--ing {
  background: $sqx-orange-light;
  color: $sqx-orange;
  border: 1rpx solid rgba(255, 107, 0, 0.28);
}

.btn-primary.btn-status--complete {
  background: #E8F0FE;
  color: $sqx-blue;
  border: 1rpx solid rgba(41, 121, 255, 0.28);
}
</style>

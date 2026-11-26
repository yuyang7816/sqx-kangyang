<template>
  <view class="page-container" :class="{ 'has-fixed-footer': detail && showApplyFooter }">
    <sqx-nav-bar title="活动详情" />

    <view class="load-tip" v-if="loading">
      <u-loading-icon text="加载中..." color="var(--sqx-brand)" />
    </view>

    <view class="load-tip" v-else-if="!detail">
      <sqx-empty text="活动不存在或加载失败" btn-text="返回" @action="goBack" />
    </view>

    <template v-else>
      <view class="cover-wrap">
        <sqx-cover-gallery
          v-if="detail.cover"
          :urls="[detail.cover]"
        />
        <view v-else class="cover-placeholder-wrap">
          <sqx-image
            class="cover-image"
            :src="DEFAULT_ACTIVITY"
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
              <text class="meta-value meta-value--wrap">{{ detail.location || '待定' }}</text>
            </view>

            <view class="meta-block">
              <view class="meta-row">
                <view class="meta-icon">
                  <u-icon name="account" size="17" color="var(--sqx-brand, #1DB954)" />
                </view>
                <text class="meta-label">名额信息</text>
                <text class="meta-value">
                  {{ isStaffView ? '已参与' : '已报' }}
                  <text class="meta-em">{{ detail.registeredCount || 0 }}</text>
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

            <view class="meta-row">
              <view class="meta-icon">
                <u-icon name="bookmark" size="16" color="var(--sqx-brand, #1DB954)" />
              </view>
              <text class="meta-label">组织方</text>
              <text class="meta-value">{{ detail.organizer || '社区康养' }}</text>
            </view>
          </view>
        </sqx-card>

        <sqx-card v-if="participantList.length" padding="md" class="participants-card">
          <view class="section-head">
            <text class="section-title">参与人员</text>
            <text class="section-extra">{{ participantTotal }}人</text>
          </view>
          <view class="participants-row">
            <view
              class="participant-item"
              v-for="(p, idx) in participantList"
              :key="idx"
            >
              <image
                class="participant-avatar"
                :src="p.avatar || defaultAvatar"
                mode="aspectFill"
              />
              <text class="participant-name">{{ displayName(p.name) }}</text>
            </view>
            <view class="participant-item" v-if="participantTotal > participantList.length">
              <view class="participant-more">+{{ participantTotal - participantList.length }}</view>
              <text class="participant-name">更多</text>
            </view>
          </view>
        </sqx-card>

        <sqx-card padding="md" class="desc-card">
          <view class="section-head">
            <text class="section-title">活动介绍</text>
          </view>
          <u-parse
            v-if="introHtml"
            class="rich-content"
            :content="introHtml"
          />
          <text v-else class="rich-content rich-content--empty">暂无活动介绍</text>
        </sqx-card>

        <view class="footer-placeholder" />
      </view>

      <view v-if="showApplyFooter" class="footer-bar">
        <view
          class="btn-primary"
          :class="footerBtnClass"
          @click="onRegister"
        >
          <text>{{ btnText }}</text>
        </view>
      </view>
    </template>
  </view>
</template>

<script setup>
import { DEFAULT_ACTIVITY } from '@/common/assets'
import { useDefaultAvatar } from '@/composables/useDefaultAvatar.js'
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiActivityDetail, apiActivityRegister } from '@/api/index.js'
import { formatDate, showToast, checkLogin } from '@/utils/index.js'
import SqxTag from '@/components/sqx-tag/sqx-tag.vue'
import { useStore } from '@/store/index.js'
import { isServiceStaff } from '@/utils/user.js'

const store = useStore()
const defaultAvatar = useDefaultAvatar()

const detail = ref(null)
const loading = ref(false)
const activityId = ref('')
/** 员工中心进入：隐藏报名相关文案与操作 */
const isStaffView = ref(false)
const isStaffUser = computed(() => isServiceStaff(store.userInfo))
const showApplyFooter = computed(() => !!detail.value && !isStaffView.value && !isStaffUser.value)

const statusText = computed(() => {
  if (!detail.value) return ''
  const s = detail.value.status
  if (s === 1) return isStaffView.value ? '进行中' : '报名中'
  if (s === 2) return '名额紧张'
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

const quotaPercent = computed(() => {
  if (!detail.value?.maxCount) return 0
  const count = detail.value.registeredCount || 0
  return Math.min(100, Math.round((count / detail.value.maxCount) * 100))
})

const remainQuota = computed(() => {
  if (!detail.value?.maxCount) return 0
  return Math.max(0, detail.value.maxCount - (detail.value.registeredCount || 0))
})

const participantList = computed(() => (detail.value?.participants || []).slice(0, 8))
const participantTotal = computed(() => detail.value?.participants?.length || 0)

const introHtml = computed(() => {
  const raw = detail.value?.content || detail.value?.description || ''
  return String(raw).trim()
})

const isDisabled = computed(() => {
  if (!detail.value) return true
  const s = detail.value.status
  if (s === 0 || s === 3) return true
  if (detail.value.hasRegistered) return true
  if (detail.value.maxCount && detail.value.registeredCount >= detail.value.maxCount) return true
  return false
})

const footerBtnClass = computed(() => {
  if (!detail.value) return 'btn-status'
  const s = detail.value.status
  if (detail.value.hasRegistered) return 'btn-status btn-status--done'
  if (s === 0 || s === 3) return 'btn-status'
  if (detail.value.maxCount && detail.value.registeredCount >= detail.value.maxCount) return 'btn-status'
  return ''
})

const btnText = computed(() => {
  if (!detail.value) return ''
  if (detail.value.status === 0 || detail.value.status === 3) return '活动已结束'
  if (detail.value.hasRegistered) return '已报名'
  if (detail.value.maxCount && detail.value.registeredCount >= detail.value.maxCount) return '名额已满'
  return '立即报名'
})

function displayName(name) {
  const s = String(name || '用户').trim()
  if (s.length <= 4) return s
  return `${s.slice(0, 4)}…`
}

onLoad((options) => {
  activityId.value = options.id
  isStaffView.value = options.from === 'staff'
  uni.setNavigationBarTitle({ title: '活动详情' })
  loadDetail()
})

const goBack = () => {
  uni.navigateBack({ fail: () => uni.switchTab({ url: '/pages/index/index' }) })
}

const loadDetail = async () => {
  loading.value = true
  try {
    const res = await apiActivityDetail(activityId.value)
    if (res.code === 0) {
      detail.value = res.data
    } else {
      showToast('加载失败')
    }
  } catch (e) {
    showToast('网络异常')
  } finally {
    loading.value = false
  }
}

const onRegister = async () => {
  if (isStaffUser.value) {
    showToast('社区员工不可报名活动')
    return
  }
  if (isDisabled.value) return
  if (!checkLogin()) return

  uni.showModal({
    title: '报名确认',
    content: `确认报名「${detail.value.title}」？`,
    success: async (modalRes) => {
      if (!modalRes.confirm) return
      try {
        uni.showLoading({ title: '提交中...' })
        const res = await apiActivityRegister(activityId.value)
        uni.hideLoading()
        if (res.code === 0) {
          showToast('报名成功', 'success')
          detail.value.hasRegistered = true
          detail.value.registeredCount = (detail.value.registeredCount || 0) + 1
        } else {
          showToast(res.msg || '报名失败，请重试')
        }
      } catch (e) {
        uni.hideLoading()
        showToast('网络异常，请重试')
      }
    },
  })
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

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

.section-extra {
  font-size: 24rpx;
  color: $sqx-text-secondary;
  line-height: 1.4;
}

.participants-card,
.desc-card {
  display: flex;
  flex-direction: column;
}

.participants-row {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx 12rpx;
}

.participant-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10rpx;
  width: 104rpx;
}

.participant-avatar {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: $sqx-bg-page;
  border: 3rpx solid #fff;
  box-shadow: 0 0 0 2rpx $sqx-brand-light;
}

.participant-name {
  font-size: 22rpx;
  color: $sqx-text-secondary;
  max-width: 104rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  text-align: center;
  line-height: 1.3;
}

.participant-more {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: $sqx-brand-light;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  color: $sqx-brand;
  font-weight: 700;
}

.rich-content {
  max-width: 100%;
  overflow: hidden;
  overflow-wrap: anywhere;
  word-break: break-word;
  font-size: 28rpx;
  color: $sqx-text-body;
  line-height: 1.75;
}

.rich-content--empty {
  color: $sqx-text-secondary;
}

.rich-content :deep(img),
.rich-content :deep(image) {
  max-width: 100% !important;
  height: auto !important;
  border-radius: $sqx-radius-md;
}

.footer-placeholder {
  height: calc(128rpx + constant(safe-area-inset-bottom));
  height: calc(128rpx + env(safe-area-inset-bottom));
}

.has-fixed-footer {
  padding-bottom: 0;
}

.load-tip {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 60vh;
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
</style>

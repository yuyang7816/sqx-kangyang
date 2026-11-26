<template>
  <view
    class="community-page"
    :class="{ 'community-page--elder': elderMode }"
    :style="pageFontStyle"
  >
    <!-- block: nav-search + nav-bell · 内容型顶栏（与首页统一浅底） -->
    <sqx-safe-top bg="var(--sqx-bg-nav-soft)">
      <view class="nav-inner">
        <sqx-nav-search placeholder="搜索社区活动、志愿活动" @click="goSearch" />
        <sqx-nav-bell :count="unreadCount" @click="goNotify" />
      </view>
    </sqx-safe-top>

    <scroll-view
      scroll-y
      class="scroll-area"
      refresher-enabled
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <!-- 社区身份头部：社区页聚焦本地动态，不再复用首页 Banner -->
      <view class="community-hero">
        <view class="community-hero__top">
          <view class="community-hero__identity">
            <view class="community-hero__mark">
              <sqx-image
                v-if="communityLogo"
                class="community-hero__logo"
                :src="communityLogo"
                mode="aspectFill"
              />
              <u-icon v-else name="home-fill" color="#fff" size="34" />
            </view>
            <view class="community-hero__copy">
              <text class="community-hero__title">{{ communityName }}</text>
            </view>
          </view>
          <view class="community-hero__switch" @click="openCommunityPicker">
            <text>{{ communityBound ? '切换' : '去绑定' }}</text>
            <u-icon name="arrow-right" color="#fff" size="20" />
          </view>
        </view>
        <text class="community-hero__desc">
          {{ communityBound ? '活动、资讯与社区公告，及时掌握身边新鲜事' : '绑定社区后，查看专属活动与健康资讯' }}
        </text>
        <view class="community-hero__metrics">
          <view class="community-hero__metric">
            <text class="community-hero__metric-value">{{ registeringActivityCount }}</text>
            <text class="community-hero__metric-label">正在报名</text>
          </view>
          <view class="community-hero__metric-divider" />
          <view class="community-hero__metric">
            <text class="community-hero__metric-value">{{ newsCount }}</text>
            <text class="community-hero__metric-label">健康资讯</text>
          </view>
          <view class="community-hero__metric-divider" />
          <view class="community-hero__metric" @click="goNoticeList">
            <text class="community-hero__metric-value">{{ noticeCount }}</text>
            <text class="community-hero__metric-label">社区公告</text>
          </view>
        </view>
      </view>

      <view class="notice-strip" @click="goNotice">
        <view class="notice-strip__icon"><u-icon name="bell" color="var(--sqx-brand)" size="26" /></view>
        <text class="notice-strip__label">公告</text>
        <text class="notice-strip__title">{{ latestNotice?.title || '暂无新的社区公告' }}</text>
        <text v-if="latestNotice" class="notice-strip__date">{{ formatDate(latestNotice.publishTime, 'MM-DD') }}</text>
        <u-icon name="arrow-right" color="#b6c2bc" size="20" />
      </view>

      <!-- 热门活动：一张主推卡，下面横向预览更多活动 -->
      <view class="section-heading">
        <view class="section-heading__copy">
          <text class="section-heading__title">正在发生</text>
          <text class="section-heading__desc">和邻里一起，参与身边的精彩活动</text>
        </view>
        <view class="section-heading__more" @click="goActivity">
          <text>全部活动</text>
          <u-icon name="arrow-right" color="#8b9a92" size="20" />
        </view>
      </view>

      <view v-if="hotActivitiesPreview.length === 0 && !loading" class="empty-block">
        <sqx-empty
          v-if="!communityBound"
          text="绑定社区后查看本社区活动"
          btn-text="去绑定社区"
          @action="openCommunityPicker"
        />
        <sqx-empty v-else text="暂无热门活动" />
      </view>

      <view v-else-if="hotActivitiesPreview.length">
        <view v-if="featuredActivity" class="featured-activity-wrap">
          <sqx-activity-card
            full-width
            :title="featuredActivity.title"
            :cover="featuredActivity.cover"
            :start-time="formatActivityTime(featuredActivity.startTime)"
            :location="featuredActivity.location"
            :status-text="statusMap[featuredActivity.status]"
            :status-type="statusTypeMap[featuredActivity.status]"
            :join-count="featuredActivity.count"
            @click="goActivityDetail(featuredActivity.id)"
          />
        </view>
        <scroll-view v-if="moreActivities.length" scroll-x class="hot-activity-scroll" :show-scrollbar="false">
          <view class="hot-activity-list">
            <sqx-activity-card
              v-for="item in moreActivities"
              :key="item.id"
              :style="activityCardStyle"
              :title="item.title"
              :cover="item.cover"
              :start-time="formatActivityTime(item.startTime)"
              :location="item.location"
              :status-text="statusMap[item.status]"
              :status-type="statusTypeMap[item.status]"
              :join-count="item.count"
              @click="goActivityDetail(item.id)"
            />
          </view>
        </scroll-view>
      </view>

      <view class="section-heading section-heading--compact">
        <view class="section-heading__copy">
          <text class="section-heading__title">健康资讯</text>
          <text class="section-heading__desc">值得关注的健康知识与生活提醒</text>
        </view>
        <view class="section-heading__more" @click="goNews">
          <text>查看全部</text>
          <u-icon name="arrow-right" color="#8b9a92" size="20" />
        </view>
      </view>

      <view v-if="newsEntries.length === 0 && !loading" class="empty-block">
        <sqx-empty text="暂无资讯" />
      </view>

      <view v-else class="news-list news-surface">
        <view
          v-for="item in newsEntries"
          :key="item.id"
          class="news-item"
          @click="goNewsDetail(item.id)"
        >
          <view class="news-cover">
            <sqx-image :src="item.cover || DEFAULT_PLACEHOLDER" mode="aspectFit" />
          </view>
          <view class="news-body">
            <text class="news-title clamp2">{{ item.title }}</text>
            <text class="news-date text-gray text-sm">{{ formatNewsDate(item.publishDate) }}</text>
          </view>
          <u-icon name="arrow-right" color="#c2cbc6" size="26" />
        </view>
      </view>

      <view v-if="loading" class="loading-tip">
        <u-loading-icon text="加载中..." />
      </view>

      <view style="height: 120rpx;" />
    </scroll-view>

    <sqx-community-picker
      v-model:show="communityPickerShow"
      optional
      @success="onCommunityBindSuccess"
    />
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useStore } from '@/store/index.js'
import { setUnreadCount, syncTabBarUnreadBadge } from '@/composables/useShellGate.js'
import { useCommunityBind } from '@/composables/useCommunityBind.js'
import { apiUnreadCount } from '@/api/index.js'
import { loadCommunityOverview } from '@/utils/communityOverview.js'
import { formatDate, getCssFontScale } from '@/utils/index.js'
import { showApiError } from '@/common/mock.js'

const store = useStore()
const unreadCount = computed(() => store.unreadCount || 0)
const elderMode = computed(() => store.elderMode)
const pageFontStyle = computed(() => ({
  '--community-font-scale': String(getCssFontScale()),
}))
const {
  communityId,
  bound: communityBound,
  communityPickerShow,
  openCommunityPicker,
  checkCommunityGate,
} = useCommunityBind()

const hotActivities = ref([])
const notices = ref([])
const newsEntries = ref([])
const registeringActivityCount = ref(0)
const newsCount = ref(0)
const noticeCount = ref(0)
const communityLogo = ref('')
const overviewCommunityName = ref('')
const loading = ref(false)
const refreshing = ref(false)

/** 首张作为主推卡，其余横向预览；再多的走「全部活动」 */
const HOT_ACTIVITY_PREVIEW_LIMIT = 8
const hotActivitiesPreview = computed(() => hotActivities.value.slice(0, HOT_ACTIVITY_PREVIEW_LIMIT))
const featuredActivity = computed(() => hotActivitiesPreview.value[0] || null)
const moreActivities = computed(() => hotActivitiesPreview.value.slice(1))
const latestNotice = computed(() => notices.value[0] || null)
const communityName = computed(() => {
  if (!communityBound.value) return '绑定我的社区'
  return overviewCommunityName.value || store.userInfo?.communityName || '我的社区'
})

const ACTIVITY_CARD_GAP_RPX = 16
const ACTIVITY_SIDE_PAD_RPX = 24
const activityCardStyle = computed(() => {
  const windowWidth = uni.getSystemInfoSync().windowWidth || 375
  const gap = (ACTIVITY_CARD_GAP_RPX / 750) * windowWidth
  const pad = (ACTIVITY_SIDE_PAD_RPX / 750) * windowWidth
  const width = Math.floor((windowWidth - pad * 2 - gap) / 2)
  return { width: `${width}px`, flexShrink: 0 }
})

/** overview 接口是否成功 */
const overviewOk = ref(true)

const statusMap = { registering: '报名中', ended: '已结束', full: '名额紧张' }
const statusTypeMap = { registering: 'green', ended: 'gray', full: 'orange' }

const formatActivityTime = (t) => {
  if (!t) return ''
  return String(t).replace('T', ' ').slice(0, 16)
}

const formatNewsDate = (t) => {
  if (!t) return ''
  return String(t).replace('T', ' ').slice(0, 10)
}

const applyOverview = (data = {}) => {
  hotActivities.value = data.hotActivities || []
  notices.value = data.notices || []
  newsEntries.value = data.newsEntries || []
  registeringActivityCount.value = Number(
    data.registeringActivityCount
      ?? hotActivities.value.filter((item) => item.status === 'registering').length
  )
  newsCount.value = Number(data.newsCount ?? newsEntries.value.length)
  noticeCount.value = Number(data.noticeCount ?? notices.value.length)
  overviewCommunityName.value = data.communityName || ''
  communityLogo.value = data.communityLogo || store.userInfo?.communityLogo || ''
  // 未读数统一走 apiUnreadCount，避免概览接口用 0 覆盖铃铛角标
}

const loadData = async () => {
  loading.value = true
  try {
    const data = await loadCommunityOverview({ communityId: communityId.value, token: store.token })
    overviewOk.value = data.overviewOk !== false
    applyOverview(data)
    if (!communityBound.value) {
      hotActivities.value = []
      communityLogo.value = ''
      overviewCommunityName.value = ''
    }
    if (!overviewOk.value) {
      showApiError('社区概览加载失败，请下拉刷新重试')
    }
  } catch (e) {
    overviewOk.value = false
    showApiError('社区数据加载失败')
  } finally {
    loading.value = false
  }
}

const refreshUnread = async () => {
  if (!store.token) {
    setUnreadCount(0)
    return
  }
  try {
    const res = await apiUnreadCount()
    if (res.code === 0) setUnreadCount(res.data || 0)
  } catch (_) {}
}

const onCommunityBindSuccess = async () => {
  await loadData()
  await refreshUnread()
}

onShow(async () => {
  syncTabBarUnreadBadge()
  await refreshUnread()
  loadData()
})

const onRefresh = async () => {
  refreshing.value = true
  await Promise.all([loadData(), refreshUnread()])
  refreshing.value = false
}

const goActivity = () => {
  if (!checkCommunityGate({ tip: '绑定社区后可查看本社区活动' })) return
  uni.navigateTo({ url: '/pages/activity/index' })
}
const goActivityDetail = (id) => {
  if (!checkCommunityGate({ tip: '绑定社区后可查看本社区活动' })) return
  uni.navigateTo({ url: `/pages/activity/detail?id=${id}` })
}
const goNews = () => uni.navigateTo({ url: '/pages/news/index' })
const goNewsDetail = (id) => uni.navigateTo({ url: `/pages/news/detail?id=${id}` })
const goSearch = () => uni.navigateTo({ url: '/pages/search/index?from=community' })
const goNotify = () => uni.navigateTo({ url: '/pages/message/index' })
const goNoticeList = () => {
  if (!checkCommunityGate({ tip: '绑定社区后可查看本社区公告' })) return
  uni.navigateTo({ url: '/pages/notice/index' })
}
const goNotice = () => {
  if (!checkCommunityGate({ tip: '绑定社区后可查看本社区公告' })) return
  if (latestNotice.value?.id) {
    uni.navigateTo({ url: `/pages/news/detail?id=${latestNotice.value.id}` })
    return
  }
  uni.navigateTo({ url: '/pages/notice/index' })
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.community-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  display: flex;
  flex-direction: column;
  height: 100vh;
  width: 100%;
  box-sizing: border-box;
}

.nav-inner {
  flex: 1;
  height: 100%;
  display: flex;
  align-items: center;
  gap: 20rpx;
  overflow: visible;
}

.scroll-area {
  flex: 1;
  height: 0;
}

.community-hero {
  margin: 20rpx $sqx-gap-page 0;
  padding: 28rpx 28rpx 24rpx;
  border-radius: $sqx-radius-xl;
  background: $sqx-brand;
  box-shadow: 0 12rpx 28rpx rgba(29, 185, 84, 0.2);
  color: #fff;
  overflow: hidden;
}

.community-hero__top,
.community-hero__identity,
.community-hero__switch,
.community-hero__metrics,
.community-hero__metric {
  display: flex;
  align-items: center;
}

.community-hero__top {
  justify-content: space-between;
  gap: 16rpx;
}

.community-hero__identity {
  min-width: 0;
  gap: 16rpx;
}

.community-hero__mark {
  width: 72rpx;
  height: 72rpx;
  flex-shrink: 0;
  border-radius: 24rpx;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.community-hero__logo {
  width: 100%;
  height: 100%;
}

.community-hero__copy {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.community-hero__title {
  color: #fff;
  font-size: 36rpx;
  line-height: 44rpx;
  font-weight: 800;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.community-hero__switch {
  flex-shrink: 0;
  gap: 2rpx;
  padding: 8rpx 0 8rpx 12rpx;
  color: #fff;
  font-size: 24rpx;
}

.community-hero__desc {
  display: block;
  margin: 22rpx 0 26rpx;
  color: rgba(255, 255, 255, 0.86);
  font-size: 24rpx;
  line-height: 34rpx;
}

.community-hero__metrics {
  justify-content: space-between;
  padding-top: 20rpx;
  border-top: 1rpx solid rgba(255, 255, 255, 0.2);
}

.community-hero__metric {
  flex: 1;
  min-width: 0;
  flex-direction: column;
  gap: 4rpx;
}

.community-hero__metric-value {
  font-size: 34rpx;
  line-height: 40rpx;
  font-weight: 800;
}

.community-hero__metric-label {
  color: rgba(255, 255, 255, 0.7);
  font-size: 22rpx;
}

.community-hero__metric-divider {
  width: 1rpx;
  height: 44rpx;
  background: rgba(255, 255, 255, 0.2);
}

.notice-strip {
  margin: 16rpx $sqx-gap-page 0;
  padding: 18rpx 20rpx;
  display: flex;
  align-items: center;
  gap: 12rpx;
  background: $sqx-bg-card;
  border: 1rpx solid rgba(29, 185, 84, 0.12);
  border-radius: $sqx-radius-lg;
  box-shadow: $sqx-shadow-card;
}

.notice-strip__icon {
  width: 44rpx;
  height: 44rpx;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: $sqx-radius-round;
  background: $sqx-brand-light;
}

.notice-strip__label {
  flex-shrink: 0;
  color: $sqx-brand-dark;
  font-size: 24rpx;
  font-weight: 700;
}

.notice-strip__title {
  flex: 1;
  min-width: 0;
  color: $sqx-text-body;
  font-size: 24rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-strip__date {
  flex-shrink: 0;
  color: $sqx-text-placeholder;
  font-size: 22rpx;
}

.section-heading {
  margin: 28rpx $sqx-gap-page 16rpx;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16rpx;
}

.section-heading--compact {
  margin-top: 34rpx;
}

.section-heading__copy {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.section-heading__title {
  color: $sqx-text-primary;
  font-size: 34rpx;
  line-height: 42rpx;
  font-weight: 800;
}

.section-heading__desc {
  color: $sqx-text-secondary;
  font-size: 22rpx;
  line-height: 30rpx;
}

.section-heading__more {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 2rpx;
  padding: 8rpx 0 4rpx 12rpx;
  color: $sqx-text-secondary;
  font-size: 24rpx;
}

/* 适老化：字号倍率 + 文案完整展示 */
.community-page--elder {
  .news-title,
  .section-heading__desc {
    line-height: 1.5;
  }
}

.featured-activity-wrap {
  padding: 0 $sqx-gap-page;
  box-sizing: border-box;
  overflow: hidden;
}

.hot-activity-scroll {
  width: 100%;
  white-space: nowrap;
  padding: 16rpx $sqx-gap-page 0;
  box-sizing: border-box;
}

.hot-activity-list {
  display: inline-flex;
  flex-direction: row;
  flex-wrap: nowrap;
  gap: 16rpx;
  box-sizing: border-box;
}

.empty-block {
  padding: 24rpx $sqx-gap-page 16rpx;
}

.news-list {
  margin: 0 $sqx-gap-page;
  display: flex;
  flex-direction: column;
  background: $sqx-bg-card;
  border-radius: $sqx-radius-lg;
  overflow: hidden;
  box-shadow: $sqx-shadow-card;
}

.news-item:last-child {
  border-bottom: none;
}

.news-item {
  display: flex;
  align-items: center;
  gap: 20rpx;
  margin: 0 20rpx;
  padding: 20rpx 0;
  border-bottom: 1rpx solid $sqx-border;
}

.news-cover {
  width: 160rpx;
  height: 120rpx;
  border-radius: $sqx-radius-md;
  flex-shrink: 0;
  overflow: hidden;
}

.news-body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 12rpx;
}

.news-title {
  font-size: calc(28rpx * var(--community-font-scale, 1));
  color: $sqx-text-body;
  font-weight: 500;
  line-height: 1.4;
}

.news-date {
  font-size: calc(22rpx * var(--community-font-scale, 1));
}

.loading-tip {
  padding: 24rpx;
  display: flex;
  justify-content: center;
}

.clamp1 {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.clamp2 {
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
</style>

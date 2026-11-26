<template>
  <view class="home-page" :class="{ 'home-page--elder': elderMode }">
    <!-- block: nav-search + nav-bell · 内容型顶栏（浅底，不与下方 hero 叠绿） -->
    <sqx-safe-top bg="var(--sqx-bg-nav-soft)">
      <view class="nav-inner">
        <sqx-nav-search placeholder="搜索活动、健康资讯、志愿服务" @click="goSearch" />
        <sqx-nav-bell :count="unreadCount" @click="goMessage" />
      </view>
    </sqx-safe-top>

    <scroll-view
      scroll-y
      class="scroll-area"
      refresher-enabled
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <!-- 未绑定社区引导 -->
      <view v-if="!communityBound" class="bind-tip" @click="openCommunityPicker">
        <view class="bind-tip__main">
          <u-icon name="home-fill" color="#1DB954" size="36" />
          <view class="bind-tip__copy">
            <text class="bind-tip__title">绑定社区，查看本地服务</text>
            <text class="bind-tip__desc">活动、食堂、报修等按社区提供</text>
          </view>
        </view>
        <view class="bind-tip__action">去绑定</view>
      </view>

      <!-- block: hero-banner · green-gradient-card -->
      <view class="block-hero banner-wrap">
        <swiper
          v-if="banners.length"
          class="banner-swiper"
          circular
          autoplay
          interval="4000"
          indicator-dots
          indicator-color="rgba(255,255,255,0.4)"
          indicator-active-color="#fff"
        >
          <swiper-item v-for="b in banners" :key="b.id">
            <view class="banner-item" @click="onBannerClick(b)">
              <view v-if="b.imageUrl" class="banner-img">
                <sqx-image :src="b.imageUrl" mode="aspectFill" />
              </view>
              <sqx-green-banner
                v-else
                :title="b.name || '智慧康养 乐享晚年'"
                subtitle="社区一站式健康养老服务平台"
                btn-text="立即查看"
              />
            </view>
          </swiper-item>
        </swiper>
        <sqx-green-banner
          v-else
          title="智慧康养 乐享晚年"
          subtitle="社区一站式健康养老服务平台"
          btn-text="立即查看"
          @click="onDefaultBannerClick"
        />
      </view>

      <!-- block: grid-menu · 金刚区来自 banner classify=2 -->
      <sqx-card v-if="gridMenu.length" class="block-grid grid-section" padding="lg" :radius="24" margin="16rpx 24rpx 0">
        <view class="grid-heading">
          <view class="grid-heading__title-wrap">
            <view class="section-accent" />
            <text class="grid-heading__title">便捷服务</text>
          </view>
          <text class="grid-heading__hint">一站式社区生活</text>
        </view>
        <view class="grid-wrap">
          <view
            v-for="item in gridMenu"
            :key="item.id || item.key"
            class="grid-item"
            @click="goGrid(item)"
          >
            <view class="grid-icon-box">
              <image class="grid-icon" :src="item.icon" mode="aspectFit" />
            </view>
            <text class="grid-label">{{ item.label }}</text>
          </view>
        </view>
      </sqx-card>

      <!-- block: hot-activity · horizontal-scroll，只预览前几条 -->
      <view class="block-hot-activity">
        <view class="activity-heading">
          <view class="activity-heading__title-wrap">
            <view class="section-accent" />
            <text class="activity-heading__title">热门活动</text>
            <view class="activity-heading__more" @click="goActivity">
              <text>查看全部 &gt;</text>
            </view>
          </view>
          <text class="activity-heading__sub">邻里相聚，乐享晚年</text>
        </view>

        <view v-if="loading && communityBound && !hotActivitiesPreview.length" class="block-empty page-loading">
          <u-loading-icon size="48" color="var(--sqx-brand)" />
          <text class="page-loading__text">加载中...</text>
        </view>

        <view v-else-if="!communityBound" class="block-empty empty-activity">
          <sqx-empty
            text="绑定社区后查看本社区活动"
            btn-text="去绑定社区"
            @action="openCommunityPicker"
          />
        </view>

        <view v-else-if="hotActivitiesPreview.length === 0" class="block-empty empty-activity">
          <sqx-empty text="暂无热门活动" />
        </view>

        <view v-else class="activity-scroll-wrap">
          <scroll-view scroll-x class="activity-scroll" :show-scrollbar="false">
            <view class="activity-list">
              <sqx-activity-card
                v-for="item in hotActivitiesPreview"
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
              >
                <template #action>
                  <view
                    v-if="item.status === 'registering' && !isStaffUser"
                    class="btn-register-sm"
                    @click.stop="registerActivity(item)"
                  >立即报名</view>
                  <view v-else class="btn-detail-sm" @click.stop="goActivityDetail(item.id)">查看详情</view>
                </template>
              </sqx-activity-card>
            </view>
          </scroll-view>
        </view>
      </view>

      <view class="bottom-spacer" />
    </scroll-view>

    <sqx-community-picker
      v-model:show="communityPickerShow"
      optional
      @success="onCommunityBindSuccess"
    />
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { apiHomeConfig, apiHotActivities, apiActivityRegister, apiUnreadCount } from '@/api/index.js'
import { useStore } from '@/store/index.js'
import { setUnreadCount, syncTabBarUnreadBadge } from '@/composables/useShellGate.js'
import { useCommunityBind, isCommunityLocalJump } from '@/composables/useCommunityBind.js'
import { checkLogin, showToast } from '@/utils/index.js'
import { navigateByJump, isHiddenModuleTarget } from '@/utils/jumpRoute.js'
import { showApiError } from '@/common/mock.js'
import { isServiceStaff } from '@/utils/user.js'

const store = useStore()
const unreadCount = computed(() => store.unreadCount || 0)
const elderMode = computed(() => !!store.elderMode)
const isStaffUser = computed(() => isServiceStaff(store.userInfo))
const {
  communityId,
  bound: communityBound,
  communityPickerShow,
  openCommunityPicker,
  checkCommunityGate,
} = useCommunityBind()

const hotActivities = ref([])
const banners = ref([])
const loading = ref(false)

const refreshing = ref(false)

/** 一屏展示约 2 张，右滑预览更多；再多的走「查看更多」 */
const HOT_ACTIVITY_PREVIEW_LIMIT = 8
const hotActivitiesPreview = computed(() => hotActivities.value.slice(0, HOT_ACTIVITY_PREVIEW_LIMIT))

/** 外层有左右页边距时，卡片宽按「内容区正好 2 张」计算，避免第三张露边 */
const ACTIVITY_CARD_GAP_RPX = 16
const ACTIVITY_SIDE_PAD_RPX = 24
const activityCardStyle = computed(() => {
  const windowWidth = uni.getSystemInfoSync().windowWidth || 375
  const gap = (ACTIVITY_CARD_GAP_RPX / 750) * windowWidth
  const pad = (ACTIVITY_SIDE_PAD_RPX / 750) * windowWidth
  const width = Math.floor((windowWidth - pad * 2 - gap) / 2)
  return { width: `${width}px`, flexShrink: 0 }
})

const statusMap = { registering: '报名中', ended: '已结束', full: '名额紧张' }
const statusTypeMap = { registering: 'green', ended: 'gray', full: 'orange' }

const gridMenu = ref([])

const mapQuickEntries = (list) => {
  if (!Array.isArray(list)) return []
  return list
    .map((item) => ({
      id: item.id,
      key: item.id,
      label: item.name,
      icon: item.imageUrl,
      jumpType: item.jumpType,
      jumpId: item.jumpId,
      jumpUrl: item.jumpUrl,
    }))
    .filter((item) => item.label && item.icon)
    // 已下线模块（智能设备 / 拼团）入口过滤
    .filter((item) => !isHiddenModuleTarget(item.jumpUrl))
}

const formatActivityTime = (t) => {
  if (!t) return ''
  return String(t).replace('T', ' ').slice(0, 16)
}

const loadHotActivities = async () => {
  if (!communityBound.value) {
    hotActivities.value = []
    return
  }
  try {
    const res = await apiHotActivities(communityId.value)
    if (res?.code === 0 && Array.isArray(res.data)) {
      hotActivities.value = res.data
    }
  } catch (_) {}
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await apiHomeConfig()
    if (res?.code !== 0) {
      showApiError(res?.msg || '首页数据加载失败')
      gridMenu.value = []
      return
    }
    const data = res.data || {}
    banners.value = (data.banners || []).filter(
      (b) => !isHiddenModuleTarget(b.jumpUrl || b.url)
    )
    gridMenu.value = mapQuickEntries(data.quickEntries)
    if (!communityBound.value) {
      hotActivities.value = []
    } else {
      hotActivities.value = data.hotActivities || []
      if (!hotActivities.value.length) {
        await loadHotActivities()
      }
    }
    // 未读数统一走 apiUnreadCount，避免 home/config 未带 userId 时用 0 覆盖铃铛角标
  } catch (e) {
    showApiError('首页数据加载失败')
    gridMenu.value = []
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

onMounted(async () => {
  await loadData()
  await refreshUnread()
})
onShow(async () => {
  syncTabBarUnreadBadge()
  // 先刷未读再刷首页，避免并行时 config 回写覆盖角标
  await refreshUnread()
  loadData()
})

const onRefresh = async () => {
  refreshing.value = true
  await Promise.all([loadData(), refreshUnread()])
  refreshing.value = false
}

const registerActivity = async (item) => {
  if (!checkLogin()) return
  if (isStaffUser.value) {
    showToast('社区员工不可报名活动')
    return
  }
  if (!checkCommunityGate({ tip: '绑定社区后可报名本社区活动' })) return
  const res = await apiActivityRegister(item.id)
  if (res.code === 0) {
    showToast('报名成功', 'success')
    item.count = (item.count || 0) + 1
  } else {
    showToast(res.msg || '报名失败')
  }
}

const onBannerClick = (b) => {
  if (isCommunityLocalJump(b) && !checkCommunityGate()) return
  navigateByJump(b)
}
const onDefaultBannerClick = () => uni.navigateTo({ url: '/pages/news/index' })

const goGrid = (item) => {
  if (isCommunityLocalJump(item) && !checkCommunityGate()) return
  if (item.jumpType || item.jumpUrl || item.jumpId) {
    navigateByJump(item)
    return
  }
  if (item.url) uni.navigateTo({ url: item.url })
}

const goSearch = () => uni.navigateTo({ url: '/pages/search/index?from=home' })
const goMessage = () => uni.navigateTo({ url: '/pages/message/index' })
const goActivity = () => {
  if (!checkCommunityGate({ tip: '绑定社区后可查看本社区活动' })) return
  uni.navigateTo({ url: '/pages/activity/index' })
}
const goActivityDetail = (id) => {
  if (!checkCommunityGate({ tip: '绑定社区后可查看本社区活动' })) return
  uni.navigateTo({ url: `/pages/activity/detail?id=${id}` })
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.home-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  display: flex;
  flex-direction: column;
  height: 100vh;
  width: 100%;
  box-sizing: border-box;
}

/* block: nav-search + nav-bell */
.nav-inner {
  flex: 1;
  height: 100%;
  display: flex;
  align-items: center;
  gap: $sqx-gap-section;
  overflow: visible;
}

.scroll-area {
  flex: 1;
  height: 0;
  width: 100%;
}

.bind-tip {
  margin: 18rpx $sqx-gap-page 0;
  padding: 22rpx 24rpx;
  background: #fff;
  border-radius: $sqx-radius-lg;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  box-shadow: 0 8rpx 24rpx rgba(29, 185, 84, 0.1);
}

.bind-tip__main {
  display: flex;
  align-items: center;
  gap: 16rpx;
  flex: 1;
  min-width: 0;
}

.bind-tip__copy {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
  min-width: 0;
}

.bind-tip__title {
  font-size: 28rpx;
  color: $sqx-text-primary;
  font-weight: 600;
}

.bind-tip__desc {
  font-size: 22rpx;
  color: $sqx-text-secondary;
}

.bind-tip__action {
  flex-shrink: 0;
  padding: 10rpx 22rpx;
  background: $sqx-brand;
  color: #fff;
  border-radius: $sqx-radius-pill;
  font-size: 24rpx;
}

/* block: hero-banner · green-gradient-card */
.banner-wrap {
  padding: 18rpx $sqx-gap-page 0;
}

.banner-swiper {
  height: 320rpx;
  border-radius: $sqx-radius-xl;
  overflow: hidden;
  box-shadow: 0 16rpx 34rpx rgba(29, 185, 84, 0.24);
}

.banner-item {
  width: 100%;
  height: 320rpx;
}

.banner-img {
  width: 100%;
  height: 320rpx;
  border-radius: $sqx-radius-xl;
  overflow: hidden;
}

/* block: grid-menu · grid-11（对齐 my/index benefits-card 间距） */
.grid-wrap {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  grid-auto-rows: 140rpx;
  row-gap: 18rpx;
  align-items: start;
  justify-items: center;
}

.grid-section {
  box-shadow: 0 14rpx 32rpx rgba(29, 185, 84, 0.12) !important;
}

.grid-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 24rpx;
}

.grid-heading__title-wrap {
  display: flex;
  align-items: center;
}

.activity-heading__title-wrap {
  width: 100%;
  display: flex;
  align-items: center;
  box-sizing: border-box;
}

.section-accent {
  width: 8rpx;
  height: 34rpx;
  margin-right: 12rpx;
  border-radius: 4rpx;
  background: $sqx-brand;
}

.grid-heading__title {
  color: $sqx-text-primary;
  font-size: 32rpx;
  font-weight: 800;
  line-height: 40rpx;
}

.grid-heading__hint,
.activity-heading__sub {
  color: $sqx-text-secondary;
  font-size: 22rpx;
  line-height: 30rpx;
}

.grid-heading__hint {
  padding: 6rpx 14rpx;
  color: $sqx-brand-dark;
  background: $sqx-brand-light;
  border-radius: $sqx-radius-pill;
  font-size: 20rpx;
}

.grid-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-start;
  width: 100%;
  min-height: 0;
  box-sizing: border-box;
  transition: opacity 0.2s;

  &:active {
    opacity: 0.75;
  }
}

.grid-icon {
  width: 100%;
  height: 100%;
  display: block;
}

.grid-icon-box {
  width: 108rpx;
  height: 108rpx;
  flex: 0 0 108rpx;
  background: transparent;
}

.grid-label {
  display: block;
  width: 100%;
  margin-top: 10rpx;
  min-height: 32rpx;
  font-size: 27rpx;
  font-weight: 500;
  color: $sqx-text-body;
  line-height: 32rpx;
  text-align: center;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 长辈模式：4 列 + 双行文案，避免截断与布局裁切 */
.home-page--elder {
  .grid-wrap {
    grid-template-columns: repeat(4, minmax(0, 1fr));
    grid-auto-rows: auto;
    row-gap: 28rpx;
  }

  .grid-icon-box {
    width: 116rpx;
    height: 116rpx;
    flex-basis: 116rpx;
  }

  .grid-label {
    min-height: 64rpx;
    font-size: 26rpx;
    line-height: 32rpx;
    white-space: normal;
    text-overflow: clip;
    display: -webkit-box;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
    overflow: hidden;
    word-break: break-all;
  }

  .btn-register-sm,
  .btn-detail-sm {
    min-width: $sqx-btn-min-md;
    height: $sqx-btn-h-md;
    font-size: $sqx-btn-fs-md;
  }
}

/* block: hot-activity · horizontal-scroll */
.block-hot-activity {
  margin-top: 28rpx;
}

.activity-heading {
  padding: 0 $sqx-gap-page 18rpx;
}

.activity-heading__title {
  flex: 1;
  min-width: 0;
  color: $sqx-text-primary;
  font-size: 32rpx;
  font-weight: 800;
  line-height: 40rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.activity-heading__more {
  flex-shrink: 0;
  margin-left: 32rpx;
  display: flex;
  align-items: center;
  color: $sqx-text-secondary;
  font-size: 28rpx;
  line-height: 40rpx;
}

.activity-heading__sub {
  display: block;
  margin: 8rpx 0 0 20rpx;
  color: $sqx-brand-dark;
  font-size: 23rpx;
}

.activity-list :deep(.sqx-activity-card) {
  border: 1rpx solid rgba(29, 185, 84, 0.1);
  box-shadow: 0 10rpx 24rpx rgba(29, 185, 84, 0.1);
}

.activity-list :deep(.sqx-activity-card__cover) {
  height: 190rpx;
}

.activity-list :deep(.sqx-activity-card__info) {
  padding: 14rpx 18rpx 16rpx;
}

.block-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.empty-activity {
  min-height: 40vh;
  padding: 48rpx $sqx-gap-page;
}

.page-loading {
  gap: 16rpx;
  padding: 80rpx $sqx-gap-page;
}

.page-loading__text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.activity-scroll-wrap {
  padding: 0 $sqx-gap-page;
  box-sizing: border-box;
  overflow: hidden;
}

.activity-scroll {
  width: 100%;
  white-space: nowrap;
  padding-bottom: $sqx-gap-section;
  box-sizing: border-box;
}

.activity-list {
  display: inline-flex;
  flex-direction: row;
  flex-wrap: nowrap;
  gap: 16rpx;
  box-sizing: border-box;
}

.btn-register-sm {
  flex-shrink: 0;
  height: $sqx-btn-h-md;
  min-width: $sqx-btn-min-md;
  padding: 0 $sqx-btn-px-md;
  background: $sqx-brand-gradient;
  color: #fff;
  border-radius: $sqx-radius-round;
  font-size: $sqx-btn-fs-md;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  box-shadow: $sqx-shadow-float;
  transition: opacity 0.2s;
  white-space: nowrap;

  &:active {
    opacity: 0.88;
  }
}

.btn-detail-sm {
  flex-shrink: 0;
  height: $sqx-btn-h-md;
  min-width: $sqx-btn-min-md;
  padding: 0 $sqx-btn-px-md;
  border: 1rpx solid rgba(29, 185, 84, 0.35);
  color: $sqx-brand-dark;
  background: $sqx-brand-light;
  border-radius: $sqx-radius-round;
  font-size: $sqx-btn-fs-md;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  transition: opacity 0.2s;
  white-space: nowrap;

  &:active {
    opacity: 0.75;
  }
}

.bottom-spacer {
  height: calc(160rpx + constant(safe-area-inset-bottom));
  height: calc(160rpx + env(safe-area-inset-bottom));
}
</style>

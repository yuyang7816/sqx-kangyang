<template>
  <view class="staff-page">
    <sqx-nav-bar title="员工中心" bg="#effaf3" />

    <scroll-view
      scroll-y
      class="scroll"
      refresher-enabled
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <view v-if="loading && !ready" class="state">
        <u-loading-icon size="40" color="var(--sqx-brand)" />
        <text class="state__text">加载中...</text>
      </view>

      <template v-else>
        <!-- 身份 -->
        <view class="hero">
          <view class="hero__glow" />
          <view class="hero__row">
            <view class="hero__avatar">
              <image
                class="hero__avatar-img"
                :src="home.avatar || defaultAvatar"
                mode="aspectFill"
              />
            </view>
            <view class="hero__copy">
              <text class="hero__name">{{ home.userName || '社区员工' }}</text>
              <view class="hero__chip">
                <u-icon name="home-fill" color="#fff" size="14" />
                <text class="hero__chip-text">{{ home.communityName || '未绑定工作社区' }}</text>
              </view>
              <text v-if="maskedPhone" class="hero__phone">{{ maskedPhone }}</text>
            </view>
          </view>
        </view>

        <!-- 待办概览：同一套指标矩阵（上 3 下 2），避免卡中卡与层级断裂 -->
        <view class="section">
          <view class="section__head">
            <text class="section__title">待办概览</text>
            <text v-if="totalTodo > 0" class="section__hint">共 {{ totalTodo }} 项待处理</text>
            <text v-else class="section__hint">暂无待办</text>
          </view>

          <view class="stat-card">
            <view class="stat-row">
              <view
                v-for="(item, idx) in primaryStats"
                :key="item.key"
                class="stat-cell"
                hover-class="stat-cell--active"
                @click="go(item.path)"
              >
                <text
                  class="stat-cell__num"
                  :class="{ 'stat-cell__num--hot': item.value > 0 }"
                >{{ item.value }}</text>
                <text class="stat-cell__name">{{ item.label }}</text>
                <view v-if="idx < primaryStats.length - 1" class="stat-cell__rule" />
              </view>
            </view>
            <view class="stat-row stat-row--ops">
              <view
                v-for="item in secondaryStats"
                :key="item.key"
                class="stat-cell"
                hover-class="stat-cell--active"
                @click="go(item.path)"
              >
                <text
                  class="stat-cell__num"
                  :class="{ 'stat-cell__num--hot': item.value > 0 }"
                >{{ item.value }}</text>
                <text class="stat-cell__name">{{ item.label }}</text>
                <view class="stat-cell__rule" />
              </view>
              <!-- 占位第三列，与上方三列网格对齐 -->
              <view class="stat-cell stat-cell--ghost" />
            </view>
          </view>
        </view>

        <!-- 快捷入口：列表 + 图标（始终可见，不依赖后端 group） -->
        <view
          v-for="group in moduleGroups"
          :key="group.key"
          class="section"
        >
          <view class="section__head">
            <text class="section__title">{{ group.title }}</text>
          </view>
          <view class="entry-list">
            <view
              v-for="(m, idx) in group.items"
              :key="m.code"
              class="entry"
              hover-class="entry--active"
              @click="go(m.path)"
            >
              <view class="entry__icon" :style="{ background: m.iconBg }">
                <sqx-uicon :name="m.icon" :color="m.iconColor" size="22" />
              </view>
              <view class="entry__body">
                <view class="entry__title-row">
                  <text class="entry__title">{{ m.title }}</text>
                  <view v-if="m.badge > 0" class="entry__badge">
                    {{ m.badge > 99 ? '99+' : m.badge }}
                  </view>
                </view>
                <text class="entry__desc">{{ m.desc }}</text>
              </view>
              <u-icon name="arrow-right" color="#cccccc" size="16" />
              <view v-if="idx < group.items.length - 1" class="entry__line" />
            </view>
          </view>
        </view>

        <view class="bottom-space" />
      </template>
    </scroll-view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { apiStaffHome } from '@/api/index.js'
import { showToast } from '@/utils/index.js'
import { useDefaultAvatar } from '@/composables/useDefaultAvatar.js'
import SqxUicon from '@/components/sqx-uicon/sqx-uicon.vue'

const defaultAvatar = useDefaultAvatar()

const ICON_META = {
  repair: { icon: 'setting', iconBg: 'rgba(255,107,0,0.12)', iconColor: '#FF6B00', group: 'service' },
  activity: { icon: 'calendar', iconBg: 'rgba(41,121,255,0.12)', iconColor: '#2979FF', group: 'ops' },
  volunteer: { icon: 'heart', iconBg: 'rgba(255,68,68,0.12)', iconColor: '#FF4444', group: 'ops' },
  news: { icon: 'edit-pen', iconBg: 'rgba(14,165,233,0.12)', iconColor: '#0EA5E9', group: 'ops' },
  job: { icon: 'account', iconBg: 'rgba(124,58,237,0.12)', iconColor: '#7C3AED', group: 'life' },
  canteen: { icon: 'bag', iconBg: 'rgba(23,166,72,0.12)', iconColor: '#17a648', group: 'life' },
}

const GROUP_META = [
  { key: 'service', title: '报修处理' },
  { key: 'ops', title: '社区运营' },
  { key: 'life', title: '就业与食堂' },
]

/** 后端 modules 异常时的本地兜底，保证入口始终可点 */
const FALLBACK_MODULES = [
  { code: 'repair', group: 'service', title: '报修工单', desc: '处理居民报修申请', path: '/pages/staff/repair', badge: 0 },
  { code: 'activity', group: 'ops', title: '社区活动', desc: '发布与管理活动、查看报名', path: '/pages/staff/activity', badge: 0 },
  { code: 'volunteer', group: 'ops', title: '志愿服务', desc: '发布志愿活动、核销签到', path: '/pages/staff/volunteer', badge: 0 },
  { code: 'news', group: 'ops', title: '资讯与公告', desc: '发布健康资讯与社区公告', path: '/pages/staff/news', badge: 0 },
  { code: 'job', group: 'life', title: '就业招聘', desc: '发布岗位、联系求职者', path: '/pages/staff/job', badge: 0 },
  { code: 'canteen', group: 'life', title: '食堂排菜', desc: '菜品、每日菜单与取餐核销', path: '/pages/staff/canteen', badge: 0 },
]

const loading = ref(true)
const refreshing = ref(false)
const ready = ref(false)
const home = ref({})
const modules = ref([])

const stats = computed(() => {
  const s = home.value?.stats || {}
  return {
    pendingRepair: Number(s.pendingRepair || 0),
    processingRepair: Number(s.processingRepair || 0),
    openActivity: Number(s.openActivity || 0),
    openVolunteer: Number(s.openVolunteer || 0),
    pendingJobApply: Number(s.pendingJobApply || 0),
  }
})

const totalTodo = computed(() =>
  stats.value.pendingRepair
  + stats.value.processingRepair
  + stats.value.pendingJobApply,
)

const maskedPhone = computed(() => {
  const p = String(home.value?.phone || '')
  if (!/^1\d{10}$/.test(p)) return p
  return `${p.slice(0, 3)}****${p.slice(7)}`
})

/** 主待办：等宽三列 */
const primaryStats = computed(() => [
  { key: 'repair1', label: '待处理报修', value: stats.value.pendingRepair, path: '/pages/staff/repair' },
  { key: 'repair2', label: '处理中报修', value: stats.value.processingRepair, path: '/pages/staff/repair' },
  { key: 'job', label: '待处理投递', value: stats.value.pendingJobApply, path: '/pages/staff/job' },
])

/** 运营在办：同矩阵第二行，等宽两列 */
const secondaryStats = computed(() => [
  { key: 'activity', label: '未结束活动', value: stats.value.openActivity, path: '/pages/staff/activity' },
  { key: 'volunteer', label: '未结束志愿', value: stats.value.openVolunteer, path: '/pages/staff/volunteer' },
])

const moduleGroups = computed(() => {
  const source = (modules.value && modules.value.length) ? modules.value : FALLBACK_MODULES
  const list = source
    .filter((m) => m.code !== 'service')
    .map((m) => {
      const meta = ICON_META[m.code] || {
        icon: m.icon || 'grid',
        iconBg: 'rgba(29,185,84,0.12)',
        iconColor: '#1DB954',
        group: m.group || 'ops',
      }
      return {
        ...m,
        ...meta,
        group: m.group || meta.group,
        badge: Number(m.badge || 0),
      }
    })
  return GROUP_META.map((g) => ({
    ...g,
    items: list.filter((m) => m.group === g.key),
  })).filter((g) => g.items.length > 0)
})

async function load() {
  loading.value = true
  try {
    const res = await apiStaffHome()
    if (res?.code !== 0) {
      showToast(res?.msg || '无权访问员工中心')
      modules.value = FALLBACK_MODULES
      return
    }
    home.value = res.data || {}
    const remote = (res.data?.modules || []).filter((m) => m.code !== 'service')
    modules.value = remote.length ? remote : FALLBACK_MODULES
    const s = stats.value
    modules.value = modules.value.map((m) => {
      let badge = Number(m.badge || 0)
      if (m.code === 'repair') badge = s.pendingRepair + s.processingRepair
      if (m.code === 'activity') badge = s.openActivity
      if (m.code === 'volunteer') badge = s.openVolunteer
      if (m.code === 'job') badge = s.pendingJobApply
      return { ...m, badge }
    })
    ready.value = true
  } catch (e) {
    showToast(e?.msg || e?.message || '加载失败')
    modules.value = FALLBACK_MODULES
    ready.value = true
  } finally {
    loading.value = false
  }
}

async function onRefresh() {
  refreshing.value = true
  await load()
  refreshing.value = false
}

function go(path) {
  if (!path) return
  uni.navigateTo({ url: path })
}

onShow(load)
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.staff-page {
  min-height: 100vh;
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(180deg, #effaf3 0%, $sqx-bg-page 36%);
}

.scroll {
  flex: 1;
  height: 0;
  padding: 0 $sqx-gap-page;
  box-sizing: border-box;
}

.state {
  padding: 160rpx 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
}

.state__text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.hero {
  position: relative;
  margin-top: 8rpx;
  margin-bottom: 28rpx;
  padding: 36rpx 32rpx;
  border-radius: 28rpx;
  overflow: hidden;
  background: $sqx-brand-gradient;
  box-shadow: 0 12rpx 28rpx rgba(29, 185, 84, 0.22);
}

.hero__glow {
  position: absolute;
  right: -48rpx;
  top: -72rpx;
  width: 240rpx;
  height: 240rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.14);
  pointer-events: none;
}

.hero__row {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 24rpx;
}

.hero__avatar {
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
  box-shadow: 0 6rpx 16rpx rgba(8, 117, 48, 0.16);
}

.hero__avatar-img {
  width: 100%;
  height: 100%;
}

.hero__copy {
  flex: 1;
  min-width: 0;
}

.hero__name {
  display: block;
  color: #fff;
  font-size: 38rpx;
  font-weight: 700;
  line-height: 1.2;
}

.hero__chip {
  margin-top: 14rpx;
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
  max-width: 100%;
  padding: 8rpx 16rpx;
  border-radius: $sqx-radius-pill;
  background: rgba(255, 255, 255, 0.22);
  box-sizing: border-box;
}

.hero__chip-text {
  color: #fff;
  font-size: 22rpx;
  max-width: 400rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.hero__phone {
  display: block;
  margin-top: 12rpx;
  color: rgba(255, 255, 255, 0.88);
  font-size: 24rpx;
  letter-spacing: 1rpx;
}

.section {
  margin-bottom: 28rpx;
}

.section__head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 16rpx;
  padding: 0 4rpx;
}

.section__title {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
}

.section__hint {
  font-size: 22rpx;
  color: $sqx-text-secondary;
}

.stat-card {
  background: $sqx-bg-card;
  border-radius: $sqx-radius-xl;
  overflow: hidden;
  box-shadow: $sqx-shadow-card;
}

/* 上 3 / 下 2：同一套指标矩阵，数字与标签字号统一；有值用颜色区分，不用字号制造假层级 */
.stat-row {
  display: flex;
  align-items: stretch;
  padding: 28rpx 8rpx;
}

.stat-row--ops {
  border-top: 1rpx solid $sqx-border;
}

.stat-cell {
  position: relative;
  flex: 1;
  min-width: 0;
  padding: 8rpx 12rpx;
  text-align: center;
  box-sizing: border-box;
}

.stat-cell--active {
  opacity: 0.7;
}

.stat-cell--ghost {
  pointer-events: none;
}

.stat-cell__num {
  display: block;
  font-size: 44rpx;
  font-weight: 700;
  color: #c8ccd1;
  line-height: 1.05;
  letter-spacing: -1rpx;
  font-variant-numeric: tabular-nums;
}

.stat-cell__num--hot {
  color: $sqx-brand-dark;
}

.stat-cell__name {
  display: block;
  margin-top: 10rpx;
  font-size: 22rpx;
  color: $sqx-text-secondary;
  line-height: 1.35;
}

.stat-cell__rule {
  position: absolute;
  right: 0;
  top: 18rpx;
  bottom: 18rpx;
  width: 1rpx;
  background: $sqx-border;
}

.entry-list {
  background: $sqx-bg-card;
  border-radius: $sqx-radius-xl;
  overflow: hidden;
  box-shadow: $sqx-shadow-card;
}

.entry {
  position: relative;
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 28rpx 24rpx;
  box-sizing: border-box;
}

.entry--active {
  background: rgba(29, 185, 84, 0.05);
}

.entry__icon {
  width: 72rpx;
  height: 72rpx;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.entry__body {
  flex: 1;
  min-width: 0;
}

.entry__title-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.entry__title {
  font-size: 30rpx;
  font-weight: 600;
  color: $sqx-text-primary;
}

.entry__badge {
  min-width: 32rpx;
  height: 32rpx;
  padding: 0 8rpx;
  border-radius: 16rpx;
  background: $sqx-danger;
  color: #fff;
  font-size: 20rpx;
  font-weight: 700;
  line-height: 32rpx;
  text-align: center;
  box-sizing: border-box;
}

.entry__desc {
  display: block;
  margin-top: 6rpx;
  font-size: 24rpx;
  color: $sqx-text-secondary;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.entry__line {
  position: absolute;
  left: 116rpx;
  right: 24rpx;
  bottom: 0;
  height: 1rpx;
  background: $sqx-border;
}

.bottom-space {
  height: calc(40rpx + constant(safe-area-inset-bottom));
  height: calc(40rpx + env(safe-area-inset-bottom));
}
</style>

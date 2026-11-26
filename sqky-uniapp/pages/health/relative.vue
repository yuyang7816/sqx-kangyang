<template>
  <view class="relative-page">
    <sqx-nav-bar :title="pageTitle" />

    <view v-if="loading && !refreshing" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载中...</text>
    </view>

    <sqx-empty
      v-else-if="loadError"
      use-uicon
      icon="wifi-off"
      text="加载失败，请下拉刷新重试"
      :btn-text="refreshing ? '' : '重新加载'"
      @action="onRefresh"
    />

    <scroll-view
      v-else
      scroll-y
      class="relative-scroll"
      refresher-enabled
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <!-- 用户资料卡 · 对齐原型 08_健康状态 -->
      <sqx-card padding="md" :radius="20" margin="24rpx 24rpx 0" class="profile-card">
        <view class="profile-card__body">
          <view class="profile-card__avatar">
            <sqx-image
              :src="info.avatar || defaultAvatar"
              mode="aspectFill"
            />
          </view>
          <view class="profile-card__main">
            <view class="profile-card__name-row">
              <text class="profile-card__name">{{ info.name || '未设置姓名' }}</text>
              <view v-if="info.relation" class="profile-card__badge">{{ info.relation }}</view>
            </view>
            <text class="profile-card__meta">{{ profileMeta }}</text>
          </view>
          <view
            v-if="info.phone"
            class="profile-card__call"
            @click="callPhone"
          >
            <u-icon name="phone-fill" color="#fff" size="36" />
          </view>
        </view>
      </sqx-card>

      <!-- 2x2 指标网格 -->
      <view class="metric-grid">
        <sqx-card
          v-for="metric in metrics"
          :key="metric.key"
          padding="md"
          :radius="20"
          margin="0"
          class="metric-grid__item"
          @click="goHealthData(metric.tab)"
        >
          <view class="metric-grid__icon-wrap" :style="{ background: metric.iconBg }">
            <sqx-uicon :name="metric.icon" :color="metric.color" size="40" />
          </view>
          <text class="metric-grid__label">{{ metric.label }}</text>
          <view class="metric-grid__value-row">
            <text class="metric-grid__value">{{ getMetricValue(metric.key) }}</text>
            <text class="metric-grid__unit">{{ metric.unit }}</text>
          </view>
        </sqx-card>
      </view>

      <!-- 近期健康状态趋势 -->
      <sqx-card padding="md" :radius="20" margin="20rpx 24rpx 0" class="trend-card">
        <text class="trend-card__title">近期健康状态趋势</text>
        <view v-if="trendPoints.length" class="trend-chart">
          <view class="trend-chart__area">
            <svg
              class="trend-chart__svg"
              viewBox="0 0 560 200"
              preserveAspectRatio="none"
            >
              <defs>
                <linearGradient id="trendFill" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" stop-color="#1DB954" stop-opacity="0.35" />
                  <stop offset="100%" stop-color="#1DB954" stop-opacity="0.02" />
                </linearGradient>
              </defs>
              <polygon v-if="areaPoints" :points="areaPoints" fill="url(#trendFill)" />
              <polyline
                v-if="linePoints"
                :points="linePoints"
                fill="none"
                stroke="#1DB954"
                stroke-width="3"
                stroke-linecap="round"
                stroke-linejoin="round"
              />
            </svg>
          </view>
          <view class="trend-chart__x">
            <text v-for="(p, i) in trendPoints" :key="i" class="trend-chart__x-label">{{ p.label }}</text>
          </view>
        </view>
        <view v-else class="trend-empty">
          <text>暂无趋势数据</text>
        </view>
      </sqx-card>

      <view class="scroll-bottom-spacer" />
    </scroll-view>
  </view>
</template>

<script setup>
import { useDefaultAvatar } from '@/composables/useDefaultAvatar.js'
import { ref, reactive, computed, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiGetRelativeHealth } from '@/api/index.js'
import { showToast, checkLogin } from '@/utils/index.js'
import SqxCard from '@/components/sqx-card/sqx-card.vue'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'
import SqxUicon from '@/components/sqx-uicon/sqx-uicon.vue'

const defaultAvatar = useDefaultAvatar()
const WEEK_LABELS = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']

const info = reactive({
  name: '',
  relation: '',
  avatar: '',
  phone: '',
  age: '',
  address: '',
})
const healthData = reactive({})
const trendPoints = ref([])
const refreshing = ref(false)
const loading = ref(true)
const loadError = ref(false)
const userId = ref('')

const pageTitle = computed(() => {
  const name = info.name || '家属'
  return `${name}的健康状态`
})

const profileMeta = computed(() => {
  const parts = []
  if (info.age) parts.push(`${info.age}岁`)
  if (info.address) parts.push(info.address)
  return parts.length ? parts.join(' | ') : '暂无地址信息'
})

const metrics = [
  {
    key: 'heartRate',
    label: '心率',
    icon: 'heart',
    color: '#FF4444',
    iconBg: 'rgba(255, 68, 68, 0.1)',
    unit: 'bpm',
    tab: 'heart_rate',
  },
  {
    key: 'bloodPressure',
    label: '血压',
    icon: 'grid',
    color: '#2979FF',
    iconBg: 'rgba(41, 121, 255, 0.1)',
    unit: 'mmHg',
    tab: 'blood_pressure',
  },
  {
    key: 'bloodSugar',
    label: '血糖',
    icon: 'info-circle',
    color: '#FF6B00',
    iconBg: 'rgba(255, 107, 0, 0.1)',
    unit: 'mmol/L',
    tab: 'blood_sugar',
  },
  {
    key: 'sleep',
    label: '睡眠',
    icon: 'star',
    color: '#7C3AED',
    iconBg: 'rgba(124, 58, 237, 0.1)',
    unit: '小时',
    tab: 'sleep',
  },
]

const getMetricValue = (key) => {
  const d = healthData[key]
  if (!d || (!d.value && !d.systolic)) return '--'
  if (key === 'bloodPressure') return `${d.systolic ?? '--'}/${d.diastolic ?? '--'}`
  return d.value ?? '--'
}

const buildTrendChart = (raw) => {
  if (!raw?.length) {
    trendPoints.value = []
    return
  }
  trendPoints.value = raw.map((p, i) => ({
    label: WEEK_LABELS[i] || p.day || '',
    score: Number(p.score) || 0,
  }))
}

const chartCoords = computed(() => {
  const pts = trendPoints.value
  if (!pts.length) return { line: '', area: '' }
  const w = 560
  const h = 200
  const pad = 20
  const step = pts.length > 1 ? (w - pad * 2) / (pts.length - 1) : 0
  const coords = pts.map((p, i) => {
    const x = pad + i * step
    const y = h - pad - ((p.score / 100) * (h - pad * 2))
    return { x, y }
  })
  const line = coords.map((c) => `${c.x},${c.y}`).join(' ')
  const area = [
    `${coords[0].x},${h - pad}`,
    ...coords.map((c) => `${c.x},${c.y}`),
    `${coords[coords.length - 1].x},${h - pad}`,
  ].join(' ')
  return { line, area }
})

const linePoints = computed(() => chartCoords.value.line)
const areaPoints = computed(() => chartCoords.value.area)

const loadData = async () => {
  if (!userId.value) {
    loading.value = false
    loadError.value = true
    return
  }
  loadError.value = false
  if (!refreshing.value) loading.value = true
  try {
    const res = await apiGetRelativeHealth(userId.value)
    if (res.code === 0 && res.data) {
      const d = res.data
      Object.assign(info, d.profile || {})
      Object.assign(healthData, d.realtime || {})
      buildTrendChart(d.trend7 || [])
    } else {
      loadError.value = true
      showToast(res.msg || '加载失败')
    }
  } catch (e) {
    loadError.value = true
    showToast('网络异常，请重试')
  } finally {
    loading.value = false
  }
}

const onRefresh = async () => {
  refreshing.value = true
  await loadData()
  refreshing.value = false
}

const goHealthData = (tab) => {
  uni.navigateTo({ url: `/pages/health/data?tab=${tab}&userId=${userId.value}` })
}

const callPhone = () => {
  if (!info.phone) return
  uni.makePhoneCall({ phoneNumber: String(info.phone) })
}

onLoad((opts) => {
  if (opts?.userId) userId.value = opts.userId
})

onMounted(() => {
  if (!checkLogin()) return
  if (!userId.value) {
    showToast('缺少家属信息')
    return
  }
  loadData()
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.relative-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
}

.relative-scroll {
  flex: 1;
  height: calc(100vh - 88rpx);
}

.profile-card__body {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.profile-card__avatar {
  width: 112rpx;
  height: 112rpx;
  border-radius: 20rpx;
  flex-shrink: 0;
  overflow: hidden;
  background: $sqx-bg-page;
}

.profile-card__main {
  flex: 1;
  min-width: 0;
}

.profile-card__name-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 10rpx;
  flex-wrap: wrap;
}

.profile-card__name {
  font-size: 34rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  line-height: 1.3;
}

.profile-card__badge {
  background: $sqx-brand-light;
  color: $sqx-brand;
  font-size: 22rpx;
  font-weight: 600;
  padding: 4rpx 16rpx;
  border-radius: 20rpx;
  line-height: 1.4;
}

.profile-card__meta {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.45;
}

.profile-card__call {
  width: 72rpx;
  height: 72rpx;
  border-radius: 36rpx;
  background: $sqx-brand;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;

  &:active {
    opacity: 0.88;
  }
}

.metric-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
  padding: 20rpx 24rpx 0;
  box-sizing: border-box;
}

.metric-grid__item {
  width: calc((100% - 20rpx) / 2);
  box-sizing: border-box;
  min-height: 200rpx;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 8rpx;

  &:active {
    opacity: 0.92;
  }
}

.metric-grid__icon-wrap {
  width: 72rpx;
  height: 72rpx;
  border-radius: 36rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 4rpx;
}

.metric-grid__label {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.metric-grid__value-row {
  display: flex;
  align-items: baseline;
  gap: 8rpx;
}

.metric-grid__value {
  font-size: 40rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  line-height: 1;
}

.metric-grid__unit {
  font-size: 22rpx;
  color: $sqx-text-placeholder;
}

.trend-card__title {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  display: block;
  margin-bottom: 20rpx;
}

.trend-chart__area {
  height: 240rpx;
}

.trend-chart__svg {
  width: 100%;
  height: 240rpx;
}

.trend-chart__x {
  display: flex;
  justify-content: space-between;
  padding: 12rpx 8rpx 0;
}

.trend-chart__x-label {
  font-size: 22rpx;
  color: $sqx-text-placeholder;
  flex: 1;
  text-align: center;
}

.trend-empty {
  padding: 48rpx 0;
  text-align: center;
  font-size: 26rpx;
  color: $sqx-text-placeholder;
}

.scroll-bottom-spacer {
  height: calc(40rpx + env(safe-area-inset-bottom));
}

.page-loading {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
  padding: 80rpx 48rpx;
}

.page-loading__text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}
</style>

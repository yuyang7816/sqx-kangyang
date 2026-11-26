<template>
  <view class="page-container">
  <sqx-nav-bar title="物流详情" />

    <!-- 加载中 -->
    <view v-if="loading" class="load-tip">
      <u-loading-icon text="加载中..." color="var(--sqx-brand)" />
    </view>

    <!-- 加载失败 / 缺少订单号 -->
    <view v-else-if="loadFailed" class="load-tip">
      <sqx-empty
        use-uicon
        icon="warning"
        :text="loadErrorText"
        btn-text="返回"
        @action="goBack"
      />
    </view>

    <!-- 无物流记录 -->
    <view v-else-if="!hasLogistics" class="load-tip">
      <sqx-empty
        use-uicon
        icon="car"
        text="暂无物流信息"
        btn-text="返回"
        @action="goBack"
      />
    </view>

    <view v-else class="form-body">
      <!-- block: express-info · 物流公司/单号 -->
      <sqx-card padding="md" :radius="20" class="section-card block-express">
        <view class="express-header">
          <view class="block-title">物流信息</view>
          <view
            v-if="expressNo"
            class="copy-btn"
            @click="copyTrackingNo"
          >
            <text class="copy-btn__text">复制单号</text>
            <u-icon name="file-text" size="28" color="var(--sqx-brand)" />
          </view>
        </view>
        <view class="info-row">
          <text class="info-label">物流公司</text>
          <text class="info-val">{{ expressCompany }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">物流单号</text>
          <text class="info-val info-val--mono">{{ expressNo || '—' }}</text>
        </view>
        <view v-if="data.statusName || data.latestDesc" class="express-status">
          <view class="status-icon-wrap">
            <u-icon name="car" color="var(--sqx-brand)" size="44" />
          </view>
          <view class="status-text">
            <text v-if="data.statusName" class="status-name">{{ data.statusName }}</text>
            <text v-if="data.latestDesc" class="status-desc">{{ data.latestDesc }}</text>
          </view>
        </view>
      </sqx-card>

      <!-- block: timeline · 轨迹时间轴 -->
      <sqx-card padding="md" :radius="20" class="section-card block-timeline">
        <view class="block-title">物流轨迹</view>
        <view v-if="traces.length" class="event-timeline">
          <view
            v-for="(node, i) in traces"
            :key="i"
            class="event-node"
          >
            <view class="event-line-wrap">
              <view :class="['event-dot', i === 0 ? 'event-dot--active' : '']" />
              <view v-if="i < traces.length - 1" class="event-line" />
            </view>
            <view class="event-content">
              <text :class="['event-desc', i === 0 ? 'event-desc--active' : '']">{{ node.desc }}</text>
              <text v-if="node.time" class="event-time">{{ node.time }}</text>
            </view>
          </view>
        </view>
        <sqx-empty
          v-else
          compact
          use-uicon
          icon="list"
          text="暂无物流轨迹，请稍后再查"
        />
      </sqx-card>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiLogistics } from '@/api/index.js'
import { formatDate, showToast, copyText } from '@/utils/index.js'

const loading = ref(true)
const loadFailed = ref(false)
const loadErrorText = ref('物流信息加载失败')
const data = ref(null)

const expressCompany = computed(() => data.value?.company || data.value?.expressCompany || '')
const expressNo = computed(() => data.value?.trackingNo || data.value?.expressNo || '')

const traces = computed(() => {
  const raw = data.value?.timeline || data.value?.traces || []
  return raw.map((node) => ({
    desc: node.desc || node.context || '',
    time: node.time ? formatDate(node.time) : '',
  }))
})

const hasLogistics = computed(() => {
  if (!data.value) return false
  return !!(expressCompany.value || expressNo.value || traces.value.length)
})

onLoad(async ({ orderId }) => {
  if (!orderId) {
    loading.value = false
    loadFailed.value = true
    loadErrorText.value = '缺少订单号'
    return
  }
  try {
    const res = await apiLogistics(orderId)
    if (res.code === 0) {
      data.value = res.data || null
    } else {
      loadFailed.value = true
      loadErrorText.value = res.msg || '物流信息加载失败'
    }
  } catch (e) {
    loadFailed.value = true
    loadErrorText.value = '加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
})

const goBack = () => {
  uni.navigateBack({ fail: () => uni.switchTab({ url: '/pages/my/index' }) })
}

const copyTrackingNo = () => {
  const no = expressNo.value
  if (!no) return showToast('暂无物流单号')
  copyText(no)
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.page-container {
  min-height: 100vh;
  box-sizing: border-box;
  background: $sqx-bg-page;
}

.load-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  padding: $sqx-gap-page;
}

.form-body {
  padding: 16rpx $sqx-gap-page $sqx-gap-page;
  display: flex;
  flex-direction: column;
  gap: $sqx-gap-section;
  box-sizing: border-box;
}

.section-card {
  margin: 0;
  width: 100%;
  box-sizing: border-box;
}

.block-title {
  font-size: 28rpx;
  font-weight: bold;
  color: $sqx-text-primary;
  margin-bottom: 16rpx;
  line-height: 1.4;
}

/* express-info */
.express-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 0;

  .block-title {
    margin-bottom: 0;
  }
}

.copy-btn {
  display: flex;
  align-items: center;
  gap: 6rpx;
  flex-shrink: 0;
  padding: 8rpx 0 8rpx 16rpx;

  &__text {
    font-size: 26rpx;
    color: $sqx-brand;
  }
}

.info-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  padding: 16rpx 0;
  border-bottom: 1rpx solid $sqx-border;
  gap: 24rpx;

  &:last-of-type {
    border-bottom: none;
  }
}

.info-label {
  font-size: 28rpx;
  color: $sqx-text-secondary;
  flex-shrink: 0;
}

.info-val {
  font-size: 26rpx;
  color: $sqx-text-body;
  text-align: right;
  word-break: break-word;
  flex: 1;
  min-width: 0;

  &--mono {
    font-family: monospace;
    letter-spacing: 1rpx;
  }
}

.express-status {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  margin-top: 16rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid $sqx-border;
}

.status-icon-wrap {
  flex-shrink: 0;
  width: 64rpx;
  height: 64rpx;
  border-radius: $sqx-radius-round;
  background: $sqx-brand-light;
  display: flex;
  align-items: center;
  justify-content: center;
}

.status-text {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.status-name {
  font-size: 26rpx;
  font-weight: bold;
  color: $sqx-text-body;
  line-height: 1.4;
}

.status-desc {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.5;
}

/* timeline */
.event-timeline {
  padding-top: 4rpx;
}

.event-node {
  display: flex;
  gap: 20rpx;
}

.event-line-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex-shrink: 0;
}

.event-dot {
  width: 20rpx;
  height: 20rpx;
  border-radius: 10rpx;
  margin-top: 8rpx;
  background: $sqx-divider;

  &--active {
    background: $sqx-brand;
  }
}

.event-line {
  width: 2rpx;
  flex: 1;
  background: $sqx-border;
  margin: 8rpx 0;
  min-height: 40rpx;
}

.event-node:last-child .event-content {
  padding-bottom: 0;
}

.event-content {
  flex: 1;
  min-width: 0;
  padding-bottom: 32rpx;
}

.event-desc {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.5;
  display: block;

  &--active {
    color: $sqx-text-body;
    font-weight: 600;
  }
}

.event-time {
  font-size: 26rpx;
  color: $sqx-text-placeholder;
  margin-top: 8rpx;
  display: block;
}
</style>

<template>
  <view class="page-container">
    <sqx-nav-bar title="血压明细" />

    <view class="date-nav">
      <view class="date-arrow" @click="prevWeek">
        <u-icon name="arrow-left" color="#333" size="32" />
      </view>
      <text class="date-range">{{ dateRangeText }}</text>
      <view class="date-arrow" @click="nextWeek">
        <u-icon name="arrow-right" color="#333" size="32" />
      </view>
    </view>

    <scroll-view scroll-y class="scroll-body">
      <!-- 周柱状图 · 对齐原型 16_血压明细 -->
      <view class="card chart-card">
        <view v-if="weekData.length > 0" class="bar-chart">
          <view class="bar-area">
            <view v-for="(item, i) in weekData" :key="i" class="bar-group">
              <view
                class="bar"
                :class="isHigh(item) ? 'bar-orange' : 'bar-green'"
                :style="{ height: getBarHeight(item) + 'rpx' }"
              />
              <text class="bar-label">{{ item.dayLabel }}</text>
            </view>
          </view>
        </view>
        <view v-else class="empty-box">
          <text>本周暂无数据</text>
        </view>
      </view>

      <text class="section-title">记录明细</text>

      <view class="card detail-card">
        <view class="detail-header">
          <text class="detail-col detail-col--time">时间</text>
          <text class="detail-col detail-col--val">数值 (mmHg)</text>
          <text class="detail-col detail-col--status">状态</text>
        </view>
        <view
          v-for="(item, i) in detailList"
          :key="item.id || i"
          class="detail-row"
        >
          <text class="detail-col detail-col--time detail-time">{{ formatDetailTime(item.recordTime) }}</text>
          <text class="detail-col detail-col--val detail-val">{{ formatValue(item) }}</text>
          <view class="detail-col detail-col--status">
            <view :class="['status-tag', 'status-' + getStatus(item)]">
              {{ formatStatus(item) }}
            </view>
          </view>
        </view>
        <view v-if="detailList.length === 0" class="empty-box">
          <text>暂无记录</text>
        </view>
      </view>

      <view style="height: 40rpx;" />
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiHealthDetail } from '@/api/index.js'
import { showToast, formatDate, checkLogin } from '@/utils/index.js'
import { normalizeTrendList, normalizeHealthRecords, resolveMetricStatus, metricStatusLabel, isLikelyHighRecord, formatHealthRecordTime } from '@/utils/health.js'

const type = ref('blood_pressure')
const weekOffset = ref(0)
const weekData = ref([])
const detailList = ref([])

const dayLabels = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']

const getWeekRange = () => {
  const now = new Date()
  const day = now.getDay() || 7
  const monday = new Date(now)
  monday.setDate(now.getDate() - day + 1 + weekOffset.value * 7)
  const sunday = new Date(monday)
  sunday.setDate(monday.getDate() + 6)
  return { start: monday, end: sunday }
}

const dateRangeText = computed(() => {
  const { start, end } = getWeekRange()
  const y = start.getFullYear()
  return `${y}年${start.getMonth() + 1}月${start.getDate()}日 - ${end.getMonth() + 1}月${end.getDate()}日`
})

const getBarHeight = (item) => {
  const val = item.systolic ?? item.value
  if (!val) return 8
  return Math.max(8, Math.round((Number(val) / 200) * 200))
}

const isHigh = (item) => isLikelyHighRecord(type.value, item)

const getStatus = (item) => resolveMetricStatus(type.value, item)
const formatStatus = (item) => metricStatusLabel(type.value, getStatus(item))

const formatValue = (item) => {
  if (type.value === 'blood_pressure') return `${item.systolic} / ${item.diastolic}`
  return String(item.value ?? '--')
}

const formatDetailTime = (t) => formatHealthRecordTime(t, { mode: 'full' })

const loadData = async () => {
  try {
    const { start, end } = getWeekRange()
    const res = await apiHealthDetail(
      type.value,
      formatDate(start, 'YYYY-MM-DD'),
      formatDate(end, 'YYYY-MM-DD'),
    )
    if (res.code === 0) {
      detailList.value = normalizeHealthRecords(res.data?.records || [])
      const raw = normalizeTrendList(res.data?.trend || [], type.value)
      weekData.value = Array.from({ length: 7 }, (_, i) => {
        const d = new Date(start)
        d.setDate(start.getDate() + i)
        const key = formatDate(d, 'YYYY-MM-DD')
        const found = raw.find((r) => r.date === key) || {}
        return {
          ...found,
          systolic: found.systolic ?? found.value,
          dayLabel: dayLabels[i],
          date: key,
        }
      })
    } else {
      detailList.value = []
      weekData.value = []
      showToast(res.msg || '加载失败')
    }
  } catch (e) {
    detailList.value = []
    weekData.value = []
    showToast('网络异常，请重试')
  }
}

const prevWeek = () => {
  weekOffset.value--
  loadData()
}
const nextWeek = () => {
  if (weekOffset.value >= 0) return showToast('已是本周')
  weekOffset.value++
  loadData()
}

onLoad((opts) => {
  if (opts?.type) type.value = opts.type
})

onMounted(() => {
  if (!checkLogin()) return
  loadData()
})
</script>

<style lang="scss" scoped>
.page-container {
  background: #F5F7F9;
  box-sizing: border-box;
}

.date-nav {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 32rpx;
  background: #fff;
  padding: 24rpx 32rpx;
}

.date-arrow {
  width: 56rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.date-range {
  font-size: 28rpx;
  font-weight: 600;
  color: #222;
}

.scroll-body {
  height: calc(100vh - 176rpx);
  box-sizing: border-box;
}

.card {
  background: #fff;
  border-radius: 20rpx;
  margin: 20rpx 24rpx;
  padding: 24rpx;
  box-shadow: 0 2rpx 16rpx rgba(0, 0, 0, 0.04);
}

.bar-chart {
  height: 280rpx;
}

.bar-area {
  height: 100%;
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  padding-bottom: 36rpx;
}

.bar-group {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
}

.bar {
  width: 36rpx;
  border-radius: 12rpx 12rpx 0 0;
  min-height: 8rpx;
  transition: height 0.3s;
}

.bar-green {
  background: #1DB954;
}

.bar-orange {
  background: #FF6B00;
}

.bar-label {
  font-size: 22rpx;
  color: #999;
  margin-top: 12rpx;
}

.section-title {
  display: block;
  font-size: 30rpx;
  font-weight: 700;
  color: #222;
  padding: 8rpx 24rpx 16rpx;
}

.empty-box {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48rpx;
  color: #ccc;
  font-size: 26rpx;
}

.detail-card {
  padding: 0;
  overflow: hidden;
}

.detail-header {
  display: flex;
  background: #F5F7F9;
  padding: 20rpx 24rpx;
  font-size: 24rpx;
  color: #999;
}

.detail-row {
  display: flex;
  align-items: center;
  padding: 24rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.detail-row:last-child {
  border-bottom: none;
}

.detail-col {
  font-size: 26rpx;
  color: #333;
  min-width: 0;
}

.detail-col--time {
  flex: 1.1;
}

.detail-col--val {
  flex: 1;
  text-align: center;
}

.detail-col--status {
  flex: 0.8;
  text-align: right;
}

.detail-time {
  color: #666;
  font-size: 26rpx;
}

.detail-val {
  font-weight: 700;
  color: #222;
  font-size: 28rpx;
}

.status-tag {
  display: inline-block;
  font-size: 22rpx;
  padding: 6rpx 16rpx;
  border-radius: 8rpx;
  font-weight: 500;
}

.status-normal {
  background: #E8F9EF;
  color: #1DB954;
}

.status-high {
  background: #FFF3E8;
  color: #FF6B00;
}

.status-low {
  background: #EEF2FF;
  color: #6366F1;
}
</style>

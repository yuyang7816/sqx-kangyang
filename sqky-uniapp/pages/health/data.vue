<template>
  <view class="health-data-page">
    <sqx-nav-bar title="健康趋势" />

    <!-- 指标 + 周期：一体控制条 -->
    <view class="control-shell">
      <view class="metric-tabs">
        <view
          v-for="(m, i) in metricTabs"
          :key="m.key"
          :class="['metric-tab', activeMetric === i && 'metric-tab--on']"
          @click="onMetricTabChange(i)"
        >
          <text class="metric-tab__label">{{ m.label }}</text>
          <view v-if="activeMetric === i" class="metric-tab__line" />
        </view>
      </view>

      <view class="time-segment">
        <view
          v-for="(r, i) in rangeOptions"
          :key="r.key"
          :class="['seg-item', activeRange === i && 'seg-item--on']"
          @click="switchRange(i)"
        >{{ r.label }}</view>
      </view>
    </view>

    <scroll-view
      scroll-y
      class="health-data-scroll"
      refresher-enabled
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <!-- 最新读数 / 冷启动引导 -->
      <view class="insight-card" :class="latestReading ? 'insight-card--data' : 'insight-card--empty'">
        <view v-if="latestReading" class="insight-data">
          <view class="insight-data__top">
            <text class="insight-data__eyebrow">{{ rangeHint }} · 最新记录</text>
            <view class="insight-data__actions">
              <view :class="['insight-badge', 'insight-badge--' + latestReading.status]">
                {{ formatStatusLabel(latestReading.status) }}
              </view>
              <view v-if="!viewUserId" class="insight-add" @click="openAdd">添加</view>
            </view>
          </view>
          <view class="insight-data__main">
            <text class="insight-data__value">{{ latestReading.value }}</text>
            <text class="insight-data__unit">{{ latestReading.unit }}</text>
          </view>
          <text class="insight-data__time">{{ latestReading.time }}</text>
        </view>
        <view v-else-if="ready" class="insight-empty">
          <text class="insight-empty__tag">{{ currentMetricMeta.label }}</text>
          <text class="insight-empty__title">开始记录{{ currentMetricMeta.label }}</text>
          <text class="insight-empty__desc">{{ currentMetricMeta.hint }}</text>
          <view v-if="!viewUserId" class="insight-empty__cta" @click="openAdd">
            录入数据
          </view>
        </view>
        <view v-else class="insight-loading">
          <u-loading-icon size="40" color="var(--sqx-brand)" />
        </view>
      </view>

      <!-- 趋势图 -->
      <view class="panel panel--chart">
        <view class="panel__head">
          <view class="panel__title-wrap">
            <text class="panel__title">{{ chartTitle }}</text>
            <text v-if="currentUnit" class="panel__meta">单位 {{ currentUnit }}</text>
          </view>
          <view v-if="activeMetric === 0 && chartData.length" class="legend">
            <view class="legend__item">
              <view class="legend__dot legend__dot--brand" />
              <text>收缩压</text>
            </view>
            <view class="legend__item">
              <view class="legend__dot legend__dot--orange" />
              <text>舒张压</text>
            </view>
          </view>
        </view>

        <view v-if="chartData.length > 0" class="chart-area">
          <view class="y-axis">
            <text v-for="y in yAxisLabels" :key="y" class="y-label">{{ y }}</text>
          </view>
          <scroll-view scroll-x class="chart-scroll" :show-scrollbar="false">
            <view class="chart-inner" :style="{ width: chartInnerWidth }">
              <view class="svg-wrap">
                <svg
                  class="chart-svg"
                  :viewBox="`0 0 ${chartSvgWidth} ${CHART_H}`"
                  preserveAspectRatio="none"
                >
                  <defs>
                    <linearGradient id="areaBrand" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="0%" stop-color="#1DB954" stop-opacity="0.22" />
                      <stop offset="100%" stop-color="#1DB954" stop-opacity="0" />
                    </linearGradient>
                  </defs>
                  <polygon
                    v-if="activeMetric !== 0 && valueAreaPoints"
                    :points="valueAreaPoints"
                    fill="url(#areaBrand)"
                  />
                  <polyline
                    v-if="activeMetric === 0 && systolicLinePoints"
                    :points="systolicLinePoints"
                    fill="none"
                    stroke="#1DB954"
                    stroke-width="2.5"
                    stroke-linecap="round"
                    stroke-linejoin="round"
                  />
                  <polyline
                    v-if="activeMetric === 0 && diastolicLinePoints"
                    :points="diastolicLinePoints"
                    fill="none"
                    stroke="#FF6B00"
                    stroke-width="2.5"
                    stroke-linecap="round"
                    stroke-linejoin="round"
                  />
                  <polyline
                    v-if="activeMetric !== 0 && valueLinePoints"
                    :points="valueLinePoints"
                    fill="none"
                    stroke="#1DB954"
                    stroke-width="2.5"
                    stroke-linecap="round"
                    stroke-linejoin="round"
                  />
                </svg>
                <view
                  v-for="(point, i) in chartData"
                  :key="'s' + i"
                  class="chart-dot-wrap"
                  :style="{ left: dotLeft(i), bottom: dotBottom(point.systolic ?? point.value) }"
                >
                  <view class="chart-dot chart-dot--brand" />
                </view>
                <view
                  v-if="activeMetric === 0"
                  v-for="(point, i) in chartData"
                  :key="'d' + i"
                  class="chart-dot-wrap"
                  :style="{ left: dotLeft(i), bottom: dotBottom(point.diastolic) }"
                >
                  <view class="chart-dot chart-dot--orange" />
                </view>
              </view>
              <view class="x-axis">
                <text
                  v-for="(point, i) in chartData"
                  :key="i"
                  class="x-label"
                >{{ point.label }}</text>
              </view>
            </view>
          </scroll-view>
        </view>

        <view v-else-if="ready" class="chart-empty">
          <view class="chart-empty__grid" />
          <view class="chart-empty__body">
            <text class="chart-empty__title">暂无趋势曲线</text>
            <text class="chart-empty__desc">录入后将按{{ rangeOptions[activeRange].label }}展示变化</text>
          </view>
        </view>
      </view>

      <!-- 平均值 -->
      <view v-if="avgCards.length" class="avg-row">
        <view
          v-for="(card, idx) in avgCards"
          :key="idx"
          class="avg-card"
        >
          <text class="avg-card__label">{{ card.label }}</text>
          <view class="avg-card__value-row">
            <text class="avg-card__value">{{ card.value }}</text>
            <text
              :class="['avg-card__status', card.status === 'high' && 'avg-card__status--high', card.status === 'low' && 'avg-card__status--low']"
            >{{ formatStatusLabel(card.status) }}</text>
          </view>
        </view>
      </view>

      <!-- 历史记录 -->
      <view class="section-head">
        <text class="section-head__title">历史记录</text>
        <view class="section-head__link" @click="goDetail">
          <text>查看明细</text>
          <u-icon name="arrow-right" color="var(--sqx-brand)" size="24" />
        </view>
      </view>

      <view class="panel panel--list">
        <view v-if="recordList.length === 0 && ready" class="list-empty">
          <text class="list-empty__text">还没有历史记录</text>
          <text v-if="!viewUserId" class="list-empty__hint" @click="openAdd">去录入第一条</text>
        </view>
        <view
          v-for="(item, idx) in recordList"
          :key="item.id"
          :class="['history-row', idx < recordList.length - 1 && 'history-row--border']"
          @click="goDetail"
        >
          <view :class="['history-row__rail', 'history-row__rail--' + resolveRecordStatus(item)]" />
          <view class="history-row__time">
            <text class="history-row__text">{{ formatHistoryDisplay(item.recordTime) }}</text>
          </view>
          <text class="history-row__value">{{ formatRecordValue(item) }}</text>
          <view :class="['history-row__status', 'history-row__status--' + resolveRecordStatus(item)]">
            {{ formatStatusLabel(resolveRecordStatus(item)) }}
          </view>
        </view>
      </view>

      <view class="bottom-spacer" />
    </scroll-view>

    <!-- 手动录入 -->
    <u-popup v-model:show="showAddPopup" mode="bottom" :round="24" :safeAreaInsetBottom="true">
      <view class="sheet">
        <view class="sheet__handle" />
        <view class="sheet__header">
          <text class="sheet__title">录入健康数据</text>
          <view class="sheet__close" @click="showAddPopup = false">
            <u-icon name="close" color="var(--sqx-text-secondary)" size="36" />
          </view>
        </view>

        <text class="sheet__label">指标类型</text>
        <view class="type-grid">
          <view
            v-for="m in metricTabs"
            :key="m.key"
            :class="['type-chip', addForm.type === m.key && 'type-chip--on']"
            @click="addForm.type = m.key"
          >
            <text>{{ m.label }}</text>
          </view>
        </view>

        <view v-if="addForm.type === 'blood_pressure'" class="field-row">
          <view class="field">
            <text class="sheet__label">收缩压</text>
            <view class="field__input">
              <u-input
                v-model="addForm.systolic"
                placeholder="如 120"
                type="digit"
                border="none"
                :customStyle="fieldInputStyle"
              />
              <text class="field__unit">mmHg</text>
            </view>
          </view>
          <view class="field">
            <text class="sheet__label">舒张压</text>
            <view class="field__input">
              <u-input
                v-model="addForm.diastolic"
                placeholder="如 80"
                type="digit"
                border="none"
                :customStyle="fieldInputStyle"
              />
              <text class="field__unit">mmHg</text>
            </view>
          </view>
        </view>
        <view v-else class="field">
          <text class="sheet__label">数值</text>
          <view class="field__input">
            <u-input
              v-model="addForm.value"
              :placeholder="getPlaceholder()"
              type="digit"
              border="none"
              :customStyle="fieldInputStyle"
            />
            <text class="field__unit">{{ unitByType(addForm.type) }}</text>
          </view>
        </view>

        <text class="sheet__label">记录时间</text>
        <u-datetime-picker
          v-model:show="showTimePicker"
          v-model="recordTimeTs"
          mode="datetime"
          :close-on-click-overlay="true"
          @confirm="onTimeConfirm"
          @cancel="onTimeCancel"
          @close="onTimeClose"
        />
        <view class="time-btn" @click="openTimePicker">
          <text>{{ addForm.recordTime || '点击选择时间' }}</text>
          <u-icon name="arrow-right" color="#ccc" size="24" />
        </view>

        <view class="sheet__footer">
          <view
            :class="['sheet__submit', submitting && 'sheet__submit--disabled']"
            @click="submitRecord"
          >{{ submitting ? '提交中...' : '提交记录' }}</view>
        </view>
      </view>
    </u-popup>
  </view>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { onLoad, onShow, onPullDownRefresh } from '@dcloudio/uni-app'
import { apiHealthData, apiAddHealthRecord } from '@/api/index.js'
import { checkLogin, showToast, formatDate } from '@/utils/index.js'
import {
  normalizeTrendList,
  normalizeHealthRecords,
  normalizeHealthRecord,
  METRIC_Y_AXIS,
  METRIC_RANGE,
  isLikelyHighRecord,
  isLikelyLowRecord,
  resolveMetricStatus,
  metricStatusLabel,
  applyMetricThresholds,
  formatHealthRecordTime,
} from '@/utils/health.js'
import { SHELL_TOKENS } from '@/styles/shell-tokens.js'

const CHART_H = 260
const DOT_STEP = 80
const DOT_OFFSET = 24

const fieldInputStyle = {
  background: 'transparent',
  padding: '0',
  height: '72rpx',
  fontSize: '30rpx',
  color: SHELL_TOKENS.textBody,
  flex: 1,
}

const metricTabs = [
  { key: 'blood_pressure', label: '血压', hint: '坚持记录，及时发现血压波动' },
  { key: 'blood_sugar', label: '血糖', hint: '餐前餐后对比，掌握血糖节奏' },
  { key: 'heart_rate', label: '心率', hint: '静息与运动心率一目了然' },
  { key: 'sleep', label: '睡眠', hint: '记录时长，改善作息质量' },
]

const chartTitleMap = {
  blood_pressure: '血压变化趋势',
  blood_sugar: '血糖变化趋势',
  heart_rate: '心率变化趋势',
  sleep: '睡眠变化趋势',
}

const rangeOptions = [
  { key: 'day', label: '日' },
  { key: 'week', label: '周' },
  { key: 'month', label: '月' },
]

const activeMetric = ref(0)
const activeRange = ref(0)
const chartData = ref([])
const recordList = ref([])
const showAddPopup = ref(false)
const showTimePicker = ref(false)
const recordTimeTs = ref(Date.now())
const viewUserId = ref('')
const ready = ref(false)
const refreshing = ref(false)
const submitting = ref(false)
const yAxisLabels = ref(METRIC_Y_AXIS.blood_pressure)
let loadSeq = 0

const addForm = reactive({
  type: 'blood_pressure',
  systolic: '',
  diastolic: '',
  value: '',
  recordTime: '',
})

const currentMetricKey = computed(() => metricTabs[activeMetric.value].key)
const currentMetricMeta = computed(() => metricTabs[activeMetric.value])
const chartTitle = computed(() => chartTitleMap[currentMetricKey.value] || '健康趋势')

const unitMap = { blood_pressure: 'mmHg', blood_sugar: 'mmol/L', heart_rate: 'bpm', sleep: '小时' }
const currentUnit = computed(() => unitMap[currentMetricKey.value] || '')
const unitByType = (type) => unitMap[type] || ''

const rangeHint = computed(() => {
  const map = { day: '今日', week: '本周', month: '本月' }
  return map[rangeOptions[activeRange.value].key] || ''
})

const chartSvgWidth = computed(() => Math.max(chartData.value.length * DOT_STEP + 40, 320))
const chartInnerWidth = computed(() => `${chartSvgWidth.value}rpx`)

const evaluateBpStatus = (systolic, diastolic) =>
  resolveMetricStatus('blood_pressure', { systolic, diastolic })

const resolveRecordStatus = (item) => resolveMetricStatus(currentMetricKey.value, item)

const formatStatusLabel = (status) => metricStatusLabel(currentMetricKey.value, status)

/** 最新记录时间 */
const formatInsightTime = (t) => formatHealthRecordTime(t, { mode: 'full' })

/**
 * 历史列表时间：
 * - 日：仅 HH:mm
 * - 周/月：走完整规则（今天/昨天/前天/本年内 MM-DD/跨年带年份）
 */
const formatHistoryDisplay = (t) => {
  const range = rangeOptions[activeRange.value].key
  return formatHealthRecordTime(t, { mode: range === 'day' ? 'listDay' : 'full' })
}

const latestReading = computed(() => {
  const first = recordList.value[0]
  if (!first) return null
  const type = currentMetricKey.value
  const status = resolveRecordStatus(first)
  if (type === 'blood_pressure') {
    return {
      value: `${first.systolic}/${first.diastolic}`,
      unit: 'mmHg',
      time: formatInsightTime(first.recordTime),
      status,
    }
  }
  return {
    value: String(first.value ?? '--'),
    unit: unitMap[type] || '',
    time: formatInsightTime(first.recordTime),
    status,
  }
})

const getY = (val) => {
  if (val == null || val === '') return 20
  const type = currentMetricKey.value
  const { min, max } = METRIC_RANGE[type] || METRIC_RANGE.blood_pressure
  const num = Number(val)
  return Math.round(((num - min) / (max - min)) * 220 + 20)
}

const dotLeft = (i) => `${i * DOT_STEP + DOT_OFFSET}rpx`
const dotBottom = (val) => `${getY(val)}rpx`

const buildLinePoints = (getter) => {
  if (!chartData.value.length) return ''
  return chartData.value
    .map((p, i) => {
      const val = getter(p)
      if (val == null || val === '') return null
      const x = i * DOT_STEP + DOT_OFFSET + 8
      const y = CHART_H - getY(val)
      return `${x},${y}`
    })
    .filter(Boolean)
    .join(' ')
}

const buildAreaPoints = (getter) => {
  const line = buildLinePoints(getter)
  if (!line) return ''
  const pts = line.split(' ')
  const firstX = pts[0].split(',')[0]
  const lastX = pts[pts.length - 1].split(',')[0]
  return `${firstX},${CHART_H} ${line} ${lastX},${CHART_H}`
}

const systolicLinePoints = computed(() => buildLinePoints((p) => p.systolic ?? p.value))
const diastolicLinePoints = computed(() => buildLinePoints((p) => p.diastolic))
const valueLinePoints = computed(() => buildLinePoints((p) => p.value))
const valueAreaPoints = computed(() => buildAreaPoints((p) => p.value))

const avgCards = computed(() => {
  if (!chartData.value.length) return []
  const type = currentMetricKey.value
  if (type === 'blood_pressure') {
    const sys = chartData.value.map((p) => Number(p.systolic ?? p.value)).filter((n) => !Number.isNaN(n))
    const dia = chartData.value.map((p) => Number(p.diastolic)).filter((n) => !Number.isNaN(n))
    if (!sys.length) return []
    const avgSys = Math.round(sys.reduce((a, b) => a + b, 0) / sys.length)
    const avgDia = dia.length ? Math.round(dia.reduce((a, b) => a + b, 0) / dia.length) : null
    const cards = [{ label: '平均收缩压', value: avgSys, status: evaluateBpStatus(avgSys, null) }]
    if (avgDia != null) {
      cards.push({ label: '平均舒张压', value: avgDia, status: evaluateBpStatus(null, avgDia) })
    }
    return cards
  }
  const vals = chartData.value.map((p) => Number(p.value)).filter((n) => !Number.isNaN(n))
  if (!vals.length) return []
  const avg = Math.round((vals.reduce((a, b) => a + b, 0) / vals.length) * 10) / 10
  const labelMap = { blood_sugar: '平均血糖', heart_rate: '平均心率', sleep: '平均睡眠' }
  return [{
    label: labelMap[type] || '平均值',
    value: avg,
    status: resolveMetricStatus(type, { value: avg }),
  }]
})

const formatRecordValue = (item) => {
  const m = metricTabs[activeMetric.value]
  if (m.key === 'blood_pressure') return `${item.systolic} / ${item.diastolic} mmHg`
  return `${item.value} ${unitMap[m.key] || ''}`
}

const getPlaceholder = () => {
  const p = { blood_sugar: '如 5.6', heart_rate: '如 72', sleep: '如 7.5' }
  return p[addForm.type] || '请输入数值'
}

const openAdd = () => {
  addForm.type = currentMetricKey.value
  showAddPopup.value = true
}

const loadData = async () => {
  const seq = ++loadSeq
  const type = currentMetricKey.value
  const range = rangeOptions[activeRange.value].key
  try {
    const res = await apiHealthData(type, range, viewUserId.value || undefined)
    if (seq !== loadSeq) return
    if (res.code === 0) {
      if (res.data?.thresholds) applyMetricThresholds(res.data.thresholds)
      chartData.value = normalizeTrendList(res.data?.trend, type)
      recordList.value = normalizeHealthRecords(res.data?.records).slice(0, 5)
      yAxisLabels.value = METRIC_Y_AXIS[type] || METRIC_Y_AXIS.blood_pressure
    } else {
      chartData.value = []
      recordList.value = []
      showToast(res.msg || '加载失败')
    }
  } catch (e) {
    if (seq !== loadSeq) return
    chartData.value = []
    recordList.value = []
    showToast('网络异常，请重试')
  } finally {
    if (seq === loadSeq) ready.value = true
  }
}

/** 录入成功后先本地插入，再强制拉服务端，保证四类指标都能即时刷新 */
const applyCreatedRecord = (created, type) => {
  if (!created) return
  const row = normalizeHealthRecord({
    ...created,
    status: created.status || resolveMetricStatus(type, created),
  })
  const rest = (recordList.value || []).filter((r) => r.id !== row.id)
  recordList.value = [row, ...rest].slice(0, 5)
  // 趋势点：当日录入补一个点，避免图仍为空
  const label = formatTrendLabelFromTime(row.recordTime)
  const point = type === 'blood_pressure'
    ? { label, systolic: row.systolic, diastolic: row.diastolic, value: row.systolic }
    : { label, value: row.value }
  if (!chartData.value?.length) {
    chartData.value = [point]
  } else {
    chartData.value = [...chartData.value, point]
  }
}

const formatTrendLabelFromTime = (t) => {
  if (!t) return ''
  const s = String(t)
  const m = s.match(/(\d{4})-(\d{2})-(\d{2})/)
  if (m) return `${m[2]}/${m[3]}`
  return s.slice(5, 10).replace('-', '/')
}

const onMetricTabChange = (e) => {
  const idx = typeof e === 'object' ? e.index : e
  if (idx === activeMetric.value) return
  activeMetric.value = idx
  addForm.type = metricTabs[idx].key
  loadData()
}

const switchRange = (i) => {
  if (i === activeRange.value) return
  activeRange.value = i
  loadData()
}

const onRefresh = async () => {
  refreshing.value = true
  await loadData()
  refreshing.value = false
}

const onTimeConfirm = (e) => {
  recordTimeTs.value = e.value
  addForm.recordTime = formatDate(e.value, 'YYYY-MM-DD HH:mm:ss')
  showTimePicker.value = false
}
const onTimeCancel = () => { showTimePicker.value = false }
const onTimeClose = () => { showTimePicker.value = false }

const parseRecordTimeTs = (str) => {
  if (!str) return Date.now()
  const t = new Date(String(str).replace(/-/g, '/')).getTime()
  return Number.isNaN(t) ? Date.now() : t
}

const openTimePicker = () => {
  recordTimeTs.value = parseRecordTimeTs(addForm.recordTime)
  showTimePicker.value = true
}

const resetAddForm = () => {
  Object.assign(addForm, { systolic: '', diastolic: '', value: '', recordTime: '' })
  recordTimeTs.value = Date.now()
}

const submitRecord = async () => {
  if (submitting.value) return
  const type = addForm.type
  if (type === 'blood_pressure') {
    if (!addForm.systolic || !addForm.diastolic) return showToast('请输入血压数值')
  } else if (!addForm.value) {
    return showToast('请输入数值')
  }
  submitting.value = true
  try {
    const payload = {
      type,
      recordTime: addForm.recordTime
        ? (String(addForm.recordTime).length === 16 ? `${addForm.recordTime}:00` : addForm.recordTime)
        : formatDate(new Date(), 'YYYY-MM-DD HH:mm:ss'),
    }
    if (type === 'blood_pressure') {
      payload.systolic = Number(addForm.systolic)
      payload.diastolic = Number(addForm.diastolic)
    } else {
      payload.value = Number(addForm.value)
    }
    const res = await apiAddHealthRecord(payload)
    if (res.code === 0) {
      showToast('录入成功', 'success')
      showAddPopup.value = false
      showTimePicker.value = false
      resetAddForm()
      const idx = metricTabs.findIndex((m) => m.key === type)
      if (idx > -1) activeMetric.value = idx
      // 先用接口返回的记录立刻刷新 UI，再拉全量纠正趋势/均值
      applyCreatedRecord(res.data, type)
      await new Promise((r) => setTimeout(r, 120))
      await loadData()
      if (isLikelyHighRecord(type, payload) || isLikelyLowRecord(type, payload)) {
        const tip = type === 'sleep' && isLikelyLowRecord(type, payload)
          ? '本次睡眠时长不足，预警消息已推送至消息中心，请及时查看。'
          : '本次录入数值异常，预警消息已推送至消息中心，请及时查看。'
        setTimeout(() => {
          uni.showModal({
            title: '健康预警',
            content: tip,
            confirmText: '去消息中心',
            cancelText: '知道了',
            success: (r) => {
              if (r.confirm) uni.navigateTo({ url: '/pages/message/index' })
            },
          })
        }, 400)
      }
    } else {
      showToast(res.msg || '录入失败')
    }
  } catch (e) {
    showToast('网络异常，请重试')
  } finally {
    submitting.value = false
  }
}

const goDetail = () => {
  uni.navigateTo({ url: `/pages/health/detail?type=${currentMetricKey.value}` })
}

onLoad((opts) => {
  if (opts?.userId) viewUserId.value = opts.userId
  if (opts?.tab) {
    const idx = metricTabs.findIndex((m) => m.key === opts.tab)
    if (idx > -1) activeMetric.value = idx
  }
})

onShow(() => {
  if (!checkLogin()) return
  loadData()
})

onPullDownRefresh(async () => {
  await loadData()
  uni.stopPullDownRefresh()
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.health-data-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;
}

/* —— 控制条 —— */
.control-shell {
  background: #fff;
  padding: 0 $sqx-gap-page 20rpx;
  border-bottom: 1rpx solid $sqx-border;
}

.metric-tabs {
  display: flex;
  align-items: stretch;
}

.metric-tab {
  flex: 1;
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 24rpx 0 20rpx;
}

.metric-tab__label {
  font-size: 28rpx;
  font-weight: 500;
  color: $sqx-text-secondary;
  line-height: 1.2;
  transition: color 0.2s;
}

.metric-tab--on .metric-tab__label {
  color: $sqx-brand;
  font-weight: 700;
}

.metric-tab__line {
  position: absolute;
  left: 50%;
  bottom: 0;
  transform: translateX(-50%);
  width: 40rpx;
  height: 6rpx;
  border-radius: 6rpx;
  background: $sqx-brand;
}

.time-segment {
  display: flex;
  background: #F0F2F5;
  border-radius: $sqx-radius-pill;
  padding: 4rpx;
  margin-top: 4rpx;
}

.seg-item {
  flex: 1;
  text-align: center;
  padding: 12rpx 0;
  font-size: 26rpx;
  font-weight: 500;
  color: $sqx-text-secondary;
  border-radius: $sqx-radius-pill;
  line-height: 1.4;
  transition: background 0.2s, color 0.2s, box-shadow 0.2s;

  &--on {
    background: #fff;
    color: $sqx-brand;
    font-weight: 700;
    box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.06);
  }
}

.health-data-scroll {
  height: calc(100vh - 240rpx);
  box-sizing: border-box;
}

/* —— 洞察卡 —— */
.insight-card {
  margin: 20rpx $sqx-gap-page 0;
  border-radius: 28rpx;
  overflow: hidden;
  box-sizing: border-box;
}

.insight-card--data {
  background: $sqx-brand-gradient;
  padding: 32rpx;
  box-shadow: 0 12rpx 36rpx rgba(29, 185, 84, 0.28);
}

.insight-card--empty {
  background: $sqx-bg-card;
  padding: 28rpx 28rpx 32rpx;
  box-shadow: $sqx-shadow-card;
}

.insight-data__top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
  gap: 16rpx;
}

.insight-data__actions {
  display: flex;
  align-items: center;
  gap: 12rpx;
  flex-shrink: 0;
}

.insight-add {
  font-size: 24rpx;
  font-weight: 600;
  color: #fff;
  padding: 8rpx 18rpx;
  border-radius: $sqx-radius-pill;
  background: rgba(255, 255, 255, 0.22);
  line-height: 1.2;
  border: 1rpx solid rgba(255, 255, 255, 0.35);

  &:active {
    opacity: 0.85;
  }
}

.insight-data__eyebrow {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.82);
  font-weight: 500;
}

.insight-badge {
  font-size: 22rpx;
  font-weight: 600;
  padding: 6rpx 16rpx;
  border-radius: $sqx-radius-pill;
  background: rgba(255, 255, 255, 0.22);
  color: #fff;

  &--high {
    background: rgba(255, 107, 0, 0.95);
  }

  &--low {
    background: rgba(124, 58, 237, 0.9);
  }
}

.insight-data__main {
  display: flex;
  align-items: baseline;
  gap: 12rpx;
}

.insight-data__value {
  font-size: 64rpx;
  font-weight: 800;
  color: #fff;
  line-height: 1.1;
  letter-spacing: -1rpx;
}

.insight-data__unit {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.85);
  font-weight: 500;
}

.insight-data__time {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.75);
}

.insight-empty {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  text-align: left;
  padding: 4rpx 0;
}

.insight-empty__tag {
  display: inline-flex;
  align-items: center;
  padding: 4rpx 14rpx;
  margin-bottom: 16rpx;
  border-radius: $sqx-radius-pill;
  background: $sqx-brand-light;
  color: $sqx-brand;
  font-size: 22rpx;
  font-weight: 600;
  line-height: 1.4;
}

.insight-empty__title {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  margin-bottom: 8rpx;
  line-height: 1.3;
}

.insight-empty__desc {
  display: block;
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.5;
  margin-bottom: 24rpx;
}

.insight-empty__cta {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 168rpx;
  height: 64rpx;
  padding: 0 28rpx;
  border-radius: $sqx-radius-pill;
  background: $sqx-brand;
  color: #fff;
  font-size: 26rpx;
  font-weight: 600;
  line-height: 1;
  box-sizing: border-box;

  &:active {
    opacity: 0.88;
  }
}

.insight-loading {
  display: flex;
  justify-content: center;
  padding: 48rpx 0;
}

/* —— 面板 —— */
.panel {
  margin: 20rpx $sqx-gap-page 0;
  background: $sqx-bg-card;
  border-radius: 24rpx;
  box-shadow: $sqx-shadow-card;
  box-sizing: border-box;
}

.panel--chart {
  padding: 28rpx 24rpx 24rpx;
}

.panel--list {
  padding: 0;
  overflow: hidden;
}

.panel__head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.panel__title-wrap {
  min-width: 0;
}

.panel__title {
  display: block;
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  line-height: 1.3;
}

.panel__meta {
  display: block;
  margin-top: 6rpx;
  font-size: 22rpx;
  color: $sqx-text-secondary;
}

.legend {
  display: flex;
  gap: 16rpx;
  flex-shrink: 0;
  padding-top: 4rpx;
}

.legend__item {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 22rpx;
  color: $sqx-text-secondary;
}

.legend__dot {
  width: 14rpx;
  height: 14rpx;
  border-radius: 7rpx;

  &--brand { background: $sqx-brand; }
  &--orange { background: $sqx-orange; }
}

.chart-area {
  display: flex;
  height: 320rpx;
}

.y-axis {
  width: 56rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 8rpx 0 36rpx;
}

.y-label {
  font-size: 20rpx;
  color: $sqx-text-placeholder;
  text-align: right;
  line-height: 1;
}

.chart-scroll {
  flex: 1;
  min-width: 0;
}

.chart-inner {
  height: 320rpx;
  position: relative;
}

.svg-wrap {
  width: 100%;
  height: 260rpx;
  position: relative;
  border-radius: 20rpx;
  background:
    linear-gradient(180deg, rgba(29, 185, 84, 0.06) 0%, transparent 55%),
    repeating-linear-gradient(
      to top,
      transparent,
      transparent 43rpx,
      rgba(0, 0, 0, 0.035) 44rpx
    );
  overflow: hidden;
}

.chart-svg {
  position: absolute;
  left: 0;
  top: 0;
  width: 100%;
  height: 260rpx;
  z-index: 1;
  pointer-events: none;
}

.chart-dot-wrap {
  position: absolute;
  z-index: 2;
  transform: translate(-50%, 50%);
}

.chart-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 8rpx;
  border: 3rpx solid #fff;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.12);

  &--brand { background: $sqx-brand; }
  &--orange { background: $sqx-orange; }
}

.x-axis {
  display: flex;
  padding-top: 8rpx;
}

.x-label {
  font-size: 20rpx;
  color: $sqx-text-placeholder;
  width: 80rpx;
  text-align: center;
}

.chart-empty {
  position: relative;
  min-height: 280rpx;
  border-radius: 20rpx;
  overflow: hidden;
  background: linear-gradient(180deg, #f7faf8 0%, #f3f5f7 100%);
}

.chart-empty__grid {
  position: absolute;
  inset: 0;
  background-image: repeating-linear-gradient(
    to top,
    transparent,
    transparent 43rpx,
    rgba(0, 0, 0, 0.03) 44rpx
  );
  opacity: 0.9;
}

.chart-empty__body {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 240rpx;
  padding: 40rpx 32rpx;
}

.chart-empty__title {
  font-size: 28rpx;
  font-weight: 600;
  color: $sqx-text-body;
  margin-bottom: 8rpx;
}

.chart-empty__desc {
  font-size: 24rpx;
  color: $sqx-text-secondary;
}

.avg-row {
  display: flex;
  gap: 16rpx;
  padding: 20rpx $sqx-gap-page 0;
  box-sizing: border-box;
}

.avg-card {
  flex: 1;
  background: $sqx-bg-card;
  border-radius: 20rpx;
  padding: 24rpx;
  box-shadow: $sqx-shadow-card;
  box-sizing: border-box;
  border: 1rpx solid rgba(29, 185, 84, 0.06);
}

.avg-card__label {
  font-size: 24rpx;
  color: $sqx-text-secondary;
  display: block;
  margin-bottom: 12rpx;
}

.avg-card__value-row {
  display: flex;
  align-items: baseline;
  gap: 10rpx;
}

.avg-card__value {
  font-size: 44rpx;
  font-weight: 800;
  color: $sqx-text-primary;
  line-height: 1;
}

.avg-card__status {
  font-size: 22rpx;
  color: $sqx-brand;
  font-weight: 600;

  &--high { color: $sqx-orange; }
  &--low { color: $sqx-purple; }
}

.section-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 32rpx $sqx-gap-page 14rpx;
}

.section-head__title {
  font-size: 32rpx;
  font-weight: 700;
  color: $sqx-text-primary;
}

.section-head__link {
  display: flex;
  align-items: center;
  gap: 4rpx;
  font-size: 26rpx;
  color: $sqx-brand;
  font-weight: 600;
}

.list-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 48rpx 24rpx;
}

.list-empty__text {
  font-size: 28rpx;
  color: $sqx-text-body;
  font-weight: 500;
  margin-bottom: 8rpx;
}

.list-empty__hint {
  font-size: 24rpx;
  color: $sqx-brand;
  font-weight: 500;
}

.history-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 28rpx 24rpx 28rpx 20rpx;
  box-sizing: border-box;
  position: relative;

  &:active {
    background: rgba(29, 185, 84, 0.04);
  }
}

.history-row--border {
  border-bottom: 1rpx solid $sqx-border;
}

.history-row__rail {
  width: 6rpx;
  align-self: stretch;
  border-radius: 6rpx;
  background: $sqx-brand;
  flex-shrink: 0;

  &--high { background: $sqx-orange; }
  &--low { background: $sqx-purple; }
}

.history-row__time {
  flex-shrink: 0;
  min-width: 88rpx;
  max-width: 260rpx;
  display: flex;
  align-items: center;
}

.history-row__text {
  font-size: 24rpx;
  color: $sqx-text-secondary;
  line-height: 1.3;
  white-space: nowrap;
}

.history-row__value {
  flex: 1;
  min-width: 0;
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  line-height: 1.4;
}

.history-row__status {
  flex-shrink: 0;
  font-size: 22rpx;
  font-weight: 600;
  padding: 6rpx 16rpx;
  border-radius: $sqx-radius-pill;
  line-height: 1.3;

  &--normal {
    background: $sqx-brand-light;
    color: $sqx-brand;
  }

  &--high {
    background: $sqx-orange-light;
    color: $sqx-orange;
  }

  &--low {
    background: $sqx-purple-light;
    color: $sqx-purple;
  }
}

.bottom-spacer {
  height: calc(48rpx + constant(safe-area-inset-bottom));
  height: calc(48rpx + env(safe-area-inset-bottom));
}

/* —— 录入 Sheet —— */
.sheet {
  padding: 12rpx 32rpx 0;
  box-sizing: border-box;
}

.sheet__handle {
  width: 72rpx;
  height: 8rpx;
  border-radius: 4rpx;
  background: #e5e7eb;
  margin: 0 auto 24rpx;
}

.sheet__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28rpx;
}

.sheet__title {
  font-size: 34rpx;
  font-weight: 700;
  color: $sqx-text-primary;
}

.sheet__close {
  width: 64rpx;
  height: 64rpx;
  border-radius: 32rpx;
  background: $sqx-bg-page;
  display: flex;
  align-items: center;
  justify-content: center;
}

.sheet__label {
  display: block;
  font-size: 26rpx;
  font-weight: 600;
  color: $sqx-text-secondary;
  margin-bottom: 14rpx;
}

.type-grid {
  display: flex;
  gap: 12rpx;
  margin-bottom: 28rpx;
}

.type-chip {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 18rpx 8rpx;
  border-radius: 16rpx;
  background: $sqx-bg-page;
  border: 2rpx solid transparent;
  font-size: 26rpx;
  color: $sqx-text-body;
  font-weight: 500;
  box-sizing: border-box;
  line-height: 1.2;

  &--on {
    background: $sqx-brand-light;
    color: $sqx-brand;
    font-weight: 700;
    border-color: rgba(29, 185, 84, 0.35);
  }
}

.field-row {
  display: flex;
  gap: 16rpx;
}

.field {
  flex: 1;
  margin-bottom: 24rpx;
  min-width: 0;
}

.field__input {
  display: flex;
  align-items: center;
  gap: 8rpx;
  background: $sqx-bg-page;
  border: 2rpx solid $sqx-border;
  border-radius: 16rpx;
  padding: 0 20rpx;
  min-height: 88rpx;
  box-sizing: border-box;
}

.field__unit {
  flex-shrink: 0;
  font-size: 24rpx;
  color: $sqx-text-secondary;
  font-weight: 500;
}

.time-btn {
  display: flex;
  align-items: center;
  gap: 12rpx;
  background: $sqx-bg-page;
  border: 2rpx solid $sqx-border;
  border-radius: 16rpx;
  padding: 24rpx 20rpx;
  font-size: 28rpx;
  color: $sqx-text-body;
  margin-bottom: 8rpx;
  box-sizing: border-box;

  text {
    flex: 1;
  }
}

.sheet__footer {
  padding: 24rpx 0 calc(16rpx + constant(safe-area-inset-bottom));
  padding: 24rpx 0 calc(16rpx + env(safe-area-inset-bottom));
}

.sheet__submit {
  height: $sqx-btn-h-lg;
  border-radius: $sqx-radius-pill;
  background: $sqx-brand-gradient;
  color: #fff;
  font-size: $sqx-btn-fs-lg;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10rpx 28rpx rgba(29, 185, 84, 0.32);

  &:active {
    opacity: 0.92;
  }

  &--disabled {
    opacity: 0.6;
    pointer-events: none;
  }
}
</style>

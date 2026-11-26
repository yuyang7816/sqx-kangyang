<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import StatChart from '@/components/dashboard/StatChart.vue'
import {
  buildRangePayload,
  getActivityStats,
  getCanteenStats,
  getCommunityStats,
  getConsultationStats,
  getHealthStats,
  getMallStats,
  getUserStats,
} from '@/api/modules/stats'
import { BRAND_ADMIN_TITLE } from '@/constants/brand'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()

const RANGE_OPTIONS = [
  { value: 'today', label: '今天' },
  { value: 'yesterday', label: '昨天' },
  { value: 'last7days', label: '近7天' },
  { value: 'month', label: '本月' },
  { value: 'year', label: '本年' },
  { value: 'custom', label: '时间范围' },
]

const MODULES = [
  { key: 'user', title: '用户增长', fetcher: getUserStats },
  { key: 'mall', title: '商城经营', fetcher: getMallStats },
  { key: 'canteen', title: '食堂订餐', fetcher: getCanteenStats },
  { key: 'activity', title: '社区活动', fetcher: getActivityStats },
  { key: 'community', title: '社区治理', fetcher: getCommunityStats },
  { key: 'health', title: '健康预警', fetcher: getHealthStats },
  { key: 'consultation', title: '问诊服务', fetcher: getConsultationStats },
]

const rangeType = ref('last7days')
const customRange = ref([])
const showCustomPicker = computed(() => rangeType.value === 'custom')

const moduleState = reactive({})
MODULES.forEach((m) => {
  moduleState[m.key] = {
    loading: false,
    data: {
      module: m.key,
      moduleName: m.title,
      kpis: [],
      lineChart: { categories: [], series: [] },
      pieChart: { title: '', items: [] },
      barChart: { categories: [], series: [] },
      list: [],
    },
  }
})

const overviewKpis = computed(() => {
  const pick = (mod, key) => {
    const item = moduleState[mod]?.data?.kpis?.find((k) => k.key === key)
    return item ? Number(item.value) || 0 : 0
  }
  return [
    { label: '新增用户', value: pick('user', 'newUsers'), color: '#409eff' },
    { label: '商城成交额', value: pick('mall', 'gmv'), color: '#13c2c2', money: true },
    { label: '食堂订餐', value: pick('canteen', 'orderCount'), color: '#67c23a' },
    { label: '活动报名', value: pick('activity', 'registrations'), color: '#722ed1' },
    { label: '报修工单', value: pick('community', 'repair'), color: '#e6a23c' },
    { label: '健康预警', value: pick('health', 'alerts'), color: '#f56c6c' },
    { label: '问诊单量', value: pick('consultation', 'consults'), color: '#eb2f96' },
  ]
})

function formatValue(val, money) {
  const num = Number(val) || 0
  if (money) {
    return num.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
  }
  return num.toLocaleString('zh-CN')
}

function currentPayload() {
  return buildRangePayload(rangeType.value, customRange.value)
}

async function loadModule(mod) {
  const state = moduleState[mod.key]
  state.loading = true
  try {
    state.data = await mod.fetcher(currentPayload())
  } finally {
    state.loading = false
  }
}

async function loadAllModules() {
  if (rangeType.value === 'custom') {
    if (!Array.isArray(customRange.value) || customRange.value.length !== 2 || !customRange.value[0] || !customRange.value[1]) {
      return
    }
  }
  await Promise.all(MODULES.map((m) => loadModule(m)))
}

function onRangeChange(value) {
  if (value !== 'custom') {
    customRange.value = []
    loadAllModules()
  }
}

watch(customRange, (val) => {
  if (rangeType.value === 'custom' && Array.isArray(val) && val.length === 2 && val[0] && val[1]) {
    loadAllModules()
  }
})

onMounted(loadAllModules)
</script>

<template>
  <div class="dashboard-page">
    <el-card shadow="never" class="page-card filter-card">
      <div class="filter-head">
        <div>
          <div class="filter-head__title">{{ BRAND_ADMIN_TITLE }} · 经营看板</div>
          <div class="filter-head__sub">欢迎，{{ authStore.profile?.name || '管理员' }} · 各业务模块独立请求，口径互不混计</div>
        </div>
        <el-button :loading="MODULES.some((m) => moduleState[m.key].loading)" @click="loadAllModules">刷新</el-button>
      </div>

      <div class="range-bar">
        <el-radio-group v-model="rangeType" size="default" @change="onRangeChange">
          <el-radio-button v-for="opt in RANGE_OPTIONS" :key="opt.value" :value="opt.value">
            {{ opt.label }}
          </el-radio-button>
        </el-radio-group>
        <el-date-picker
          v-if="showCustomPicker"
          v-model="customRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          class="range-picker"
        />
      </div>
    </el-card>

    <el-row :gutter="12" class="overview-row">
      <el-col v-for="item in overviewKpis" :key="item.label" :xs="12" :sm="8" :md="6" :lg="3">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-card__value" :style="{ color: item.color }">
            {{ item.money ? '¥' : '' }}{{ formatValue(item.value, item.money) }}
          </div>
          <div class="overview-card__label">{{ item.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card
      v-for="mod in MODULES"
      :key="mod.key"
      v-loading="moduleState[mod.key].loading"
      shadow="never"
      class="page-card module-card"
    >
      <template #header>
        <div class="module-head">
          <strong>{{ moduleState[mod.key].data.moduleName || mod.title }}</strong>
          <span class="module-head__meta">
            {{ moduleState[mod.key].data.startTime || '-' }}
            ~
            {{ moduleState[mod.key].data.endTime || '-' }}
          </span>
        </div>
      </template>

      <el-row :gutter="12" class="kpi-row">
        <el-col
          v-for="kpi in moduleState[mod.key].data.kpis"
          :key="kpi.key"
          :xs="12"
          :sm="8"
          :md="6"
        >
          <div class="kpi-box">
            <div class="kpi-box__value">
              {{ kpi.unit === '元' ? '¥' : '' }}{{ formatValue(kpi.value, kpi.unit === '元') }}
              <span v-if="kpi.unit && kpi.unit !== '元'" class="kpi-box__unit">{{ kpi.unit }}</span>
            </div>
            <div class="kpi-box__label">{{ kpi.label }}</div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16" class="chart-row">
        <el-col :xs="24" :lg="12">
          <div class="chart-block">
            <div class="chart-block__title">趋势（折线）</div>
            <StatChart
              type="line"
              :categories="moduleState[mod.key].data.lineChart?.categories || []"
              :series="moduleState[mod.key].data.lineChart?.series || []"
            />
          </div>
        </el-col>
        <el-col :xs="24" :lg="12">
          <div class="chart-block">
            <div class="chart-block__title">{{ moduleState[mod.key].data.pieChart?.title || '结构（饼图）' }}</div>
            <StatChart type="pie" :pie-items="moduleState[mod.key].data.pieChart?.items || []" />
          </div>
        </el-col>
        <el-col :xs="24" :lg="12">
          <div class="chart-block">
            <div class="chart-block__title">对比（柱状图）</div>
            <StatChart
              type="bar"
              :categories="moduleState[mod.key].data.barChart?.categories || []"
              :series="moduleState[mod.key].data.barChart?.series || []"
            />
          </div>
        </el-col>
        <el-col :xs="24" :lg="12">
          <div class="chart-block">
            <div class="chart-block__title">明细列表</div>
            <el-table :data="moduleState[mod.key].data.list || []" size="small" stripe max-height="280" empty-text="暂无数据">
              <el-table-column prop="title" label="标题" min-width="120" show-overflow-tooltip />
              <el-table-column prop="subtitle" label="说明" min-width="140" show-overflow-tooltip />
              <el-table-column prop="value" label="数值" width="110" />
              <el-table-column prop="extra" label="备注" min-width="120" show-overflow-tooltip />
            </el-table>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<style scoped>
.dashboard-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.filter-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

.filter-head__title {
  font-size: 18px;
  font-weight: 700;
  color: var(--el-text-color-primary);
}

.filter-head__sub {
  margin-top: 4px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.range-bar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
}

.range-picker {
  width: 280px;
}

.overview-row {
  margin: 0 !important;
}

.overview-card {
  margin-bottom: 12px;
}

.overview-card__value {
  font-size: 22px;
  font-weight: 700;
  line-height: 1.2;
}

.overview-card__label {
  margin-top: 6px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.module-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
}

.module-head__meta {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  font-weight: 400;
}

.kpi-row {
  margin-bottom: 8px;
}

.kpi-box {
  background: var(--el-fill-color-light);
  border-radius: 8px;
  padding: 12px 14px;
  margin-bottom: 12px;
}

.kpi-box__value {
  font-size: 20px;
  font-weight: 700;
  color: var(--el-text-color-primary);
}

.kpi-box__unit {
  margin-left: 4px;
  font-size: 12px;
  font-weight: 500;
  color: var(--el-text-color-secondary);
}

.kpi-box__label {
  margin-top: 4px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.chart-block {
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 16px;
  background: #fff;
}

.chart-block__title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
  color: var(--el-text-color-primary);
}
</style>

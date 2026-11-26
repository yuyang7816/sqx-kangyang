<script setup>
import { onMounted, reactive, ref } from 'vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { healthRecordPageApi } from '@/api/modules/health'
import { listDictByType } from '@/api/modules/dicts'
import { HEALTH_METRIC_OPTIONS, HEALTH_SOURCE_OPTIONS, enumLabel } from '@/constants/labels'
import { showError } from '@/utils/modal'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const metricOptions = ref([...HEALTH_METRIC_OPTIONS])

const filters = reactive({
  metricType: '',
  userPhone: '',
  source: '',
})

const statusOptions = [
  { label: '正常', value: 1 },
  { label: '异常', value: 2 },
  { label: '正常', value: 'normal' },
  { label: '异常', value: 'abnormal' },
]

async function loadMetricOptions() {
  try {
    const list = await listDictByType('健康指标类型')
    if (list?.length) metricOptions.value = list
  } catch (_) {
    metricOptions.value = [...HEALTH_METRIC_OPTIONS]
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await healthRecordPageApi({
      page: pageNum.value,
      limit: pageSize.value,
      metricType: filters.metricType || undefined,
      userPhone: filters.userPhone || undefined,
      source: filters.source || undefined,
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

function resetFilters() {
  Object.assign(filters, { metricType: '', userPhone: '', source: '' })
  pageNum.value = 1
  loadData()
}

function formatValue(row) {
  if (row.metricType === 'blood_pressure') {
    return `${row.systolic}/${row.diastolic} mmHg`
  }
  if (row.value != null) {
    return `${row.value}${row.unit ? ` ${row.unit}` : ''}`
  }
  return '-'
}

onMounted(async () => {
  await loadMetricOptions()
  await loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>健康数据</strong></template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="指标类型">
        <el-select v-model="filters.metricType" clearable placeholder="全部" style="width: 130px">
          <el-option v-for="item in metricOptions" :key="item.value" v-bind="item" />
        </el-select>
      </el-form-item>
      <el-form-item label="用户手机">
        <el-input v-model="filters.userPhone" clearable placeholder="手机号" />
      </el-form-item>
      <el-form-item label="数据来源">
        <el-select v-model="filters.source" clearable placeholder="全部" style="width: 120px">
          <el-option v-for="item in HEALTH_SOURCE_OPTIONS" :key="item.value" v-bind="item" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="userName" label="用户" width="100" />
      <el-table-column prop="userPhone" label="用户手机" width="130" />
      <el-table-column label="指标类型" width="120">
        <template #default="{ row }">{{ enumLabel(metricOptions, row.metricType, row.metricType || '-') }}</template>
      </el-table-column>
      <el-table-column label="测量值" min-width="130">
        <template #default="{ row }">{{ formatValue(row) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">{{ enumLabel(statusOptions, row.status, row.status || '-') }}</template>
      </el-table-column>
      <el-table-column label="来源" width="100">
        <template #default="{ row }">{{ enumLabel(HEALTH_SOURCE_OPTIONS, row.source, row.source || '-') }}</template>
      </el-table-column>
      <el-table-column prop="recordTime" label="测量时间" min-width="170" />
    </el-table>
    <BasePagination
      :current-page="pageNum"
      :page-size="pageSize"
      :total="total"
      @update:current-page="pageNum = $event; loadData()"
      @update:page-size="pageSize = $event; pageNum = 1; loadData()"
    />
  </el-card>
</template>

<style scoped>
.filter-form { margin-bottom: 12px; }
</style>

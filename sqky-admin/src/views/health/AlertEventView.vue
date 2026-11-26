<script setup>
import { onMounted, reactive, ref } from 'vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { healthAlertEventPageApi } from '@/api/modules/health'
import { listDictByType } from '@/api/modules/dicts'
import { HEALTH_METRIC_OPTIONS, enumLabel } from '@/constants/labels'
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
})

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
    const data = await healthAlertEventPageApi({
      page: pageNum.value,
      limit: pageSize.value,
      metricType: filters.metricType || undefined,
      userPhone: filters.userPhone || undefined,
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
  Object.assign(filters, { metricType: '', userPhone: '' })
  pageNum.value = 1
  loadData()
}

onMounted(async () => {
  await loadMetricOptions()
  await loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>预警记录</strong></template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="指标类型">
        <el-select v-model="filters.metricType" clearable placeholder="全部" style="width: 130px">
          <el-option v-for="item in metricOptions" :key="item.value" v-bind="item" />
        </el-select>
      </el-form-item>
      <el-form-item label="用户手机">
        <el-input v-model="filters.userPhone" clearable placeholder="手机号" />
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
      <el-table-column prop="triggerValue" label="触发值" min-width="120" />
      <el-table-column prop="message" label="预警消息" min-width="180" show-overflow-tooltip />
      <el-table-column label="已读" width="80">
        <template #default="{ row }">{{ row.readStatus === 1 ? '是' : '否' }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="触发时间" min-width="170" />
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

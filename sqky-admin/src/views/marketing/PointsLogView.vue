<script setup>
import { onMounted, reactive, ref } from 'vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { pointsLogPageApi } from '@/api/modules/points'
import { showError } from '@/utils/modal'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const directionOptions = [
  { label: '获得', value: 1 },
  { label: '消耗', value: 2 },
]

const sourceTypeOptions = [
  { label: '确认收货', value: 'order_confirm' },
  { label: '售后退款', value: 'order_refund' },
  { label: '志愿完成', value: 'volunteer_complete' },
  { label: '积分兑换', value: 'exchange' },
  { label: '后台调整', value: 'admin_adjust' },
]

const filters = reactive({
  userPhone: '',
  direction: '',
  sourceType: '',
})

const sourceTypeLabel = {
  order_confirm: '确认收货',
  order_refund: '售后退款',
  volunteer_complete: '志愿完成',
  exchange: '积分兑换',
  admin_adjust: '后台调整',
}

async function loadData() {
  loading.value = true
  try {
    const data = await pointsLogPageApi({
      page: pageNum.value,
      limit: pageSize.value,
      userPhone: filters.userPhone || undefined,
      direction: filters.direction === '' ? undefined : Number(filters.direction),
      sourceType: filters.sourceType || undefined,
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
  Object.assign(filters, { userPhone: '', direction: '', sourceType: '' })
  pageNum.value = 1
  loadData()
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>积分明细</strong></template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="用户手机">
        <el-input v-model="filters.userPhone" clearable placeholder="手机号" />
      </el-form-item>
      <el-form-item label="方向">
        <el-select v-model="filters.direction" clearable placeholder="全部" style="width: 110px">
          <el-option v-for="o in directionOptions" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="来源">
        <el-select v-model="filters.sourceType" clearable placeholder="全部" style="width: 140px">
          <el-option v-for="o in sourceTypeOptions" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="userName" label="用户名称" min-width="120" show-overflow-tooltip />
      <el-table-column prop="userPhone" label="用户手机" width="130" />
      <el-table-column prop="title" label="标题" min-width="140" show-overflow-tooltip />
      <el-table-column label="方向" width="90">
        <template #default="{ row }">
          <el-tag :type="row.direction === 1 ? 'success' : 'warning'" size="small">
            {{ row.direction === 1 ? '获得' : row.direction === 2 ? '消耗' : row.direction }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="changePoints" label="变动积分" width="100" />
      <el-table-column prop="balanceAfter" label="变动后余额" width="110" />
      <el-table-column label="来源" width="120">
        <template #default="{ row }">{{ sourceTypeLabel[row.sourceType] || row.sourceType || '-' }}</template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip />
      <el-table-column prop="createTime" label="时间" min-width="170" />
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

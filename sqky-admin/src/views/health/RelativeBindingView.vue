<script setup>
import { onMounted, reactive, ref } from 'vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { healthRelativePageApi } from '@/api/modules/health'
import { showError } from '@/utils/modal'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const filters = reactive({
  applicantPhone: '',
  targetPhone: '',
  status: '',
})

const statusMap = { 0: '待确认', 1: '已确认', 2: '已拒绝', 3: '已解绑' }

async function loadData() {
  loading.value = true
  try {
    const data = await healthRelativePageApi({
      page: pageNum.value,
      limit: pageSize.value,
      applicantPhone: filters.applicantPhone || undefined,
      targetPhone: filters.targetPhone || undefined,
      status: filters.status === '' ? undefined : Number(filters.status),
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
  Object.assign(filters, { applicantPhone: '', targetPhone: '', status: '' })
  pageNum.value = 1
  loadData()
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>家属绑定</strong></template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="申请人手机">
        <el-input v-model="filters.applicantPhone" clearable placeholder="手机号" />
      </el-form-item>
      <el-form-item label="被绑定人手机">
        <el-input v-model="filters.targetPhone" clearable placeholder="手机号" />
      </el-form-item>
      <el-form-item label="绑定状态">
        <el-select v-model="filters.status" clearable placeholder="全部" style="width: 120px">
          <el-option label="待确认" :value="0" />
          <el-option label="已确认" :value="1" />
          <el-option label="已拒绝" :value="2" />
          <el-option label="已解绑" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="applicantName" label="申请人" width="100" />
      <el-table-column prop="applicantPhone" label="申请人手机" width="130" />
      <el-table-column prop="targetName" label="被绑定人" width="100" />
      <el-table-column prop="targetPhone" label="被绑定人手机" width="130" />
      <el-table-column prop="relation" label="关系" width="90" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">{{ statusMap[row.status] ?? row.status }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" min-width="170" />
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

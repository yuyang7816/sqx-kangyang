<script setup>
import { onMounted, reactive, ref } from 'vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { deviceBindingPageApi } from '@/api/modules/device'
import { showError } from '@/utils/modal'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const filters = reactive({ deviceSn: '', deviceType: '', userPhone: '', status: '' })

async function loadData() {
  loading.value = true
  try {
    const data = await deviceBindingPageApi({
      page: pageNum.value, limit: pageSize.value,
      deviceSn: filters.deviceSn || undefined,
      deviceType: filters.deviceType || undefined,
      userPhone: filters.userPhone || undefined,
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
  Object.assign(filters, { deviceSn: '', deviceType: '', userPhone: '', status: '' })
  pageNum.value = 1
  loadData()
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>设备绑定</strong></template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="设备SN"><el-input v-model="filters.deviceSn" clearable /></el-form-item>
      <el-form-item label="设备类型"><el-input v-model="filters.deviceType" clearable /></el-form-item>
      <el-form-item label="用户手机"><el-input v-model="filters.userPhone" clearable /></el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable style="width: 110px">
          <el-option label="有效" :value="1" /><el-option label="已解绑" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item><el-button type="primary" native-type="submit">查询</el-button><el-button @click="resetFilters">重置</el-button></el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="userName" label="用户" width="100" />
      <el-table-column prop="userPhone" label="用户手机" width="130" />
      <el-table-column prop="modelName" label="设备型号" width="120" />
      <el-table-column prop="deviceSn" label="设备SN" width="130" />
      <el-table-column prop="deviceName" label="设备名称" width="120" />
      <el-table-column label="在线" width="80"><template #default="{ row }">{{ row.onlineStatus === 1 ? '在线' : '离线' }}</template></el-table-column>
      <el-table-column prop="lastReportTime" label="最后上报" min-width="170" />
      <el-table-column label="状态" width="90"><template #default="{ row }">{{ row.status === 1 ? '有效' : '已解绑' }}</template></el-table-column>
    </el-table>
    <BasePagination :current-page="pageNum" :page-size="pageSize" :total="total" @update:current-page="pageNum = $event; loadData()" @update:page-size="pageSize = $event; pageNum = 1; loadData()" />
  </el-card>
</template>

<style scoped>
.filter-form { margin-bottom: 12px; }
</style>

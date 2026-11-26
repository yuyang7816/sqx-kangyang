<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { pointsExchangePageApi, pointsExchangeVerifyApi } from '@/api/modules/points'
import { enumLabel } from '@/constants/labels'
import { validateForm } from '@/utils/form'
import { showError, showSuccess } from '@/utils/modal'

const loading = ref(false)
const verifyDialogVisible = ref(false)
const verifyDialogLoading = ref(false)
const verifyFormRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const exchangeStatusOptions = [
  { label: '待核销', value: 'pending' },
  { label: '已核销', value: 'verified' },
  { label: '已取消', value: 'cancelled' },
  { label: '已过期', value: 'expired' },
]

const filters = reactive({
  exchangeNo: '',
  userPhone: '',
  status: '',
})

const verifyForm = reactive({
  exchangeNo: '',
  pickupCode: '',
})

async function loadData() {
  loading.value = true
  try {
    const data = await pointsExchangePageApi({
      page: pageNum.value,
      limit: pageSize.value,
      exchangeNo: filters.exchangeNo || undefined,
      userPhone: filters.userPhone || undefined,
      status: filters.status || undefined,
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
  Object.assign(filters, { exchangeNo: '', userPhone: '', status: '' })
  pageNum.value = 1
  loadData()
}

function openVerify(row) {
  Object.assign(verifyForm, { exchangeNo: row.exchangeNo, pickupCode: '' })
  verifyDialogVisible.value = true
}

async function submitVerify() {
  const valid = await validateForm(verifyFormRef)
  if (!valid) return
  verifyDialogLoading.value = true
  try {
    await pointsExchangeVerifyApi({ ...verifyForm })
    showSuccess('核销成功')
    verifyDialogVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '核销失败')
  } finally {
    verifyDialogLoading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>积分订单</strong></template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="兑换单号"><el-input v-model="filters.exchangeNo" clearable /></el-form-item>
      <el-form-item label="用户手机"><el-input v-model="filters.userPhone" clearable /></el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable style="width: 110px">
          <el-option
            v-for="item in exchangeStatusOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="exchangeNo" label="兑换单号" min-width="150" />
      <el-table-column prop="productName" label="商品名称" min-width="140" />
      <el-table-column prop="userPhone" label="用户手机" width="130" />
      <el-table-column prop="points" label="积分" width="80" />
      <el-table-column prop="pickupCode" label="核销码" width="120" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">{{ enumLabel(exchangeStatusOptions, row.status, row.status || '-') }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="兑换时间" min-width="170" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 'pending'" link type="success" @click="openVerify(row)">核销</el-button>
        </template>
      </el-table-column>
    </el-table>
    <BasePagination
      :current-page="pageNum" :page-size="pageSize" :total="total"
      @update:current-page="pageNum = $event; loadData()"
      @update:page-size="pageSize = $event; pageNum = 1; loadData()"
    />

    <AppDialog v-model="verifyDialogVisible" title="自提核销" :loading="verifyDialogLoading" @confirm="submitVerify">
      <el-form ref="verifyFormRef" :model="verifyForm" label-width="100px">
        <el-form-item label="兑换单号"><el-input v-model="verifyForm.exchangeNo" disabled /></el-form-item>
        <el-form-item label="核销码" prop="pickupCode" :rules="[{ required: true, message: '必填' }]">
          <el-input v-model="verifyForm.pickupCode" />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

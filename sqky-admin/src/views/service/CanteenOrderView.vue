<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { canteenOrderPageApi, canteenVerifyApi, canteenDeliverApi } from '@/api/modules/canteen'
import { enumLabel, MEAL_TYPE_OPTIONS } from '@/constants/labels'
import { validateForm } from '@/utils/form'
import { showError, showSuccess } from '@/utils/modal'

const loading = ref(false)
const verifyVisible = ref(false)
const deliverVisible = ref(false)
const verifyLoading = ref(false)
const deliverLoading = ref(false)
const verifyFormRef = ref()
const deliverFormRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const filters = reactive({
  orderNo: '',
  voucherCode: '',
  mealDate: '',
  mealType: '',
  fulfillType: '',
  voucherStatus: '',
})
const verifyForm = reactive({ orderNo: '', voucherCode: '', verifiedBy: '' })
const deliverForm = reactive({ orderNo: '', verifiedBy: '' })

async function loadData() {
  loading.value = true
  try {
    const data = await canteenOrderPageApi({
      page: pageNum.value,
      limit: pageSize.value,
      orderNo: filters.orderNo || undefined,
      voucherCode: filters.voucherCode || undefined,
      mealDate: filters.mealDate || undefined,
      mealType: filters.mealType || undefined,
      fulfillType: filters.fulfillType || undefined,
      voucherStatus: filters.voucherStatus === '' ? undefined : Number(filters.voucherStatus),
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
  Object.assign(filters, {
    orderNo: '',
    voucherCode: '',
    mealDate: '',
    mealType: '',
    fulfillType: '',
    voucherStatus: '',
  })
  pageNum.value = 1
  loadData()
}

function openVerify(row) {
  Object.assign(verifyForm, { orderNo: row.orderNo, voucherCode: row.voucherCode, verifiedBy: '' })
  verifyVisible.value = true
}

function openDeliver(row) {
  Object.assign(deliverForm, { orderNo: row.orderNo, verifiedBy: '' })
  deliverVisible.value = true
}

async function submitVerify() {
  if (!(await validateForm(verifyFormRef))) return
  verifyLoading.value = true
  try {
    await canteenVerifyApi({ ...verifyForm })
    showSuccess('核销成功')
    verifyVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '核销失败')
  } finally {
    verifyLoading.value = false
  }
}

async function submitDeliver() {
  if (!(await validateForm(deliverFormRef))) return
  deliverLoading.value = true
  try {
    await canteenDeliverApi({ ...deliverForm })
    showSuccess('已确认送达')
    deliverVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '操作失败')
  } finally {
    deliverLoading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>食堂订单</strong></template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="订单号"><el-input v-model="filters.orderNo" clearable /></el-form-item>
      <el-form-item label="核销码"><el-input v-model="filters.voucherCode" clearable /></el-form-item>
      <el-form-item label="用餐日期"><el-date-picker v-model="filters.mealDate" type="date" value-format="YYYY-MM-DD" clearable /></el-form-item>
      <el-form-item label="餐次">
        <el-select v-model="filters.mealType" clearable placeholder="全部" style="width: 120px">
          <el-option
            v-for="opt in MEAL_TYPE_OPTIONS"
            :key="opt.value"
            :label="opt.label"
            :value="opt.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="履约状态">
        <el-select v-model="filters.voucherStatus" clearable style="width: 110px">
          <el-option label="未核销" :value="0" />
          <el-option label="已核销" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="orderNo" label="订单号" min-width="150" />
      <el-table-column prop="mealDate" label="用餐日期" width="120" />
      <el-table-column label="餐次" width="90">
        <template #default="{ row }">{{ enumLabel(MEAL_TYPE_OPTIONS, row.mealType) }}</template>
      </el-table-column>
      <el-table-column prop="dishSummary" label="菜品摘要" min-width="140" show-overflow-tooltip />
      <el-table-column prop="voucherCode" label="核销码" width="120" />
      <el-table-column label="核销状态" width="90">
        <template #default="{ row }">{{ row.voucherStatus === 1 ? '已核销' : '未核销' }}</template>
      </el-table-column>
      <el-table-column prop="payAmount" label="实付" width="90" />
      <el-table-column prop="verifiedBy" label="操作人" width="100" />
      <el-table-column label="操作" width="110" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="row.voucherStatus !== 1 && row.fulfillType !== 'delivery'"
            link
            type="primary"
            @click="openVerify(row)"
          >核销</el-button>
          <el-button
            v-if="row.voucherStatus !== 1 && row.fulfillType === 'delivery' && row.orderStatus === 2"
            link
            type="primary"
            @click="openDeliver(row)"
          >确认送达</el-button>
        </template>
      </el-table-column>
    </el-table>
    <BasePagination
      :current-page="pageNum"
      :page-size="pageSize"
      :total="total"
      @update:current-page="pageNum = $event; loadData()"
      @update:page-size="pageSize = $event; pageNum = 1; loadData()"
    />
    <AppDialog v-model="verifyVisible" title="备餐核销" :loading="verifyLoading" @confirm="submitVerify">
      <el-form ref="verifyFormRef" :model="verifyForm" label-width="100px">
        <el-form-item label="订单号"><el-input v-model="verifyForm.orderNo" disabled /></el-form-item>
        <el-form-item label="核销码"><el-input v-model="verifyForm.voucherCode" /></el-form-item>
        <el-form-item label="核销操作人" :rules="[{ required: true, message: '请输入操作人', trigger: 'blur' }]">
          <el-input v-model="verifyForm.verifiedBy" />
        </el-form-item>
      </el-form>
    </AppDialog>
    <AppDialog v-model="deliverVisible" title="确认送达" :loading="deliverLoading" @confirm="submitDeliver">
      <el-form ref="deliverFormRef" :model="deliverForm" label-width="100px">
        <el-form-item label="订单号"><el-input v-model="deliverForm.orderNo" disabled /></el-form-item>
        <el-form-item label="操作人" :rules="[{ required: true, message: '请输入操作人', trigger: 'blur' }]">
          <el-input v-model="deliverForm.verifiedBy" />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.filter-form { margin-bottom: 12px; }
</style>

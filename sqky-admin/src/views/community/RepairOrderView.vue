<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { repairHandleApi, repairPageApi } from '@/api/modules/repair'
import { enumLabel, REPAIR_TYPE_OPTIONS } from '@/constants/labels'
import { validateForm } from '@/utils/form'
import { showError, showSuccess } from '@/utils/modal'

const loading = ref(false)
const handleDialogVisible = ref(false)
const handleDialogLoading = ref(false)
const handleFormRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const filters = reactive({
  orderNo: '',
  repairType: '',
  status: '',
  userPhone: '',
})

const handleForm = reactive({
  orderNo: '',
  status: 2,
  handlerName: '',
  handleRemark: '',
})

async function loadData() {
  loading.value = true
  try {
    const data = await repairPageApi({
      page: pageNum.value,
      limit: pageSize.value,
      orderNo: filters.orderNo || undefined,
      repairType: filters.repairType || undefined,
      status: filters.status === '' ? undefined : Number(filters.status),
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
  Object.assign(filters, { orderNo: '', repairType: '', status: '', userPhone: '' })
  pageNum.value = 1
  loadData()
}

function openHandle(row) {
  Object.assign(handleForm, {
    orderNo: row.orderNo,
    status: row.status === 1 ? 2 : 3,
    handlerName: row.handlerName || '',
    handleRemark: '',
  })
  handleDialogVisible.value = true
}

async function submitHandle() {
  const valid = await validateForm(handleFormRef)
  if (!valid) return
  handleDialogLoading.value = true
  try {
    await repairHandleApi({ ...handleForm })
    showSuccess('处理成功')
    handleDialogVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '处理失败')
  } finally {
    handleDialogLoading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <strong>报修工单</strong>
    </template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="报修单号">
        <el-input v-model="filters.orderNo" clearable placeholder="业务单号" />
      </el-form-item>
      <el-form-item label="报修类型">
        <el-select v-model="filters.repairType" clearable placeholder="全部" style="width: 140px">
          <el-option
            v-for="opt in REPAIR_TYPE_OPTIONS"
            :key="opt.value"
            :label="opt.label"
            :value="opt.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="工单状态">
        <el-select v-model="filters.status" clearable placeholder="全部" style="width: 120px">
          <el-option label="待处理" :value="1" />
          <el-option label="处理中" :value="2" />
          <el-option label="已完成" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item label="报修人手机">
        <el-input v-model="filters.userPhone" clearable placeholder="手机号" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="orderNo" label="报修单号" min-width="150" />
      <el-table-column prop="userName" label="报修人" width="110" />
      <el-table-column label="报修类型" width="110">
        <template #default="{ row }">{{ enumLabel(REPAIR_TYPE_OPTIONS, row.repairType) }}</template>
      </el-table-column>
      <el-table-column prop="location" label="报修位置" min-width="140" />
      <el-table-column prop="contactPhone" label="联系电话" width="130" />
      <el-table-column prop="statusLabel" label="状态" width="100" />
      <el-table-column prop="handlerName" label="处理人" width="110" />
      <el-table-column prop="createTime" label="提交时间" min-width="170" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status !== 3" link type="primary" @click="openHandle(row)">处理</el-button>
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

    <AppDialog v-model="handleDialogVisible" title="报修工单处理" :loading="handleDialogLoading" @confirm="submitHandle">
      <el-form ref="handleFormRef" :model="handleForm" label-width="100px">
        <el-form-item label="报修单号">
          <el-input v-model="handleForm.orderNo" disabled />
        </el-form-item>
        <el-form-item label="工单状态">
          <el-select v-model="handleForm.status">
            <el-option label="处理中" :value="2" />
            <el-option label="已完成" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理人">
          <el-input v-model="handleForm.handlerName" />
        </el-form-item>
        <el-form-item label="处理备注">
          <el-input v-model="handleForm.handleRemark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.filter-form {
  margin-bottom: 12px;
}
</style>

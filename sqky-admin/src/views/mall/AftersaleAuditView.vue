<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { aftersaleAuditApi, aftersaleConfirmRefundApi, aftersalePageApi } from '@/api/modules/aftersale'
import { validateForm } from '@/utils/form'
import { showError, showSuccess } from '@/utils/modal'

const loading = ref(false)
const auditDialogVisible = ref(false)
const auditDialogLoading = ref(false)
const auditFormRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const filters = reactive({
  aftersaleNo: '',
  orderNo: '',
  status: '',
  userPhone: '',
})

const auditForm = reactive({
  id: null,
  aftersaleNo: '',
  approved: true,
  auditRemark: '',
})

const statusOptions = [
  { label: '待审核', value: 'applying' },
  { label: '已通过', value: 'approved' },
  { label: '退货中', value: 'returning' },
  { label: '已退款', value: 'refunded' },
  { label: '已驳回', value: 'rejected' },
]

async function loadData() {
  loading.value = true
  try {
    const data = await aftersalePageApi({
      page: pageNum.value,
      limit: pageSize.value,
      aftersaleNo: filters.aftersaleNo || undefined,
      orderNo: filters.orderNo || undefined,
      status: filters.status || undefined,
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
  Object.assign(filters, { aftersaleNo: '', orderNo: '', status: '', userPhone: '' })
  pageNum.value = 1
  loadData()
}

function openAudit(row, approved) {
  Object.assign(auditForm, {
    id: row.id,
    aftersaleNo: row.aftersaleNo,
    approved,
    auditRemark: '',
  })
  auditDialogVisible.value = true
}

async function submitAudit() {
  const valid = await validateForm(auditFormRef)
  if (!valid) return
  auditDialogLoading.value = true
  try {
    await aftersaleAuditApi({
      id: auditForm.id,
      approved: auditForm.approved,
      auditRemark: auditForm.auditRemark,
    })
    showSuccess(auditForm.approved ? '已通过审核' : '已驳回')
    auditDialogVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '审核失败')
  } finally {
    auditDialogLoading.value = false
  }
}

async function confirmRefund(row) {
  try {
    await aftersaleConfirmRefundApi({ id: row.id, remark: '收到退货，确认退款' })
    showSuccess('已确认退款')
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '确认退款失败')
  }
}

function aftersaleTypeLabel(type) {
  if (type === 'refund_only') return '仅退款'
  if (type === 'refund_return') return '退货退款'
  return type || '—'
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>售后审核</strong></template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="售后单号"><el-input v-model="filters.aftersaleNo" clearable /></el-form-item>
      <el-form-item label="订单号"><el-input v-model="filters.orderNo" clearable /></el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable placeholder="全部" style="width: 120px">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="用户手机"><el-input v-model="filters.userPhone" clearable /></el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="aftersaleNo" label="售后单号" min-width="150" />
      <el-table-column prop="orderNo" label="订单号" min-width="150" />
      <el-table-column prop="userPhone" label="用户手机" width="130" />
      <el-table-column prop="aftersaleType" label="类型" width="120">
        <template #default="{ row }">{{ row.aftersaleTypeName || aftersaleTypeLabel(row.aftersaleType) }}</template>
      </el-table-column>
      <el-table-column prop="reason" label="原因" min-width="120" />
      <el-table-column prop="returnTrackingNo" label="退货物流" min-width="140">
        <template #default="{ row }">{{ row.returnTrackingNo || '—' }}</template>
      </el-table-column>
      <el-table-column prop="statusName" label="状态" width="100" />
      <el-table-column prop="createTime" label="申请时间" min-width="170" />
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 'applying'">
            <el-button link type="success" @click="openAudit(row, true)">通过</el-button>
            <el-button link type="danger" @click="openAudit(row, false)">驳回</el-button>
          </template>
          <template v-else-if="row.status === 'returning'">
            <el-button link type="primary" @click="confirmRefund(row)">确认退款</el-button>
          </template>
          <span v-else class="text-muted">{{ row.auditRemark || '—' }}</span>
        </template>
      </el-table-column>
    </el-table>
    <BasePagination
      :current-page="pageNum" :page-size="pageSize" :total="total"
      @update:current-page="pageNum = $event; loadData()"
      @update:page-size="pageSize = $event; pageNum = 1; loadData()"
    />

    <AppDialog
      v-model="auditDialogVisible"
      :title="auditForm.approved ? '通过售后' : '驳回售后'"
      :loading="auditDialogLoading"
      @confirm="submitAudit"
    >
      <el-form ref="auditFormRef" :model="auditForm" label-width="100px">
        <el-form-item label="售后单号"><el-input v-model="auditForm.aftersaleNo" disabled /></el-form-item>
        <el-form-item label="审核备注"><el-input v-model="auditForm.auditRemark" type="textarea" :rows="3" /></el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.text-muted { color: var(--el-text-color-secondary); font-size: 13px; }
</style>

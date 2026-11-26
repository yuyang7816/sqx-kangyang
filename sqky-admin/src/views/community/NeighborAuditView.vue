<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { neighborAuditApi, neighborPageApi } from '@/api/modules/neighbor'
import { enumLabel, NEIGHBOR_POST_TYPE_OPTIONS } from '@/constants/labels'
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
  postCode: '',
  title: '',
  postType: '',
  auditStatus: '',
  userPhone: '',
})

const auditForm = reactive({
  postCode: '',
  title: '',
  auditStatus: 1,
  auditRemark: '',
})

async function loadData() {
  loading.value = true
  try {
    const data = await neighborPageApi({
      page: pageNum.value,
      limit: pageSize.value,
      postCode: filters.postCode || undefined,
      title: filters.title || undefined,
      postType: filters.postType || undefined,
      auditStatus: filters.auditStatus === '' ? undefined : Number(filters.auditStatus),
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
  Object.assign(filters, { postCode: '', title: '', postType: '', auditStatus: '', userPhone: '' })
  pageNum.value = 1
  loadData()
}

function openAudit(row, status) {
  Object.assign(auditForm, {
    postCode: row.postCode,
    title: row.title,
    auditStatus: status,
    auditRemark: '',
  })
  auditDialogVisible.value = true
}

async function submitAudit() {
  const valid = await validateForm(auditFormRef)
  if (!valid) return
  if (auditForm.auditStatus === 2 && !String(auditForm.auditRemark || '').trim()) {
    showError('驳回时请填写审核备注')
    return
  }
  auditDialogLoading.value = true
  try {
    await neighborAuditApi({
      postCode: auditForm.postCode,
      auditStatus: auditForm.auditStatus,
      auditRemark: auditForm.auditRemark || undefined,
    })
    showSuccess('审核完成')
    auditDialogVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '审核失败')
  } finally {
    auditDialogLoading.value = false
  }
}

function auditStatusLabel(status) {
  const map = { 0: '待审核', 1: '已通过', 2: '已驳回' }
  return map[status] || '-'
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <strong>邻里信息审核</strong>
    </template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="标题">
        <el-input v-model="filters.title" clearable placeholder="标题" />
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="filters.postType" clearable placeholder="全部" style="width: 120px">
          <el-option label="闲置" value="secondhand" />
          <el-option label="求助" value="help" />
          <el-option label="分享" value="rent" />
        </el-select>
      </el-form-item>
      <el-form-item label="审核状态">
        <el-select v-model="filters.auditStatus" clearable placeholder="全部" style="width: 120px">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已驳回" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="发布者手机">
        <el-input v-model="filters.userPhone" clearable placeholder="手机号" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="title" label="标题" min-width="160" />
      <el-table-column label="类型" width="90">
        <template #default="{ row }">{{ enumLabel(NEIGHBOR_POST_TYPE_OPTIONS, row.postType) }}</template>
      </el-table-column>
      <el-table-column prop="userName" label="发布者" width="110" />
      <el-table-column prop="price" label="价格" width="90" />
      <el-table-column prop="auditStatus" label="审核状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.auditStatus === 1 ? 'success' : row.auditStatus === 2 ? 'danger' : 'warning'">
            {{ auditStatusLabel(row.auditStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="发布时间" min-width="170" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <template v-if="row.auditStatus === 0">
            <el-button link type="success" @click="openAudit(row, 1)">通过</el-button>
            <el-button link type="danger" @click="openAudit(row, 2)">驳回</el-button>
          </template>
          <el-button v-else link type="primary" @click="openAudit(row, row.auditStatus)">重新审核</el-button>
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

    <AppDialog
      v-model="auditDialogVisible"
      :title="auditForm.auditStatus === 1 ? '审核通过' : '审核驳回'"
      :loading="auditDialogLoading"
      @confirm="submitAudit"
    >
      <el-form ref="auditFormRef" :model="auditForm" label-width="100px">
        <el-form-item label="标题">
          <el-input v-model="auditForm.title" disabled />
        </el-form-item>
        <el-form-item label="审核备注">
          <el-input v-model="auditForm.auditRemark" type="textarea" :rows="3" placeholder="驳回时必填" />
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

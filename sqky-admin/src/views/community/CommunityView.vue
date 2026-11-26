<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import LocationPickFields from '@/components/common/LocationPickFields.vue'
import TableImage from '@/components/common/TableImage.vue'
import { communityApi } from '@/api/modules/community-base'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

const statusOptions = [
  { label: '正常', value: 1 },
  { label: '停用', value: 2 },
]

function statusLabel(value) {
  return value === 1 ? '正常' : value === 2 ? '停用' : '-'
}

function statusTagType(value) {
  return value === 1 ? 'success' : 'info'
}

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const filters = reactive({ communityName: '', status: '' })
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const editingId = ref(null)
const form = reactive({
  communityCode: '',
  communityName: '',
  logo: '',
  address: '',
  latitude: null,
  longitude: null,
  contactPhone: '',
  status: 1,
  sort: 0,
})
const rules = {
  communityName: [{ required: true, message: '请输入社区名称', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
}

async function loadData() {
  loading.value = true
  try {
    const data = await communityApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      communityName: filters.communityName || undefined,
      status: filters.status === '' ? undefined : Number(filters.status),
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载社区列表失败')
  } finally {
    loading.value = false
  }
}

function resetFilters() {
  Object.assign(filters, { communityName: '', status: '' })
  pageNum.value = 1
  loadData()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    communityCode: '',
    communityName: '',
    logo: '',
    address: '',
    latitude: null,
    longitude: null,
    contactPhone: '',
    status: 1,
    sort: 0,
  })
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    const data = await communityApi.info(row.id)
    Object.assign(form, {
      communityCode: data.communityCode,
      communityName: data.communityName,
      logo: data.logo || '',
      address: data.address || '',
      latitude: data.latitude ?? null,
      longitude: data.longitude ?? null,
      contactPhone: data.contactPhone || '',
      status: data.status ?? 1,
      sort: data.sort ?? 0,
    })
  } catch (error) {
    showError(error?.msg || error?.message || '加载社区详情失败')
    dialogVisible.value = false
  } finally {
    dialogLoading.value = false
  }
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  dialogLoading.value = true
  try {
    const payload = { ...form }
    if (editingId.value) {
      await communityApi.update({ ...payload, id: editingId.value })
      showSuccess('社区已更新')
    } else {
      await communityApi.save(payload)
      showSuccess('社区已新增')
    }
    dialogVisible.value = false
    await loadData()
  } finally {
    dialogLoading.value = false
  }
}

async function handleDelete(row) {
  await confirmAction(`确认删除社区「${row.communityName}」吗？`)
  await communityApi.delete({ id: row.id })
  showSuccess('社区已删除')
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <strong>社区管理</strong>
    </template>

    <el-form :inline="true" class="search-grid">
      <el-form-item label="社区名称">
        <el-input v-model="filters.communityName" clearable placeholder="社区名称" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable placeholder="全部">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="pageNum = 1; loadData()">搜索</el-button>
          <el-button @click="resetFilters">重置</el-button>
          <el-button type="success" @click="openCreate">新增社区</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无社区数据">
      <el-table-column label="Logo" width="88">
        <template #default="{ row }">
          <TableImage :src="row.logo" :size="40" />
        </template>
      </el-table-column>
      <el-table-column prop="communityName" label="社区名称" min-width="140" />
      <el-table-column prop="address" label="社区地址" min-width="180" show-overflow-tooltip />
      <el-table-column label="经纬度" min-width="160">
        <template #default="{ row }">
          <span v-if="row.latitude != null && row.longitude != null">
            {{ row.latitude }}, {{ row.longitude }}
          </span>
          <span v-else class="text-muted">未设置</span>
        </template>
      </el-table-column>
      <el-table-column prop="contactPhone" label="联系电话" min-width="130" />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column prop="createTime" label="创建时间" min-width="170" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </el-space>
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
      v-model="dialogVisible"
      :title="editingId ? '编辑社区' : '新增社区'"
      :loading="dialogLoading"
      width="760px"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="社区名称" prop="communityName">
          <el-input v-model="form.communityName" placeholder="如 雁塔阳光康养社区" />
        </el-form-item>
        <el-form-item label="社区 Logo">
          <ImageUpload v-model="form.logo" tip="经本项目 file/upload 上传，建议方形 png，单张不超过 5MB" />
        </el-form-item>
        <LocationPickFields
          v-model:address="form.address"
          v-model:latitude="form.latitude"
          v-model:longitude="form.longitude"
          address-label="社区地址"
          address-placeholder="搜索社区附近地点并选择"
        />
        <el-form-item label="联系电话">
          <el-input v-model="form.contactPhone" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.search-grid { margin-bottom: 12px; }
.text-muted { color: #909399; }
</style>

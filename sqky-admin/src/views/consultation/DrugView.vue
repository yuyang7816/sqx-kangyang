<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { drugApi } from '@/api/modules/consultation'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const editingId = ref(null)
const filters = reactive({ name: '', status: '' })
const form = reactive({ name: '', usage: '', indication: '', notes: '', status: 1 })
const rules = { name: [{ required: true, message: '请输入药品名称', trigger: 'blur' }] }

async function loadData() {
  loading.value = true
  try {
    const data = await drugApi.page({
      page: pageNum.value, limit: pageSize.value,
      name: filters.name || undefined,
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
  Object.assign(filters, { name: '', status: '' })
  pageNum.value = 1
  loadData()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, { name: '', usage: '', indication: '', notes: '', status: 1 })
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    Object.assign(form, await drugApi.info(row.id) || row)
  } catch (error) {
    showError(error?.msg || error?.message || '加载失败')
    dialogVisible.value = false
  } finally {
    dialogLoading.value = false
  }
}

async function submitForm() {
  if (!(await validateForm(formRef))) return
  dialogLoading.value = true
  try {
    const payload = { ...form, id: editingId.value || undefined }
    if (editingId.value) await drugApi.update(payload)
    else await drugApi.save(payload)
    showSuccess('保存成功')
    dialogVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    dialogLoading.value = false
  }
}

async function removeRow(row) {
  await confirmAction('确认删除该药品吗？')
  await drugApi.delete({ id: row.id })
  showSuccess('删除成功')
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><div class="card-header"><strong>药品库</strong><el-button type="primary" @click="openCreate">新增</el-button></div></template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="药品名称"><el-input v-model="filters.name" clearable /></el-form-item>
      <el-form-item label="状态"><el-select v-model="filters.status" clearable style="width: 110px"><el-option label="启用" :value="1" /><el-option label="停用" :value="2" /></el-select></el-form-item>
      <el-form-item><el-button type="primary" native-type="submit">查询</el-button><el-button @click="resetFilters">重置</el-button></el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="name" label="药品名称" min-width="120" />
      <el-table-column prop="usage" label="用法用量" min-width="140" show-overflow-tooltip />
      <el-table-column prop="indication" label="适应症" min-width="140" show-overflow-tooltip />
      <el-table-column label="状态" width="90"><template #default="{ row }">{{ row.status === 1 ? '启用' : '停用' }}</template></el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }"><el-button link type="primary" @click="openEdit(row)">编辑</el-button><el-button link type="danger" @click="removeRow(row)">删除</el-button></template>
      </el-table-column>
    </el-table>
    <BasePagination :current-page="pageNum" :page-size="pageSize" :total="total" @update:current-page="pageNum = $event; loadData()" @update:page-size="pageSize = $event; pageNum = 1; loadData()" />
    <AppDialog v-model="dialogVisible" :title="editingId ? '编辑药品' : '新增药品'" :loading="dialogLoading" @confirm="submitForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="药品名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="用法用量"><el-input v-model="form.usage" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="适应症"><el-input v-model="form.indication" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="注意事项"><el-input v-model="form.notes" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio :value="1">启用</el-radio><el-radio :value="2">停用</el-radio></el-radio-group></el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.filter-form { margin-bottom: 12px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>

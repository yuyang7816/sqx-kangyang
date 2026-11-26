<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { doctorPageApi, doctorScheduleApi } from '@/api/modules/consultation'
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
const doctorOptions = ref([])
const filters = reactive({ doctorName: '', slotDate: '', status: '' })
const form = reactive({
  doctorId: null, slotDate: '', startTime: '', endTime: '', slotLabel: '', capacity: 10, status: 1,
})
const rules = {
  doctorId: [{ required: true, message: '请选择医生', trigger: 'change' }],
  slotDate: [{ required: true, message: '请选择排班日期', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
}

async function loadDoctors() {
  const data = await doctorPageApi({ page: 1, limit: 200, status: 1 })
  doctorOptions.value = data.list || []
}

async function loadData() {
  loading.value = true
  try {
    const data = await doctorScheduleApi.page({
      page: pageNum.value, limit: pageSize.value,
      doctorName: filters.doctorName || undefined,
      slotDate: filters.slotDate || undefined,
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
  Object.assign(filters, { doctorName: '', slotDate: '', status: '' })
  pageNum.value = 1
  loadData()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, { doctorId: null, slotDate: '', startTime: '', endTime: '', slotLabel: '', capacity: 10, status: 1 })
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    Object.assign(form, await doctorScheduleApi.info(row.id) || row)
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
    if (editingId.value) await doctorScheduleApi.update(payload)
    else await doctorScheduleApi.save(payload)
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
  await confirmAction('确认删除该排班吗？')
  await doctorScheduleApi.delete({ id: row.id })
  showSuccess('删除成功')
  await loadData()
}

onMounted(async () => {
  await loadDoctors()
  await loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><div class="card-header"><strong>医生排班</strong><el-button type="primary" @click="openCreate">新增</el-button></div></template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="医生姓名"><el-input v-model="filters.doctorName" clearable /></el-form-item>
      <el-form-item label="排班日期"><el-date-picker v-model="filters.slotDate" type="date" value-format="YYYY-MM-DD" clearable /></el-form-item>
      <el-form-item label="状态"><el-select v-model="filters.status" clearable style="width: 120px"><el-option label="可预约" :value="1" /><el-option label="已满" :value="2" /><el-option label="停用" :value="3" /></el-select></el-form-item>
      <el-form-item><el-button type="primary" native-type="submit">查询</el-button><el-button @click="resetFilters">重置</el-button></el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="doctorName" label="医生" width="100" />
      <el-table-column prop="slotDate" label="日期" width="120" />
      <el-table-column prop="slotLabel" label="时段" min-width="140" />
      <el-table-column prop="capacity" label="名额" width="80" />
      <el-table-column prop="bookedCount" label="已约" width="80" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">{{ { 1: '可预约', 2: '已满', 3: '停用' }[row.status] ?? row.status }}</template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }"><el-button link type="primary" @click="openEdit(row)">编辑</el-button><el-button link type="danger" @click="removeRow(row)">删除</el-button></template>
      </el-table-column>
    </el-table>
    <BasePagination :current-page="pageNum" :page-size="pageSize" :total="total" @update:current-page="pageNum = $event; loadData()" @update:page-size="pageSize = $event; pageNum = 1; loadData()" />
    <AppDialog v-model="dialogVisible" :title="editingId ? '编辑排班' : '新增排班'" :loading="dialogLoading" @confirm="submitForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="医生" prop="doctorId">
          <el-select v-model="form.doctorId" filterable placeholder="选择医生" style="width: 100%">
            <el-option v-for="d in doctorOptions" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="排班日期" prop="slotDate"><el-date-picker v-model="form.slotDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" /></el-form-item>
        <el-form-item label="开始时间" prop="startTime"><el-time-picker v-model="form.startTime" value-format="HH:mm:ss" style="width: 100%" /></el-form-item>
        <el-form-item label="结束时间" prop="endTime"><el-time-picker v-model="form.endTime" value-format="HH:mm:ss" style="width: 100%" /></el-form-item>
        <el-form-item label="时段文案"><el-input v-model="form.slotLabel" placeholder="如 上午 9:00-11:00" /></el-form-item>
        <el-form-item label="可预约名额"><el-input-number v-model="form.capacity" :min="1" /></el-form-item>
        <el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio :value="1">可预约</el-radio><el-radio :value="2">已满</el-radio><el-radio :value="3">停用</el-radio></el-radio-group></el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.filter-form { margin-bottom: 12px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>

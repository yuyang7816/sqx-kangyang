<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { doctorPageApi, doctorLeaveApi } from '@/api/modules/consultation'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { ElMessageBox } from 'element-plus'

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
const filters = reactive({ doctorName: '', leaveDate: '', leaveType: '', status: '' })
const form = reactive({
  doctorId: null,
  leaveDate: '',
  leaveType: 1,
  startTime: '',
  endTime: '',
  reason: '',
  status: 1,
})
const rules = computed(() => ({
  doctorId: [{ required: true, message: '请选择医生', trigger: 'change' }],
  leaveDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
  leaveType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  startTime: form.leaveType === 2
    ? [{ required: true, message: '请选择开始时间', trigger: 'change' }]
    : [],
  endTime: form.leaveType === 2
    ? [{ required: true, message: '请选择结束时间', trigger: 'change' }]
    : [],
}))

/** 兼容旧值 09:00（整点一小时）与新值 10:00-11:30 */
function parseSlotRange(slotCode) {
  const raw = String(slotCode || '').trim()
  if (!raw) return { start: '', end: '' }
  if (raw.includes('-')) {
    const [s, e] = raw.split('-')
    return {
      start: String(s || '').trim().slice(0, 5),
      end: String(e || '').trim().slice(0, 5),
    }
  }
  const start = raw.slice(0, 5)
  const hour = Number(start.slice(0, 2))
  if (Number.isNaN(hour)) return { start: '', end: '' }
  return {
    start,
    end: `${String(hour + 1).padStart(2, '0')}:00`,
  }
}

function formatSlotLabel(slotCode) {
  const { start, end } = parseSlotRange(slotCode)
  if (!start || !end) return slotCode || '-'
  return `${start}-${end}`
}

function buildSlotCode() {
  const start = String(form.startTime || '').trim()
  const end = String(form.endTime || '').trim()
  if (!start || !end) return ''
  if (end <= start) {
    throw new Error('结束时间必须晚于开始时间')
  }
  return `${start}-${end}`
}

async function loadDoctors() {
  const data = await doctorPageApi({ page: 1, limit: 200, status: 1 })
  doctorOptions.value = data.list || []
}

async function loadData() {
  loading.value = true
  try {
    const data = await doctorLeaveApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      doctorName: filters.doctorName || undefined,
      leaveDate: filters.leaveDate || undefined,
      leaveType: filters.leaveType === '' ? undefined : Number(filters.leaveType),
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
  Object.assign(filters, { doctorName: '', leaveDate: '', leaveType: '', status: '' })
  pageNum.value = 1
  loadData()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    doctorId: null,
    leaveDate: '',
    leaveType: 1,
    startTime: '',
    endTime: '',
    reason: '',
    status: 1,
  })
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    const data = await doctorLeaveApi.info(row.id) || row
    const range = parseSlotRange(data.slotCode)
    Object.assign(form, {
      doctorId: data.doctorId,
      leaveDate: data.leaveDate,
      leaveType: data.leaveType || 1,
      startTime: range.start,
      endTime: range.end,
      reason: data.reason || '',
      status: data.status ?? 1,
    })
  } catch (error) {
    showError(error?.msg || error?.message || '加载失败')
    dialogVisible.value = false
  } finally {
    dialogLoading.value = false
  }
}

async function submitForm() {
  if (!(await validateForm(formRef))) return
  let slotCode
  try {
    slotCode = form.leaveType === 2 ? buildSlotCode() : undefined
  } catch (error) {
    showError(error?.message || '时段无效')
    return
  }
  const payload = {
    doctorId: form.doctorId,
    leaveDate: form.leaveDate,
    leaveType: form.leaveType,
    reason: form.reason,
    status: form.status,
    id: editingId.value || undefined,
    slotCode,
    notifyPatients: false,
  }

  // 有效停诊时：若有已约患者，询问是否通知改约（保存后会释放时段）
  if (form.status === 1) {
    try {
      const conflict = await doctorLeaveApi.conflictCheck(payload)
      const count = Number(conflict?.affectedCount || 0)
      if (count > 0) {
        try {
          await ElMessageBox.confirm(
            `该范围已有 ${count} 条患者预约。保存停诊将释放这些时段，是否同时通知患者改约？`,
            '已有预约',
            {
              type: 'warning',
              distinguishCancelAndClose: true,
              confirmButtonText: '通知并保存',
              cancelButtonText: '仅保存不通知',
            },
          )
          payload.notifyPatients = true
        } catch (action) {
          if (action === 'close') return
          payload.notifyPatients = false
        }
      }
    } catch (error) {
      showError(error?.msg || error?.message || '冲突检查失败')
      return
    }
  }

  dialogLoading.value = true
  try {
    const result = editingId.value
      ? await doctorLeaveApi.update(payload)
      : await doctorLeaveApi.save(payload)
    const released = Number(result?.releasedCount || 0)
    const notified = Number(result?.notifiedCount || 0)
    if (released > 0) {
      showSuccess(notified > 0
        ? `已保存，并释放 ${released} 条预约、通知 ${notified} 位患者`
        : `已保存，并释放 ${released} 条预约（未通知患者）`)
    } else {
      showSuccess('保存成功')
    }
    dialogVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    dialogLoading.value = false
  }
}

async function removeRow(row) {
  await confirmAction('确认删除该休息/停诊记录吗？')
  await doctorLeaveApi.delete({ id: row.id })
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
    <template #header>
      <div class="card-header">
        <strong>医生休息/停诊</strong>
        <el-button type="primary" @click="openCreate">新增</el-button>
      </div>
    </template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="医生姓名"><el-input v-model="filters.doctorName" clearable /></el-form-item>
      <el-form-item label="日期"><el-date-picker v-model="filters.leaveDate" type="date" value-format="YYYY-MM-DD" clearable /></el-form-item>
      <el-form-item label="类型">
        <el-select v-model="filters.leaveType" clearable style="width: 120px">
          <el-option label="全天" :value="1" />
          <el-option label="时段" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable style="width: 110px">
          <el-option label="有效" :value="1" />
          <el-option label="取消" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="doctorName" label="医生" width="100" />
      <el-table-column prop="leaveDate" label="日期" width="120" />
      <el-table-column label="类型" width="100">
        <template #default="{ row }">{{ row.leaveType === 2 ? '指定时段' : '全天' }}</template>
      </el-table-column>
      <el-table-column label="时段" min-width="140">
        <template #default="{ row }">{{ row.leaveType === 2 ? formatSlotLabel(row.slotCode) : '全天' }}</template>
      </el-table-column>
      <el-table-column prop="reason" label="原因" min-width="140" show-overflow-tooltip />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">{{ row.status === 1 ? '有效' : '取消' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="removeRow(row)">删除</el-button>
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
    <AppDialog v-model="dialogVisible" :title="editingId ? '编辑休息/停诊' : '新增休息/停诊'" :loading="dialogLoading" @confirm="submitForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="医生" prop="doctorId">
          <el-select v-model="form.doctorId" filterable placeholder="选择医生" style="width: 100%">
            <el-option v-for="d in doctorOptions" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期" prop="leaveDate">
          <el-date-picker v-model="form.leaveDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="类型" prop="leaveType">
          <el-radio-group v-model="form.leaveType">
            <el-radio :value="1">全天休息</el-radio>
            <el-radio :value="2">指定时段</el-radio>
          </el-radio-group>
        </el-form-item>
        <template v-if="form.leaveType === 2">
          <el-form-item label="开始时间" prop="startTime">
            <el-time-picker
              v-model="form.startTime"
              format="HH:mm"
              value-format="HH:mm"
              placeholder="开始"
              :minute-step="5"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="结束时间" prop="endTime">
            <el-time-picker
              v-model="form.endTime"
              format="HH:mm"
              value-format="HH:mm"
              placeholder="结束"
              :minute-step="5"
              style="width: 100%"
            />
          </el-form-item>
          <div class="form-tip">可自选任意起止时间（5 分钟步进），例如 10:00-11:30</div>
        </template>
        <el-form-item label="原因"><el-input v-model="form.reason" placeholder="如：请假、休息、培训" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">有效</el-radio>
            <el-radio :value="2">取消</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.filter-form { margin-bottom: 12px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.form-tip { margin: -6px 0 14px 100px; font-size: 12px; color: #999; line-height: 1.4; }
</style>

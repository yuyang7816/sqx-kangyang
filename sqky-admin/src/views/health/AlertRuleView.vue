<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { healthAlertRuleApi } from '@/api/modules/health'
import { listDictByType } from '@/api/modules/dicts'
import { HEALTH_METRIC_OPTIONS, enumLabel } from '@/constants/labels'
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
const metricOptions = ref([...HEALTH_METRIC_OPTIONS])

const filters = reactive({
  ruleName: '',
  metricType: '',
  status: '',
})

const form = reactive({
  ruleCode: '',
  ruleName: '',
  metricType: '',
  minValue: null,
  maxValue: null,
  minSystolic: null,
  maxSystolic: null,
  minDiastolic: null,
  maxDiastolic: null,
  alertLevel: 1,
  status: 1,
})

const rules = {
  ruleName: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
  metricType: [{ required: true, message: '请选择指标类型', trigger: 'change' }],
}

async function loadMetricOptions() {
  try {
    const list = await listDictByType('健康指标类型')
    if (list?.length) metricOptions.value = list
  } catch (_) {
    metricOptions.value = [...HEALTH_METRIC_OPTIONS]
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await healthAlertRuleApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      ruleName: filters.ruleName || undefined,
      metricType: filters.metricType || undefined,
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
  Object.assign(filters, { ruleName: '', metricType: '', status: '' })
  pageNum.value = 1
  loadData()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    ruleCode: '', ruleName: '', metricType: '', minValue: null, maxValue: null,
    minSystolic: null, maxSystolic: null, minDiastolic: null, maxDiastolic: null,
    alertLevel: 1, status: 1,
  })
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    const data = await healthAlertRuleApi.info(row.id)
    Object.assign(form, data || row)
  } catch (error) {
    showError(error?.msg || error?.message || '加载详情失败')
    dialogVisible.value = false
  } finally {
    dialogLoading.value = false
  }
}

async function submitForm() {
  const valid = await validateForm(formRef)
  if (!valid) return
  dialogLoading.value = true
  try {
    if (editingId.value) {
      await healthAlertRuleApi.update({ ...form, id: editingId.value })
      showSuccess('更新成功')
    } else {
      await healthAlertRuleApi.save(form)
      showSuccess('创建成功')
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
  await confirmAction('确认删除该预警规则吗？')
  await healthAlertRuleApi.delete({ id: row.id })
  showSuccess('删除成功')
  await loadData()
}

onMounted(async () => {
  await loadMetricOptions()
  await loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>预警规则</strong>
        <el-button type="primary" @click="openCreate">新增</el-button>
      </div>
    </template>
    <el-alert type="info" show-icon :closable="false" style="margin-bottom: 12px">
      这里维护的上下限即健康数据判定阈值（血压/血糖/心率/睡眠），启用后立即生效，无需再改系统配置。
    </el-alert>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="规则名称">
        <el-input v-model="filters.ruleName" clearable placeholder="名称" />
      </el-form-item>
      <el-form-item label="指标类型">
        <el-select v-model="filters.metricType" clearable placeholder="全部" style="width: 130px">
          <el-option v-for="item in metricOptions" :key="item.value" v-bind="item" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable placeholder="全部" style="width: 110px">
          <el-option label="启用" :value="1" />
          <el-option label="停用" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="ruleName" label="规则名称" min-width="120" />
      <el-table-column label="指标类型" width="130">
        <template #default="{ row }">{{ enumLabel(metricOptions, row.metricType, row.metricType || '-') }}</template>
      </el-table-column>
      <el-table-column label="预警级别" width="100">
        <template #default="{ row }">{{ row.alertLevel === 2 ? '严重' : '一般' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">{{ row.status === 1 ? '启用' : '停用' }}</template>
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
    <AppDialog v-model="dialogVisible" :title="editingId ? '编辑预警规则' : '新增预警规则'" :loading="dialogLoading" @confirm="submitForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="规则名称" prop="ruleName">
          <el-input v-model="form.ruleName" placeholder="如 高血压预警" />
        </el-form-item>
        <el-form-item label="指标类型" prop="metricType">
          <el-select v-model="form.metricType" placeholder="选择指标（业务字典维护）" style="width: 100%">
            <el-option v-for="item in metricOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <template v-if="form.metricType === 'blood_pressure'">
          <el-form-item label="收缩压下限"><el-input-number v-model="form.minSystolic" :min="0" /></el-form-item>
          <el-form-item label="收缩压上限"><el-input-number v-model="form.maxSystolic" :min="0" /></el-form-item>
          <el-form-item label="舒张压下限"><el-input-number v-model="form.minDiastolic" :min="0" /></el-form-item>
          <el-form-item label="舒张压上限"><el-input-number v-model="form.maxDiastolic" :min="0" /></el-form-item>
        </template>
        <template v-else>
          <el-form-item label="数值下限"><el-input-number v-model="form.minValue" :precision="2" /></el-form-item>
          <el-form-item label="数值上限"><el-input-number v-model="form.maxValue" :precision="2" /></el-form-item>
        </template>
        <el-form-item label="预警级别">
          <el-radio-group v-model="form.alertLevel">
            <el-radio :value="1">一般</el-radio>
            <el-radio :value="2">严重</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="2">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.filter-form { margin-bottom: 12px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>

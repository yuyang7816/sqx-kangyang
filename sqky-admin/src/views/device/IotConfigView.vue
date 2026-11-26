<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import {
  deleteSystemConfigApi,
  getSystemConfigListApi,
  saveSystemConfigApi,
  updateSystemConfigApi,
} from '@/api/modules/system-config'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

/** IoT 上报配置占位：复用系统配置，paramType=iot */
const IOT_PARAM_TYPE = 'iot'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const tableData = ref([])
const editingId = ref(null)

const form = reactive({
  paramKey: '',
  paramValue: '',
  status: '1',
  remark: '',
  paramType: IOT_PARAM_TYPE,
})

const rules = {
  paramKey: [{ required: true, message: '请输入配置键', trigger: 'blur' }],
  paramValue: [{ required: true, message: '请输入配置值', trigger: 'blur' }],
}

const presetKeys = [
  { key: 'iot.report.secret', name: 'IoT 上报密钥', remark: '设备 POST /app/device/report 鉴权密钥' },
  { key: 'iot.report.endpoint', name: '上报接口地址', remark: '对外展示的 IoT 上报 URL' },
  { key: 'iot.report.enabled', name: '上报开关', remark: '1 启用 / 0 关闭' },
]

const existingKeys = computed(() => tableData.value.map((r) => r.paramKey))

async function loadData() {
  loading.value = true
  try {
    const groups = await getSystemConfigListApi()
    const iotGroup = (groups || []).find((g) => g.paramType === IOT_PARAM_TYPE)
    tableData.value = iotGroup?.sysConfigEntityList || []
  } catch (error) {
    showError(error?.msg || error?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

function openCreate(preset) {
  editingId.value = null
  Object.assign(form, {
    paramKey: preset?.key || '',
    paramValue: '',
    status: '1',
    remark: preset?.remark || '',
    paramType: IOT_PARAM_TYPE,
  })
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, {
    paramKey: row.paramKey,
    paramValue: row.paramValue,
    status: String(row.status ?? '1'),
    remark: row.remark || '',
    paramType: IOT_PARAM_TYPE,
  })
  dialogVisible.value = true
}

async function submitForm() {
  if (!(await validateForm(formRef))) return
  dialogLoading.value = true
  try {
    const payload = { ...form, paramType: IOT_PARAM_TYPE }
    if (editingId.value) {
      await updateSystemConfigApi({ ...payload, id: editingId.value })
    } else {
      await saveSystemConfigApi(payload)
    }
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
  await confirmAction('确认删除该配置吗？')
  await deleteSystemConfigApi([row.id])
  showSuccess('删除成功')
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>IoT 上报配置</strong>
        <el-button type="primary" @click="openCreate()">新增配置</el-button>
      </div>
    </template>
    <el-alert type="info" :closable="false" show-icon class="tip">
      设备 IoT 上报密钥与端点占位配置，存储于系统配置 paramType=iot；后续可对接真实鉴权逻辑。
    </el-alert>
    <div class="preset-row">
      <span>快捷新增：</span>
      <el-button
        v-for="item in presetKeys"
        :key="item.key"
        size="small"
        :disabled="existingKeys.includes(item.key)"
        @click="openCreate(item)"
      >
        {{ item.name }}
      </el-button>
    </div>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="paramValue" label="配置值" min-width="200" show-overflow-tooltip />
      <el-table-column prop="remark" label="说明" min-width="200" show-overflow-tooltip />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">{{ row.status === '1' || row.status === 1 ? '启用' : '停用' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="removeRow(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <AppDialog v-model="dialogVisible" :title="editingId ? '编辑 IoT 配置' : '新增 IoT 配置'" :loading="dialogLoading" @confirm="submitForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item v-if="!editingId" label="配置键" prop="paramKey">
          <el-input v-model="form.paramKey" placeholder="如 iot.report.secret" />
        </el-form-item>
        <el-form-item label="配置值" prop="paramValue">
          <el-input v-model="form.paramValue" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="说明"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status"><el-radio value="1">启用</el-radio><el-radio value="0">停用</el-radio></el-radio-group>
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.tip { margin-bottom: 12px; }
.preset-row { margin-bottom: 12px; display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
</style>

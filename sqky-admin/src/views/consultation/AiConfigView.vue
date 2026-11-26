<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { aiConfigApi } from '@/api/modules/consultation'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

/** 后端实际读取的配置键，随便新建无效 */
const KNOWN_CONFIG_KEYS = [
  { key: 'ai_enabled', name: 'AI 问诊开关', remark: 'true=开启居民端 AI 问诊，false=关闭' },
  { key: 'default_greeting', name: 'AI 问候语', remark: '居民端聊天页第一条消息' },
  { key: 'reliability_base', name: '默认可靠性基准', remark: '问诊结果默认可信度（0-100）' },
  { key: 'risk_high_keywords', name: '高风险关键词', remark: '逗号分隔，命中后按高风险处理' },
]

const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const editingId = ref(null)
const filters = reactive({ configName: '' })
const form = reactive({ configKey: '', configName: '', configValue: '', remark: '' })
const rules = {
  configKey: [{ required: true, message: '请选择配置项', trigger: 'change' }],
  configName: [{ required: true, message: '请输入配置名称', trigger: 'blur' }],
}

const existingKeys = computed(() => new Set((tableData.value || []).map((row) => row.configKey)))
const createKeyOptions = computed(() =>
  KNOWN_CONFIG_KEYS.filter((item) => !existingKeys.value.has(item.key)),
)

function displayName(row) {
  const known = KNOWN_CONFIG_KEYS.find((item) => item.key === row.configKey)
  return row.configName || known?.name || row.configKey
}

async function loadData() {
  loading.value = true
  try {
    const data = await aiConfigApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      configName: filters.configName || undefined,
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
  Object.assign(filters, { configName: '' })
  pageNum.value = 1
  loadData()
}

function onCreateKeyChange(key) {
  const known = KNOWN_CONFIG_KEYS.find((item) => item.key === key)
  if (!known) return
  form.configName = known.name
  if (!form.remark) form.remark = known.remark
}

function openCreate() {
  if (!createKeyOptions.value.length) {
    showError('系统识别的配置项均已存在，请直接编辑')
    return
  }
  editingId.value = null
  Object.assign(form, { configKey: '', configName: '', configValue: '', remark: '' })
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    Object.assign(form, await aiConfigApi.info(row.id) || row)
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
    if (editingId.value) await aiConfigApi.update(payload)
    else await aiConfigApi.save(payload)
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
  await confirmAction('确认删除该 AI 参数吗？')
  await aiConfigApi.delete({ id: row.id })
  showSuccess('删除成功')
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>AI 问诊参数</strong>
        <el-button type="primary" @click="openCreate">新增</el-button>
      </div>
    </template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="配置名称">
        <el-input v-model="filters.configName" clearable placeholder="配置名称" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column label="配置名称" min-width="140">
        <template #default="{ row }">{{ displayName(row) }}</template>
      </el-table-column>
      <el-table-column prop="configValue" label="配置值" min-width="200" show-overflow-tooltip />
      <el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip />
      <el-table-column prop="updateTime" label="更新时间" min-width="170" />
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
    <AppDialog
      v-model="dialogVisible"
      :title="editingId ? '编辑 AI 参数' : '新增 AI 参数'"
      :loading="dialogLoading"
      @confirm="submitForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item v-if="!editingId" label="配置项" prop="configKey">
          <el-select
            v-model="form.configKey"
            placeholder="请选择系统支持的配置项"
            style="width: 100%"
            @change="onCreateKeyChange"
          >
            <el-option
              v-for="item in createKeyOptions"
              :key="item.key"
              :label="item.name"
              :value="item.key"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="配置名称" prop="configName">
          <el-input v-model="form.configName" />
        </el-form-item>
        <el-form-item label="配置值">
          <el-input v-model="form.configValue" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.filter-form { margin-bottom: 12px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>

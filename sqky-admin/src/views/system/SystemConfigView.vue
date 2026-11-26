<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import RichHtmlEditor from '@/components/common/RichHtmlEditor.vue'
import {
  deleteSystemConfigApi,
  getSystemConfigListApi,
  refreshSystemConfigApi,
  saveSystemConfigApi,
  updateSystemConfigApi,
} from '@/api/modules/system-config'
import { validateForm } from '@/utils/form'
import { confirmAction, showSuccess } from '@/utils/modal'
import { isAuth } from '@/utils/tool'

const AGREEMENT_KEY_RE = /agreement|privacy|consent|about_content|policy/i

/** 已迁到业务菜单维护的配置，系统配置页不再展示 */
const HIDDEN_CONFIG_KEYS = new Set([
  'mall_product_assurances',
  'health_threshold_blood_pressure',
  'health_threshold_blood_sugar',
  'health_threshold_heart_rate',
  'health_threshold_sleep',
  'health_metric_thresholds',
])

const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const groups = ref([])
const activeTab = ref('')
const tableData = ref([])
const editingId = ref(null)

const form = reactive({
  id: null,
  paramKey: '',
  paramValue: '',
  status: '1',
  remark: '',
  paramType: '',
  paramTypeDesc: '',
})

const rules = {
  paramKey: [{ required: true, message: '请输入配置键', trigger: 'blur' }],
  paramValue: [{ required: true, message: '请输入配置值', trigger: 'blur' }],
}

const isAgreementForm = computed(() => AGREEMENT_KEY_RE.test(form.paramKey || ''))

function isAgreementKey(key = '') {
  return AGREEMENT_KEY_RE.test(key)
}

function stripHtml(html = '') {
  return String(html)
    .replace(/<[^>]+>/g, ' ')
    .replace(/\s+/g, ' ')
    .trim()
}

function valuePreview(row) {
  const raw = row?.paramValue ?? ''
  if (!raw) return '-'
  if (isAgreementKey(row.paramKey) || /<\/?[a-z][\s\S]*>/i.test(raw)) {
    const text = stripHtml(raw)
    if (!text) return '（富文本正文，请点编辑查看）'
    return text.length > 48 ? `${text.slice(0, 48)}…` : text
  }
  return raw.length > 80 ? `${raw.slice(0, 80)}…` : raw
}

function syncTableData() {
  tableData.value = groups.value.find((item) => item.paramType === activeTab.value)?.list || []
}

async function loadData() {
  loading.value = true
  try {
    const data = await getSystemConfigListApi()
    groups.value = (data || []).map((item) => ({
      paramType: item.paramType,
      paramTypeDesc: item.paramTypeDesc || item.paramType,
      list: (item.sysConfigEntityList || []).filter((row) => !HIDDEN_CONFIG_KEYS.has(row.paramKey)),
    })).filter((group) => group.list.length > 0)
    if (!activeTab.value && groups.value.length) {
      activeTab.value = groups.value[0].paramType
    } else if (activeTab.value && !groups.value.some((g) => g.paramType === activeTab.value)) {
      activeTab.value = groups.value[0]?.paramType || ''
    }
    syncTableData()
  } finally {
    loading.value = false
  }
}

function handleTabChange() {
  syncTableData()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    id: null,
    paramKey: '',
    paramValue: '',
    status: '1',
    remark: '',
    paramType: activeTab.value,
    paramTypeDesc: groups.value.find((item) => item.paramType === activeTab.value)?.paramTypeDesc || '',
  })
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, {
    id: row.id,
    paramKey: row.paramKey,
    paramValue: row.paramValue,
    status: row.status || '1',
    remark: row.remark || '',
    paramType: row.paramType || activeTab.value,
    paramTypeDesc: row.paramTypeDesc,
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  dialogLoading.value = true
  try {
    if (editingId.value) await updateSystemConfigApi({ ...form })
    else await saveSystemConfigApi({ ...form })
    showSuccess(editingId.value ? '配置已更新' : '配置已新增')
    dialogVisible.value = false
    await loadData()
  } finally {
    dialogLoading.value = false
  }
}

async function handleDelete(row) {
  await confirmAction(`确认删除配置“${row.remark || row.paramKey}”吗？`)
  await deleteSystemConfigApi([row.id])
  showSuccess('配置已删除')
  await loadData()
}

async function handleRefresh() {
  await refreshSystemConfigApi()
  showSuccess('配置缓存已刷新')
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>系统配置</strong>
        <el-space>
          <el-button v-if="isAuth('sys:config:save')" type="primary" @click="openCreate">新增配置</el-button>
          <el-button v-if="isAuth('sys:config:update')" @click="handleRefresh">刷新缓存</el-button>
        </el-space>
      </div>
    </template>
    <el-alert
      type="info"
      :closable="false"
      show-icon
      title="用户协议、隐私政策等请在「协议配置」页签中编辑；列表对长文本仅展示摘要，点编辑可改完整正文。保存后请点「刷新缓存」。"
      style="margin-bottom: 12px"
    />
    <el-tabs v-if="groups.length" v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane v-for="item in groups" :key="item.paramType" :label="item.paramTypeDesc" :name="item.paramType">
        <el-table v-loading="loading" :data="tableData" border>
          <el-table-column prop="remark" label="名称" min-width="140" show-overflow-tooltip>
            <template #default="{ row }">{{ row.remark || row.paramKey }}</template>
          </el-table-column>
          <el-table-column label="配置值" min-width="280" show-overflow-tooltip>
            <template #default="{ row }">{{ valuePreview(row) }}</template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === '1' ? 'success' : 'info'">{{ row.status === '1' ? '启用' : '禁用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-space>
                <el-button v-if="isAuth('sys:config:update')" link type="primary" @click="openEdit(row)">编辑</el-button>
                <el-button v-if="isAuth('sys:config:delete')" link type="danger" @click="handleDelete(row)">删除</el-button>
              </el-space>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
    <el-empty v-else description="暂无配置数据" />
    <AppDialog
      v-model="dialogVisible"
      :title="editingId ? '编辑配置' : '新增配置'"
      :loading="dialogLoading"
      :width="isAgreementForm ? '760px' : '640px'"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="参数名称">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="建议填写中文名称，如：用户服务协议" autofocus />
        </el-form-item>
        <el-form-item v-if="!editingId" label="配置键" prop="paramKey">
          <el-input v-model="form.paramKey" placeholder="系统内部键名，如 user_agreement" />
        </el-form-item>
        <el-form-item label="配置值" prop="paramValue">
          <RichHtmlEditor
            v-if="isAgreementForm && dialogVisible"
            :key="`agreement-${editingId || 'new'}-${form.paramKey}`"
            v-model="form.paramValue"
            placeholder="直接编辑协议正文，标题、段落、列表可点工具栏设置"
            :min-height="280"
          />
          <el-input
            v-else
            v-model="form.paramValue"
            type="textarea"
            :rows="4"
          />
          <div v-if="isAgreementForm" class="form-tip">所见即所得编辑，保存后请点「刷新缓存」以便移动端立即生效。</div>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="启用" value="1" />
            <el-option label="禁用" value="0" />
          </el-select>
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.form-tip {
  margin-top: 6px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
  line-height: 1.4;
}
</style>

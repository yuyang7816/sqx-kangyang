<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { createDictApi, deleteDictApi, getDictPage, updateDictApi } from '@/api/modules/dicts'
import { patchFormModel, resetFormModel, validateForm } from '@/utils/form'
import { confirmAction, showSuccess } from '@/utils/modal'
import { isAuth } from '@/utils/tool'

const route = useRoute()
const router = useRouter()
const bizMode = computed(() => route.meta.bizMode === true)
const DEFAULT_BIZ_TYPE = '岗位分类'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const editingId = ref(null)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const filters = reactive({
  keyword: '',
  type: bizMode.value ? (String(route.query.type || '') || DEFAULT_BIZ_TYPE) : '',
})
const pageTitle = computed(() => (bizMode.value ? '业务字典' : '字典管理'))
const canSave = computed(() => bizMode.value || isAuth('sys:dict:save'))
const canUpdate = computed(() => bizMode.value || isAuth('sys:dict:update'))
const canDelete = computed(() => bizMode.value || isAuth('sys:dict:delete'))

/** 业务枚举字典 type（与 server DictEnumService / 种子一致；类型名尽量中文好认） */
const BUSINESS_DICT_TYPES = [
  { type: '活动类型', label: '活动类型' },
  { type: '岗位分类', label: '岗位分类' },
  { type: '菜品分类', label: '菜品分类' },
  { type: '餐次', label: '餐次' },
  { type: '邻里分类', label: '邻里分类' },
  { type: '积分商品分类', label: '积分商品分类' },
  { type: '健康指标类型', label: '健康指标类型' },
  { type: 'repair_type', label: '报修类型' },
  { type: 'express_company', label: '快递公司' },
]
const initialForm = { name: '', type: '', code: '', value: '', orderNum: 0, remark: '' }
const form = reactive({ ...initialForm })
const rules = {
  name: [{ required: true, message: '请输入字典名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择分类', trigger: 'change' }],
  value: [{ required: true, message: '请输入字典值', trigger: 'blur' }],
}

async function loadData() {
  loading.value = true
  try {
    const data = await getDictPage({
      page: pageNum.value,
      limit: pageSize.value,
      keyword: filters.keyword,
      type: filters.type,
    })
    tableData.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function syncTypeQuery(type) {
  if (!bizMode.value) return
  const next = type || undefined
  if (String(route.query.type || '') === String(next || '')) return
  router.replace({ query: { ...route.query, type: next } })
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, {
    keyword: '',
    type: bizMode.value ? DEFAULT_BIZ_TYPE : '',
  })
  pageNum.value = 1
  syncTypeQuery(filters.type)
  loadData()
}

function filterByBusinessType(type) {
  filters.type = type
  pageNum.value = 1
  syncTypeQuery(type)
  loadData()
}

function openCreate() {
  editingId.value = null
  resetFormModel(form, initialForm)
  if (filters.type) {
    form.type = filters.type
    const hit = BUSINESS_DICT_TYPES.find((item) => item.type === filters.type)
    if (hit) form.remark = hit.label
  }
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  patchFormModel(form, row, initialForm)
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  if (!form.name) form.name = form.value
  // 字典码默认跟字典值一致，避免运营手填编码
  if (!String(form.code || '').trim()) {
    form.code = String(form.value || form.name || '').trim()
  }
  dialogLoading.value = true
  try {
    if (editingId.value) await updateDictApi({ ...form, id: editingId.value })
    else await createDictApi(form)
    showSuccess(editingId.value ? '已更新' : '已新增')
    dialogVisible.value = false
    loadData()
  } finally {
    dialogLoading.value = false
  }
}

async function handleDelete(row) {
  await confirmAction(`确认删除“${row.name}”吗？`)
  await deleteDictApi([row.id])
  showSuccess('已删除')
  loadData()
}

onMounted(() => {
  if (bizMode.value && !filters.type) filters.type = DEFAULT_BIZ_TYPE
  loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>{{ pageTitle }}</strong>
        <el-button v-if="canSave" type="primary" @click="openCreate">新增</el-button>
      </div>
    </template>
    <el-alert type="info" show-icon :closable="false" class="dict-tip">
      <template v-if="bizMode">
        在这里维护社区业务选项：岗位分类、报修类型、活动类型、邻里分类、菜品分类、餐次、积分商品分类、健康指标类型、快递公司。
        先点分类，再新增；填「字典值」（用户看到的名字）。
        健康指标类型请额外填写「字典码」（如 blood_pressure），与业务存库码一致。
      </template>
      <template v-else>
        平台统一字典：活动类型、岗位分类、菜品分类、餐次、邻里分类、积分商品分类、健康指标类型、报修类型、快递公司。
        岗位分类请点下方「岗位分类」筛选后新增（type 填 <code>岗位分类</code>）；
        健康指标类型字典码用英文（如 <code>blood_pressure</code>）；
        报修类型请点「报修类型」筛选后新增（type 填 <code>repair_type</code>）。
        报修/快递仍用英文 type（兼容旧数据）。
      </template>
    </el-alert>
    <div class="preset-row">
      <span>{{ bizMode ? '选择分类：' : '业务字典快捷筛选：' }}</span>
      <el-button
        v-for="item in BUSINESS_DICT_TYPES"
        :key="item.type"
        size="small"
        :type="filters.type === item.type ? 'primary' : 'default'"
        @click="filterByBusinessType(item.type)"
      >
        {{ bizMode ? item.label : `${item.label}（${item.type}）` }}
      </el-button>
      <el-button v-if="filters.type && !bizMode" size="small" link @click="handleReset">清除筛选</el-button>
    </div>
    <el-form :inline="true" class="search-grid">
      <el-form-item label="关键词">
        <el-input v-model="filters.keyword" clearable placeholder="名称" />
      </el-form-item>
      <el-form-item v-if="!bizMode" label="类型">
        <el-input v-model="filters.type" clearable placeholder="字典类型" />
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="name" label="字典名称" min-width="140" />
      <el-table-column v-if="!bizMode" prop="type" label="字典类型" min-width="140" />
      <el-table-column prop="code" label="字典码" min-width="140" />
      <el-table-column prop="value" label="字典值" min-width="120" />
      <el-table-column prop="orderNum" label="排序" min-width="80" />
      <el-table-column prop="remark" label="备注" min-width="180" />
      <el-table-column label="操作" min-width="150" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button v-if="canUpdate" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="canDelete" link type="danger" @click="handleDelete(row)">删除</el-button>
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
    <AppDialog v-model="dialogVisible" :title="editingId ? '编辑' : '新增'" :loading="dialogLoading" @confirm="handleSubmit">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="字典名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="所属分类" prop="type">
          <el-select
            v-model="form.type"
            filterable
            :allow-create="!bizMode"
            default-first-option
            placeholder="选择分类"
            style="width: 100%"
          >
            <el-option v-for="item in BUSINESS_DICT_TYPES" :key="item.type" :label="item.label" :value="item.type" />
          </el-select>
        </el-form-item>
        <el-form-item label="字典值" prop="value">
          <el-input v-model="form.value" placeholder="用户看到的名称，如 血压 / 家政" />
        </el-form-item>
        <el-form-item label="字典码">
          <el-input
            v-model="form.code"
            placeholder="业务存库码，如 blood_pressure；空则跟字典值相同"
          />
        </el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.orderNum" :min="0" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="3" /></el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.dict-tip {
  margin-bottom: 12px;
}
.dict-tip code {
  font-size: 12px;
}
.preset-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}
</style>

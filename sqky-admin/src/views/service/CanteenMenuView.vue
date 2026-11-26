<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import RichHtmlEditor from '@/components/common/RichHtmlEditor.vue'
import TableImage from '@/components/common/TableImage.vue'
import { canteenDishApi } from '@/api/modules/canteen'
import { communityApi } from '@/api/modules/community-base'
import { listDictByType } from '@/api/modules/dicts'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

const MEAL_OPTIONS = ref([
  { label: '早餐', value: 'breakfast' },
  { label: '午餐', value: 'lunch' },
  { label: '晚餐', value: 'dinner' },
])
const CATEGORY_OPTIONS = ref([
  { label: '热菜', value: 'hot' },
  { label: '凉菜', value: 'cold' },
  { label: '主食', value: 'staple' },
  { label: '汤品', value: 'soup' },
])

const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const editingId = ref(null)
const communityOptions = ref([])
const filters = reactive({ name: '', category: '', mealType: '', status: '', communityId: '' })
const form = reactive({
  name: '',
  subtitle: '',
  category: 'hot',
  mealType: 'lunch',
  price: 0,
  originPrice: 0,
  coverImage: '',
  images: '[]',
  tags: '[]',
  nutrition: '[]',
  detail: '',
  communityId: null,
  status: 1,
  sort: 0,
})
const tagsText = ref('')
const nutritionText = ref('')
const rules = {
  name: [{ required: true, message: '请输入菜品名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  mealType: [{ required: true, message: '请选择餐次', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  communityId: [{ required: true, message: '请选择所属社区', trigger: 'change' }],
}

const imagesModel = computed({
  get() {
    try {
      const arr = JSON.parse(form.images || '[]')
      return Array.isArray(arr) ? arr.filter(Boolean).join(',') : ''
    } catch {
      return ''
    }
  },
  set(v) {
    const arr = String(v || '')
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean)
    form.images = JSON.stringify(arr)
  },
})

function mealLabel(v) {
  return MEAL_OPTIONS.value.find((i) => i.value === v)?.label || v || '-'
}
function categoryLabel(v) {
  return CATEGORY_OPTIONS.value.find((i) => i.value === v)?.label || v || '-'
}
function communityLabel(id) {
  if (id == null || id === '') return '-'
  const hit = communityOptions.value.find((c) => Number(c.id) === Number(id))
  return hit?.communityName || hit?.name || `社区#${id}`
}

function parseJsonArray(raw) {
  if (!raw) return []
  if (Array.isArray(raw)) return raw
  try {
    const parsed = JSON.parse(raw)
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
}

function syncTagFieldsFromForm() {
  tagsText.value = parseJsonArray(form.tags).map(String).filter(Boolean).join('、')
  const nuts = parseJsonArray(form.nutrition)
  nutritionText.value = nuts
    .map((n) => {
      if (!n || typeof n !== 'object') return ''
      return [n.name, n.value, n.unit].filter((x) => x != null && x !== '').join(',')
    })
    .filter(Boolean)
    .join('\n')
}

function applyTagFieldsToForm() {
  const tags = String(tagsText.value || '')
    .split(/[,，、]/)
    .map((s) => s.trim())
    .filter(Boolean)
  form.tags = JSON.stringify(tags)
  const nutrition = String(nutritionText.value || '')
    .split('\n')
    .map((line) => line.trim())
    .filter(Boolean)
    .map((line) => {
      const parts = line.split(/[,，]/).map((s) => s.trim())
      return {
        name: parts[0] || '',
        value: parts[1] || '',
        unit: parts[2] || '',
      }
    })
    .filter((n) => n.name)
  form.nutrition = JSON.stringify(nutrition)
}

async function loadCommunityOptions() {
  try {
    const data = await communityApi.page({ page: 1, limit: 500, status: 1 })
    communityOptions.value = data.list || []
  } catch (e) {
    communityOptions.value = []
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await canteenDishApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      name: filters.name || undefined,
      category: filters.category || undefined,
      mealType: filters.mealType || undefined,
      status: filters.status === '' ? undefined : Number(filters.status),
      communityId: filters.communityId === '' ? undefined : Number(filters.communityId),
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
  Object.assign(filters, { name: '', category: '', mealType: '', status: '', communityId: '' })
  pageNum.value = 1
  loadData()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    name: '',
    subtitle: '',
    category: 'hot',
    mealType: 'lunch',
    price: 0,
    originPrice: 0,
    coverImage: '',
    images: '[]',
    tags: '[]',
    nutrition: '[]',
    detail: '',
    communityId: null,
    status: 1,
    sort: 0,
  })
  syncTagFieldsFromForm()
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    Object.assign(form, (await canteenDishApi.info(row.id)) || row)
    if (!form.images) form.images = '[]'
    if (!form.tags) form.tags = '[]'
    if (!form.nutrition) form.nutrition = '[]'
    syncTagFieldsFromForm()
  } catch (error) {
    showError(error?.msg || error?.message || '加载失败')
    dialogVisible.value = false
  } finally {
    dialogLoading.value = false
  }
}

async function submitForm() {
  if (!(await validateForm(formRef))) return
  applyTagFieldsToForm()
  dialogLoading.value = true
  try {
    const payload = {
      ...form,
      communityId: form.communityId == null || form.communityId === '' ? null : Number(form.communityId),
    }
    if (editingId.value) await canteenDishApi.update({ ...payload, id: editingId.value })
    else await canteenDishApi.save(payload)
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
  await confirmAction('确认下架该菜品吗？')
  await canteenDishApi.delete({ id: row.id })
  showSuccess('已下架')
  await loadData()
}

onMounted(async () => {
  try {
    const [meals, dishes] = await Promise.all([
      listDictByType('餐次'),
      listDictByType('菜品分类'),
    ])
    if (meals?.length) MEAL_OPTIONS.value = meals
    if (dishes?.length) CATEGORY_OPTIONS.value = dishes
  } catch (e) {}
  await loadCommunityOptions()
  loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>食堂菜品库</strong>
        <el-button type="primary" @click="openCreate">新增菜品</el-button>
      </div>
    </template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="菜品名称"><el-input v-model="filters.name" clearable /></el-form-item>
      <el-form-item label="分类">
        <el-select v-model="filters.category" clearable style="width: 120px">
          <el-option v-for="o in CATEGORY_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="默认餐次">
        <el-select v-model="filters.mealType" clearable style="width: 120px">
          <el-option v-for="o in MEAL_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="所属社区">
        <el-select v-model="filters.communityId" clearable filterable placeholder="全部" style="width: 160px">
          <el-option
            v-for="c in communityOptions"
            :key="c.id"
            :label="c.communityName || c.name"
            :value="c.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable style="width: 110px">
          <el-option label="上架" :value="1" />
          <el-option label="下架" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column label="封面" width="88">
        <template #default="{ row }"><TableImage :src="row.coverImage" :size="48" /></template>
      </el-table-column>
      <el-table-column prop="name" label="菜品名称" min-width="120" />
      <el-table-column label="分类" width="100">
        <template #default="{ row }">{{ categoryLabel(row.category) }}</template>
      </el-table-column>
      <el-table-column label="默认餐次" width="100">
        <template #default="{ row }">{{ mealLabel(row.mealType) }}</template>
      </el-table-column>
      <el-table-column label="所属社区" min-width="120">
        <template #default="{ row }">{{ communityLabel(row.communityId) }}</template>
      </el-table-column>
      <el-table-column prop="price" label="售价" width="90" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">{{ row.status === 1 ? '上架' : '下架' }}</template>
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="removeRow(row)">下架</el-button>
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
      :title="editingId ? '编辑菜品' : '新增菜品'"
      width="760px"
      :loading="dialogLoading"
      @confirm="submitForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="菜品名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="副标题"><el-input v-model="form.subtitle" /></el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" style="width: 100%">
            <el-option v-for="o in CATEGORY_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="默认餐次" prop="mealType">
          <el-select v-model="form.mealType" placeholder="选择餐次" style="width: 100%">
            <el-option v-for="o in MEAL_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属社区" prop="communityId">
          <el-select v-model="form.communityId" filterable placeholder="选择社区（居民端按社区可见）" style="width: 100%">
            <el-option
              v-for="c in communityOptions"
              :key="c.id"
              :label="c.communityName || c.name"
              :value="c.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="售价" prop="price"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="原价"><el-input-number v-model="form.originPrice" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="封面图"><ImageUpload v-model="form.coverImage" /></el-form-item>
        <el-form-item label="轮播图">
          <ImageUpload v-model="imagesModel" multiple :limit="9" tip="居民端菜品详情轮播，可多张" />
        </el-form-item>
        <el-form-item label="标签">
          <el-input v-model="tagsText" placeholder="如：低脂、高蛋白，用顿号或逗号分隔" />
          <div class="form-tip">对应居民端菜品标签展示</div>
        </el-form-item>
        <el-form-item label="营养成分">
          <el-input
            v-model="nutritionText"
            type="textarea"
            :rows="4"
            placeholder="每行一项：名称,数值,单位&#10;如：热量,320,kcal"
          />
          <div class="form-tip">对应居民端「营养成分」区块</div>
        </el-form-item>
        <el-form-item label="详情">
          <RichHtmlEditor v-model="form.detail" placeholder="菜品详情，支持排版" :min-height="160" />
        </el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.filter-form { margin-bottom: 12px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.form-tip { margin-top: 4px; color: var(--el-text-color-secondary); font-size: 12px; }
</style>

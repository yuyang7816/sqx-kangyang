<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { canteenDailyMenuApi, canteenDishApi } from '@/api/modules/canteen'
import { communityApi } from '@/api/modules/community-base'
import { listDictByType } from '@/api/modules/dicts'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

const MEAL_OPTIONS = ref([
  { label: '早餐', value: 'breakfast' },
  { label: '午餐', value: 'lunch' },
  { label: '晚餐', value: 'dinner' },
])

const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const tableData = ref([])
const dishOptions = ref([])
const communityOptions = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const today = new Date().toISOString().slice(0, 10)
const filters = reactive({ menuDate: today, mealType: 'lunch', communityId: '', status: '' })
const form = reactive({
  communityId: null,
  menuDate: today,
  mealType: 'lunch',
  dishId: null,
  soldOut: 0,
  sort: 0,
})
const rules = {
  communityId: [{ required: true, message: '请选择所属社区', trigger: 'change' }],
  menuDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
  mealType: [{ required: true, message: '请选择餐次', trigger: 'change' }],
  dishId: [{ required: true, message: '请选择菜品', trigger: 'change' }],
}

const formDishOptions = computed(() => {
  if (form.communityId == null || form.communityId === '') return dishOptions.value
  return dishOptions.value.filter((d) => Number(d.communityId) === Number(form.communityId))
})

function mealLabel(v) {
  return MEAL_OPTIONS.value.find((i) => i.value === v)?.label || v || '-'
}

function communityLabel(id) {
  if (id == null || id === '') return '-'
  const hit = communityOptions.value.find((c) => Number(c.id) === Number(id))
  return hit?.communityName || hit?.name || `社区#${id}`
}

async function loadCommunityOptions() {
  try {
    const data = await communityApi.page({ page: 1, limit: 500, status: 1 })
    communityOptions.value = data.list || []
  } catch (_) {
    communityOptions.value = []
  }
}

async function loadDishOptions() {
  try {
    const data = await canteenDishApi.page({ page: 1, limit: 500, status: 1 })
    dishOptions.value = data.list || []
  } catch (_) {
    dishOptions.value = []
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await canteenDailyMenuApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      menuDate: filters.menuDate || undefined,
      mealType: filters.mealType || undefined,
      communityId: filters.communityId === '' ? undefined : Number(filters.communityId),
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
  Object.assign(filters, { menuDate: today, mealType: 'lunch', communityId: '', status: '' })
  pageNum.value = 1
  loadData()
}

function openCreate() {
  Object.assign(form, {
    communityId: filters.communityId === '' ? null : Number(filters.communityId),
    menuDate: filters.menuDate || today,
    mealType: filters.mealType || 'lunch',
    dishId: null,
    soldOut: 0,
    sort: 0,
  })
  dialogVisible.value = true
}

watch(
  () => form.communityId,
  () => {
    if (
      form.dishId != null &&
      !formDishOptions.value.some((d) => Number(d.id) === Number(form.dishId))
    ) {
      form.dishId = null
    }
  },
)

async function submitForm() {
  if (!(await validateForm(formRef))) return
  dialogLoading.value = true
  try {
    await canteenDailyMenuApi.save({
      ...form,
      communityId: Number(form.communityId),
    })
    showSuccess('排菜成功')
    dialogVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    dialogLoading.value = false
  }
}

async function toggleSoldOut(row) {
  const next = row.soldOut === 1 ? 0 : 1
  await canteenDailyMenuApi.update({ id: row.id, soldOut: next })
  showSuccess(next === 1 ? '已标记售罄' : '已恢复可售')
  await loadData()
}

async function removeRow(row) {
  await confirmAction(`确认移除「${row.dishName || row.dishId}」的排菜吗？`)
  await canteenDailyMenuApi.delete({ id: row.id })
  showSuccess('已移除')
  await loadData()
}

onMounted(async () => {
  try {
    const meals = await listDictByType('餐次')
    if (meals?.length) MEAL_OPTIONS.value = meals
  } catch (e) {}
  await loadCommunityOptions()
  await loadDishOptions()
  await loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>每日排菜</strong>
        <el-button type="primary" @click="openCreate">添加排菜</el-button>
      </div>
    </template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="所属社区">
        <el-select v-model="filters.communityId" clearable filterable placeholder="全部" style="width: 180px">
          <el-option
            v-for="c in communityOptions"
            :key="c.id"
            :label="c.communityName || c.name"
            :value="c.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="供应日期">
        <el-date-picker v-model="filters.menuDate" type="date" value-format="YYYY-MM-DD" clearable />
      </el-form-item>
      <el-form-item label="餐次">
        <el-select v-model="filters.mealType" clearable style="width: 120px">
          <el-option v-for="o in MEAL_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable style="width: 110px">
          <el-option label="启用" :value="1" />
          <el-option label="停用" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column label="所属社区" min-width="140">
        <template #default="{ row }">{{ communityLabel(row.communityId) }}</template>
      </el-table-column>
      <el-table-column prop="menuDate" label="供应日期" width="120" />
      <el-table-column label="餐次" width="90">
        <template #default="{ row }">{{ mealLabel(row.mealType) }}</template>
      </el-table-column>
      <el-table-column prop="dishName" label="菜品名称" min-width="140" />
      <el-table-column prop="price" label="售价" width="90" />
      <el-table-column label="售罄" width="90">
        <template #default="{ row }">{{ row.soldOut === 1 ? '是' : '否' }}</template>
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="toggleSoldOut(row)">
            {{ row.soldOut === 1 ? '恢复可售' : '标记售罄' }}
          </el-button>
          <el-button link type="danger" @click="removeRow(row)">移除</el-button>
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
    <AppDialog v-model="dialogVisible" title="添加排菜" width="520px" :loading="dialogLoading" @confirm="submitForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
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
        <el-form-item label="供应日期" prop="menuDate">
          <el-date-picker v-model="form.menuDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="餐次" prop="mealType">
          <el-select v-model="form.mealType" style="width: 100%">
            <el-option v-for="o in MEAL_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="菜品" prop="dishId">
          <el-select
            v-model="form.dishId"
            filterable
            style="width: 100%"
            :placeholder="form.communityId ? '从该社区菜品库选择' : '请先选择社区'"
            :disabled="!form.communityId"
          >
            <el-option
              v-for="d in formDishOptions"
              :key="d.id"
              :label="`${d.name}（¥${d.price}）`"
              :value="d.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.filter-form { margin-bottom: 12px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import TableImage from '@/components/common/TableImage.vue'
import { serviceItemApi } from '@/api/modules/service-fulfillment'
import { communityApi } from '@/api/modules/community-base'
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
const communityOptions = ref([])
const filters = reactive({ name: '', status: '', communityId: '' })
const form = reactive({
  name: '',
  icon: '',
  price: 0,
  unit: '次',
  durationHours: 1,
  description: '',
  communityId: null,
  status: 1,
  sort: 0,
})
const rules = {
  name: [{ required: true, message: '请输入服务名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入单价', trigger: 'blur' }],
  unit: [{ required: true, message: '请输入计费单位', trigger: 'blur' }],
  communityId: [{ required: true, message: '请选择所属社区', trigger: 'change' }],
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
  } catch (e) {
    communityOptions.value = []
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await serviceItemApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      name: filters.name || undefined,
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
  Object.assign(filters, { name: '', status: '', communityId: '' })
  pageNum.value = 1
  loadData()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    name: '',
    icon: '',
    price: 0,
    unit: '次',
    durationHours: 1,
    description: '',
    communityId: null,
    status: 1,
    sort: 0,
  })
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    Object.assign(form, (await serviceItemApi.info(row.id)) || row)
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
    const payload = {
      ...form,
      communityId: form.communityId == null || form.communityId === '' ? null : Number(form.communityId),
    }
    if (editingId.value) await serviceItemApi.update({ ...payload, id: editingId.value })
    else await serviceItemApi.save(payload)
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
  await confirmAction('确认下架该服务项目吗？')
  await serviceItemApi.delete({ id: row.id })
  showSuccess('已下架')
  await loadData()
}

onMounted(async () => {
  await loadCommunityOptions()
  loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>上门服务项目</strong>
        <el-button type="primary" @click="openCreate">新增</el-button>
      </div>
    </template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="服务名称"><el-input v-model="filters.name" clearable /></el-form-item>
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
      <el-table-column label="图标" width="80">
        <template #default="{ row }"><TableImage :src="row.icon" :size="40" /></template>
      </el-table-column>
      <el-table-column prop="name" label="服务名称" min-width="120" />
      <el-table-column label="所属社区" min-width="120">
        <template #default="{ row }">{{ communityLabel(row.communityId) }}</template>
      </el-table-column>
      <el-table-column prop="price" label="单价" width="90" />
      <el-table-column prop="unit" label="单位" width="80" />
      <el-table-column prop="durationHours" label="时长(h)" width="90" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">{{ row.status === 1 ? '上架' : '下架' }}</template>
      </el-table-column>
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
      :title="editingId ? '编辑服务项目' : '新增服务项目'"
      :loading="dialogLoading"
      @confirm="submitForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="服务名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="图标">
          <ImageUpload v-model="form.icon" tip="居民端服务列表展示的图标" />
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
        <el-form-item label="单价" prop="price"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="计费单位" prop="unit"><el-input v-model="form.unit" /></el-form-item>
        <el-form-item label="服务时长(h)"><el-input-number v-model="form.durationHours" :min="1" /></el-form-item>
        <el-form-item label="服务说明"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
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
</style>

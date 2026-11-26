<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import TableImage from '@/components/common/TableImage.vue'
import { doctorApi } from '@/api/modules/consultation'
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
const filters = reactive({ name: '', dept: '', status: '', communityId: '' })
const form = reactive({
  doctorCode: '',
  name: '',
  title: '',
  dept: '',
  specialty: '',
  avatar: '',
  bindPhone: '',
  communityId: null,
  status: 1,
})
const rules = {
  name: [{ required: true, message: '请输入医生姓名', trigger: 'blur' }],
  communityId: [{ required: true, message: '请选择所属社区', trigger: 'change' }],
  bindPhone: [
    {
      validator: (_rule, value, callback) => {
        const phone = String(value || '').trim()
        if (!phone) {
          callback()
          return
        }
        if (!/^1\d{10}$/.test(phone)) {
          callback(new Error('手机号格式不正确'))
          return
        }
        callback()
      },
      trigger: 'blur',
    },
  ],
}

async function loadCommunityOptions() {
  try {
    const data = await communityApi.page({ page: 1, limit: 500, status: 1 })
    communityOptions.value = data.list || []
  } catch {
    communityOptions.value = []
  }
}

function communityLabel(id) {
  if (id == null || id === '') return '-'
  const hit = communityOptions.value.find((c) => Number(c.id) === Number(id))
  return hit?.communityName || hit?.name || `社区#${id}`
}

async function loadData() {
  loading.value = true
  try {
    const data = await doctorApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      name: filters.name || undefined,
      dept: filters.dept || undefined,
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
  Object.assign(filters, { name: '', dept: '', status: '', communityId: '' })
  pageNum.value = 1
  loadData()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    doctorCode: '',
    name: '',
    title: '',
    dept: '',
    specialty: '',
    avatar: '',
    bindPhone: '',
    communityId: null,
    status: 1,
  })
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    const data = await doctorApi.info(row.id) || row
    Object.assign(form, {
      doctorCode: data.doctorCode || '',
      name: data.name || '',
      title: data.title || '',
      dept: data.dept || '',
      specialty: data.specialty || '',
      avatar: data.avatar || '',
      bindPhone: data.boundUserPhone || '',
      communityId: data.communityId ?? null,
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
  dialogLoading.value = true
  try {
    const phone = String(form.bindPhone || '').trim()
    const payload = {
      id: editingId.value || undefined,
      doctorCode: form.doctorCode || undefined,
      name: form.name,
      title: form.title,
      dept: form.dept,
      specialty: form.specialty,
      avatar: form.avatar,
      bindPhone: phone || null,
      // 清空手机号时显式解绑
      userId: phone ? undefined : null,
      communityId: form.communityId == null || form.communityId === '' ? null : Number(form.communityId),
      status: form.status,
    }
    if (editingId.value) await doctorApi.update(payload)
    else await doctorApi.save(payload)
    showSuccess(phone ? '保存成功（已按手机号绑定/新建账号）' : '保存成功')
    dialogVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    dialogLoading.value = false
  }
}

async function removeRow(row) {
  await confirmAction(`确认删除医生「${row.name}」吗？`)
  await doctorApi.delete({ id: row.id })
  showSuccess('删除成功')
  await loadData()
}

onMounted(async () => {
  await Promise.all([loadCommunityOptions(), loadData()])
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>医生档案</strong>
        <el-button type="primary" @click="openCreate">新增</el-button>
      </div>
    </template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="姓名"><el-input v-model="filters.name" clearable /></el-form-item>
      <el-form-item label="科室"><el-input v-model="filters.dept" clearable /></el-form-item>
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
      <el-table-column label="头像" width="72">
        <template #default="{ row }">
          <TableImage v-if="row.avatar" :src="row.avatar" :size="36" round />
          <el-avatar v-else :size="36">{{ (row.name || '?').slice(0, 1) }}</el-avatar>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="title" label="职称" width="110" />
      <el-table-column prop="dept" label="科室" min-width="120" />
      <el-table-column label="所属社区" min-width="120">
        <template #default="{ row }">{{ communityLabel(row.communityId) }}</template>
      </el-table-column>
      <el-table-column prop="specialty" label="擅长" min-width="160" show-overflow-tooltip />
      <el-table-column label="绑定账号" min-width="180">
        <template #default="{ row }">
          <span v-if="row.userId">{{ row.boundUserName || '-' }}{{ row.boundUserPhone ? ` / ${row.boundUserPhone}` : '' }}</span>
          <span v-else class="muted">未绑定</span>
        </template>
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
    <AppDialog
      v-model="dialogVisible"
      :title="editingId ? '编辑医生' : '新增医生'"
      :loading="dialogLoading"
      width="640px"
      @confirm="submitForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="姓名" prop="name"><el-input v-model="form.name" placeholder="如 王医生" /></el-form-item>
        <el-form-item label="职称"><el-input v-model="form.title" placeholder="如 主任医师" /></el-form-item>
        <el-form-item label="科室"><el-input v-model="form.dept" placeholder="如 社区健康中心" /></el-form-item>
        <el-form-item label="擅长"><el-input v-model="form.specialty" type="textarea" :rows="2" placeholder="擅长领域" /></el-form-item>
        <el-form-item label="头像"><ImageUpload v-model="form.avatar" tip="建议上传方形头像" /></el-form-item>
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
        <el-form-item label="绑定账号" prop="bindPhone">
          <el-input
            v-model="form.bindPhone"
            maxlength="11"
            clearable
            placeholder="填写手机号（用于工作台接诊）"
          />
          <div class="form-tip">与员工一致：系统已有该手机号用户则直接绑定；没有则自动新建 App 账号</div>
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
.muted { color: #999; }
.form-tip { margin-top: 6px; font-size: 12px; color: #999; line-height: 1.4; }
</style>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import {
  deleteAppUserApi,
  getAppUserPage,
  upsertStaffApi,
} from '@/api/modules/app-user'
import { communityApi } from '@/api/modules/community-base'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

const router = useRouter()

const loading = ref(false)
const staffDialogVisible = ref(false)
const staffDialogLoading = ref(false)
const staffFormRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const communityOptions = ref([])

const filters = reactive({
  username: '',
  phone: '',
  status: '',
  communityId: '',
  staffCommunityId: '',
  isServiceStaff: '',
})

const staffForm = reactive({
  phone: '',
  staffCommunityId: null,
  userName: '',
})

const staffRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' },
  ],
  staffCommunityId: [{ required: true, message: '请选择工作社区', trigger: 'change' }],
}

function communityNameOf(id) {
  if (id == null || id === '') return '-'
  const hit = communityOptions.value.find((c) => String(c.id) === String(id))
  return hit?.communityName || `社区#${id}`
}

async function loadCommunities() {
  try {
    const data = await communityApi.page({ page: 1, limit: 500 })
    communityOptions.value = data.list || []
  } catch (_) {
    communityOptions.value = []
  }
}

async function loadData() {
  loading.value = true
  try {
    const params = {
      page: pageNum.value,
      limit: pageSize.value,
      username: filters.username || undefined,
      phone: filters.phone || undefined,
      status: filters.status === '' ? undefined : Number(filters.status),
      communityId: filters.communityId === '' ? undefined : Number(filters.communityId),
      staffCommunityId: filters.staffCommunityId === '' ? undefined : Number(filters.staffCommunityId),
      isServiceStaff: filters.isServiceStaff === '' ? undefined : Number(filters.isServiceStaff),
    }
    const data = await getAppUserPage(params)
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载用户列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, {
    username: '',
    phone: '',
    status: '',
    communityId: '',
    staffCommunityId: '',
    isServiceStaff: '',
  })
  pageNum.value = 1
  loadData()
}

function openAddStaff() {
  Object.assign(staffForm, { phone: '', staffCommunityId: null, userName: '' })
  staffDialogVisible.value = true
}

async function submitStaff() {
  const valid = await validateForm(staffFormRef)
  if (!valid) return
  staffDialogLoading.value = true
  try {
    await upsertStaffApi({
      phone: staffForm.phone.trim(),
      staffCommunityId: staffForm.staffCommunityId,
      userName: staffForm.userName?.trim() || undefined,
    })
    showSuccess('员工已添加/更新，可使用该手机号登录 App 进入员工中心')
    staffDialogVisible.value = false
    filters.isServiceStaff = 1
    pageNum.value = 1
    loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '添加员工失败')
  } finally {
    staffDialogLoading.value = false
  }
}

async function openDetail(row) {
  router.push(`/users/${row.userId}`)
}

async function handleDelete(row) {
  await confirmAction(`确认删除用户「${row.userName || row.phone}」吗？`)
  await deleteAppUserApi({ userId: row.userId })
  showSuccess('用户已删除')
  loadData()
}

onMounted(() => {
  loadCommunities()
  loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>用户管理</strong>
        <el-button type="primary" @click="openAddStaff">添加员工</el-button>
      </div>
    </template>

    <el-form :inline="true" class="search-grid">
        <el-form-item label="用户名">
          <el-input v-model="filters.username" clearable placeholder="模糊搜索" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="filters.phone" clearable placeholder="模糊搜索" />
        </el-form-item>
      <el-form-item label="生活社区">
        <el-select v-model="filters.communityId" clearable filterable placeholder="全部" style="width: 160px">
          <el-option
            v-for="c in communityOptions"
            :key="c.id"
            :label="c.communityName"
            :value="c.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="工作社区">
        <el-select v-model="filters.staffCommunityId" clearable filterable placeholder="全部" style="width: 160px">
          <el-option
            v-for="c in communityOptions"
            :key="`s-${c.id}`"
            :label="c.communityName"
            :value="c.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="员工">
        <el-select v-model="filters.isServiceStaff" clearable placeholder="全部" style="width: 120px">
          <el-option label="仅员工" :value="1" />
          <el-option label="非员工" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item label="账号状态">
        <el-select v-model="filters.status" clearable placeholder="全部">
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无用户">
      <el-table-column prop="userName" label="用户名" min-width="120" />
      <el-table-column prop="phone" label="手机号" min-width="130" />
      <el-table-column prop="realName" label="真实姓名" min-width="100" />
      <el-table-column label="生活社区" min-width="120">
        <template #default="{ row }">
          {{ communityNameOf(row.communityId) }}
        </template>
      </el-table-column>
      <el-table-column label="工作社区" min-width="120">
        <template #default="{ row }">
          {{ row.isServiceStaff ? communityNameOf(row.staffCommunityId) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="履约角色" min-width="140">
        <template #default="{ row }">
          <el-tag v-if="row.isDoctor" size="small" type="success" class="role-tag">医生</el-tag>
          <el-tag v-if="row.isServiceStaff" size="small" type="warning" class="role-tag">员工</el-tag>
          <span v-if="!row.isDoctor && !row.isServiceStaff" class="muted">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="账号状态" min-width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="170" />
      <el-table-column label="操作" min-width="140" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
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

    <AppDialog v-model="staffDialogVisible" title="添加员工" :loading="staffDialogLoading" @confirm="submitStaff">
      <el-form ref="staffFormRef" :model="staffForm" :rules="staffRules" label-width="96px">
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="staffForm.phone" placeholder="员工登录手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="工作社区" prop="staffCommunityId">
          <el-select v-model="staffForm.staffCommunityId" filterable placeholder="选择工作社区" style="width: 100%">
            <el-option
              v-for="c in communityOptions"
              :key="`new-staff-${c.id}`"
              :label="c.communityName"
              :value="c.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="staffForm.userName" placeholder="可选，默认使用手机号" />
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
  gap: 12px;
}
.role-tag { margin-right: 4px; }
.muted { color: #999; }
.form-tip { font-size: 12px; color: #999; line-height: 1.5; }
</style>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import RichHtmlEditor from '@/components/common/RichHtmlEditor.vue'
import { jobApplicationPageApi, jobPostingApi } from '@/api/modules/job'
import { communityApi } from '@/api/modules/community-base'
import { listDictByType } from '@/api/modules/dicts'
import { JOB_APPLY_STATUS_OPTIONS, JOB_STATUS_OPTIONS, SHELF_STATUS_12_OPTIONS, enumLabel } from '@/constants/labels'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const applyDialogVisible = ref(false)
const applyLoading = ref(false)
const formRef = ref()
const tableData = ref([])
const applyData = ref([])
const applyTotal = ref(0)
const applyPageNum = ref(1)
const applyPageSize = ref(10)
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const editingId = ref(null)
const currentJob = ref(null)
const jobCategoryOptions = ref([])
const communityOptions = ref([])

const filters = reactive({
  jobCode: '',
  title: '',
  category: '',
  companyName: '',
  communityId: '',
  status: '',
  state: '',
})

const applyFilters = reactive({
  jobCode: '',
  jobTitle: '',
  userPhone: '',
  status: '',
})

const form = reactive({
  jobCode: '',
  title: '',
  category: '',
  companyName: '',
  salary: '',
  location: '',
  description: '',
  content: '',
  requirements: '',
  contactPhone: '',
  communityId: null,
  status: 1,
  state: 1,
  sort: 0,
})

async function loadData() {
  loading.value = true
  try {
    const data = await jobPostingApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      jobCode: filters.jobCode || undefined,
      title: filters.title || undefined,
      category: filters.category || undefined,
      companyName: filters.companyName || undefined,
      communityId: filters.communityId === '' ? undefined : Number(filters.communityId),
      status: filters.status === '' ? undefined : Number(filters.status),
      state: filters.state === '' ? undefined : Number(filters.state),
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
  Object.assign(filters, {
    jobCode: '',
    title: '',
    category: '',
    companyName: '',
    communityId: '',
    status: '',
    state: '',
  })
  pageNum.value = 1
  loadData()
}

function communityNameOf(communityId) {
  if (communityId == null || communityId === '') return '-'
  const hit = communityOptions.value.find((c) => Number(c.id) === Number(communityId))
  return hit?.communityName || hit?.name || `社区#${communityId}`
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    jobCode: '',
    title: '',
    category: '',
    companyName: '',
    salary: '',
    location: '',
    description: '',
    content: '',
    requirements: '',
    contactPhone: '',
    communityId: null,
    status: 1,
    state: 1,
    sort: 0,
  })
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    const data = await jobPostingApi.info(row.id)
    Object.assign(form, {
      jobCode: data.jobCode || '',
      title: data.title || '',
      category: data.category || '',
      companyName: data.companyName || '',
      salary: data.salary || '',
      location: data.location || '',
      description: data.description || '',
      content: data.content || '',
      requirements: data.requirements || '',
      contactPhone: data.contactPhone || '',
      communityId: data.communityId ?? null,
      status: data.status ?? 1,
      state: data.state ?? 1,
      sort: data.sort ?? 0,
    })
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
    // 与移动端一致：岗位详情优先 content；为空时用简介兜底写入 content
    const content = String(form.content || '').trim() || String(form.description || '').trim()
    const payload = {
      ...form,
      content,
      salaryUnit: '',
    }
    if (editingId.value) {
      await jobPostingApi.update({ ...payload, id: editingId.value })
      showSuccess('更新成功')
    } else {
      await jobPostingApi.save(payload)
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
  await confirmAction('确认删除该岗位吗？')
  await jobPostingApi.delete({ id: row.id })
  showSuccess('删除成功')
  await loadData()
}

function openApplications(row) {
  currentJob.value = row
  applyFilters.jobCode = row.jobCode
  applyPageNum.value = 1
  applyDialogVisible.value = true
  loadApplications()
}

async function loadApplications() {
  applyLoading.value = true
  try {
    const data = await jobApplicationPageApi({
      page: applyPageNum.value,
      limit: applyPageSize.value,
      jobCode: applyFilters.jobCode || undefined,
      jobTitle: applyFilters.jobTitle || undefined,
      userPhone: applyFilters.userPhone || undefined,
      status: applyFilters.status === '' ? undefined : Number(applyFilters.status),
    })
    applyData.value = data.list
    applyTotal.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载投递记录失败')
  } finally {
    applyLoading.value = false
  }
}

async function loadCommunityOptions() {
  try {
    const data = await communityApi.page({ page: 1, limit: 500, status: 1 })
    communityOptions.value = data.list || []
  } catch (e) {
    communityOptions.value = []
  }
}

onMounted(async () => {
  try {
    jobCategoryOptions.value = await listDictByType('岗位分类')
  } catch (e) {
    jobCategoryOptions.value = []
  }
  await loadCommunityOptions()
  loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>岗位管理</strong>
        <el-button type="primary" @click="openCreate">新增岗位</el-button>
      </div>
    </template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="岗位名称">
        <el-input v-model="filters.title" clearable placeholder="名称" />
      </el-form-item>
      <el-form-item label="岗位分类">
        <el-select v-model="filters.category" clearable placeholder="全部" style="width: 140px">
          <el-option v-for="o in jobCategoryOptions" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="公司名称">
        <el-input v-model="filters.companyName" clearable placeholder="公司" />
      </el-form-item>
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
      <el-form-item label="招聘状态">
        <el-select v-model="filters.status" clearable placeholder="全部" style="width: 110px">
          <el-option label="招聘中" :value="1" />
          <el-option label="已停招" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="title" label="岗位名称" min-width="140" />
      <el-table-column prop="category" label="分类" width="100" />
      <el-table-column prop="companyName" label="公司" min-width="140" />
      <el-table-column label="所属社区" min-width="140">
        <template #default="{ row }">{{ communityNameOf(row.communityId) }}</template>
      </el-table-column>
      <el-table-column prop="salary" label="薪资" width="100" />
      <el-table-column prop="location" label="地点" min-width="120" />
      <el-table-column prop="applyCount" label="投递数" width="90" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">{{ enumLabel(JOB_STATUS_OPTIONS, row.status) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="220" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openApplications(row)">投递记录</el-button>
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

    <AppDialog v-model="dialogVisible" :title="editingId ? '编辑岗位' : '新增岗位'" :loading="dialogLoading" width="760px" @confirm="submitForm">
      <el-form ref="formRef" :model="form" label-width="110px">
        <el-form-item label="岗位名称" prop="title" :rules="[{ required: true, message: '请输入岗位名称' }]">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="岗位分类" prop="category" :rules="[{ required: true, message: '请选择分类' }]">
          <el-select v-model="form.category" placeholder="请选择" style="width: 100%">
            <el-option v-for="o in jobCategoryOptions" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="公司名称" prop="companyName" :rules="[{ required: true, message: '请输入公司' }]">
          <el-input v-model="form.companyName" />
        </el-form-item>
        <el-form-item label="薪资">
          <el-input v-model="form.salary" placeholder="如 3000-5000 或 面议" />
        </el-form-item>
        <el-form-item label="工作地点">
          <el-input v-model="form.location" />
        </el-form-item>
        <el-form-item label="岗位简介">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="列表摘要；详情为空时也会作为岗位详情展示" />
        </el-form-item>
        <el-form-item label="岗位详情">
          <RichHtmlEditor v-model="form.content" placeholder="居民端「岗位详情」展示内容" :min-height="160" />
        </el-form-item>
        <el-form-item label="任职要求">
          <RichHtmlEditor v-model="form.requirements" placeholder="居民端「任职要求」展示内容" :min-height="140" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.contactPhone" />
        </el-form-item>
        <el-form-item
          label="所属社区"
          prop="communityId"
          :rules="[{ required: true, message: '请选择所属社区' }]"
        >
          <el-select v-model="form.communityId" filterable placeholder="选择社区（居民端按社区可见）" style="width: 100%">
            <el-option
              v-for="c in communityOptions"
              :key="c.id"
              :label="c.communityName || c.name"
              :value="c.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="editingId" label="招聘状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option v-for="o in JOB_STATUS_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="editingId" label="上架状态">
          <el-select v-model="form.state" style="width: 100%">
            <el-option v-for="o in SHELF_STATUS_12_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
      </el-form>
    </AppDialog>

    <AppDialog v-model="applyDialogVisible" :title="`投递记录 - ${currentJob?.title || ''}`" :show-footer="false" width="860px">
      <el-form inline class="filter-form" @submit.prevent="applyPageNum = 1; loadApplications()">
        <el-form-item label="手机号">
          <el-input v-model="applyFilters.userPhone" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" native-type="submit">查询</el-button>
        </el-form-item>
      </el-form>
      <el-table v-loading="applyLoading" :data="applyData" border>
        <el-table-column prop="jobTitle" label="岗位名称" min-width="140" />
        <el-table-column prop="userName" label="姓名" width="110" />
        <el-table-column prop="userPhone" label="手机号" width="130" />
        <el-table-column prop="intro" label="自我介绍" min-width="180" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">{{ enumLabel(JOB_APPLY_STATUS_OPTIONS, row.status) }}</template>
        </el-table-column>
        <el-table-column prop="applyTime" label="投递时间" min-width="170" />
      </el-table>
      <BasePagination
        :current-page="applyPageNum"
        :page-size="applyPageSize"
        :total="applyTotal"
        @update:current-page="applyPageNum = $event; loadApplications()"
        @update:page-size="applyPageSize = $event; applyPageNum = 1; loadApplications()"
      />
    </AppDialog>
  </el-card>
</template>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.filter-form {
  margin-bottom: 12px;
}
</style>

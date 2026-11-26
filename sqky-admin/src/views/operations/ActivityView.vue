<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import RichHtmlEditor from '@/components/common/RichHtmlEditor.vue'
import TableImage from '@/components/common/TableImage.vue'
import { activityApi, activityEndApi, activityRegistrationsApi } from '@/api/modules/activity'
import { communityApi } from '@/api/modules/community-base'
import { listDictByType } from '@/api/modules/dicts'
import { ACTIVITY_REG_STATUS_OPTIONS, enumLabel } from '@/constants/labels'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

const loading = ref(false)
const regLoading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const regDialogVisible = ref(false)
const formRef = ref()
const tableData = ref([])
const regData = ref([])
const regTotal = ref(0)
const regPageNum = ref(1)
const regPageSize = ref(10)
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const editingId = ref(null)
const currentActivity = ref(null)
const communityOptions = ref([])
const activityTypeOptions = ref([])

const filters = reactive({
  activityCode: '',
  title: '',
  activityType: '',
  status: '',
  homeRecommend: '',
  state: '',
  communityId: '',
})

const form = reactive({
  activityCode: '',
  title: '',
  cover: '',
  activityType: '',
  description: '',
  content: '',
  startTime: '',
  endTime: '',
  location: '',
  organizer: '',
  communityId: null,
  maxCount: 0,
  status: 1,
  homeRecommend: 0,
  sort: 0,
  state: 1,
})

const regFilters = reactive({
  activityCode: '',
  activityTitle: '',
  userPhone: '',
})

function communityName(id) {
  if (id == null || id === '') return '未绑定社区'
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
    const data = await activityApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      activityCode: filters.activityCode || undefined,
      title: filters.title || undefined,
      activityType: filters.activityType || undefined,
      status: filters.status === '' ? undefined : Number(filters.status),
      homeRecommend: filters.homeRecommend === '' ? undefined : Number(filters.homeRecommend),
      state: filters.state === '' ? undefined : Number(filters.state),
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
  Object.assign(filters, {
    activityCode: '', title: '', activityType: '', status: '', homeRecommend: '', state: '', communityId: '',
  })
  pageNum.value = 1
  loadData()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    activityCode: '',
    title: '',
    cover: '',
    activityType: '',
    description: '',
    content: '',
    startTime: '',
    endTime: '',
    location: '',
    organizer: '',
    communityId: null,
    maxCount: 0,
    status: 1,
    homeRecommend: 0,
    sort: 0,
    state: 1,
  })
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    const data = await activityApi.info(row.id)
    Object.assign(form, data)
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
    const payload = {
      ...form,
      communityId: form.communityId === '' || form.communityId == null ? null : Number(form.communityId),
    }
    if (editingId.value) {
      await activityApi.update({ ...payload, id: editingId.value })
      showSuccess('更新成功')
    } else {
      await activityApi.save(payload)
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
  await confirmAction('确认删除该活动吗？')
  await activityApi.delete({ id: row.id })
  showSuccess('删除成功')
  await loadData()
}

async function endRow(row) {
  await confirmAction(`确认结束活动「${row.title || ''}」吗？结束后将无法继续报名。`)
  await activityEndApi({ id: row.id })
  showSuccess('已结束活动')
  await loadData()
}

function openRegistrations(row) {
  currentActivity.value = row
  regFilters.activityCode = row.activityCode
  regFilters.activityTitle = ''
  regFilters.userPhone = ''
  regPageNum.value = 1
  regDialogVisible.value = true
  loadRegistrations()
}

async function loadRegistrations() {
  regLoading.value = true
  try {
    const data = await activityRegistrationsApi({
      page: regPageNum.value,
      limit: regPageSize.value,
      activityCode: regFilters.activityCode || undefined,
      activityTitle: regFilters.activityTitle || undefined,
      userPhone: regFilters.userPhone || undefined,
    })
    regData.value = data.list
    regTotal.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载报名名单失败')
  } finally {
    regLoading.value = false
  }
}

onMounted(async () => {
  await loadCommunityOptions()
  try {
    activityTypeOptions.value = await listDictByType('活动类型')
  } catch (e) {
    activityTypeOptions.value = []
  }
  loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>社区活动管理</strong>
        <el-button type="primary" @click="openCreate">新增活动</el-button>
      </div>
    </template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="活动标题">
        <el-input v-model="filters.title" clearable placeholder="标题" />
      </el-form-item>
      <el-form-item label="活动类型">
        <el-select v-model="filters.activityType" clearable placeholder="全部" style="width: 140px">
          <el-option v-for="o in activityTypeOptions" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="活动状态">
        <el-select v-model="filters.status" clearable placeholder="全部" style="width: 120px">
          <el-option label="报名中" :value="1" />
          <el-option label="名额紧张" :value="2" />
          <el-option label="已结束" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item label="热门活动">
        <el-select v-model="filters.homeRecommend" clearable placeholder="全部" style="width: 100px">
          <el-option label="是" :value="1" />
          <el-option label="否" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item label="上架状态">
        <el-select v-model="filters.state" clearable placeholder="全部" style="width: 100px">
          <el-option label="上架" :value="1" />
          <el-option label="下架" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="所属社区">
        <el-select v-model="filters.communityId" clearable filterable placeholder="全部" style="width: 160px">
          <el-option v-for="c in communityOptions" :key="c.id" :label="c.communityName || c.name" :value="c.id" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column label="封面" width="88">
        <template #default="{ row }"><TableImage :src="row.cover" :size="48" /></template>
      </el-table-column>
      <el-table-column prop="title" label="活动标题" min-width="160" />
      <el-table-column label="所属社区" min-width="120">
        <template #default="{ row }">{{ communityName(row.communityId) }}</template>
      </el-table-column>
      <el-table-column prop="activityType" label="类型" width="100" />
      <el-table-column prop="startTime" label="开始时间" min-width="170" />
      <el-table-column prop="endTime" label="结束时间" min-width="170" />
      <el-table-column prop="location" label="地点" min-width="120" />
      <el-table-column prop="registeredCount" label="已报名" width="90" />
      <el-table-column prop="status" label="活动状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 3 ? 'info' : row.status === 2 ? 'warning' : 'success'">
            {{ row.status === 3 ? '已结束' : row.status === 2 ? '名额紧张' : '报名中' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="homeRecommend" label="热门活动" width="100">
        <template #default="{ row }">
          <el-tag :type="row.homeRecommend === 1 ? 'success' : 'info'">{{ row.homeRecommend === 1 ? '是' : '否' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="state" label="上架" width="80">
        <template #default="{ row }">
          <el-tag :type="row.state === 1 ? 'success' : 'info'">{{ row.state === 1 ? '上架' : '下架' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="280" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openRegistrations(row)">报名名单</el-button>
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="row.status !== 3" link type="warning" @click="endRow(row)">结束</el-button>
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

    <AppDialog v-model="dialogVisible" :title="editingId ? '编辑活动' : '新增活动'" :loading="dialogLoading" width="760px" @confirm="submitForm">
      <el-form ref="formRef" :model="form" label-width="110px">
        <el-form-item label="活动标题" prop="title" :rules="[{ required: true, message: '请输入活动标题' }]">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="封面图">
          <ImageUpload v-model="form.cover" />
        </el-form-item>
        <el-form-item label="活动类型">
          <el-select v-model="form.activityType" clearable placeholder="请选择" style="width: 100%">
            <el-option v-for="o in activityTypeOptions" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="详情">
          <RichHtmlEditor v-model="form.content" placeholder="活动详情，支持排版" :min-height="180" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime" :rules="[{ required: true, message: '请选择开始时间' }]">
          <el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime" :rules="[{ required: true, message: '请选择结束时间' }]">
          <el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="活动地点">
          <el-input v-model="form.location" />
        </el-form-item>
        <el-form-item label="组织方">
          <el-input v-model="form.organizer" />
        </el-form-item>
        <el-form-item
          label="所属社区"
          prop="communityId"
          :rules="[{ required: true, message: '请选择所属社区' }]"
        >
          <el-select v-model="form.communityId" filterable placeholder="选择社区（员工端同社区可见可操作）" style="width: 100%">
            <el-option v-for="c in communityOptions" :key="c.id" :label="c.communityName || c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="最大名额">
          <el-input-number v-model="form.maxCount" :min="0" />
        </el-form-item>
        <el-form-item label="活动状态">
          <el-select v-model="form.status">
            <el-option label="报名中" :value="1" />
            <el-option label="名额紧张" :value="2" />
            <el-option label="已结束" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="首页推荐">
          <el-select v-model="form.homeRecommend">
            <el-option label="否" :value="0" />
            <el-option label="是" :value="1" />
          </el-select>
          <div class="form-tip">推荐后会出现在居民端首页活动推荐</div>
        </el-form-item>
        <el-form-item label="上架状态">
          <el-select v-model="form.state">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
      </el-form>
    </AppDialog>

    <AppDialog v-model="regDialogVisible" :title="`报名名单 - ${currentActivity?.title || ''}`" :show-footer="false" width="860px">
      <el-form inline class="filter-form" @submit.prevent="regPageNum = 1; loadRegistrations()">
        <el-form-item label="活动标题">
          <el-input v-model="regFilters.activityTitle" clearable />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="regFilters.userPhone" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" native-type="submit">查询</el-button>
        </el-form-item>
      </el-form>
      <el-table v-loading="regLoading" :data="regData" border>
        <el-table-column prop="activityTitle" label="活动标题" min-width="160" />
        <el-table-column prop="userName" label="用户姓名" width="120" />
        <el-table-column prop="userPhone" label="手机号" width="130" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">{{ enumLabel(ACTIVITY_REG_STATUS_OPTIONS, row.status) }}</template>
        </el-table-column>
        <el-table-column prop="registerTime" label="报名时间" min-width="170" />
      </el-table>
      <BasePagination
        :current-page="regPageNum"
        :page-size="regPageSize"
        :total="regTotal"
        @update:current-page="regPageNum = $event; loadRegistrations()"
        @update:page-size="regPageSize = $event; regPageNum = 1; loadRegistrations()"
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
.form-tip {
  margin-top: 4px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
</style>

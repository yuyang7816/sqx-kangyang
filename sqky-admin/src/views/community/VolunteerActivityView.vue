<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import RichHtmlEditor from '@/components/common/RichHtmlEditor.vue'
import TableImage from '@/components/common/TableImage.vue'
import {
  volunteerActivityApi,
  volunteerActivityEndApi,
  volunteerApplyPageApi,
  volunteerCheckinApi,
} from '@/api/modules/volunteer'
import { communityApi } from '@/api/modules/community-base'
import { getSystemConfigListApi } from '@/api/modules/system-config'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const applyDialogVisible = ref(false)
const checkinDialogVisible = ref(false)
const checkinDialogLoading = ref(false)
const formRef = ref()
const checkinFormRef = ref()
const tableData = ref([])
const applyData = ref([])
const applyTotal = ref(0)
const applyPageNum = ref(1)
const applyPageSize = ref(10)
const applyLoading = ref(false)
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const editingId = ref(null)
const currentActivity = ref(null)
const communityOptions = ref([])
/** sys_config.biz_volunteer_points_rate，默认 10 */
const pointsPerHour = ref(10)

const filters = reactive({
  activityCode: '',
  title: '',
  status: '',
  state: '',
  communityId: '',
})

const applyFilters = reactive({
  activityCode: '',
  activityTitle: '',
  userPhone: '',
  checkinStatus: '',
})

const form = reactive({
  activityCode: '',
  title: '',
  cover: '',
  description: '',
  content: '',
  startTime: '',
  endTime: '',
  location: '',
  organizer: '',
  communityId: null,
  serviceHours: 0,
  maxCount: 0,
  sort: 0,
  state: 1,
})

const checkinForm = reactive({ checkinCode: '' })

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

async function loadPointsRate() {
  try {
    const list = await getSystemConfigListApi({})
    const hit = (list || []).find((c) => c.paramKey === 'biz_volunteer_points_rate')
    const val = Number(hit?.paramValue)
    if (val > 0) pointsPerHour.value = val
  } catch (e) {
    /* keep default */
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await volunteerActivityApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      activityCode: filters.activityCode || undefined,
      title: filters.title || undefined,
      status: filters.status === '' ? undefined : Number(filters.status),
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
  Object.assign(filters, { activityCode: '', title: '', status: '', state: '', communityId: '' })
  pageNum.value = 1
  loadData()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    activityCode: '',
    title: '',
    cover: '',
    description: '',
    content: '',
    startTime: '',
    endTime: '',
    location: '',
    organizer: '',
    communityId: null,
    serviceHours: 0,
    maxCount: 0,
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
    const data = await volunteerActivityApi.info(row.id)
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
      await volunteerActivityApi.update({ ...payload, id: editingId.value })
      showSuccess('更新成功')
    } else {
      await volunteerActivityApi.save(payload)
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
  await confirmAction('确认删除该志愿活动吗？')
  await volunteerActivityApi.delete({ id: row.id })
  showSuccess('删除成功')
  await loadData()
}

async function endRow(row) {
  await confirmAction(`确认结束志愿活动「${row.title || ''}」吗？结束后将无法继续报名。`)
  await volunteerActivityEndApi({ id: row.id })
  showSuccess('已结束活动')
  await loadData()
}

function openApplies(row) {
  currentActivity.value = row
  applyFilters.activityCode = row.activityCode
  applyFilters.activityTitle = ''
  applyFilters.userPhone = ''
  applyFilters.checkinStatus = ''
  applyPageNum.value = 1
  applyDialogVisible.value = true
  loadApplies()
}

async function loadApplies() {
  applyLoading.value = true
  try {
    const data = await volunteerApplyPageApi({
      page: applyPageNum.value,
      limit: applyPageSize.value,
      activityCode: applyFilters.activityCode || undefined,
      activityTitle: applyFilters.activityTitle || undefined,
      userPhone: applyFilters.userPhone || undefined,
      checkinStatus: applyFilters.checkinStatus === '' ? undefined : Number(applyFilters.checkinStatus),
    })
    applyData.value = data.list
    applyTotal.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载报名名单失败')
  } finally {
    applyLoading.value = false
  }
}

function openCheckin() {
  checkinForm.checkinCode = ''
  checkinDialogVisible.value = true
}

async function submitCheckin() {
  const valid = await validateForm(checkinFormRef)
  if (!valid) return
  checkinDialogLoading.value = true
  try {
    const msg = await volunteerCheckinApi({ checkinCode: checkinForm.checkinCode })
    showSuccess(typeof msg === 'string' && msg ? msg : '核销成功')
    checkinDialogVisible.value = false
    if (applyDialogVisible.value) await loadApplies()
  } catch (error) {
    showError(error?.msg || error?.message || '核销失败')
  } finally {
    checkinDialogLoading.value = false
  }
}

onMounted(async () => {
  await Promise.all([loadCommunityOptions(), loadPointsRate()])
  loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>志愿活动管理</strong>
        <el-space>
          <el-button type="warning" @click="openCheckin">签到/签退核销</el-button>
          <el-button type="primary" @click="openCreate">新增活动</el-button>
        </el-space>
      </div>
    </template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="活动标题">
        <el-input v-model="filters.title" clearable placeholder="标题" />
      </el-form-item>
      <el-form-item label="活动状态">
        <el-select v-model="filters.status" clearable placeholder="全部" style="width: 120px">
          <el-option label="报名中" :value="1" />
          <el-option label="进行中" :value="2" />
          <el-option label="已结束" :value="3" />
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
      <el-table-column prop="location" label="地点" min-width="120" />
      <el-table-column prop="serviceHours" label="服务时长" width="100" />
      <el-table-column label="完成积分" width="100">
        <template #default="{ row }">
          {{
            row.rewardPoints != null
              ? row.rewardPoints
              : Math.floor(Number(row.serviceHours || 0) * pointsPerHour)
          }}
        </template>
      </el-table-column>
      <el-table-column prop="registeredCount" label="已报名" width="90" />
      <el-table-column prop="status" label="活动状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 3 ? 'info' : row.status === 2 ? 'warning' : 'success'">
            {{ row.status === 3 ? '已结束' : row.status === 2 ? '已满' : '报名中' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="startTime" label="开始时间" min-width="170" />
      <el-table-column prop="state" label="上架" width="80">
        <template #default="{ row }">
          <el-tag :type="row.state === 1 ? 'success' : 'info'">{{ row.state === 1 ? '上架' : '下架' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="280" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openApplies(row)">报名名单</el-button>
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

    <AppDialog v-model="dialogVisible" :title="editingId ? '编辑志愿活动' : '新增志愿活动'" :loading="dialogLoading" width="760px" @confirm="submitForm">
      <el-form ref="formRef" :model="form" label-width="110px">
        <el-form-item label="活动标题" prop="title" :rules="[{ required: true, message: '请输入标题' }]">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="封面图">
          <ImageUpload v-model="form.cover" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="详情">
          <RichHtmlEditor v-model="form.content" placeholder="志愿活动详情，支持排版" :min-height="180" />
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
        <el-form-item label="服务时长(h)">
          <el-input-number v-model="form.serviceHours" :min="0" :precision="1" />
          <div style="margin-top: 6px; color: #909399; font-size: 12px">
            完成后志愿者可获 {{ Math.floor(Number(form.serviceHours || 0) * pointsPerHour) }} 积分（当前按 1 小时 = {{ pointsPerHour }} 积分）
          </div>
        </el-form-item>
        <el-form-item label="最大名额">
          <el-input-number v-model="form.maxCount" :min="0" />
        </el-form-item>
        <el-form-item v-if="editingId" label="上架状态">
          <el-select v-model="form.state" style="width: 100%">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
      </el-form>
    </AppDialog>

    <AppDialog v-model="applyDialogVisible" :title="`报名名单 - ${currentActivity?.title || ''}`" :show-footer="false" width="900px">
      <el-form inline class="filter-form" @submit.prevent="applyPageNum = 1; loadApplies()">
        <el-form-item label="活动标题">
          <el-input v-model="applyFilters.activityTitle" clearable />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="applyFilters.userPhone" clearable />
        </el-form-item>
        <el-form-item label="签到状态">
          <el-select v-model="applyFilters.checkinStatus" clearable placeholder="全部" style="width: 110px">
            <el-option label="未签到" :value="0" />
            <el-option label="服务中" :value="1" />
            <el-option label="已完成" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" native-type="submit">查询</el-button>
        </el-form-item>
      </el-form>
      <el-table v-loading="applyLoading" :data="applyData" border>
        <el-table-column prop="userName" label="姓名" width="110" />
        <el-table-column prop="userPhone" label="手机号" width="130" />
        <el-table-column prop="checkinCode" label="核销码" min-width="140" />
        <el-table-column prop="checkinStatus" label="签到" width="90">
          <template #default="{ row }">
            <el-tag :type="row.checkinStatus === 2 ? 'success' : row.checkinStatus === 1 ? 'warning' : 'info'">
              {{ row.checkinStatus === 2 ? '已完成' : row.checkinStatus === 1 ? '服务中' : '未签到' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="报名时间" min-width="170" />
      </el-table>
      <BasePagination
        :current-page="applyPageNum"
        :page-size="applyPageSize"
        :total="applyTotal"
        @update:current-page="applyPageNum = $event; loadApplies()"
        @update:page-size="applyPageSize = $event; applyPageNum = 1; loadApplies()"
      />
    </AppDialog>

    <AppDialog v-model="checkinDialogVisible" title="志愿签到/签退核销" :loading="checkinDialogLoading" @confirm="submitCheckin">
      <el-form ref="checkinFormRef" :model="checkinForm" label-width="100px">
        <el-alert
          type="info"
          :closable="false"
          show-icon
          title="同一核销码：第一次=签到开始，第二次=签退完成并记入时长与积分"
          style="margin-bottom: 12px"
        />
        <el-form-item label="核销码" prop="checkinCode" :rules="[{ required: true, message: '请输入核销码' }]">
          <el-input v-model="checkinForm.checkinCode" placeholder="扫描或输入签到码" />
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
.filter-form {
  margin-bottom: 12px;
}
</style>

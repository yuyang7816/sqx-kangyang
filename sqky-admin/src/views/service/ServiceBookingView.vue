<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { serviceAcceptApi, serviceBookingPageApi, serviceStaffStatsApi } from '@/api/modules/service-fulfillment'
import { getStaffUserList } from '@/api/modules/app-user'
import { validateForm } from '@/utils/form'
import { showError, showSuccess } from '@/utils/modal'

const activeTab = ref('bookings')
const loading = ref(false)
const staffLoading = ref(false)
const dispatchVisible = ref(false)
const dispatchLoading = ref(false)
const dispatchFormRef = ref()
const tableData = ref([])
const staffStats = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const filters = reactive({ bookingNo: '', orderNo: '', serviceName: '', bookDate: '', status: '' })
const dispatchForm = reactive({ bookingNo: '', orderNo: '', staffUserId: null, staffName: '', staffPhone: '' })
const staffOptions = ref([])
const dispatchRules = {
  staffUserId: [{ required: true, message: '请选择上门员账号', trigger: 'change' }],
}

async function loadData() {
  loading.value = true
  try {
    const data = await serviceBookingPageApi({
      page: pageNum.value, limit: pageSize.value,
      bookingNo: filters.bookingNo || undefined,
      orderNo: filters.orderNo || undefined,
      serviceName: filters.serviceName || undefined,
      bookDate: filters.bookDate || undefined,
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

async function loadStaffStats() {
  staffLoading.value = true
  try {
    const data = await serviceStaffStatsApi()
    staffStats.value = Array.isArray(data) ? data : (data?.list || [])
  } catch (error) {
    showError(error?.msg || error?.message || '加载人员均分失败')
  } finally {
    staffLoading.value = false
  }
}

function resetFilters() {
  Object.assign(filters, { bookingNo: '', orderNo: '', serviceName: '', bookDate: '', status: '' })
  pageNum.value = 1
  loadData()
}

function openDispatch(row) {
  Object.assign(dispatchForm, {
    bookingNo: row.bookingNo,
    orderNo: row.orderNo,
    staffUserId: row.staffUserId || null,
    staffName: row.staffName || '',
    staffPhone: row.staffPhone || '',
  })
  dispatchVisible.value = true
  loadStaffOptions()
}

async function loadStaffOptions() {
  try {
    const data = await getStaffUserList()
    staffOptions.value = Array.isArray(data) ? data : []
  } catch (error) {
    staffOptions.value = []
    showError(error?.msg || error?.message || '加载上门员失败')
  }
}

function onStaffSelect(userId) {
  const staff = staffOptions.value.find((u) => u.userId === userId)
  if (!staff) return
  dispatchForm.staffName = staff.realName || staff.userName || ''
  dispatchForm.staffPhone = staff.phone || ''
}

async function submitDispatch() {
  if (!(await validateForm(dispatchFormRef))) return
  dispatchLoading.value = true
  try {
    await serviceAcceptApi({
      bookingNo: dispatchForm.bookingNo,
      orderNo: dispatchForm.orderNo,
      staffUserId: dispatchForm.staffUserId,
      staffName: dispatchForm.staffName,
      staffPhone: dispatchForm.staffPhone,
    })
    showSuccess('派单成功')
    dispatchVisible.value = false
    await loadData()
    if (activeTab.value === 'staff') await loadStaffStats()
  } catch (error) {
    showError(error?.msg || error?.message || '派单失败')
  } finally {
    dispatchLoading.value = false
  }
}

watch(activeTab, (tab) => {
  if (tab === 'staff') loadStaffStats()
})

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>服务预约（派单）</strong></template>
    <el-tabs v-model="activeTab">
      <el-tab-pane label="预约单" name="bookings">
        <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
          <el-form-item label="预约单号"><el-input v-model="filters.bookingNo" clearable /></el-form-item>
          <el-form-item label="订单号"><el-input v-model="filters.orderNo" clearable /></el-form-item>
          <el-form-item label="服务名称"><el-input v-model="filters.serviceName" clearable /></el-form-item>
          <el-form-item label="预约日期"><el-date-picker v-model="filters.bookDate" type="date" value-format="YYYY-MM-DD" clearable /></el-form-item>
          <el-form-item label="状态"><el-input v-model="filters.status" clearable placeholder="状态码" style="width: 100px" /></el-form-item>
          <el-form-item><el-button type="primary" native-type="submit">查询</el-button><el-button @click="resetFilters">重置</el-button></el-form-item>
        </el-form>
        <el-table v-loading="loading" :data="tableData" border>
          <el-table-column prop="bookingNo" label="预约单号" min-width="150" />
          <el-table-column prop="orderNo" label="订单号" min-width="150" />
          <el-table-column prop="userName" label="用户" width="100" />
          <el-table-column prop="userPhone" label="用户手机" width="130" />
          <el-table-column prop="serviceName" label="服务项目" min-width="120" />
          <el-table-column prop="bookDate" label="预约日期" width="120" />
          <el-table-column prop="slotLabel" label="时段" width="120" />
          <el-table-column prop="statusName" label="状态" width="100" />
          <el-table-column prop="staffName" label="服务人员" width="100" />
          <el-table-column label="评价" width="160">
            <template #default="{ row }">
              <span v-if="row.reviewScore">{{ row.reviewScore }}星 · {{ row.reviewContent || '无文字' }}</span>
              <span v-else class="muted">未评价</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openDispatch(row)">派单</el-button>
            </template>
          </el-table-column>
        </el-table>
        <BasePagination :current-page="pageNum" :page-size="pageSize" :total="total" @update:current-page="pageNum = $event; loadData()" @update:page-size="pageSize = $event; pageNum = 1; loadData()" />
      </el-tab-pane>

      <el-tab-pane label="人员均分" name="staff">
        <div class="staff-toolbar">
          <el-button type="primary" @click="loadStaffStats">刷新</el-button>
        </div>
        <el-table v-loading="staffLoading" :data="staffStats" border>
          <el-table-column prop="staffName" label="服务人员" min-width="120" />
          <el-table-column prop="staffPhone" label="联系电话" width="140" />
          <el-table-column prop="bookingCount" label="派单次数" width="110" />
          <el-table-column prop="reviewCount" label="已评次数" width="110" />
          <el-table-column label="评价均分" width="120">
            <template #default="{ row }">
              <span v-if="row.avgScore != null">{{ row.avgScore }} 星</span>
              <span v-else class="muted">暂无评价</span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <AppDialog v-model="dispatchVisible" title="服务派单" :loading="dispatchLoading" @confirm="submitDispatch">
      <el-form ref="dispatchFormRef" :model="dispatchForm" :rules="dispatchRules" label-width="110px">
        <el-form-item label="预约单号"><el-input v-model="dispatchForm.bookingNo" disabled /></el-form-item>
        <el-form-item label="订单号"><el-input v-model="dispatchForm.orderNo" disabled /></el-form-item>
        <el-form-item label="上门员账号" prop="staffUserId">
          <el-select
            v-model="dispatchForm.staffUserId"
            filterable
            clearable
            placeholder="选择上门员"
            style="width: 100%"
            @change="onStaffSelect"
          >
            <el-option
              v-for="u in staffOptions"
              :key="u.userId"
              :label="`${u.realName || u.userName || '用户'}（${u.phone || '-'}）`"
              :value="u.userId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="服务人员"><el-input v-model="dispatchForm.staffName" placeholder="自动带出，可改" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="dispatchForm.staffPhone" placeholder="自动带出，可改" /></el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.filter-form { margin-bottom: 12px; }
.staff-toolbar { margin-bottom: 12px; }
.muted { color: #999; font-size: 13px; }
</style>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { healthProfileInfoApi, healthProfilePageApi } from '@/api/modules/health'
import { GENDER_OPTIONS, enumLabel } from '@/constants/labels'
import { showError } from '@/utils/modal'

const loading = ref(false)
const detailVisible = ref(false)
const detailLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const detail = ref(null)

const filters = reactive({
  name: '',
  contactPhone: '',
})

async function loadData() {
  loading.value = true
  try {
    const data = await healthProfilePageApi({
      page: pageNum.value,
      limit: pageSize.value,
      name: filters.name || undefined,
      contactPhone: filters.contactPhone || undefined,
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
  Object.assign(filters, { name: '', contactPhone: '' })
  pageNum.value = 1
  loadData()
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  try {
    detail.value = await healthProfileInfoApi(row.id)
  } catch (error) {
    showError(error?.msg || error?.message || '加载详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>健康档案</strong></template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="姓名">
        <el-input v-model="filters.name" clearable placeholder="档案姓名" />
      </el-form-item>
      <el-form-item label="联系电话">
        <el-input v-model="filters.contactPhone" clearable placeholder="手机号" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="userPhone" label="用户手机" width="130" />
      <el-table-column label="性别" width="80">
        <template #default="{ row }">{{ enumLabel(GENDER_OPTIONS, row.gender, row.gender || '-') }}</template>
      </el-table-column>
      <el-table-column prop="age" label="年龄" width="80" />
      <el-table-column prop="bloodType" label="血型" width="80" />
      <el-table-column prop="phone" label="联系电话" width="130" />
      <el-table-column label="操作" width="90" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">详情</el-button>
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
    <AppDialog v-model="detailVisible" title="健康档案详情" :show-footer="false">
      <div v-loading="detailLoading">
        <el-descriptions v-if="detail" :column="2" border>
          <el-descriptions-item label="姓名">{{ detail.name }}</el-descriptions-item>
          <el-descriptions-item label="用户手机">{{ detail.userPhone }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ enumLabel(GENDER_OPTIONS, detail.gender, detail.gender || '-') }}</el-descriptions-item>
          <el-descriptions-item label="年龄">{{ detail.age }}</el-descriptions-item>
          <el-descriptions-item label="血型">{{ detail.bloodType }}</el-descriptions-item>
          <el-descriptions-item label="身高(cm)">{{ detail.height }}</el-descriptions-item>
          <el-descriptions-item label="体重(kg)">{{ detail.weight }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ detail.phone }}</el-descriptions-item>
          <el-descriptions-item label="过敏史" :span="2">{{ detail.allergies || '无' }}</el-descriptions-item>
          <el-descriptions-item label="慢性病史" :span="2">{{ (detail.diseases || []).join('、') || '无' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.filter-form { margin-bottom: 12px; }
</style>

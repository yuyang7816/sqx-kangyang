<script setup>
import { onMounted, reactive, ref } from 'vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { activityApi } from '@/api/modules/activity'
import { showError, showSuccess } from '@/utils/modal'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const filters = reactive({
  title: '',
  homeRecommend: '',
})

async function loadData() {
  loading.value = true
  try {
    const data = await activityApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      title: filters.title || undefined,
      homeRecommend: filters.homeRecommend === '' ? undefined : Number(filters.homeRecommend),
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
  Object.assign(filters, { title: '', homeRecommend: '' })
  pageNum.value = 1
  loadData()
}

async function toggleRecommend(row) {
  const homeRecommend = row.homeRecommend === 1 ? 0 : 1
  try {
    await activityApi.update({ ...row, homeRecommend })
    showSuccess(homeRecommend === 1 ? '已设为首页推荐' : '已取消首页推荐')
    row.homeRecommend = homeRecommend
  } catch (error) {
    showError(error?.msg || error?.message || '更新失败')
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <strong>首页活动推荐</strong>
    </template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="活动标题">
        <el-input v-model="filters.title" clearable placeholder="标题关键词" />
      </el-form-item>
      <el-form-item label="首页推荐">
        <el-select v-model="filters.homeRecommend" clearable placeholder="全部" style="width: 120px">
          <el-option label="是" :value="1" />
          <el-option label="否" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="title" label="活动标题" min-width="180" />
      <el-table-column prop="activityType" label="活动类型" width="110" />
      <el-table-column prop="startTime" label="开始时间" min-width="170" />
      <el-table-column prop="endTime" label="结束时间" min-width="170" />
      <el-table-column prop="registeredCount" label="已报名" width="90" />
      <el-table-column prop="homeRecommend" label="首页推荐" width="100">
        <template #default="{ row }">
          <el-tag :type="row.homeRecommend === 1 ? 'success' : 'info'">{{ row.homeRecommend === 1 ? '是' : '否' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="toggleRecommend(row)">
            {{ row.homeRecommend === 1 ? '取消推荐' : '设为推荐' }}
          </el-button>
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
  </el-card>
</template>

<style scoped>
.filter-form {
  margin-bottom: 12px;
}
</style>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { messagesApi } from '@/api/modules/messages'
import { showError } from '@/utils/modal'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const msgCategoryOptions = [
  { label: '系统', value: 'system' },
  { label: '健康', value: 'health' },
  { label: '订单', value: 'order' },
  { label: '活动', value: 'activity' },
  { label: '实名', value: 'realname' },
]

const recordFilters = reactive({
  title: '',
  msgCategory: '',
  userName: '',
  phone: '',
  isRead: '',
})

const statsPlaceholder = computed(() => ({
  total: total.value,
  read: tableData.value.filter((item) => item.isRead === 1).length,
  unread: tableData.value.filter((item) => item.isRead === 0).length,
}))

async function loadRecords() {
  loading.value = true
  try {
    const data = await messagesApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      title: recordFilters.title || undefined,
      msgCategory: recordFilters.msgCategory || undefined,
      userName: recordFilters.userName || undefined,
      phone: recordFilters.phone || undefined,
      isRead: recordFilters.isRead === '' ? undefined : Number(recordFilters.isRead),
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载推送记录失败')
  } finally {
    loading.value = false
  }
}

function resetRecordFilters() {
  Object.assign(recordFilters, { title: '', msgCategory: '', userName: '', phone: '', isRead: '' })
  pageNum.value = 1
  loadRecords()
}

onMounted(loadRecords)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <strong>消息管理</strong>
    </template>
    <el-row :gutter="16" class="stats-row">
      <el-col :span="8">
        <el-statistic title="当前页记录数（占位）" :value="statsPlaceholder.total" />
      </el-col>
      <el-col :span="8">
        <el-statistic title="已读数（占位）" :value="statsPlaceholder.read" />
      </el-col>
      <el-col :span="8">
        <el-statistic title="未读数（占位）" :value="statsPlaceholder.unread" />
      </el-col>
    </el-row>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadRecords()">
      <el-form-item label="标题">
        <el-input v-model="recordFilters.title" clearable placeholder="消息标题" />
      </el-form-item>
      <el-form-item label="分类">
        <el-select v-model="recordFilters.msgCategory" clearable placeholder="全部" style="width: 120px">
          <el-option v-for="item in msgCategoryOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="用户名">
        <el-input v-model="recordFilters.userName" clearable placeholder="接收用户" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="recordFilters.phone" clearable placeholder="接收手机号" />
      </el-form-item>
      <el-form-item label="已读">
        <el-select v-model="recordFilters.isRead" clearable placeholder="全部" style="width: 100px">
          <el-option label="未读" :value="0" />
          <el-option label="已读" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetRecordFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="title" label="标题" min-width="160" />
      <el-table-column prop="msgCategory" label="分类" width="100" />
      <el-table-column prop="userName" label="用户名" width="120" />
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column prop="isRead" label="已读" width="80">
        <template #default="{ row }">
          <el-tag :type="row.isRead === 1 ? 'success' : 'warning'">{{ row.isRead === 1 ? '已读' : '未读' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="推送时间" min-width="170" />
    </el-table>
    <BasePagination
      :current-page="pageNum"
      :page-size="pageSize"
      :total="total"
      @update:current-page="pageNum = $event; loadRecords()"
      @update:page-size="pageSize = $event; pageNum = 1; loadRecords()"
    />
  </el-card>
</template>

<style scoped>
.filter-form {
  margin: 12px 0;
}
.stats-row {
  margin-bottom: 12px;
}
</style>

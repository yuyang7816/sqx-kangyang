<script setup>
import { onMounted, reactive, ref } from 'vue'
import CrudPage from '@/components/common/CrudPage.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import { dissolveGroupBuyApi, groupBuyApi } from '@/api/modules/groupbuy'
import { mallProductApi } from '@/api/modules/mall-product'
import { ENABLE_STATUS_OPTIONS, GROUP_BUY_TYPE_STR_OPTIONS } from '@/constants/labels'
import { showError, showSuccess } from '@/utils/modal'
import { ElMessageBox } from 'element-plus'

const crudRef = ref()
const productOptions = ref([])

const columns = [
  { prop: 'image', label: '封面', width: 88, type: 'image', imageSize: 48 },
  { prop: 'name', label: '活动名称', minWidth: 140 },
  { prop: 'type', label: '类型', width: 90, type: 'enum', options: GROUP_BUY_TYPE_STR_OPTIONS },
  { prop: 'groupPrice', label: '拼团价', width: 90 },
  { prop: 'seckillPrice', label: '秒杀价', width: 90 },
  { prop: 'groupSize', label: '成团人数', width: 100 },
  { prop: 'sold', label: '已售', width: 80 },
  { prop: 'total', label: '秒杀总量', width: 100 },
  { prop: 'status', label: '状态', width: 90, type: 'enum', options: ENABLE_STATUS_OPTIONS },
]

const filters = reactive({
  name: '',
  type: '',
  status: '',
})

function search(loadData) {
  loadData({
    name: filters.name || undefined,
    type: filters.type || undefined,
    status: filters.status === '' ? undefined : Number(filters.status),
  })
}

function reset(loadData) {
  Object.assign(filters, { name: '', type: '', status: '' })
  loadData({ name: undefined, type: undefined, status: undefined })
}

async function dissolveRow(row) {
  try {
    await ElMessageBox.confirm(
      `确认解散「${row.name}」？已支付成员将发起退款并收到「拼团失败已退款」消息。`,
      '解散拼团',
      { type: 'warning' },
    )
  } catch {
    return
  }
  try {
    await dissolveGroupBuyApi({ id: row.id })
    showSuccess('已解散并处理退款')
    crudRef.value?.loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '解散失败')
  }
}

onMounted(async () => {
  try {
    const data = await mallProductApi.page({ page: 1, limit: 500, status: 1 })
    productOptions.value = data.list || []
  } catch {
    productOptions.value = []
  }
})
</script>

<template>
  <CrudPage
    ref="crudRef"
    title="拼团活动"
    :api="groupBuyApi"
    :columns="columns"
    :create-defaults="{ type: 'group', groupSize: 2, status: 1, sort: 0 }"
  >
    <template #toolbar="{ loadData }">
      <el-form inline class="filter-form" @submit.prevent="search(loadData)">
        <el-form-item label="活动名称"><el-input v-model="filters.name" clearable /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="filters.type" clearable style="width: 100px">
            <el-option label="拼团" value="group" /><el-option label="秒杀" value="seckill" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filters.status" clearable style="width: 100px">
            <el-option label="进行中" :value="1" /><el-option label="已结束" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" native-type="submit">查询</el-button>
          <el-button @click="reset(loadData)">重置</el-button>
        </el-form-item>
      </el-form>
    </template>
    <template #actions="{ row }">
      <el-button
        v-if="row.type === 'group' && Number(row.status) === 1"
        link
        type="warning"
        @click="dissolveRow(row)"
      >
        解散退款
      </el-button>
    </template>
    <template #form="{ form }">
      <el-form-item label="活动名称" prop="name" :rules="[{ required: true, message: '请输入活动名称' }]">
        <el-input v-model="form.name" />
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="form.type"><el-option label="拼团" value="group" /><el-option label="秒杀" value="seckill" /></el-select>
      </el-form-item>
      <el-form-item label="关联商品" prop="productId" :rules="[{ required: true, message: '请选择商品' }]">
        <el-select v-model="form.productId" filterable placeholder="选择商城商品" style="width: 100%">
          <el-option v-for="p in productOptions" :key="p.id" :label="p.name" :value="p.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="封面图"><ImageUpload v-model="form.image" /></el-form-item>
      <el-form-item label="原价"><el-input-number v-model="form.originalPrice" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="拼团价"><el-input-number v-model="form.groupPrice" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="秒杀价"><el-input-number v-model="form.seckillPrice" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="成团人数"><el-input-number v-model="form.groupSize" :min="1" /></el-form-item>
      <el-form-item label="秒杀总量"><el-input-number v-model="form.seckillTotal" :min="0" /></el-form-item>
      <el-form-item label="开始时间"><el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" /></el-form-item>
      <el-form-item label="结束时间"><el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" /></el-form-item>
      <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
      <el-form-item label="状态">
        <el-select v-model="form.status"><el-option label="进行中" :value="1" /><el-option label="已结束" :value="2" /></el-select>
      </el-form-item>
    </template>
  </CrudPage>
</template>

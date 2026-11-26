<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { orderInfoApi, orderPageApi, orderShipApi } from '@/api/modules/mall-order'
import { enumLabel } from '@/constants/labels'
import { validateForm } from '@/utils/form'
import { showError, showSuccess } from '@/utils/modal'

const loading = ref(false)
const detailVisible = ref(false)
const detailLoading = ref(false)
const shipDialogVisible = ref(false)
const shipDialogLoading = ref(false)
const shipFormRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const orderDetail = ref(null)

const filters = reactive({
  orderNo: '',
  orderType: '',
  status: '',
  userPhone: '',
})

const shipForm = reactive({
  orderNo: '',
  company: '',
  trackingNo: '',
})

const orderTypeOptions = [
  { label: '商城商品', value: 'product' },
  { label: '商城', value: 'mall' },
  { label: '上门服务', value: 'service' },
  { label: '拼团', value: 'groupbuy' },
]

const statusOptions = [
  { label: '已取消', value: 0 },
  { label: '待付款', value: 1 },
  { label: '待发货', value: 2 },
  { label: '待收货', value: 3 },
  { label: '已完成', value: 4 },
  { label: '待使用', value: 5 },
]

async function loadData() {
  loading.value = true
  try {
    const data = await orderPageApi({
      page: pageNum.value,
      limit: pageSize.value,
      orderNo: filters.orderNo || undefined,
      orderType: filters.orderType || undefined,
      status: filters.status === '' ? undefined : Number(filters.status),
      userPhone: filters.userPhone || undefined,
    })
    tableData.value = (data.list || []).filter((row) => row.orderType !== 'canteen')
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

function resetFilters() {
  Object.assign(filters, { orderNo: '', orderType: '', status: '', userPhone: '' })
  pageNum.value = 1
  loadData()
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  try {
    orderDetail.value = await orderInfoApi(row.orderNo)
  } catch (error) {
    showError(error?.msg || error?.message || '加载详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

function openShip(row) {
  Object.assign(shipForm, { orderNo: row.orderNo, company: '', trackingNo: '' })
  shipDialogVisible.value = true
}

async function submitShip() {
  const valid = await validateForm(shipFormRef)
  if (!valid) return
  shipDialogLoading.value = true
  try {
    await orderShipApi({ ...shipForm })
    showSuccess('发货成功，已触发消息通知')
    shipDialogVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '发货失败')
  } finally {
    shipDialogLoading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>商品订单</strong></template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="订单号"><el-input v-model="filters.orderNo" clearable placeholder="业务订单号" /></el-form-item>
      <el-form-item label="订单类型">
        <el-select v-model="filters.orderType" clearable placeholder="全部" style="width: 120px">
          <el-option v-for="item in orderTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="订单状态">
        <el-select v-model="filters.status" clearable placeholder="全部" style="width: 120px">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="用户手机"><el-input v-model="filters.userPhone" clearable /></el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="orderNo" label="订单号" min-width="160" />
      <el-table-column label="类型" width="100">
        <template #default="{ row }">{{ enumLabel(orderTypeOptions, row.orderType, row.orderType || '-') }}</template>
      </el-table-column>
      <el-table-column prop="statusName" label="状态" width="100" />
      <el-table-column prop="userPhone" label="用户手机" width="130" />
      <el-table-column prop="receiverName" label="收货人" width="100" />
      <el-table-column prop="payAmount" label="实付金额" width="100" />
      <el-table-column prop="createTime" label="下单时间" min-width="170" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">详情</el-button>
          <el-button v-if="row.status === 2" link type="success" @click="openShip(row)">发货</el-button>
        </template>
      </el-table-column>
    </el-table>
    <BasePagination
      :current-page="pageNum" :page-size="pageSize" :total="total"
      @update:current-page="pageNum = $event; loadData()"
      @update:page-size="pageSize = $event; pageNum = 1; loadData()"
    />

    <AppDialog v-model="detailVisible" title="订单详情" :show-footer="false" :loading="detailLoading">
      <template v-if="orderDetail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ orderDetail.orderId }}</el-descriptions-item>
          <el-descriptions-item label="类型">{{ enumLabel(orderTypeOptions, orderDetail.orderType, orderDetail.orderType || '-') }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ orderDetail.statusName }}</el-descriptions-item>
          <el-descriptions-item label="实付">{{ orderDetail.payAmount }}</el-descriptions-item>
          <el-descriptions-item label="收货人">{{ orderDetail.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="手机">{{ orderDetail.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="地址" :span="2">{{ orderDetail.receiverAddress }}</el-descriptions-item>
        </el-descriptions>
        <el-table :data="orderDetail.items || []" border style="margin-top: 12px">
          <el-table-column prop="productName" label="商品" min-width="140" />
          <el-table-column prop="specLabel" label="规格" width="120" />
          <el-table-column prop="price" label="单价" width="90" />
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column prop="subtotal" label="小计" width="90" />
        </el-table>
      </template>
    </AppDialog>

    <AppDialog v-model="shipDialogVisible" title="订单发货" :loading="shipDialogLoading" @confirm="submitShip">
      <el-form ref="shipFormRef" :model="shipForm" label-width="100px">
        <el-form-item label="订单号"><el-input v-model="shipForm.orderNo" disabled /></el-form-item>
        <el-form-item label="物流公司" prop="company" :rules="[{ required: true, message: '必填' }]">
          <el-input v-model="shipForm.company" placeholder="如：顺丰速运" />
        </el-form-item>
        <el-form-item label="物流单号" prop="trackingNo" :rules="[{ required: true, message: '必填' }]">
          <el-input v-model="shipForm.trackingNo" />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

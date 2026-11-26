<script setup>
import { ref } from 'vue'
import CrudPage from '@/components/common/CrudPage.vue'
import { confirmWithdrawRecordApi, withdrawRecordApi } from '@/api/modules/withdraw-record'
import { PAY_ACCOUNT_TYPE_OPTIONS, WITHDRAW_STATUS_OPTIONS } from '@/constants/labels'
import { showSuccess } from '@/utils/modal'

const crudRef = ref()

const columns = [
  { prop: 'amount', label: '申请金额', width: 110 },
  { prop: 'actualAmount', label: '到账金额', width: 110 },
  { prop: 'accountType', label: '账户类型', width: 100, type: 'enum', options: PAY_ACCOUNT_TYPE_OPTIONS },
  { prop: 'status', label: '状态', width: 100, type: 'enum', options: WITHDRAW_STATUS_OPTIONS },
  { prop: 'createTime', label: '申请时间', minWidth: 180 },
]

async function confirmRow(row) {
  await confirmWithdrawRecordApi({ id: row.id })
  showSuccess('提现已确认')
  crudRef.value?.loadData()
}
</script>

<template>
  <CrudPage
    ref="crudRef"
    title="用户提现"
    :api="withdrawRecordApi"
    :columns="columns"
    :create-defaults="{ amount: 0, status: 1, accountType: 1 }"
    :show-create="false"
  >
    <template #actions="{ row }">
      <el-button v-if="row.status === 1" link type="success" @click="confirmRow(row)">确认打款</el-button>
    </template>
    <template #form="{ form }">
      <el-form-item label="金额"><el-input-number v-model="form.amount" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="账户类型">
        <el-select v-model="form.accountType">
          <el-option v-for="item in PAY_ACCOUNT_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="form.status">
          <el-option v-for="item in WITHDRAW_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="拒绝理由"><el-input v-model="form.reason" type="textarea" :rows="3" /></el-form-item>
    </template>
  </CrudPage>
</template>

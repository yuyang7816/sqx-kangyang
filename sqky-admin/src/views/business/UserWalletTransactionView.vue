<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import { userWalletTransactionApi } from '@/api/modules/user-wallet-transaction'
import {
  WALLET_DIRECTION_OPTIONS,
  WALLET_TX_STATUS_OPTIONS,
  WALLET_TX_TYPE_OPTIONS,
} from '@/constants/labels'

const columns = [
  { prop: 'title', label: '标题', minWidth: 140 },
  { prop: 'amount', label: '金额', width: 100 },
  { prop: 'transactionType', label: '交易类型', width: 100, type: 'enum', options: WALLET_TX_TYPE_OPTIONS },
  { prop: 'direction', label: '方向', width: 80, type: 'enum', options: WALLET_DIRECTION_OPTIONS },
  { prop: 'status', label: '状态', width: 90, type: 'enum', options: WALLET_TX_STATUS_OPTIONS },
  { prop: 'createTime', label: '创建时间', minWidth: 180 },
]
</script>

<template>
  <CrudPage
    title="钱包流水"
    :api="userWalletTransactionApi"
    :columns="columns"
    :create-defaults="{ transactionType: 1, direction: 1, bizType: 1, status: 2, amount: 0 }"
    :show-create="false"
  >
    <template #form="{ form }">
      <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
      <el-form-item label="金额"><el-input-number v-model="form.amount" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="交易类型">
        <el-select v-model="form.transactionType" style="width: 100%">
          <el-option v-for="item in WALLET_TX_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="方向">
        <el-select v-model="form.direction">
          <el-option v-for="item in WALLET_DIRECTION_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="form.status">
          <el-option v-for="item in WALLET_TX_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
    </template>
  </CrudPage>
</template>

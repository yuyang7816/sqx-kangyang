<script setup>
import { reactive, ref } from 'vue'
import CrudPage from '@/components/common/CrudPage.vue'
import AppDialog from '@/components/common/AppDialog.vue'
import { updateUserWalletAmountApi, userWalletApi } from '@/api/modules/user-wallet'
import { WALLET_DIRECTION_OPTIONS } from '@/constants/labels'
import { showSuccess } from '@/utils/modal'

const crudRef = ref()
const amountDialogVisible = ref(false)
const amountLoading = ref(false)
const amountForm = reactive({ id: null, amount: 0, direction: 1, title: '', description: '' })

const columns = [
  { prop: 'amount', label: '余额', minWidth: 120 },
  { prop: 'createTime', label: '创建时间', minWidth: 180 },
]

function openAmount(row) {
  Object.assign(amountForm, { id: row.id, amount: 0, direction: 1, title: '系统调整', description: '' })
  amountDialogVisible.value = true
}

async function submitAmount() {
  amountLoading.value = true
  try {
    await updateUserWalletAmountApi({ ...amountForm })
    showSuccess('余额已调整')
    amountDialogVisible.value = false
    crudRef.value?.loadData()
  } finally {
    amountLoading.value = false
  }
}
</script>

<template>
  <CrudPage ref="crudRef" title="用户钱包" :api="userWalletApi" :columns="columns" :create-defaults="{ amount: 0 }" :show-create="false">
    <template #actions="{ row }">
      <el-button link type="warning" @click="openAmount(row)">调额</el-button>
    </template>
    <template #form="{ form }">
      <el-form-item label="余额"><el-input-number v-model="form.amount" :min="0" :precision="2" /></el-form-item>
    </template>
  </CrudPage>
  <AppDialog v-model="amountDialogVisible" title="调整余额" :loading="amountLoading" @confirm="submitAmount">
    <el-form :model="amountForm" label-width="110px">
      <el-form-item label="金额"><el-input-number v-model="amountForm.amount" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="方向">
        <el-select v-model="amountForm.direction">
          <el-option v-for="item in WALLET_DIRECTION_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="标题"><el-input v-model="amountForm.title" /></el-form-item>
      <el-form-item label="描述"><el-input v-model="amountForm.description" type="textarea" :rows="3" /></el-form-item>
    </el-form>
  </AppDialog>
</template>

<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import { withdrawalAccountApi } from '@/api/modules/withdrawal-account'
import { PAY_ACCOUNT_TYPE_OPTIONS } from '@/constants/labels'

const columns = [
  { prop: 'accountName', label: '账户名称', minWidth: 140 },
  { prop: 'accountNumber', label: '账号', minWidth: 160 },
  { prop: 'type', label: '类型', width: 100, type: 'enum', options: PAY_ACCOUNT_TYPE_OPTIONS },
]
</script>

<template>
  <CrudPage title="提现账户" :api="withdrawalAccountApi" :columns="columns" :create-defaults="{ type: 1 }" :show-create="false">
    <template #form="{ form }">
      <el-form-item label="账户名称"><el-input v-model="form.accountName" /></el-form-item>
      <el-form-item label="账号"><el-input v-model="form.accountNumber" /></el-form-item>
      <el-form-item label="类型">
        <el-select v-model="form.type">
          <el-option v-for="item in PAY_ACCOUNT_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
    </template>
  </CrudPage>
</template>

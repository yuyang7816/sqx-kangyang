<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import { referralCommissionApi } from '@/api/modules/referral-commission'
import {
  REFERRAL_COMMISSION_TYPE_OPTIONS,
  WALLET_DIRECTION_OPTIONS,
} from '@/constants/labels'

const columns = [
  { prop: 'title', label: '说明', minWidth: 140 },
  { prop: 'amount', label: '佣金', width: 100 },
  {
    prop: 'rate',
    label: '比例',
    width: 90,
    formatter: (v) => (v == null ? '-' : `${Number(v) * 100}%`),
  },
  {
    prop: 'level',
    label: '层级',
    width: 80,
    formatter: (v) => (v === 2 ? '二级' : v === 1 ? '一级' : '-'),
  },
  { prop: 'type', label: '类型', width: 100, type: 'enum', options: REFERRAL_COMMISSION_TYPE_OPTIONS },
  { prop: 'direction', label: '方向', width: 80, type: 'enum', options: WALLET_DIRECTION_OPTIONS },
  { prop: 'createTime', label: '时间', minWidth: 180 },
]
</script>

<template>
  <CrudPage
    title="分销佣金"
    :api="referralCommissionApi"
    :columns="columns"
    :create-defaults="{ amount: 0, rate: 0, type: 1, direction: 1 }"
    :show-create="false"
  >
    <template #form="{ form }">
      <el-form-item label="佣金金额"><el-input-number v-model="form.amount" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="佣金比例"><el-input-number v-model="form.rate" :min="0" :max="1" :step="0.01" :precision="2" /></el-form-item>
      <el-form-item label="类型">
        <el-select v-model="form.type">
          <el-option v-for="item in REFERRAL_COMMISSION_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="方向">
        <el-select v-model="form.direction">
          <el-option v-for="item in WALLET_DIRECTION_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
      <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
    </template>
  </CrudPage>
</template>

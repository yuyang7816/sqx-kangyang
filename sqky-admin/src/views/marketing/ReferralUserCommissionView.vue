<script setup>
import { reactive, ref } from 'vue'
import { getAppUserPage } from '@/api/modules/app-user'
import {
  referralUserCommissionInfoApi,
  referralUserCommissionUpdateApi,
} from '@/api/modules/referral-user-commission'
import { validateForm } from '@/utils/form'
import { showError, showSuccess } from '@/utils/modal'

const formRef = ref()
const loading = ref(false)
const saving = ref(false)

const searchForm = reactive({
  userPhone: '',
})

const commissionForm = reactive({
  id: null,
  userId: null,
  userPhone: '',
  commission: 0,
})

async function searchUser() {
  if (!searchForm.userPhone) {
    showError('请输入用户手机号')
    return
  }
  loading.value = true
  try {
    const data = await getAppUserPage({ page: 1, limit: 1, phone: searchForm.userPhone })
    const user = data.list?.[0]
    if (!user) {
      showError('未找到该用户')
      Object.assign(commissionForm, { id: null, userId: null, userPhone: '', commission: 0 })
      return
    }
    const info = await referralUserCommissionInfoApi(user.userId)
    Object.assign(commissionForm, {
      id: info?.id || null,
      userId: user.userId,
      userPhone: user.phone || searchForm.userPhone,
      commission: info?.commission ?? 0,
    })
  } catch (error) {
    showError(error?.msg || error?.message || '查询失败')
  } finally {
    loading.value = false
  }
}

async function saveCommission() {
  const valid = await validateForm(formRef)
  if (!valid) return
  if (!commissionForm.userId) {
    showError('请先查询用户')
    return
  }
  saving.value = true
  try {
    await referralUserCommissionUpdateApi({
      id: commissionForm.id,
      userId: commissionForm.userId,
      commission: commissionForm.commission,
    })
    showSuccess('佣金已更新')
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>用户佣金汇总</strong></template>
    <el-form inline @submit.prevent="searchUser">
      <el-form-item label="用户手机">
        <el-input v-model="searchForm.userPhone" clearable placeholder="手机号" style="width: 200px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="loading" native-type="submit">查询</el-button>
      </el-form-item>
    </el-form>
    <el-form ref="formRef" :model="commissionForm" label-width="110px" style="max-width: 480px; margin-top: 16px">
      <el-form-item label="用户手机"><el-input v-model="commissionForm.userPhone" disabled /></el-form-item>
      <el-form-item label="可提现佣金" prop="commission" :rules="[{ required: true, message: '必填' }]">
        <el-input-number v-model="commissionForm.commission" :min="0" :precision="2" style="width: 100%" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="saving" :disabled="!commissionForm.userId" @click="saveCommission">保存调整</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getSystemConfigListApi, updateSystemConfigApi } from '@/api/modules/system-config'
import { showError, showSuccess } from '@/utils/modal'

const loading = ref(false)
const saving = ref(false)

const configs = reactive({
  officialInvitationCode: { id: null, value: '', remark: '官方邀请码（注册未传邀请码时绑定）' },
  firstCommission: { id: null, value: '0.10', remark: '一级分佣比例（小数，如 0.10=10%）' },
  secondCommission: { id: null, value: '0.05', remark: '二级分佣比例（小数，如 0.05=5%）' },
})

function findConfig(groups, key) {
  for (const group of groups || []) {
    const hit = (group.sysConfigEntityList || []).find((item) => item.paramKey === key)
    if (hit) return hit
  }
  return null
}

async function loadConfig() {
  loading.value = true
  try {
    const groups = await getSystemConfigListApi()
    const official = findConfig(groups, 'official_invitation_code')
    const first = findConfig(groups, 'first_commission')
    const second = findConfig(groups, 'second_commission')
    if (official) {
      configs.officialInvitationCode.id = official.id
      configs.officialInvitationCode.value = official.paramValue || ''
      configs.officialInvitationCode.remark = official.remark || configs.officialInvitationCode.remark
    }
    if (first) {
      configs.firstCommission.id = first.id
      configs.firstCommission.value = first.paramValue || '0.10'
      configs.firstCommission.remark = first.remark || configs.firstCommission.remark
    }
    if (second) {
      configs.secondCommission.id = second.id
      configs.secondCommission.value = second.paramValue || '0.05'
      configs.secondCommission.remark = second.remark || configs.secondCommission.remark
    }
  } catch (error) {
    showError(error?.msg || error?.message || '加载配置失败')
  } finally {
    loading.value = false
  }
}

function assertRate(value, label) {
  const rate = Number(value)
  if (Number.isNaN(rate) || rate < 0 || rate > 1) {
    showError(`${label}须为 0~1 之间的小数，如 0.10 表示 10%`)
    return false
  }
  return true
}

async function saveOne(key, paramKey, label) {
  const item = configs[key]
  if (!item?.id) {
    showError(`未找到配置项 ${paramKey}，请先执行 SQL V1.0.73`)
    return false
  }
  if (paramKey !== 'official_invitation_code' && !assertRate(item.value, label)) {
    return false
  }
  await updateSystemConfigApi({
    id: item.id,
    paramKey,
    paramValue: String(item.value ?? ''),
    remark: item.remark,
    status: '1',
  })
  return true
}

async function saveConfig() {
  saving.value = true
  try {
    const ok =
      (await saveOne('officialInvitationCode', 'official_invitation_code', '官方邀请码')) &&
      (await saveOne('firstCommission', 'first_commission', '一级分佣比例')) &&
      (await saveOne('secondCommission', 'second_commission', '二级分佣比例'))
    if (ok) showSuccess('分销规则已保存')
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    saving.value = false
  }
}

onMounted(loadConfig)
</script>

<template>
  <el-card v-loading="loading" shadow="never" class="page-card">
    <template #header><strong>分销规则配置</strong></template>
    <el-form label-width="140px" style="max-width: 560px">
      <el-form-item label="官方邀请码">
        <el-input v-model="configs.officialInvitationCode.value" placeholder="注册未填邀请码时绑定此码" />
      </el-form-item>
      <el-form-item label="一级分佣比例">
        <el-input v-model="configs.firstCommission.value" placeholder="如 0.10 表示 10%">
          <template #append>× 实付金额</template>
        </el-input>
      </el-form-item>
      <el-form-item label="二级分佣比例">
        <el-input v-model="configs.secondCommission.value" placeholder="如 0.05 表示 5%">
          <template #append>× 实付金额</template>
        </el-input>
      </el-form-item>
      <el-form-item label="说明">
        <el-input v-model="configs.firstCommission.remark" type="textarea" :rows="2" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="saving" @click="saveConfig">保存</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

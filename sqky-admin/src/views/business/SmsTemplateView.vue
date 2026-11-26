<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import { smsTemplateApi } from '@/api/modules/sms-template'
import { SMS_BIZ_LABELS } from '@/constants/labels'

const columns = [
  {
    prop: 'bizCode',
    label: '用途',
    minWidth: 140,
    formatter: (v) => SMS_BIZ_LABELS[v] || v || '-',
  },
  { prop: 'content', label: '模板内容', minWidth: 260, showOverflowTooltip: true },
  { prop: 'createTime', label: '创建时间', minWidth: 180 },
]
</script>

<template>
  <CrudPage title="短信模板" :api="smsTemplateApi" :columns="columns">
    <template #form="{ form }">
      <el-form-item label="用途" prop="bizCode" :rules="[{ required: true, message: '请选择用途' }]">
        <el-select v-model="form.bizCode" placeholder="选择短信用途" style="width: 100%">
          <el-option
            v-for="(label, code) in SMS_BIZ_LABELS"
            :key="code"
            :label="label"
            :value="code"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="模板内容">
        <el-input v-model="form.content" type="textarea" :rows="4" placeholder="短信正文，可用 {code} 表示验证码" />
      </el-form-item>
    </template>
  </CrudPage>
</template>

<style scoped>
.form-tip {
  margin-top: 4px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
</style>

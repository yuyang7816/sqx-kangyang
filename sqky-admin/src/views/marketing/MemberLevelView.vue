<script setup>
import { reactive } from 'vue'
import CrudPage from '@/components/common/CrudPage.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import { memberLevelApi } from '@/api/modules/member-level'
import { ENABLE_STATUS_OPTIONS } from '@/constants/labels'

const columns = [
  { prop: 'levelName', label: '等级名称', minWidth: 120 },
  { prop: 'icon', label: '图标', width: 88, type: 'image', imageSize: 40 },
  { prop: 'minGrowth', label: '成长值下限', width: 110 },
  { prop: 'maxGrowth', label: '成长值上限', width: 110 },
  { prop: 'sort', label: '排序', width: 80 },
  { prop: 'status', label: '状态', width: 80, type: 'enum', options: ENABLE_STATUS_OPTIONS },
]

const filters = reactive({
  levelName: '',
  status: '',
})

function search(loadData) {
  loadData({
    levelName: filters.levelName || undefined,
    status: filters.status === '' ? undefined : Number(filters.status),
  })
}

function reset(loadData) {
  Object.assign(filters, { levelName: '', status: '' })
  loadData({ levelName: undefined, status: undefined })
}
</script>

<template>
  <CrudPage
    title="会员等级 / 成长值规则"
    :api="memberLevelApi"
    :columns="columns"
    :create-defaults="{ minGrowth: 0, maxGrowth: 999, sort: 0, status: 1 }"
  >
    <template #toolbar="{ loadData }">
      <el-alert type="info" show-icon :closable="false" style="margin-bottom: 12px">
        成长值区间决定用户等级；可与 VIP 套餐/权益配合使用。
      </el-alert>
      <el-form inline class="filter-form" @submit.prevent="search(loadData)">
        <el-form-item label="等级名称"><el-input v-model="filters.levelName" clearable /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filters.status" clearable style="width: 100px">
            <el-option label="启用" :value="1" /><el-option label="停用" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" native-type="submit">查询</el-button>
          <el-button @click="reset(loadData)">重置</el-button>
        </el-form-item>
      </el-form>
    </template>
    <template #form="{ form }">
      <el-form-item label="等级名称" prop="levelName" :rules="[{ required: true, message: '请输入等级名称' }]">
        <el-input v-model="form.levelName" placeholder="如 普通会员 / 银卡" />
      </el-form-item>
      <el-form-item label="成长值下限"><el-input-number v-model="form.minGrowth" :min="0" /></el-form-item>
      <el-form-item label="成长值上限"><el-input-number v-model="form.maxGrowth" :min="0" /></el-form-item>
      <el-form-item label="等级图标"><ImageUpload v-model="form.icon" /></el-form-item>
      <el-form-item label="权益说明">
        <el-input v-model="form.benefitsJson" type="textarea" :rows="3" placeholder="可选，给前端展示的权益文案" />
      </el-form-item>
      <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
      <el-form-item label="状态">
        <el-select v-model="form.status"><el-option label="启用" :value="1" /><el-option label="停用" :value="2" /></el-select>
      </el-form-item>
    </template>
  </CrudPage>
</template>

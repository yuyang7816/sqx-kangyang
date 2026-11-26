<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import { vipRightsApi } from '@/api/modules/vip-rights'

const columns = [
  { prop: 'name', label: '权益名称', minWidth: 140 },
  { prop: 'img', label: '图标', width: 88, type: 'image', imageSize: 40 },
  { prop: 'sort', label: '排序', width: 80 },
]
</script>

<template>
  <CrudPage title="VIP权益" :api="vipRightsApi" :columns="columns" :create-defaults="{ sort: 1 }">
    <template #toolbar>
      <el-alert type="info" show-icon :closable="false" style="margin-bottom: 12px">
        权益图标请使用上传组件；与会员等级权益说明可配合展示。
      </el-alert>
    </template>
    <template #form="{ form }">
      <el-form-item label="权益名称"><el-input v-model="form.name" /></el-form-item>
      <el-form-item label="权益图标"><ImageUpload v-model="form.img" /></el-form-item>
      <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
    </template>
  </CrudPage>
</template>

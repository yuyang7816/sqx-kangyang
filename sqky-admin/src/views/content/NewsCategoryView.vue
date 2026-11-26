<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import { newsCategoryApi } from '@/api/modules/news'
import { ENABLE_STATUS_OPTIONS } from '@/constants/labels'

const columns = [
  { prop: 'categoryName', label: '分类名称', minWidth: 140 },
  { prop: 'sort', label: '排序', width: 80 },
  { prop: 'status', label: '状态', width: 90, type: 'enum', options: ENABLE_STATUS_OPTIONS },
]
</script>

<template>
  <CrudPage
    title="资讯分类"
    :api="newsCategoryApi"
    :columns="columns"
    :create-defaults="{ sort: 0, status: 1 }"
  >
    <template #form="{ form }">
      <el-form-item label="分类名称" prop="categoryName" :rules="[{ required: true, message: '请输入分类名称' }]">
        <el-input
          :model-value="form.categoryName ?? form.name"
          placeholder="如 推荐 / 养生 / 饮食 / 运动 / 科普 / 社区公告"
          @update:model-value="form.categoryName = $event"
        />
      </el-form-item>
      <el-form-item label="排序">
        <el-input-number v-model="form.sort" :min="0" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="form.status">
          <el-option label="启用" :value="1" />
          <el-option label="停用" :value="2" />
        </el-select>
      </el-form-item>
    </template>
  </CrudPage>
</template>

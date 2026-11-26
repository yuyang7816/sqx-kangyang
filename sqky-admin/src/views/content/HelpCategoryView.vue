<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import { helpCategoryApi } from '@/api/modules/help'
import { ENABLE_STATUS_OPTIONS } from '@/constants/labels'

const columns = [
  { prop: 'name', label: '分类名称', minWidth: 140 },
  { prop: 'sort', label: '排序', width: 80 },
  { prop: 'status', label: '状态', width: 90, type: 'enum', options: ENABLE_STATUS_OPTIONS },
]
</script>

<template>
  <CrudPage
    title="帮助分类"
    :api="helpCategoryApi"
    :columns="columns"
    :create-defaults="{ sort: 0, status: 1 }"
  >
    <template #form="{ form }">
      <el-form-item label="分类名称" prop="name" :rules="[{ required: true, message: '请输入分类名称' }]">
        <el-input v-model="form.name" placeholder="如 使用指南 / 常见问题" />
      </el-form-item>
      <el-form-item label="图标名">
        <el-input v-model="form.icon" placeholder="可选，如 question-circle（小程序内置图标名）" />
        <div class="form-tip">不填则使用默认图标；一般保持默认即可</div>
      </el-form-item>
      <el-form-item label="主题色">
        <el-input v-model="form.color" placeholder="如 #FF5722，可选" />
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

<style scoped>
.form-tip {
  margin-top: 4px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
</style>

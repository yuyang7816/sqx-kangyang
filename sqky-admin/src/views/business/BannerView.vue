<script setup>
import { reactive } from 'vue'
import CrudPage from '@/components/common/CrudPage.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import JumpTargetFields from '@/components/common/JumpTargetFields.vue'
import { bannerApi, updateBannerStateApi } from '@/api/modules/banner'
import { BANNER_JUMP_TYPE_OPTIONS, BANNER_STATE_OPTIONS, normalizeBannerState } from '@/constants/labels'
import { showSuccess } from '@/utils/modal'

const columns = [
  { prop: 'name', label: '名称', minWidth: 140 },
  { prop: 'imageUrl', label: '图片', width: 100, type: 'image', imageSize: 56 },
  { prop: 'jumpType', label: '跳转类型', width: 100, type: 'enum', options: BANNER_JUMP_TYPE_OPTIONS },
  {
    prop: 'jumpDesc',
    label: '跳转说明',
    minWidth: 160,
    formatter: (_, row) => {
      if (row.jumpType === 4 || row.jumpType === 1) return row.url || '-'
      if (row.jumpId) return row.jumpName || row.jumpTitle || '已配置跳转目标'
      return '-'
    },
  },
  { prop: 'sort', label: '排序', width: 80 },
  {
    prop: 'state',
    label: '状态',
    width: 90,
    type: 'enum',
    options: BANNER_STATE_OPTIONS,
    formatter: (value) => {
      const hit = BANNER_STATE_OPTIONS.find((item) => item.value === normalizeBannerState(value))
      return hit?.label || '-'
    },
  },
]

const filters = reactive({ name: '', state: '' })

async function toggleState(row) {
  const state = normalizeBannerState(row.state) === 1 ? 2 : 1
  await updateBannerStateApi({ id: row.id, state })
  showSuccess('状态已更新')
  row.state = state
}

function search(loadData) {
  loadData({
    name: filters.name || undefined,
    state: filters.state === '' ? undefined : Number(filters.state),
  })
}

function reset(loadData) {
  filters.name = ''
  filters.state = ''
  loadData({ name: undefined, state: undefined })
}
</script>

<template>
  <CrudPage
    title="轮播图"
    :api="bannerApi"
    :columns="columns"
    :default-query="{ classify: 1 }"
    :create-defaults="{ classify: 1, sort: 1, state: 1, jumpType: 1, quickEntry: 0 }"
  >
    <template #toolbar="{ loadData }">
      <el-form inline class="filter-form" @submit.prevent="search(loadData)">
        <el-form-item label="名称">
          <el-input v-model="filters.name" clearable placeholder="轮播名称" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filters.state" clearable placeholder="全部" style="width: 120px">
            <el-option v-for="item in BANNER_STATE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" native-type="submit">查询</el-button>
          <el-button @click="reset(loadData)">重置</el-button>
        </el-form-item>
      </el-form>
    </template>
    <template #actions="{ row }">
      <el-button link type="warning" @click="toggleState(row)">
        {{ normalizeBannerState(row.state) === 1 ? '隐藏' : '启用' }}
      </el-button>
    </template>
    <template #form="{ form }">
      <el-form-item label="名称" prop="name" :rules="[{ required: true, message: '请输入名称' }]">
        <el-input v-model="form.name" />
      </el-form-item>
      <el-form-item label="图片" prop="imageUrl">
        <ImageUpload v-model="form.imageUrl" />
      </el-form-item>
      <el-form-item label="跳转类型">
        <el-select v-model="form.jumpType" style="width: 100%">
          <el-option v-for="item in BANNER_JUMP_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <JumpTargetFields :form="form" />
      <el-form-item label="排序">
        <el-input-number v-model="form.sort" :min="0" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select
          :model-value="normalizeBannerState(form.state)"
          style="width: 100%"
          @update:model-value="(v) => (form.state = v)"
        >
          <el-option v-for="item in BANNER_STATE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="描述">
        <el-input v-model="form.description" type="textarea" :rows="3" />
      </el-form-item>
    </template>
  </CrudPage>
</template>

<style scoped>
.filter-form {
  margin-bottom: 12px;
}
.form-tip {
  margin-top: 4px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
  line-height: 1.4;
}
</style>

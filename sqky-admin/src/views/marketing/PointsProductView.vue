<script setup>
import { onMounted, reactive, ref } from 'vue'
import CrudPage from '@/components/common/CrudPage.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import RichHtmlEditor from '@/components/common/RichHtmlEditor.vue'
import { pointsProductApi } from '@/api/modules/points'
import { listDictByType } from '@/api/modules/dicts'

const categoryOptions = ref([])

const columns = [
  { prop: 'image', label: '封面', width: 88, type: 'image', imageSize: 48 },
  { prop: 'name', label: '商品名称', minWidth: 140 },
  { prop: 'categoryName', label: '分类', width: 100 },
  { prop: 'points', label: '所需积分', width: 100 },
  { prop: 'stock', label: '库存', width: 80 },
  { prop: 'exchangeCount', label: '已兑换', width: 90 },
]

const filters = reactive({
  productCode: '',
  name: '',
  categoryCode: '',
})

function search(loadData) {
  loadData({
    name: filters.name || undefined,
    categoryCode: filters.categoryCode || undefined,
  })
}

function reset(loadData) {
  Object.assign(filters, { productCode: '', name: '', categoryCode: '' })
  loadData({ productCode: undefined, name: undefined, categoryCode: undefined })
}

function onCategoryChange(form, code) {
  const hit = categoryOptions.value.find((o) => o.value === code)
  form.categoryCode = code || ''
  form.categoryName = hit?.label || hit?.name || code || ''
}

onMounted(async () => {
  try {
    categoryOptions.value = await listDictByType('积分商品分类')
  } catch (_) {
    categoryOptions.value = []
  }
})
</script>

<template>
  <CrudPage
    title="积分商品"
    :api="pointsProductApi"
    :columns="columns"
    dialog-width="760px"
    :create-defaults="{ pointsCost: 100, stock: 0, status: 1, sort: 0, categoryCode: '', categoryName: '' }"
  >
    <template #toolbar="{ loadData }">
      <el-form inline class="filter-form" @submit.prevent="search(loadData)">
        <el-form-item label="商品名称"><el-input v-model="filters.name" clearable placeholder="商品名称" /></el-form-item>
        <el-form-item label="分类">
          <el-select v-model="filters.categoryCode" clearable placeholder="全部" style="width: 140px">
            <el-option v-for="o in categoryOptions" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" native-type="submit">查询</el-button>
          <el-button @click="reset(loadData)">重置</el-button>
        </el-form-item>
      </el-form>
    </template>
    <template #form="{ form }">
      <el-form-item label="商品名称" prop="name" :rules="[{ required: true, message: '请输入商品名称' }]">
        <el-input v-model="form.name" />
      </el-form-item>
      <el-form-item label="分类" prop="categoryCode" :rules="[{ required: true, message: '请选择分类' }]">
        <el-select
          :model-value="form.categoryCode"
          filterable
          placeholder="请选择（在业务字典维护）"
          style="width: 100%"
          @update:model-value="(v) => onCategoryChange(form, v)"
        >
          <el-option v-for="o in categoryOptions" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="封面图"><ImageUpload v-model="form.image" /></el-form-item>
      <el-form-item label="所需积分"><el-input-number v-model="form.pointsCost" :min="1" /></el-form-item>
      <el-form-item label="库存"><el-input-number v-model="form.stock" :min="0" /></el-form-item>
      <el-form-item label="详情">
        <RichHtmlEditor v-model="form.detailHtml" placeholder="商品详情，支持排版" :min-height="180" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="form.status"><el-option label="上架" :value="1" /><el-option label="下架" :value="2" /></el-select>
      </el-form-item>
      <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
    </template>
  </CrudPage>
</template>

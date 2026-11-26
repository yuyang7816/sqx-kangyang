<script setup>
import { onMounted, reactive, ref } from 'vue'
import CrudPage from '@/components/common/CrudPage.vue'
import RichHtmlEditor from '@/components/common/RichHtmlEditor.vue'
import { helpArticleApi, helpCategoryApi } from '@/api/modules/help'
import { PUBLISH_STATUS_OPTIONS, YES_NO_OPTIONS } from '@/constants/labels'

const categoryOptions = ref([])

const columns = [
  { prop: 'title', label: '标题', minWidth: 160 },
  { prop: 'categoryName', label: '分类', width: 120 },
  { prop: 'isHot', label: '热门', width: 80, type: 'enum', options: YES_NO_OPTIONS },
  { prop: 'views', label: '阅读量', width: 90 },
  { prop: 'status', label: '状态', width: 90, type: 'enum', options: PUBLISH_STATUS_OPTIONS },
]

const filters = reactive({
  articleCode: '',
  title: '',
  categoryName: '',
  status: '',
})

async function loadCategories() {
  const data = await helpCategoryApi.page({ page: 1, limit: 200, status: 1 })
  categoryOptions.value = data.list || []
}

function search(loadData) {
  loadData({
    title: filters.title || undefined,
    categoryName: filters.categoryName || undefined,
    status: filters.status === '' ? undefined : Number(filters.status),
  })
}

function reset(loadData) {
  Object.assign(filters, { articleCode: '', title: '', categoryName: '', status: '' })
  loadData({ articleCode: undefined, title: undefined, categoryName: undefined, status: undefined })
}

onMounted(loadCategories)
</script>

<template>
  <CrudPage
    title="帮助文章"
    :api="helpArticleApi"
    :columns="columns"
    dialog-width="760px"
    :create-defaults="{ status: 1, sort: 0, isHot: 0 }"
  >
    <template #toolbar="{ loadData }">
      <el-form inline class="filter-form" @submit.prevent="search(loadData)">
        <el-form-item label="标题">
          <el-input v-model="filters.title" clearable placeholder="标题关键词" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="filters.categoryName" clearable placeholder="全部" style="width: 160px">
            <el-option v-for="item in categoryOptions" :key="item.id" :label="item.name" :value="item.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filters.status" clearable placeholder="全部" style="width: 100px">
            <el-option label="发布" :value="1" />
            <el-option label="草稿" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" native-type="submit">查询</el-button>
          <el-button @click="reset(loadData)">重置</el-button>
        </el-form-item>
      </el-form>
    </template>
    <template #form="{ form }">
      <el-form-item label="分类">
        <el-select v-model="form.categoryId" filterable style="width: 100%">
          <el-option
            v-for="item in categoryOptions"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="标题">
        <el-input v-model="form.title" />
      </el-form-item>
      <el-form-item label="正文">
        <RichHtmlEditor v-model="form.content" placeholder="帮助文章正文，支持标题、段落、列表排版" />
      </el-form-item>
      <el-form-item label="热门">
        <el-select v-model="form.isHot">
          <el-option label="否" :value="0" />
          <el-option label="是" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="form.status">
          <el-option label="发布" :value="1" />
          <el-option label="草稿" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="排序">
        <el-input-number v-model="form.sort" :min="0" />
      </el-form-item>
    </template>
  </CrudPage>
</template>

<style scoped>
.filter-form {
  margin-bottom: 12px;
}
</style>

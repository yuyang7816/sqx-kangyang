<script setup>
import { onMounted, reactive, ref } from 'vue'
import CrudPage from '@/components/common/CrudPage.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import RichHtmlEditor from '@/components/common/RichHtmlEditor.vue'
import { newsArticleApi, newsCategoryApi } from '@/api/modules/news'
import { communityApi } from '@/api/modules/community-base'
import { PUBLISH_STATUS_OPTIONS, YES_NO_OPTIONS } from '@/constants/labels'

const categoryOptions = ref([])
const communityOptions = ref([])

const columns = [
  { prop: 'cover', label: '封面', width: 88, type: 'image', imageSize: 48 },
  { prop: 'title', label: '标题', minWidth: 160 },
  { prop: 'categoryName', label: '分类', width: 100 },
  { prop: 'isRecommend', label: '推荐', width: 80, type: 'enum', options: YES_NO_OPTIONS },
  { prop: 'publishDate', label: '发布日期', width: 120 },
  { prop: 'views', label: '阅读量', width: 90 },
  { prop: 'status', label: '状态', width: 90, type: 'enum', options: PUBLISH_STATUS_OPTIONS },
]

const filters = reactive({
  articleCode: '',
  title: '',
  categoryName: '',
  communityId: '',
  isRecommend: '',
  status: '',
})

function categoryLabel(item) {
  return item?.categoryName || item?.name || ''
}

function isPublishCategory(item) {
  const code = item?.categoryCode || ''
  const name = categoryLabel(item)
  return code !== 'recommend' && name !== '推荐'
}

function categoryOptionLabel(item) {
  const name = categoryLabel(item)
  if ((item?.categoryCode === 'notice') || name === '社区公告' || name === '公告') {
    return '社区公告（社区页公告栏）'
  }
  return name
}

async function loadCategories() {
  const data = await newsCategoryApi.page({ page: 1, limit: 200, status: 1 })
  categoryOptions.value = (data.list || []).filter(isPublishCategory)
}

async function loadCommunities() {
  try {
    const data = await communityApi.page({ page: 1, limit: 500, status: 1 })
    communityOptions.value = data.list || []
  } catch (e) {
    communityOptions.value = []
  }
}

function search(loadData) {
  loadData({
    title: filters.title || undefined,
    categoryName: filters.categoryName || undefined,
    communityId: filters.communityId === '' ? undefined : Number(filters.communityId),
    isRecommend: filters.isRecommend === '' ? undefined : Number(filters.isRecommend),
    status: filters.status === '' ? undefined : Number(filters.status),
  })
}

function reset(loadData) {
  Object.assign(filters, {
    articleCode: '',
    title: '',
    categoryName: '',
    communityId: '',
    isRecommend: '',
    status: '',
  })
  loadData({
    articleCode: undefined,
    title: undefined,
    categoryName: undefined,
    communityId: undefined,
    isRecommend: undefined,
    status: undefined,
  })
}

onMounted(() => {
  loadCategories()
  loadCommunities()
})
</script>

<template>
  <CrudPage
    title="资讯与公告"
    :api="newsArticleApi"
    :columns="columns"
    dialog-width="760px"
    :create-defaults="{ status: 1, sort: 0, isRecommend: 0, communityId: null }"
  >
    <template #toolbar="{ loadData }">
      <el-form inline class="filter-form" @submit.prevent="search(loadData)">
        <el-form-item label="标题">
          <el-input v-model="filters.title" clearable placeholder="标题关键词" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="filters.categoryName" clearable placeholder="全部" style="width: 180px">
            <el-option
              v-for="item in categoryOptions"
              :key="item.id"
              :label="categoryOptionLabel(item)"
              :value="categoryLabel(item)"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="所属社区">
          <el-select v-model="filters.communityId" clearable filterable placeholder="全部" style="width: 160px">
            <el-option v-for="c in communityOptions" :key="c.id" :label="c.communityName || c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="是否推荐">
          <el-select v-model="filters.isRecommend" clearable placeholder="全部" style="width: 100px">
            <el-option label="是" :value="1" />
            <el-option label="否" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filters.status" clearable placeholder="全部" style="width: 100px">
            <el-option v-for="item in PUBLISH_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" native-type="submit">查询</el-button>
          <el-button @click="reset(loadData)">重置</el-button>
        </el-form-item>
      </el-form>
    </template>
    <template #form="{ form }">
      <el-form-item
        label="所属社区"
        prop="communityId"
        :rules="[{ required: true, message: '请选择所属社区' }]"
      >
        <el-select v-model="form.communityId" filterable placeholder="选择社区（居民端按社区可见）" style="width: 100%">
          <el-option v-for="c in communityOptions" :key="c.id" :label="c.communityName || c.name" :value="c.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="分类" prop="categoryId" :rules="[{ required: true, message: '请选择分类' }]">
        <el-select v-model="form.categoryId" filterable style="width: 100%">
          <el-option
            v-for="item in categoryOptions"
            :key="item.id"
            :label="categoryOptionLabel(item)"
            :value="item.id"
          />
        </el-select>
        <div class="form-tip">选「社区公告」会出现在居民端社区页公告栏，不会进入健康资讯列表。</div>
      </el-form-item>
      <el-form-item label="标题" prop="title" :rules="[{ required: true, message: '请输入标题' }]">
        <el-input v-model="form.title" />
      </el-form-item>
      <el-form-item label="摘要">
        <el-input v-model="form.summary" type="textarea" :rows="2" />
      </el-form-item>
      <el-form-item label="封面图">
        <ImageUpload v-model="form.cover" tip="支持 jpg/png，单张不超过 5MB" />
      </el-form-item>
      <el-form-item label="正文">
        <RichHtmlEditor v-model="form.content" placeholder="公告/资讯正文，支持标题、段落、列表排版" />
      </el-form-item>
      <el-form-item label="发布日期">
        <el-date-picker v-model="form.publishDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
      </el-form-item>
      <el-form-item label="是否推荐">
        <el-select v-model="form.isRecommend">
          <el-option label="否" :value="0" />
          <el-option label="是" :value="1" />
        </el-select>
        <div class="form-tip">推荐后会出现在居民端「推荐」资讯列表</div>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="form.status">
          <el-option v-for="item in PUBLISH_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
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
.form-tip {
  margin-top: 4px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
</style>

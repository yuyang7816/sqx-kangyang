<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { activityApi } from '@/api/modules/activity'
import { mallProductApi } from '@/api/modules/mall-product'
import { newsArticleApi } from '@/api/modules/news'

const props = defineProps({
  form: { type: Object, required: true },
  pagePlaceholder: { type: String, default: '如 /pages/activity/index' },
})

const activityOptions = ref([])
const productOptions = ref([])
const newsOptions = ref([])

const jumpType = computed(() => Number(props.form.jumpType))
const needTargetId = computed(() => [2, 3, 5].includes(jumpType.value))
const needUrl = computed(() => [1, 4].includes(jumpType.value))

watch(jumpType, (next, prev) => {
  if (prev !== undefined && Number(next) !== Number(prev)) {
    props.form.jumpId = undefined
  }
})

onMounted(async () => {
  try {
    const [a, p, n] = await Promise.all([
      activityApi.page({ page: 1, limit: 500 }),
      mallProductApi.page({ page: 1, limit: 500, status: 1 }),
      newsArticleApi.page({ page: 1, limit: 500, status: 1 }),
    ])
    activityOptions.value = a.list || []
    productOptions.value = p.list || []
    newsOptions.value = n.list || []
  } catch {
    activityOptions.value = []
    productOptions.value = []
    newsOptions.value = []
  }
})
</script>

<template>
  <el-form-item v-if="needTargetId" label="跳转目标" required>
    <el-select
      v-if="jumpType === 2"
      v-model="form.jumpId"
      filterable
      placeholder="选择社区活动"
      style="width: 100%"
    >
      <el-option v-for="item in activityOptions" :key="item.id" :label="item.title" :value="item.id" />
    </el-select>
    <el-select
      v-else-if="jumpType === 3"
      v-model="form.jumpId"
      filterable
      placeholder="选择商城商品"
      style="width: 100%"
    >
      <el-option v-for="item in productOptions" :key="item.id" :label="item.name" :value="item.id" />
    </el-select>
    <el-select
      v-else
      v-model="form.jumpId"
      filterable
      placeholder="选择资讯或公告"
      style="width: 100%"
    >
      <el-option
        v-for="item in newsOptions"
        :key="item.id"
        :label="item.categoryName ? `${item.title}（${item.categoryName}）` : item.title"
        :value="item.id"
      />
    </el-select>
  </el-form-item>
  <el-form-item v-if="needUrl" :label="jumpType === 1 ? '外链地址' : '小程序页面'">
    <el-input
      v-model="form.url"
      :placeholder="jumpType === 1 ? 'https://...' : pagePlaceholder"
    />
  </el-form-item>
</template>

<template>
  <view class="help-detail-page">
    <sqx-nav-bar :title="pageTitle" />

    <!-- 分类文章列表 -->
    <view v-if="isCategory" class="page-body">
      <sqx-empty
        v-if="!loading && !categoryList.length"
        use-uicon
        icon="file-text"
        text="暂无帮助内容"
      />
      <sqx-card
        v-else-if="categoryList.length"
        padding="none"
        :radius="20"
        margin="20rpx 24rpx 0"
        class="faq-list"
      >
        <view
          v-for="item in categoryList"
          :key="item.id"
          class="faq-row"
          hover-class="none"
          @click="openArticle(item.id)"
        >
          <text class="faq-row__title">{{ item.title }}</text>
          <u-icon name="arrow-right" color="#ccc" size="16" />
        </view>
      </sqx-card>
      <u-loadmore v-if="categoryList.length > 0" :status="loadStatus" />
    </view>

    <!-- 文章详情 -->
    <view v-else-if="article" class="page-body">
      <sqx-card padding="lg" :radius="20" margin="20rpx 24rpx 0" class="article-card">
        <view class="article-meta">
          <text v-if="article.categoryName" class="article-tag">{{ article.categoryName }}</text>
          <text v-if="articleDate" class="article-date">{{ articleDate }}</text>
        </view>
        <text class="article-title">{{ article.title }}</text>
        <view class="article-divider" />
        <u-parse :content="article.content || ''" class="rich-content" />
      </sqx-card>

      <sqx-card
        v-if="relatedList.length"
        padding="none"
        :radius="20"
        margin="20rpx 24rpx 0"
      >
        <view class="related-head">
          <view class="related-head__bar" />
          <text class="related-head__title">相关问题</text>
        </view>
        <view
          v-for="item in relatedList"
          :key="item.id"
          class="faq-row"
          hover-class="none"
          @click="openArticle(item.id)"
        >
          <text class="faq-row__title">{{ item.title }}</text>
          <u-icon name="arrow-right" color="#ccc" size="16" />
        </view>
      </sqx-card>
    </view>

    <view v-else-if="loading" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载中...</text>
    </view>

    <sqx-empty
      v-else
      use-uicon
      icon="file-text"
      text="暂无帮助内容"
    />

    <view class="bottom-spacer" />
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiHelpDetail, apiHelpList } from '@/api/index.js'
import { showToast } from '@/utils/index.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'

const article = ref(null)
const articleId = ref('')
const relatedList = ref([])
const categoryList = ref([])
const pageTitle = ref('帮助详情')
const isCategory = ref(false)
const loading = ref(true)
const page = ref(1)
const loadStatus = ref('loadmore')
const categoryId = ref(null)

const articleDate = computed(() => formatArticleDate(article.value?.updatedAt))

const decodeTitle = (title) => {
  if (!title) return ''
  try {
    return decodeURIComponent(title)
  } catch (e) {
    return title
  }
}

function formatArticleDate(v) {
  if (!v) return ''
  const s = String(v)
  return s.length >= 10 ? s.slice(0, 10) : s
}

const loadCategoryList = async (reset = false) => {
  if (!categoryId.value) return
  if (loading.value) return
  if (!reset && loadStatus.value !== 'loadmore') return

  if (reset) {
    page.value = 1
    categoryList.value = []
    loadStatus.value = 'loadmore'
  }

  loading.value = true
  try {
    await withListLoading(async () => {
      const res = await apiHelpList(categoryId.value, '', page.value, PAGE_LIMIT)
      if (res.code === 0) {
        const items = res.data?.list || []
        categoryList.value = reset ? items : [...categoryList.value, ...items]
        if (items.length < PAGE_LIMIT) loadStatus.value = 'nomore'
        else {
          loadStatus.value = 'loadmore'
          page.value++
        }
      } else {
        showToast(res.msg || '加载失败')
        if (reset) loadStatus.value = 'nomore'
      }
    })
  } catch (e) {
    showToast('加载失败')
    if (reset) loadStatus.value = 'nomore'
  } finally {
    loading.value = false
  }
}

async function loadRelated(catId, excludeId) {
  relatedList.value = []
  if (!catId) return
  try {
    const res = await apiHelpList(catId, '', 1, 8)
    if (res.code !== 0) return
    relatedList.value = (res.data?.list || [])
      .filter((item) => String(item.id) !== String(excludeId))
      .slice(0, 5)
  } catch (e) {
    relatedList.value = []
  }
}

async function loadArticle({ silent = false } = {}) {
  if (!articleId.value) return
  if (!silent) loading.value = true
  try {
    const res = await apiHelpDetail(articleId.value)
    if (res.code === 0 && res.data) {
      article.value = res.data
      await loadRelated(res.data.categoryId, res.data.id)
    } else {
      if (!silent) {
        article.value = null
        relatedList.value = []
      }
      showToast(res.msg || '加载失败')
    }
  } catch (e) {
    if (!silent) {
      article.value = null
      relatedList.value = []
    }
    showToast('加载失败')
  } finally {
    loading.value = false
  }
}

onLoad(async ({ id, type, title }) => {
  if (type === 'category') {
    isCategory.value = true
    pageTitle.value = decodeTitle(title) || '帮助中心'
    categoryId.value = id
    loading.value = false
    await loadCategoryList(true)
    return
  }

  isCategory.value = false
  pageTitle.value = '帮助详情'
  articleId.value = id || ''
  await loadArticle()
})

onPullDownRefresh(async () => {
  try {
    if (isCategory.value) await loadCategoryList(true)
    else await loadArticle({ silent: true })
  } finally {
    try { uni.stopPullDownRefresh() } catch (e) {}
  }
})

onReachBottom(() => {
  if (isCategory.value && loadStatus.value === 'loadmore') loadCategoryList()
})

const openArticle = (id) => {
  uni.navigateTo({ url: `/pages/help/detail?id=${id}` })
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.help-detail-page {
  min-height: 100vh;
  width: 100%;
  box-sizing: border-box;
  background: $sqx-bg-page;
}

.page-body {
  width: 100%;
  box-sizing: border-box;
}

.page-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 50vh;
  padding: $sqx-gap-page;
}

.page-loading__text {
  margin-top: 20rpx;
  font-size: 28rpx;
  color: $sqx-text-secondary;
}

.article-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12rpx 16rpx;
  margin-bottom: 20rpx;
}

.article-tag {
  display: inline-flex;
  align-items: center;
  height: $sqx-btn-h-sm;
  padding: 0 $sqx-btn-px-sm;
  border-radius: $sqx-radius-sm;
  background: $sqx-brand-light;
  color: $sqx-brand;
  font-size: $sqx-btn-fs-sm;
  font-weight: 600;
  line-height: 1;
}

.article-date {
  font-size: 24rpx;
  color: $sqx-text-secondary;
  line-height: 1.2;
}

.article-title {
  display: block;
  font-size: 36rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  line-height: 1.45;
  overflow-wrap: anywhere;
}

.article-divider {
  height: 1rpx;
  background: $sqx-border;
  margin: 28rpx 0 24rpx;
}

.related-head {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 24rpx 24rpx 8rpx;
}

.related-head__bar {
  width: 8rpx;
  height: 28rpx;
  border-radius: 8rpx;
  background: $sqx-brand-gradient;
  flex-shrink: 0;
}

.related-head__title {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  line-height: 1.3;
}

.faq-list .faq-row:first-child {
  border-top: none;
}

.faq-row {
  display: flex;
  align-items: center;
  padding: 28rpx 24rpx;
  border-top: 1rpx solid $sqx-border;
  -webkit-tap-highlight-color: transparent;
}

.faq-row__title {
  flex: 1;
  min-width: 0;
  font-size: 28rpx;
  color: $sqx-text-body;
  line-height: 1.5;
  padding-right: 16rpx;
}

.rich-content {
  display: block;
  width: 100%;
  min-width: 0;
  max-width: 100%;
  box-sizing: border-box;
  overflow: hidden;
  overflow-wrap: anywhere;
  word-break: break-word;
  font-size: 30rpx;
  line-height: 1.85;
  color: $sqx-text-body;

  :deep(img),
  :deep(image) {
    max-width: 100% !important;
    height: auto !important;
    border-radius: $sqx-radius-md;
    margin: 12rpx 0;
    box-sizing: border-box;
  }

  :deep(p) {
    margin: 0 0 20rpx;
  }

  :deep(p:last-child) {
    margin-bottom: 0;
  }

  :deep(strong),
  :deep(b) {
    color: $sqx-text-primary;
    font-weight: 700;
  }

  :deep(ul),
  :deep(ol) {
    margin: 0 0 20rpx;
    padding-left: 40rpx;
  }

  :deep(li) {
    margin: 0 0 12rpx;
  }

  :deep(h1),
  :deep(h2),
  :deep(h3) {
    margin: 0 0 16rpx;
    color: $sqx-text-primary;
    font-weight: 700;
    line-height: 1.4;
  }

  :deep(h1) { font-size: 34rpx; }
  :deep(h2) { font-size: 32rpx; }
  :deep(h3) { font-size: 30rpx; }

  :deep(a) {
    color: $sqx-brand;
  }
}

.bottom-spacer {
  height: calc(48rpx + constant(safe-area-inset-bottom));
  height: calc(48rpx + env(safe-area-inset-bottom));
}
</style>

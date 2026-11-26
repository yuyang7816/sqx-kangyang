<template>
  <view class="article-page" :class="{ 'article-page--notice': isNotice }">
    <sqx-nav-bar :title="navTitle" />

    <view v-if="loading" class="loading-wrap">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="loading-wrap__text">加载中...</text>
    </view>

    <scroll-view v-else scroll-y class="scroll-body">
      <view v-if="detail.cover" class="cover-wrap">
        <sqx-cover-gallery :urls="[detail.cover]" />
      </view>

      <view class="article-main">
        <text class="kicker">{{ categoryLabel }}</text>
        <text class="article-title">{{ detail.title }}</text>
        <view class="article-meta">
          <text v-if="publishLabel">{{ publishLabel }}</text>
          <text v-if="detail.author" class="meta-dot">·</text>
          <text v-if="detail.author">{{ detail.author }}</text>
          <text v-if="viewsLabel" class="meta-dot">·</text>
          <text v-if="viewsLabel">{{ viewsLabel }}</text>
        </view>

        <view class="article-rule" />

        <u-parse class="article-body" :content="detail.content || ''" />

        <view v-if="detail.tags && detail.tags.length" class="article-tags">
          <text
            v-for="tag in detail.tags"
            :key="tag"
            class="article-tag"
          >{{ tag }}</text>
        </view>
      </view>

      <view class="scroll-end" />
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiNewsDetail } from '@/api/index.js'
import { showToast } from '@/utils/index.js'

const loading = ref(true)
const newsId = ref('')
const detail = reactive({
  title: '',
  cover: '',
  publishDate: '',
  views: 0,
  author: '',
  categoryName: '',
  content: '',
  tags: [],
})

const isNotice = computed(() => (
  detail.categoryName === '社区公告' || detail.categoryName === '公告'
))
const navTitle = computed(() => (isNotice.value ? '公告详情' : '资讯详情'))
const categoryLabel = computed(() => detail.categoryName || (isNotice.value ? '社区公告' : '健康资讯'))
const publishLabel = computed(() => formatPublishDate(detail.publishDate))
const viewsLabel = computed(() => {
  const n = Number(detail.views)
  if (!Number.isFinite(n) || n < 0) return ''
  return `${n} 次阅读`
})

function formatPublishDate(value) {
  if (!value) return ''
  const s = String(value).slice(0, 10)
  const m = s.match(/^(\d{4})-(\d{2})-(\d{2})/)
  if (!m) return s
  return `${Number(m[1])}年${Number(m[2])}月${Number(m[3])}日`
}

const loadDetail = async (id) => {
  loading.value = true
  try {
    const res = await apiNewsDetail(id)
    if (res.code === 0 && res.data) {
      Object.assign(detail, res.data)
    }
  } catch (e) {
    showToast('加载失败')
  }
  loading.value = false
}

onLoad((opts) => {
  if (opts?.id) {
    newsId.value = opts.id
    loadDetail(opts.id)
  } else {
    loading.value = false
  }
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.article-page {
  min-height: 100vh;
  background: $sqx-bg-page;
}

.article-page--notice {
  background: #f4f6f5;
}

.loading-wrap {
  min-height: 70vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
}

.loading-wrap__text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.scroll-body {
  height: 100vh;
}

.cover-wrap {
  width: 100%;
  overflow: hidden;
  background: $sqx-bg-page;
}

.article-main {
  padding: 40rpx 40rpx 8rpx;
  background: $sqx-bg-card;
}

.article-page--notice .article-main {
  margin-top: 0;
  padding-top: 48rpx;
}

.kicker {
  display: block;
  margin-bottom: 16rpx;
  font-size: 24rpx;
  font-weight: 600;
  letter-spacing: 0.12em;
  color: $sqx-brand;
  line-height: 1.2;
}

.article-title {
  display: block;
  font-size: 36rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  line-height: 1.4;
}

.article-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8rpx 0;
  margin-top: 20rpx;
  font-size: 24rpx;
  color: $sqx-text-secondary;
  line-height: 1.4;
}

.meta-dot {
  margin: 0 10rpx;
  color: $sqx-text-placeholder;
}

.article-rule {
  height: 1rpx;
  margin: 36rpx 0 32rpx;
  background: $sqx-border;
}

.article-body {
  max-width: 100%;
  box-sizing: border-box;
  overflow: hidden;
  overflow-wrap: anywhere;
  word-break: break-word;
  font-size: 32rpx;
  color: $sqx-text-body;
  line-height: 1.85;
}

.article-body :deep(p) {
  margin: 0 0 0.8em;
  text-align: left;
}

.article-body :deep(p:last-child) {
  margin-bottom: 0;
}

.article-body :deep(._ul),
.article-body :deep(._ol),
.article-body :deep(ul),
.article-body :deep(ol) {
  margin: 0.6em 0;
  padding-left: 1.2em;
  text-align: left;
}

.article-body :deep(._li),
.article-body :deep(li) {
  margin-left: 0;
  padding-left: 0;
  text-align: left;
}

.article-body :deep(img),
.article-body :deep(image) {
  max-width: 100% !important;
  height: auto !important;
  border-radius: $sqx-radius-md;
}

.article-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: 40rpx;
}

.article-tag {
  font-size: 24rpx;
  color: $sqx-text-secondary;
  line-height: 1.2;
}

.scroll-end {
  height: calc(48rpx + env(safe-area-inset-bottom));
  background: $sqx-bg-card;
}
</style>

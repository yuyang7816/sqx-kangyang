<template>
  <view class="page">
    <sqx-nav-bar title="资讯与公告">
      <template #right>
        <view class="nav-action-btn" @click="openCreate">发布</view>
      </template>
    </sqx-nav-bar>

    <view class="scroll">
      <view
        v-for="item in list"
        :key="item.id"
        class="card card--manage"
        hover-class="card--active"
        @click="openEdit(item)"
      >
        <view class="card__body-row">
          <view v-if="item.cover" class="card__thumb" @click.stop>
            <sqx-image
              class="card__thumb-img"
              :src="item.cover"
              :urls="[item.cover]"
              mode="aspectFill"
            />
          </view>
          <view class="card__main">
            <view class="card__head">
              <text class="card__title">{{ item.title }}</text>
              <sqx-tag
                :text="statusText(item.status)"
                :type="statusType(item.status)"
                size="md"
              />
            </view>
            <text class="card__meta">{{ item.categoryName || '未分类' }} · {{ item.publishDate || '-' }}</text>
            <text class="card__meta">阅读 {{ item.views || 0 }}{{ item.isRecommend === 1 ? ' · 推荐' : '' }}</text>
          </view>
        </view>
        <view class="card__footer" @click.stop>
          <view class="btn ghost" @click="openEdit(item)">编辑</view>
          <view class="btn danger" @click="remove(item)">删除</view>
        </view>
      </view>

      <view v-if="!loading && !list.length" class="empty">
        <text>暂无本社区资讯或公告</text>
        <view class="empty__btn" @click="openCreate">去发布</view>
      </view>
      <view v-if="loading" class="empty">加载中...</view>
      <view class="safe-bottom" />
    </view>

    <sqx-sheet v-model:show="showForm" :round="20" :closeable="true">
      <view class="sheet">
        <text class="sheet__title">{{ editingId ? '编辑' : '发布资讯 / 公告' }}</text>
        <view class="sheet__body sheet__body--form">
          <view class="field">
            <text class="field__label">标题 <text class="req">*</text></text>
            <input
              v-model="form.title"
              class="field__input"
              placeholder="请输入资讯标题"
              maxlength="80"
              :adjust-position="true"
              hold-keyboard
            />
          </view>
          <view class="field">
            <text class="field__label">分类 <text class="req">*</text></text>
            <view class="chips">
              <text
                v-for="c in categoryOptions"
                :key="c.id"
                :class="['chip', form.categoryId === c.id && 'chip--on']"
                @click="pickCategory(c)"
              >{{ c.name || c.categoryName }}</text>
            </view>
            <text class="field__hint">选「社区公告」会显示在社区页公告栏，不会出现在健康资讯里。</text>
          </view>
          <view class="field">
            <text class="field__label">封面图 <text class="field__hint">选填</text></text>
            <view class="cover-upload">
              <view v-if="form.cover" class="cover-upload__item">
                <sqx-image
                  class="cover-upload__img"
                  :src="form.cover"
                  :urls="[form.cover]"
                  mode="aspectFill"
                />
                <view class="cover-upload__del" @click.stop="form.cover = ''">
                  <u-icon name="close" size="20" color="#fff" />
                </view>
              </view>
              <view v-else class="cover-upload__add" @click="chooseCover">
                <u-icon name="camera" size="40" color="#999" />
                <text class="cover-upload__add-text">上传封面</text>
              </view>
            </view>
          </view>
          <view class="field">
            <text class="field__label">摘要</text>
            <textarea
              v-model="form.summary"
              class="field__textarea"
              placeholder="一句话简介（选填）"
              maxlength="200"
              :adjust-position="true"
            />
          </view>
          <view class="field">
            <text class="field__label">正文 <text class="req">*</text></text>
            <textarea
              v-model="form.content"
              class="field__textarea field__textarea--lg"
              placeholder="请输入资讯正文，支持换行"
              maxlength="5000"
              :fixed="true"
              :adjust-position="true"
              :show-confirm-bar="false"
            />
          </view>
          <view class="field">
            <text class="field__label">发布日期</text>
            <picker mode="date" :value="form.publishDate" @change="onDateChange">
              <view class="field__picker">
                <text :class="form.publishDate ? 'on' : 'ph'">{{ form.publishDate || '点击选择日期' }}</text>
                <u-icon name="calendar" size="18" color="#999" />
              </view>
            </picker>
          </view>
          <view class="field">
            <text class="field__label">状态</text>
            <view class="chips">
              <text
                :class="['chip', form.status === 1 && 'chip--on']"
                @click="form.status = 1"
              >发布</text>
              <text
                :class="['chip', form.status === 2 && 'chip--on']"
                @click="form.status = 2"
              >草稿</text>
            </view>
          </view>
          <view class="field">
            <text class="field__label">是否推荐</text>
            <view class="chips">
              <text
                :class="['chip', form.isRecommend === 1 && 'chip--on']"
                @click="form.isRecommend = 1"
              >推荐</text>
              <text
                :class="['chip', form.isRecommend === 0 && 'chip--on']"
                @click="form.isRecommend = 0"
              >不推荐</text>
            </view>
          </view>
        </view>
        <view class="sheet__footer">
          <view class="btn-primary" :class="{ disabled: submitting }" @click="submit">
            {{ submitting ? '提交中...' : (editingId ? '保存修改' : '提交发布') }}
          </view>
        </view>
      </view>
    </sqx-sheet>
  </view>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import {
  apiStaffNewsPage,
  apiStaffNewsSave,
  apiStaffNewsUpdate,
  apiStaffNewsDelete,
  apiStaffNewsCategories,
} from '@/api/index.js'
import { showToast, chooseAndUploadImages } from '@/utils/index.js'
import { confirmDelete, extractPageList, formatDateOnly, htmlToPlainText, plainTextToHtml } from '@/utils/staff.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'

const list = ref([])
const page = ref(1)
const noMore = ref(false)
const loading = ref(false)
const submitting = ref(false)
const showForm = ref(false)
const editingId = ref(null)
const categoryOptions = ref([])

const form = reactive({
  title: '',
  categoryId: null,
  cover: '',
  summary: '',
  content: '',
  publishDate: formatDateOnly(),
  status: 1,
  isRecommend: 0,
})

function statusText(s) {
  return ({ 1: '已发布', 2: '草稿', 3: '已下架' })[s] || '-'
}

function statusType(s) {
  return ({ 1: 'green', 2: 'orange', 3: 'gray' })[s] || 'gray'
}

function pickCategory(c) {
  form.categoryId = c.id
  const notice = c.categoryCode === 'notice' || c.name === '社区公告' || c.categoryName === '社区公告'
  if (notice) form.isRecommend = 0
}

async function loadCategories() {
  try {
    const res = await apiStaffNewsCategories()
    if (res?.code !== 0) return
    // 发布时不选「推荐」分类（推荐 Tab 按 isRecommend 展示）
    categoryOptions.value = (res.data || []).filter(
      (c) => c.categoryCode !== 'recommend' && c.name !== '推荐',
    )
  } catch (e) {}
}

async function load(reset = false) {
  if (loading.value) return
  if (reset) {
    page.value = 1
    noMore.value = false
    list.value = []
  }
  if (noMore.value) return
  loading.value = true
  try {
    await withListLoading(async () => {
      const res = await apiStaffNewsPage({ page: page.value, limit: PAGE_LIMIT })
      if (res?.code !== 0) {
        showToast(res?.msg || '加载失败')
        return
      }
      const rows = extractPageList(res)
      list.value = reset ? rows : list.value.concat(rows)
      if (rows.length < PAGE_LIMIT) noMore.value = true
      else page.value += 1
    })
  } finally {
    loading.value = false
  }
}

function resetForm() {
  Object.assign(form, {
    title: '',
    categoryId: categoryOptions.value[0]?.id || null,
    cover: '',
    summary: '',
    content: '',
    publishDate: formatDateOnly(),
    status: 1,
    isRecommend: 0,
  })
}

function openCreate() {
  editingId.value = null
  resetForm()
  showForm.value = true
}

function openEdit(item) {
  editingId.value = item.id
  Object.assign(form, {
    title: item.title || '',
    categoryId: item.categoryId || null,
    cover: item.cover || '',
    summary: item.summary || '',
    content: htmlToPlainText(item.content || ''),
    publishDate: item.publishDate ? String(item.publishDate).slice(0, 10) : formatDateOnly(),
    status: item.status || 1,
    isRecommend: item.isRecommend === 1 ? 1 : 0,
  })
  showForm.value = true
}

async function chooseCover() {
  try {
    const urls = await chooseAndUploadImages(1)
    if (urls?.[0]) form.cover = urls[0]
  } catch (e) {}
}

function onDateChange(e) {
  form.publishDate = e?.detail?.value || formatDateOnly()
}

async function submit() {
  if (submitting.value) return
  if (!form.title.trim()) return showToast('请填写标题')
  if (!form.categoryId) return showToast('请选择分类')
  if (!form.content.trim()) return showToast('请填写正文')
  submitting.value = true
  try {
    const cat = categoryOptions.value.find((c) => c.id === form.categoryId)
    const notice = cat?.categoryCode === 'notice' || cat?.name === '社区公告' || cat?.categoryName === '社区公告'
    const payload = {
      title: form.title.trim(),
      categoryId: form.categoryId,
      cover: form.cover || undefined,
      summary: form.summary.trim() || undefined,
      content: plainTextToHtml(form.content),
      publishDate: form.publishDate || formatDateOnly(),
      status: form.status,
      isRecommend: notice ? 0 : (form.isRecommend === 1 ? 1 : 0),
      sort: 0,
    }
    let res
    if (editingId.value) {
      res = await apiStaffNewsUpdate({ id: editingId.value, ...payload })
    } else {
      res = await apiStaffNewsSave(payload)
    }
    if (res?.code !== 0) {
      showToast(res?.msg || '保存失败')
      return
    }
    showToast(editingId.value ? '已保存' : '已发布')
    showForm.value = false
    load(true)
  } finally {
    submitting.value = false
  }
}

async function remove(item) {
  const ok = await confirmDelete(item.title || '该资讯')
  if (!ok) return
  const res = await apiStaffNewsDelete({ id: item.id })
  if (res?.code !== 0) {
    showToast(res?.msg || '删除失败')
    return
  }
  showToast('已删除')
  load(true)
}

onMounted(async () => {
  await loadCategories()
  load(true)
})

onPullDownRefresh(() => load(true))
onReachBottom(() => load(false))
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';
@import '@/styles/staff-pages.scss';

.field__textarea--lg {
  min-height: 160rpx;
}
</style>

<template>
  <view class="page">
    <sqx-nav-bar title="就业招聘">
      <template #right>
        <view class="nav-action-btn" @click="openCreate">发布</view>
      </template>
    </sqx-nav-bar>

    <view class="tabs">
      <text :class="['tab', tab === 'jobs' && 'tab--on']" @click="switchTab('jobs')">岗位</text>
      <text :class="['tab', tab === 'apps' && 'tab--on']" @click="switchTab('apps')">求职投递</text>
    </view>

    <view class="scroll">
      <template v-if="tab === 'jobs'">
        <view
          v-for="item in jobs"
          :key="item.id"
          class="card card--manage"
          hover-class="card--active"
          @click="goJobDetail(item)"
        >
          <view class="card__body-row">
            <view class="card__main">
              <view class="card__head">
                <text class="card__title">{{ item.title }}</text>
                <sqx-tag
                  :text="jobStatusText(item.status)"
                  :type="jobStatusType(item.status)"
                  size="md"
                />
              </view>
              <text class="card__meta">{{ item.companyName || '社区岗位' }} · {{ item.salary || '面议' }}</text>
              <text class="card__meta">{{ item.location || '地点待定' }}</text>
            </view>
          </view>
          <view class="card__footer" @click.stop>
            <view class="btn danger" @click="removeJob(item)">删除</view>
          </view>
        </view>
        <view v-if="!loading && !jobs.length" class="empty">
          <text>暂无岗位</text>
          <view class="empty__btn" @click="openCreate">发布岗位</view>
        </view>
      </template>
      <template v-else>
        <view
          v-for="item in apps"
          :key="item.id"
          class="card card--manage"
          hover-class="card--active"
          @click="openAppDetail(item)"
        >
          <view class="card__body-row">
            <view class="card__avatar">
              <sqx-image
                class="card__avatar-img"
                :src="item.userAvatar || defaultAvatar"
                mode="aspectFill"
                :preview="false"
              />
            </view>
            <view class="card__main">
              <view class="card__head">
                <text class="card__title">{{ item.userName || '求职者' }} · {{ item.jobTitle }}</text>
              </view>
              <text class="card__meta">{{ item.userPhone || '无手机号' }}</text>
              <text class="card__desc">{{ item.intro || '暂无自我介绍' }}</text>
            </view>
          </view>
          <view v-if="item.userPhone" class="card__footer" @click.stop>
            <view class="btn ghost" @click="call(item.userPhone)">电话</view>
          </view>
        </view>
        <view v-if="!loading && !apps.length" class="empty">暂无投递</view>
      </template>
      <view v-if="loading" class="empty">加载中...</view>
      <view class="safe-bottom" />
    </view>

    <sqx-sheet v-model:show="showForm" :round="20" :closeable="true">
      <view class="sheet">
        <text class="sheet__title">发布岗位</text>
        <view class="sheet__body sheet__body--form">
          <view class="field">
            <text class="field__label">岗位名称 <text class="req">*</text></text>
            <input
              v-model="form.title"
              class="field__input"
              placeholder="如：社区保洁员"
              maxlength="50"
              :adjust-position="true"
              hold-keyboard
            />
          </view>
          <view class="field">
            <text class="field__label">岗位分类 <text class="req">*</text></text>
            <view class="chips">
              <text
                v-for="c in categories"
                :key="c.value"
                :class="['chip', form.category === c.value && 'chip--on']"
                @click="form.category = c.value"
              >{{ c.label }}</text>
            </view>
          </view>
          <view class="field">
            <text class="field__label">用人单位</text>
            <input
              v-model="form.companyName"
              class="field__input"
              placeholder="默认使用社区名称"
              maxlength="50"
              :adjust-position="true"
              hold-keyboard
            />
          </view>
          <view class="field">
            <text class="field__label">薪资</text>
            <input
              v-model="form.salary"
              class="field__input"
              placeholder="如：5000-8000 或 面议"
              :adjust-position="true"
              hold-keyboard
            />
          </view>
          <view class="field">
            <text class="field__label">工作地点</text>
            <input
              v-model="form.location"
              class="field__input"
              placeholder="工作地点"
              maxlength="80"
              :adjust-position="true"
              hold-keyboard
            />
          </view>
          <view class="field">
            <text class="field__label">联系电话</text>
            <input
              v-model="form.contactPhone"
              class="field__input"
              type="number"
              placeholder="默认员工手机号"
              maxlength="11"
              :adjust-position="true"
              hold-keyboard
            />
          </view>
          <view class="field">
            <text class="field__label">岗位简介</text>
            <textarea
              v-model="form.description"
              class="field__textarea"
              placeholder="岗位职责与说明"
              maxlength="500"
              :fixed="true"
              :adjust-position="true"
              :show-confirm-bar="false"
            />
          </view>
          <view class="field">
            <text class="field__label">任职要求</text>
            <textarea
              v-model="form.requirements"
              class="field__textarea"
              placeholder="可选"
              maxlength="500"
              :fixed="true"
              :adjust-position="true"
              :show-confirm-bar="false"
            />
          </view>
        </view>
        <view class="sheet__footer">
          <view class="btn-primary" :class="{ disabled: submitting }" @click="submit">提交发布</view>
        </view>
      </view>
    </sqx-sheet>

    <u-popup v-model:show="showApp" mode="bottom" round="20" :closeable="true">
      <view class="sheet" v-if="appDetail">
        <text class="sheet__title">投递详情</text>
        <scroll-view scroll-y class="sheet__body">
          <view class="field" style="display:flex;align-items:center;gap:16rpx">
            <view class="card__avatar">
              <sqx-image
                class="card__avatar-img"
                :src="appDetail.userAvatar || defaultAvatar"
                mode="aspectFill"
                :preview="false"
              />
            </view>
            <view>
              <text class="field__label">求职者</text>
              <text class="card__title">{{ appDetail.userName || '求职者' }}</text>
            </view>
          </view>
          <view class="field">
            <text class="field__label">手机号</text>
            <text class="card__meta">{{ appDetail.userPhone || '无' }}</text>
          </view>
          <view class="field">
            <text class="field__label">应聘岗位</text>
            <text class="card__meta">{{ appDetail.jobTitle }}</text>
          </view>
          <view class="field">
            <text class="field__label">自我介绍</text>
            <text class="card__desc">{{ appDetail.intro || '暂无' }}</text>
          </view>
        </scroll-view>
        <view class="sheet__footer" v-if="appDetail.userPhone">
          <view class="btn-primary" @click="call(appDetail.userPhone)">电话沟通</view>
        </view>
      </view>
    </u-popup>
  </view>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import {
  apiStaffJobPage,
  apiStaffJobSave,
  apiStaffJobDelete,
  apiStaffJobApplicationPage,
  apiDictItems,
  DICT_TYPE,
} from '@/api/index.js'
import { showToast } from '@/utils/index.js'
import { confirmDelete, extractPageList } from '@/utils/staff.js'
import { normalizeDictItems } from '@/utils/communityLife.js'
import { useDefaultAvatar } from '@/composables/useDefaultAvatar.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'

const defaultAvatar = useDefaultAvatar()
const categories = ref([])
const tab = ref('jobs')
const jobs = ref([])
const apps = ref([])
const page = ref(1)
const noMore = ref(false)
const loading = ref(false)
const submitting = ref(false)
const showForm = ref(false)
const showApp = ref(false)
const appDetail = ref(null)
const form = reactive({
  title: '',
  category: '',
  companyName: '',
  salary: '',
  location: '',
  contactPhone: '',
  description: '',
  requirements: '',
})

function jobStatusText(s) {
  return ({ 1: '招聘中', 2: '已暂停', 3: '已结束' })[s] || '招聘中'
}

function jobStatusType(s) {
  return ({ 1: 'green', 2: 'orange', 3: 'gray' })[s] || 'green'
}

async function loadCategories() {
  try {
    const res = await apiDictItems(DICT_TYPE.JOB)
    if (res?.code === 0 && res.data?.length) {
      categories.value = normalizeDictItems(res.data)
      if (!form.category) form.category = categories.value[0]?.value || ''
    }
  } catch (e) {}
}

async function loadJobs(reset = false) {
  if (loading.value) return
  if (reset) {
    page.value = 1
    noMore.value = false
    jobs.value = []
  }
  if (noMore.value) return
  loading.value = true
  try {
    await withListLoading(async () => {
      const res = await apiStaffJobPage({ page: page.value, limit: PAGE_LIMIT })
      if (res?.code !== 0) {
        showToast(res?.msg || '加载失败')
        return
      }
      const rows = extractPageList(res)
      jobs.value = reset ? rows : jobs.value.concat(rows)
      if (rows.length < PAGE_LIMIT) noMore.value = true
      else page.value += 1
    })
  } finally {
    loading.value = false
  }
}

async function loadApps(reset = false) {
  if (loading.value) return
  if (reset) {
    page.value = 1
    noMore.value = false
    apps.value = []
  }
  if (noMore.value) return
  loading.value = true
  try {
    await withListLoading(async () => {
      const res = await apiStaffJobApplicationPage({ page: page.value, limit: PAGE_LIMIT })
      if (res?.code !== 0) {
        showToast(res?.msg || '加载失败')
        return
      }
      const rows = extractPageList(res)
      apps.value = reset ? rows : apps.value.concat(rows)
      if (rows.length < PAGE_LIMIT) noMore.value = true
      else page.value += 1
    })
  } finally {
    loading.value = false
  }
}

function switchTab(v) {
  tab.value = v
  if (v === 'jobs') loadJobs(true)
  else loadApps(true)
}

function onMore() {
  if (tab.value === 'jobs') loadJobs(false)
  else loadApps(false)
}

function goJobDetail(item) {
  const code = item.jobCode || item.id
  if (!code) return
  uni.navigateTo({ url: `/pages/job/detail?code=${encodeURIComponent(code)}&from=staff` })
}

function openAppDetail(item) {
  appDetail.value = item
  showApp.value = true
}

function openCreate() {
  Object.assign(form, {
    title: '',
    category: categories.value.find((c) => c.value === '社区岗位')?.value || categories.value[0]?.value || '',
    companyName: '',
    salary: '',
    location: '',
    contactPhone: '',
    description: '',
    requirements: '',
  })
  showForm.value = true
}

async function submit() {
  if (submitting.value) return
  if (!form.title.trim()) return showToast('请填写岗位名称')
  if (!form.category) return showToast('请选择岗位分类')
  submitting.value = true
  try {
    const payload = {
      title: form.title.trim(),
      category: form.category,
      salary: form.salary.trim(),
      location: form.location.trim(),
      description: form.description.trim(),
      // 与居民端「岗位详情」字段对齐：员工填写的简介同步写入 content
      content: form.description.trim(),
      requirements: form.requirements.trim(),
    }
    if (form.companyName.trim()) payload.companyName = form.companyName.trim()
    if (form.contactPhone.trim()) payload.contactPhone = form.contactPhone.trim()
    const res = await apiStaffJobSave(payload)
    if (res?.code !== 0) {
      showToast(res?.msg || '发布失败')
      return
    }
    showToast('已发布')
    showForm.value = false
    tab.value = 'jobs'
    loadJobs(true)
  } finally {
    submitting.value = false
  }
}

async function removeJob(item) {
  const ok = await confirmDelete(item.title || '该岗位')
  if (!ok) return
  const res = await apiStaffJobDelete({ id: item.id })
  if (res?.code !== 0) {
    showToast(res?.msg || '删除失败')
    return
  }
  showToast('已删除')
  loadJobs(true)
}

function call(phone) {
  uni.makePhoneCall({ phoneNumber: String(phone) })
}

onMounted(() => {
  loadCategories()
  loadJobs(true)
})

onPullDownRefresh(() => {
  if (tab.value === 'jobs') loadJobs(true)
  else loadApps(true)
})
onReachBottom(() => onMore())
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';
@import '@/styles/staff-pages.scss';
</style>

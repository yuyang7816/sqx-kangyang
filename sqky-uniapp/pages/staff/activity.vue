<template>
  <view class="page">
    <sqx-nav-bar title="活动管理">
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
        @click="goDetail(item)"
      >
        <view class="card__body-row">
          <view v-if="item.cover" class="card__thumb" @click.stop>
            <sqx-image
              class="card__thumb-img"
              :src="item.cover"
              :urls="[item.cover]"
              mode="aspectFill"
            />
            <view v-if="item.homeRecommend === 1" class="card__hot">热门</view>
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
            <text class="card__meta">{{ item.startTime || '-' }}</text>
            <text class="card__meta">{{ item.location || '地点待定' }} · 报名 {{ item.registeredCount || 0 }}</text>
          </view>
        </view>
        <view class="card__footer" @click.stop>
          <view class="btn ghost" @click="openRegs(item)">参与名单</view>
          <view v-if="item.status !== 3" class="btn warn" @click="endActivity(item)">结束</view>
          <view class="btn danger" @click="remove(item)">删除</view>
        </view>
      </view>

      <view v-if="!loading && !list.length" class="empty">
        <text>暂无本社区活动</text>
        <view class="empty__btn" @click="openCreate">发布活动</view>
      </view>
      <view v-if="loading" class="empty">加载中...</view>
      <view class="safe-bottom" />
    </view>

    <sqx-sheet v-model:show="showForm" :round="20" :closeable="true">
      <view class="sheet">
        <text class="sheet__title">发布活动</text>
        <view class="sheet__body sheet__body--form">
          <view class="field">
            <text class="field__label">活动标题 <text class="req">*</text></text>
            <input
              v-model="form.title"
              class="field__input"
              placeholder="请输入活动标题"
              maxlength="50"
              :adjust-position="true"
              hold-keyboard
            />
          </view>
          <view class="field">
            <text class="field__label">活动类型</text>
            <view class="chips">
              <text
                v-for="t in activityTypeOptions"
                :key="t.value"
                :class="['chip', form.activityType === t.value && 'chip--on']"
                @click="form.activityType = t.value"
              >{{ t.label }}</text>
            </view>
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
            <text class="field__label">活动地点</text>
            <input
              v-model="form.location"
              class="field__input"
              placeholder="如：社区活动中心"
              maxlength="80"
              :adjust-position="true"
              hold-keyboard
            />
          </view>
          <view class="field" @click="openPicker('start')">
            <text class="field__label">开始时间 <text class="req">*</text></text>
            <view class="field__picker">
              <text :class="form.startTime ? 'on' : 'ph'">{{ form.startTime || '点击选择开始时间' }}</text>
              <u-icon name="calendar" size="18" color="#999" />
            </view>
          </view>
          <view class="field" @click="openPicker('end')">
            <text class="field__label">结束时间 <text class="req">*</text></text>
            <view class="field__picker">
              <text :class="form.endTime ? 'on' : 'ph'">{{ form.endTime || '点击选择结束时间' }}</text>
              <u-icon name="calendar" size="18" color="#999" />
            </view>
          </view>
          <view class="field">
            <text class="field__label">名额上限</text>
            <input
              v-model="form.maxCount"
              class="field__input"
              type="number"
              placeholder="0 表示不限"
              :adjust-position="true"
              hold-keyboard
            />
          </view>
          <view class="field">
            <text class="field__label">是否热门活动</text>
            <view class="chips">
              <text
                :class="['chip', form.homeRecommend === 1 && 'chip--on']"
                @click="form.homeRecommend = 1"
              >是</text>
              <text
                :class="['chip', form.homeRecommend === 0 && 'chip--on']"
                @click="form.homeRecommend = 0"
              >否</text>
            </view>
            <text class="field__hint-line">选「是」后会出现在首页/社区的热门活动</text>
          </view>
          <view class="field">
            <text class="field__label">活动简介</text>
            <textarea
              v-model="form.description"
              class="field__textarea"
              placeholder="简要介绍活动内容"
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

    <u-datetime-picker
      v-model:show="showTimePicker"
      v-model="pickerTs"
      mode="datetime"
      :close-on-click-overlay="true"
      @confirm="onTimeConfirm"
      @cancel="showTimePicker = false"
      @close="showTimePicker = false"
    />

    <u-popup v-model:show="showRegs" mode="bottom" round="20" :closeable="true">
      <view class="sheet">
        <text class="sheet__title">参与名单 · {{ regTitle }}</text>
        <scroll-view scroll-y class="sheet__body sheet__body--list">
          <view v-for="r in regs" :key="r.id" class="reg-row">
            <view class="reg-row__avatar">
              <sqx-image
                class="reg-row__avatar-img"
                :src="r.userAvatar || defaultAvatar"
                mode="aspectFill"
                :preview="false"
              />
            </view>
            <view class="reg-row__main">
              <text class="reg-row__name">{{ r.userName || '用户' }}</text>
              <text class="reg-row__meta">{{ r.userPhone || '无手机号' }} · {{ r.registerTime || '' }}</text>
            </view>
            <sqx-tag
              :text="r.status === 2 ? '已取消' : '已参与'"
              :type="r.status === 2 ? 'gray' : 'green'"
              size="md"
            />
          </view>
          <view v-if="!regLoading && !regs.length" class="empty">暂无参与记录</view>
        </scroll-view>
      </view>
    </u-popup>
  </view>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import {
  apiStaffActivityPage,
  apiStaffActivitySave,
  apiStaffActivityDelete,
  apiStaffActivityEnd,
  apiStaffActivityRegistrations,
  apiDictItems,
  DICT_TYPE,
} from '@/api/index.js'
import { showToast, chooseAndUploadImages } from '@/utils/index.js'
import { confirmAction, confirmDelete, extractPageList, formatDateTime } from '@/utils/staff.js'
import { normalizeDictItems } from '@/utils/communityLife.js'
import { useDefaultAvatar } from '@/composables/useDefaultAvatar.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'

const defaultAvatar = useDefaultAvatar()
const list = ref([])
const page = ref(1)
const noMore = ref(false)
const loading = ref(false)
const submitting = ref(false)
const showForm = ref(false)
const showRegs = ref(false)
const showTimePicker = ref(false)
const pickerField = ref('start')
const pickerTs = ref(Date.now())
const regs = ref([])
const regLoading = ref(false)
const regTitle = ref('')
const activityTypeOptions = ref([])
const form = reactive({
  title: '',
  activityType: '',
  cover: '',
  location: '',
  startTime: '',
  endTime: '',
  description: '',
  maxCount: '',
  homeRecommend: 0,
})

async function loadActivityTypes() {
  try {
    const res = await apiDictItems(DICT_TYPE.ACTIVITY)
    if (res?.code === 0 && res.data?.length) {
      activityTypeOptions.value = normalizeDictItems(res.data)
    }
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
      const res = await apiStaffActivityPage({ page: page.value, limit: PAGE_LIMIT })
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

function goDetail(item) {
  if (!item?.id) return
  uni.navigateTo({ url: `/pages/activity/detail?id=${item.id}&from=staff` })
}

function statusText(status) {
  if (Number(status) === 3) return '已结束'
  if (Number(status) === 2) return '名额紧张'
  return '报名中'
}

function statusType(status) {
  if (Number(status) === 3) return 'gray'
  if (Number(status) === 2) return 'orange'
  return 'green'
}

function openCreate() {
  const start = new Date()
  start.setMinutes(0, 0, 0)
  start.setHours(start.getHours() + 1)
  const end = new Date(start.getTime() + 2 * 3600 * 1000)
  Object.assign(form, {
    title: '',
    activityType: activityTypeOptions.value[0]?.value || '',
    cover: '',
    location: '',
    startTime: formatDateTime(start),
    endTime: formatDateTime(end),
    description: '',
    maxCount: '',
    homeRecommend: 0,
  })
  showForm.value = true
}

async function chooseCover() {
  try {
    const urls = await chooseAndUploadImages(1)
    if (urls?.[0]) form.cover = urls[0]
  } catch (e) {}
}

function openPicker(field) {
  pickerField.value = field
  const raw = field === 'start' ? form.startTime : form.endTime
  const ts = raw ? new Date(raw.replace(/-/g, '/')).getTime() : Date.now()
  pickerTs.value = Number.isNaN(ts) ? Date.now() : ts
  showTimePicker.value = true
}

function onTimeConfirm(e) {
  const val = e?.value ?? pickerTs.value
  const text = formatDateTime(typeof val === 'number' ? val : Date.now())
  if (pickerField.value === 'start') form.startTime = text
  else form.endTime = text
  showTimePicker.value = false
}

async function submit() {
  if (submitting.value) return
  if (!form.title.trim()) return showToast('请填写活动标题')
  if (!form.startTime || !form.endTime) return showToast('请选择起止时间')
  if (form.startTime >= form.endTime) return showToast('结束时间需晚于开始时间')
  submitting.value = true
  try {
    const res = await apiStaffActivitySave({
      activityCode: `A${Date.now()}`,
      title: form.title.trim(),
      activityType: form.activityType || undefined,
      cover: form.cover || undefined,
      location: form.location.trim(),
      startTime: form.startTime,
      endTime: form.endTime,
      description: form.description.trim(),
      maxCount: form.maxCount === '' ? 0 : Number(form.maxCount) || 0,
      homeRecommend: form.homeRecommend === 1 ? 1 : 0,
      status: 1,
    })
    if (res?.code !== 0) {
      showToast(res?.msg || '发布失败')
      return
    }
    showToast('已发布')
    showForm.value = false
    load(true)
  } finally {
    submitting.value = false
  }
}

async function openRegs(item) {
  regTitle.value = item.title || ''
  showRegs.value = true
  regLoading.value = true
  regs.value = []
  try {
    const res = await apiStaffActivityRegistrations({
      page: 1,
      limit: 100,
      activityCode: item.activityCode,
    })
    if (res?.code !== 0) {
      showToast(res?.msg || '加载名单失败')
      return
    }
    regs.value = extractPageList(res)
  } finally {
    regLoading.value = false
  }
}

async function remove(item) {
  const ok = await confirmDelete(item.title || '该活动')
  if (!ok) return
  const res = await apiStaffActivityDelete({ id: item.id })
  if (res?.code !== 0) {
    showToast(res?.msg || '删除失败')
    return
  }
  showToast('已删除')
  load(true)
}

async function endActivity(item) {
  const ok = await confirmAction({
    title: '结束活动',
    content: `确定结束「${item.title || '该活动'}」吗？结束后无法继续报名。`,
    confirmText: '结束',
  })
  if (!ok) return
  const res = await apiStaffActivityEnd({ id: item.id })
  if (res?.code !== 0) {
    showToast(res?.msg || '操作失败')
    return
  }
  showToast('已结束')
  load(true)
}

onMounted(() => {
  loadActivityTypes()
  load(true)
})

onPullDownRefresh(() => load(true))
onReachBottom(() => load(false))
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';
@import '@/styles/staff-pages.scss';
</style>

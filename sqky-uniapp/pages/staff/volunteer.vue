<template>
  <view class="page">
    <sqx-nav-bar title="志愿管理">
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
            <text class="card__meta">{{ item.location || '地点待定' }}</text>
            <text v-if="item.rewardPoints || item.serviceHours" class="card__meta">
              {{ item.serviceHours ? `${item.serviceHours}小时` : '' }}
              {{ item.rewardPoints ? ` · 完成+${item.rewardPoints}积分` : '' }}
            </text>
          </view>
        </view>
        <view class="card__footer" @click.stop>
          <view class="btn ghost" @click="openApplies(item)">
            {{ item.status === 3 ? '参与名单' : '签到核销' }}
          </view>
          <view v-if="item.status !== 3" class="btn warn" @click="endActivity(item)">结束</view>
          <view class="btn danger" @click="remove(item)">删除</view>
        </view>
      </view>
      <view v-if="!loading && !list.length" class="empty">
        <text>暂无志愿活动</text>
        <view class="empty__btn" @click="openCreate">发布活动</view>
      </view>
      <view v-if="loading" class="empty">加载中...</view>
      <view class="safe-bottom" />
    </view>

    <sqx-sheet v-model:show="showForm" :round="20" :closeable="true">
      <view class="sheet">
        <text class="sheet__title">发布志愿活动</text>
        <view class="sheet__body sheet__body--form">
          <view class="field">
            <text class="field__label">标题 <text class="req">*</text></text>
            <input
              v-model="form.title"
              class="field__input"
              placeholder="志愿活动标题"
              maxlength="50"
              :adjust-position="true"
              hold-keyboard
            />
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
            <text class="field__label">地点</text>
            <input
              v-model="form.location"
              class="field__input"
              placeholder="集合/服务地点"
              maxlength="80"
              :adjust-position="true"
              hold-keyboard
            />
          </view>
          <view class="field" @click="openPicker('start')">
            <text class="field__label">开始时间 <text class="req">*</text></text>
            <view class="field__picker">
              <text :class="form.startTime ? 'on' : 'ph'">{{ form.startTime || '点击选择' }}</text>
              <u-icon name="calendar" size="18" color="#999" />
            </view>
          </view>
          <view class="field" @click="openPicker('end')">
            <text class="field__label">结束时间 <text class="req">*</text></text>
            <view class="field__picker">
              <text :class="form.endTime ? 'on' : 'ph'">{{ form.endTime || '点击选择' }}</text>
              <u-icon name="calendar" size="18" color="#999" />
            </view>
          </view>
          <view class="field">
            <text class="field__label">服务时长（小时）</text>
            <input
              v-model="form.serviceHours"
              class="field__input"
              type="digit"
              placeholder="如：2"
              :adjust-position="true"
              hold-keyboard
            />
            <text class="field__hint-line">
              完成后志愿者可获 {{ estimatedRewardPoints }} 积分（1小时={{ pointsPerHour }}积分）
            </text>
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
            <text class="field__label">简介</text>
            <textarea
              v-model="form.description"
              class="field__textarea"
              placeholder="活动说明"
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

    <sqx-sheet v-model:show="showApplies" :round="20" :closeable="true">
      <view class="sheet">
        <text class="sheet__title">{{ applyEnded ? '参与名单' : '签到核销' }} · {{ applyTitle }}</text>
        <view v-if="!applyEnded && pendingApplies.length" class="batch-bar">
          <text class="batch-bar__text">待签到 {{ pendingApplies.length }} 人</text>
          <text class="batch-bar__btn" @click="batchCheckin">一键核销全部</text>
        </view>
        <scroll-view scroll-y class="sheet__body sheet__body--list">
          <view v-for="r in applies" :key="r.id" class="reg-row">
            <view class="reg-row__avatar">
              <sqx-image
                class="reg-row__avatar-img"
                :src="r.userAvatar || defaultAvatar"
                mode="aspectFill"
                :preview="false"
              />
            </view>
            <view class="reg-row__main">
              <text class="reg-row__name">{{ r.userName || '志愿者' }}</text>
              <text class="reg-row__meta">
                {{ r.userPhone || '无手机号' }} · {{ checkinText(r.checkinStatus) }}
              </text>
              <text v-if="r.checkinCode" class="reg-row__meta">核销码 {{ r.checkinCode }}</text>
            </view>
            <view
              v-if="!applyEnded && r.status === 1 && r.checkinStatus !== 2"
              class="btn ghost"
              @click="checkinOne(r)"
            >核销</view>
            <sqx-tag
              v-else
              :text="checkinText(r.checkinStatus)"
              :type="checkinType(r.checkinStatus)"
              size="md"
            />
          </view>
          <view v-if="!applyLoading && !applies.length" class="empty">暂无参与记录</view>
        </scroll-view>
        <view v-if="!applyEnded" class="sheet__footer">
          <view class="field" style="margin-bottom: 16rpx">
            <text class="field__label">核销码签到</text>
            <view class="toolbar" style="margin-bottom: 0">
              <input
                v-model="manualCode"
                class="toolbar__input"
                placeholder="请输入核销码"
                confirm-type="done"
                @confirm="submitManualCheckin"
              />
              <text class="mini-btn" @click="submitManualCheckin">核销</text>
            </view>
          </view>
        </view>
      </view>
    </sqx-sheet>
  </view>
</template>

<script setup>
import { computed, reactive, ref, onMounted } from 'vue'
import { onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import {
  apiStaffVolunteerPage,
  apiStaffVolunteerSave,
  apiStaffVolunteerDelete,
  apiStaffVolunteerEnd,
  apiStaffVolunteerApplyPage,
  apiStaffVolunteerCheckin,
  apiGetSysConfig,
} from '@/api/index.js'
import { showToast, chooseAndUploadImages } from '@/utils/index.js'
import { confirmAction, confirmAboveSheets, confirmDelete, extractPageList, formatDateTime } from '@/utils/staff.js'
import { useDefaultAvatar } from '@/composables/useDefaultAvatar.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'

const defaultAvatar = useDefaultAvatar()
const list = ref([])
const page = ref(1)
const noMore = ref(false)
const loading = ref(false)
const submitting = ref(false)
const showForm = ref(false)
const showApplies = ref(false)
const applyEnded = ref(false)
const showTimePicker = ref(false)
const pickerField = ref('start')
const pickerTs = ref(Date.now())
const applies = ref([])
const applyLoading = ref(false)
const applyTitle = ref('')
const currentActivityCode = ref('')
const manualCode = ref('')
const form = reactive({
  title: '',
  cover: '',
  location: '',
  startTime: '',
  endTime: '',
  description: '',
  serviceHours: '2',
  maxCount: '',
})

/** 来自 sys_config.biz_volunteer_points_rate */
const pointsPerHour = ref(10)

const estimatedRewardPoints = computed(() => {
  const hours = Number(form.serviceHours)
  if (!hours || hours <= 0) return 0
  return Math.floor(hours * pointsPerHour.value)
})

const pendingApplies = computed(() =>
  applies.value.filter((r) => r.status === 1 && (r.checkinStatus == null || r.checkinStatus === 0) && r.checkinCode),
)

function checkinText(s) {
  return ({ 0: '未签到', 1: '已签到', 2: '已签退' })[s] || '未签到'
}

function checkinType(s) {
  return ({ 0: 'orange', 1: 'blue', 2: 'gray' })[s] || 'orange'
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
      const res = await apiStaffVolunteerPage({ page: page.value, limit: PAGE_LIMIT })
      if (res?.code !== 0) {
        showToast(res?.msg || '加载失败')
        return
      }
      const rows = extractPageList(res).map((row) => {
        const hours = row.serviceHours != null ? Number(row.serviceHours) : 0
        const rewardPoints =
          row.rewardPoints != null
            ? Number(row.rewardPoints)
            : hours > 0
              ? Math.floor(hours * pointsPerHour.value)
              : 0
        return { ...row, rewardPoints }
      })
      list.value = reset ? rows : list.value.concat(rows)
      if (rows.length < PAGE_LIMIT) noMore.value = true
      else page.value += 1
    })
  } finally {
    loading.value = false
  }
}

function goDetail(item) {
  const code = item.activityCode || item.id
  if (!code) return
  uni.navigateTo({ url: `/pages/volunteer/detail?code=${encodeURIComponent(code)}&from=staff` })
}

function statusText(status) {
  if (Number(status) === 3) return '已结束'
  if (Number(status) === 2) return '已满'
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
    cover: '',
    location: '',
    startTime: formatDateTime(start),
    endTime: formatDateTime(end),
    description: '',
    serviceHours: '2',
    maxCount: '',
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
  if (!form.title.trim()) return showToast('请填写标题')
  if (!form.startTime || !form.endTime) return showToast('请选择起止时间')
  if (form.startTime >= form.endTime) return showToast('结束时间需晚于开始时间')
  submitting.value = true
  try {
    const res = await apiStaffVolunteerSave({
      title: form.title.trim(),
      cover: form.cover || undefined,
      location: form.location.trim(),
      startTime: form.startTime,
      endTime: form.endTime,
      description: form.description.trim(),
      serviceHours: form.serviceHours === '' ? undefined : Number(form.serviceHours),
      maxCount: form.maxCount === '' ? 0 : Number(form.maxCount) || 0,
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

async function openApplies(item) {
  applyTitle.value = item.title || ''
  currentActivityCode.value = item.activityCode || ''
  applyEnded.value = Number(item.status) === 3
  manualCode.value = ''
  showApplies.value = true
  await loadApplies()
}

async function loadApplies() {
  applyLoading.value = true
  applies.value = []
  try {
    const res = await apiStaffVolunteerApplyPage({
      page: 1,
      limit: 200,
      activityCode: currentActivityCode.value,
    })
    if (res?.code !== 0) {
      showToast(res?.msg || '加载名单失败')
      return
    }
    applies.value = extractPageList(res)
  } finally {
    applyLoading.value = false
  }
}

async function doCheckin(code) {
  if (applyEnded.value) {
    showToast('活动已结束，无法核销')
    return false
  }
  if (submitting.value) return false
  submitting.value = true
  try {
    const res = await apiStaffVolunteerCheckin({ checkinCode: code })
    if (res?.code !== 0) {
      showToast(res?.msg || '核销失败')
      return false
    }
    showToast((typeof res.data === 'string' && res.data) ? res.data : '核销成功')
    return true
  } finally {
    submitting.value = false
  }
}

async function checkinOne(row) {
  if (!row.checkinCode) return showToast('暂无核销码')
  const ok = await doCheckin(row.checkinCode)
  if (ok) loadApplies()
}

async function batchCheckin() {
  const rows = pendingApplies.value
  if (!rows.length) return showToast('没有待签到人员')
  // 签到名单 sheet 层级高于 native modal，须先关再确认
  const ok = await confirmAboveSheets(showApplies, {
    title: '一键核销',
    content: `将为 ${rows.length} 位未签到志愿者执行签到核销，是否继续？`,
    confirmText: '全部核销',
  })
  if (!ok) return
  let success = 0
  for (const row of rows) {
    const res = await apiStaffVolunteerCheckin({ checkinCode: row.checkinCode })
    if (res?.code === 0) success += 1
  }
  showToast(`已核销 ${success}/${rows.length}`)
  showApplies.value = true
  loadApplies()
}

async function submitManualCheckin() {
  const code = manualCode.value.trim()
  if (!code) return showToast('请输入核销码')
  const ok = await doCheckin(code)
  if (ok) {
    manualCode.value = ''
    loadApplies()
  }
}

async function remove(item) {
  const ok = await confirmDelete(item.title || '该志愿活动')
  if (!ok) return
  const res = await apiStaffVolunteerDelete({ id: item.id })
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
    content: `确定结束「${item.title || '该志愿活动'}」吗？结束后无法继续报名。`,
    confirmText: '结束',
  })
  if (!ok) return
  const res = await apiStaffVolunteerEnd({ id: item.id })
  if (res?.code !== 0) {
    showToast(res?.msg || '操作失败')
    return
  }
  showToast('已结束')
  load(true)
}

async function loadPointsRate() {
  try {
    const res = await apiGetSysConfig('biz_volunteer_points_rate')
    const val = Number(res?.data?.value ?? res?.data)
    if (res?.code === 0 && val > 0) pointsPerHour.value = val
  } catch (e) {
    /* 使用默认 */
  }
}

onMounted(async () => {
  await loadPointsRate()
  load(true)
})

onPullDownRefresh(() => load(true))
onReachBottom(() => load(false))
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';
@import '@/styles/staff-pages.scss';
</style>

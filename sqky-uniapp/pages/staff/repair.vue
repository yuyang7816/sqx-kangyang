<template>
  <view class="page">
    <sqx-nav-bar title="报修工单" />
    <view class="tabs">
      <text
        v-for="t in tabs"
        :key="String(t.value)"
        :class="['tab', status === t.value && 'tab--on']"
        @click="switchTab(t.value)"
      >{{ t.label }}</text>
    </view>

    <view class="scroll">
      <view
        v-for="item in list"
        :key="item.orderNo"
        class="card card--manage repair-card"
        :class="{ 'repair-card--solo': !hasActions(item) }"
        hover-class="card--active"
        @click="openDetail(item)"
      >
        <view class="repair-card__top">
          <view class="card__avatar">
            <sqx-image
              class="card__avatar-img"
              :src="item.userAvatar || defaultAvatar"
              mode="aspectFill"
              :preview="false"
            />
          </view>
          <view class="repair-card__body">
            <view class="card__head">
              <text class="card__title">{{ typeLabel(item.repairType) }}</text>
              <sqx-tag
                :text="statusText(item.status)"
                :type="statusType(item.status)"
                size="md"
              />
            </view>
            <view class="repair-card__content">
              <view class="repair-card__info">
                <view class="repair-card__facts">
                  <view class="repair-fact">
                    <view class="repair-fact__icon">
                      <u-icon name="account-fill" size="22" color="#17a648" />
                    </view>
                    <view class="repair-fact__body">
                      <text class="repair-fact__primary">{{ contactName(item) }}</text>
                      <text
                        v-if="contactPhone(item)"
                        class="repair-fact__primary"
                      >{{ contactPhone(item) }}</text>
                    </view>
                  </view>
                  <view class="repair-fact">
                    <view class="repair-fact__icon">
                      <u-icon name="map-fill" size="22" color="#2979FF" />
                    </view>
                    <text class="repair-fact__primary repair-fact__primary--wrap">{{ item.location || '地址待补充' }}</text>
                  </view>
                </view>
                <text class="repair-card__desc">{{ item.description || '暂无描述' }}</text>
                <text v-if="item.createTime" class="repair-card__time">{{ formatDateTime(item.createTime) }}</text>
              </view>
              <view
                v-if="repairImages(item).length"
                class="repair-card__side"
                @click.stop="previewRepairImages(item)"
              >
                <sqx-image
                  class="repair-card__side-img"
                  :src="repairImages(item)[0]"
                  :preview="false"
                  mode="aspectFill"
                />
                <view v-if="repairImages(item).length > 1" class="repair-card__side-badge">
                  {{ repairImages(item).length }}张
                </view>
              </view>
            </view>
          </view>
        </view>

        <view
          v-if="hasActions(item)"
          class="card__footer"
          @click.stop
        >
          <view
            v-if="item.contactPhone || item.userPhone"
            class="btn ghost"
            @click="call(item)"
          >电话</view>
          <view
            v-if="item.status === 1"
            class="btn"
            @click="handle(item, 2)"
          >接单</view>
          <view
            v-if="item.status === 2"
            class="btn"
            @click="handle(item, 3)"
          >完成</view>
        </view>
      </view>

      <view v-if="!loading && !list.length" class="empty">暂无工单</view>
      <view v-if="loading" class="empty">加载中...</view>
      <view class="safe-bottom" />
    </view>

    <u-popup v-model:show="showDetail" mode="bottom" round="20" :closeable="true">
      <view class="sheet" v-if="current">
        <text class="sheet__title">工单详情</text>
        <scroll-view scroll-y class="sheet__body sheet__body--list">
          <view class="field">
            <text class="field__label">工单号</text>
            <text class="card__meta">{{ current.orderNo }}</text>
          </view>
          <view class="field">
            <text class="field__label">状态</text>
            <sqx-tag
              :text="statusText(current.status)"
              :type="statusType(current.status)"
              size="md"
            />
          </view>
          <view class="field">
            <text class="field__label">报修类型</text>
            <text class="card__meta">{{ typeLabel(current.repairType) }}</text>
          </view>
          <view class="field detail-contact">
            <view class="card__avatar">
              <sqx-image
                class="card__avatar-img"
                :src="current.userAvatar || defaultAvatar"
                mode="aspectFill"
                :preview="false"
              />
            </view>
            <view class="detail-contact__main">
              <text class="field__label">联系人</text>
              <text class="card__meta">{{ formatContact(current) }}</text>
            </view>
          </view>
          <view class="field">
            <text class="field__label">地址</text>
            <text class="card__desc">{{ current.location || '-' }}</text>
          </view>
          <view class="field">
            <text class="field__label">问题描述</text>
            <text class="card__desc">{{ current.description || '暂无' }}</text>
          </view>
          <view v-if="currentImages.length" class="field">
            <text class="field__label">现场照片（{{ currentImages.length }}）</text>
            <view class="card__photos">
              <view
                v-for="(img, idx) in currentImages"
                :key="idx"
                class="card__photo"
                @click.stop="previewDetailImage(img)"
              >
                <sqx-image
                  class="card__photo-img"
                  :src="img"
                  :preview="false"
                  mode="aspectFill"
                />
              </view>
            </view>
          </view>
          <view v-if="current.handleRemark || current.handleNote" class="field">
            <text class="field__label">处理说明</text>
            <text class="card__desc">{{ current.handleRemark || current.handleNote }}</text>
          </view>
        </scroll-view>
        <view class="sheet__footer detail-footer">
          <view
            v-if="current.contactPhone || current.userPhone"
            class="btn ghost"
            @click="call(current)"
          >电话沟通</view>
          <view
            v-if="current.status === 1"
            class="btn"
            @click="handle(current, 2)"
          >接单处理</view>
          <view
            v-if="current.status === 2"
            class="btn"
            @click="handle(current, 3)"
          >标记完成</view>
        </view>
      </view>
    </u-popup>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiRepairTypes, apiStaffRepairPage, apiStaffRepairHandle } from '@/api/index.js'
import { showToast } from '@/utils/index.js'
import { confirmAboveSheets, extractPageList, formatDateTime, resolveMediaUrls } from '@/utils/staff.js'
import { previewImages, previewAboveSheets } from '@/utils/previewImage.js'
import { useDefaultAvatar } from '@/composables/useDefaultAvatar.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'

const defaultAvatar = useDefaultAvatar()
const tabs = [
  { label: '全部', value: '' },
  { label: '待处理', value: 1 },
  { label: '处理中', value: 2 },
  { label: '已完成', value: 3 },
]
const status = ref('')
const list = ref([])
const page = ref(1)
const noMore = ref(false)
const loading = ref(false)
const showDetail = ref(false)
const current = ref(null)
const typeMap = ref({})
/** 详情弹层因预览临时关闭后，需在 onShow 里恢复 */
const reopenDetailAfterPreview = ref(null)

const FALLBACK_TYPES = {
  water_electric: '水电',
  door_window: '门窗',
  elevator: '电梯',
  facility: '设施故障',
  sanitation: '环境卫生',
  noise: '噪音投诉',
  other: '其他',
}

const currentImages = computed(() => resolveMediaUrls(current.value || {}))

function statusText(s) {
  return ({ 1: '待处理', 2: '处理中', 3: '已完成' })[s] || '-'
}

function statusType(s) {
  return ({ 1: 'orange', 2: 'blue', 3: 'green' })[s] || 'gray'
}

function typeLabel(code) {
  if (!code) return '报修'
  return typeMap.value[code] || FALLBACK_TYPES[code] || code
}

function repairImages(item) {
  return resolveMediaUrls(item)
}

function previewRepairImages(item) {
  const imgs = repairImages(item)
  if (!imgs.length) return
  previewImages(imgs, imgs[0])
}

/** 详情在弹层内：先关弹层再预览，避免被 u-popup 挡住 */
function previewDetailImage(img) {
  const imgs = currentImages.value
  if (!imgs.length) return
  reopenDetailAfterPreview.value = previewAboveSheets(showDetail, imgs, img)
}

function hasActions(item) {
  return item.status === 1 || item.status === 2 || item.contactPhone || item.userPhone
}

async function loadTypes() {
  try {
    const res = await apiRepairTypes()
    if (res?.code !== 0 || !Array.isArray(res.data)) return
    const map = {}
    res.data.forEach((row) => {
      const code = row.code || row.value
      const label = row.label || row.name
      if (code && label) map[code] = label
    })
    typeMap.value = map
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
      const payload = { page: page.value, limit: PAGE_LIMIT }
      if (status.value !== '') payload.status = status.value
      const res = await apiStaffRepairPage(payload)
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

function switchTab(v) {
  status.value = v
  load(true)
}

function openDetail(item) {
  current.value = item
  showDetail.value = true
}

/** 姓名若本身就是手机号，避免与电话重复显示 */
function formatContact(item) {
  const name = contactName(item)
  const phone = contactPhone(item)
  if (name === '-' && !phone) return '-'
  if (!phone || name === phone) return name
  return `${name}  ${phone}`
}

function contactName(item) {
  if (!item) return '-'
  const name = String(item.userName || '').trim()
  const phone = String(item.userPhone || item.contactPhone || '').trim()
  if (!name && !phone) return '-'
  if (!name) return phone
  if (/^1\d{10}$/.test(name)) return phone || name
  return name
}

function contactPhone(item) {
  if (!item) return ''
  const name = String(item.userName || '').trim()
  const phone = String(item.userPhone || item.contactPhone || '').trim()
  if (!phone) return ''
  if (!name || name === phone || /^1\d{10}$/.test(name)) return ''
  return phone
}

async function handle(item, nextStatus) {
  const tip = nextStatus === 3 ? '确认将该工单标记为已完成？' : '确认接单并开始处理？'
  const ok = await confirmAboveSheets(showDetail, {
    title: nextStatus === 3 ? '完成确认' : '接单确认',
    content: tip,
    confirmText: '确认',
  })
  if (!ok) return
  const res = await apiStaffRepairHandle({
    orderNo: item.orderNo,
    status: nextStatus,
    handleRemark: nextStatus === 3 ? '已处理完成' : '已接单处理中',
  })
  if (res?.code !== 0) {
    showToast(res?.msg || '操作失败')
    return
  }
  showToast('已更新')
  showDetail.value = false
  load(true)
}

function call(item) {
  const phone = item.contactPhone || item.userPhone
  if (!phone) return
  uni.makePhoneCall({ phoneNumber: String(phone) })
}

onShow(() => {
  const reopen = reopenDetailAfterPreview.value
  if (!reopen) return
  reopenDetailAfterPreview.value = null
  setTimeout(() => reopen(), 30)
})

onMounted(async () => {
  await loadTypes()
  load(true)
})

onPullDownRefresh(() => load(true))
onReachBottom(() => load(false))
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';
@import '@/styles/staff-pages.scss';

.repair-card__top {
  display: flex;
  align-items: flex-start;
  gap: 20rpx;
}

.repair-card__body {
  flex: 1;
  min-width: 0;
}

.repair-card__content {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  margin-top: 4rpx;
}

.repair-card__info {
  flex: 1;
  min-width: 0;
}

.repair-card--solo {
  padding-bottom: 24rpx;
}

.repair-card__facts {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
  margin-top: 12rpx;
}

.repair-fact {
  display: flex;
  align-items: center;
  gap: 12rpx;
  min-width: 0;
}

.repair-fact__icon {
  width: 36rpx;
  height: 36rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;

  :deep(.u-icon) {
    display: flex !important;
    align-items: center;
    justify-content: center;
  }

  :deep(.u-icon__icon) {
    line-height: 1 !important;
  }
}

.repair-fact__body {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 8rpx 16rpx;
}

.repair-fact__primary {
  font-size: 30rpx;
  font-weight: 500;
  color: $sqx-text-body;
  line-height: 1.45;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.repair-fact__primary--wrap {
  flex: 1;
  min-width: 0;
  white-space: normal;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  line-clamp: 2;
}

.repair-card__desc {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  overflow: hidden;
  margin-top: 14rpx;
  font-size: 28rpx;
  color: $sqx-text-body;
  line-height: 1.5;
}

/* 右侧现场图：与联系人/地址/描述同列对齐，语义独立于头像 */
.repair-card__side {
  position: relative;
  width: 148rpx;
  height: 148rpx;
  border-radius: 14rpx;
  overflow: hidden;
  flex-shrink: 0;
  background: $sqx-bg-page;
  margin-top: 12rpx;
}

.repair-card__side-img {
  width: 100%;
  height: 100%;
  display: block;
  pointer-events: none;
}

.repair-card__side :deep(.sqx-image) {
  pointer-events: none;
}

.repair-card__side-badge {
  position: absolute;
  right: 8rpx;
  bottom: 8rpx;
  z-index: 2;
  pointer-events: none;
  min-width: 36rpx;
  height: 36rpx;
  padding: 0 12rpx;
  border-radius: 18rpx;
  background: rgba(0, 0, 0, 0.55);
  color: #fff;
  font-size: 20rpx;
  font-weight: 600;
  line-height: 36rpx;
  text-align: center;
  box-sizing: border-box;
}

.repair-card__time {
  display: block;
  margin-top: 12rpx;
  font-size: 22rpx;
  color: $sqx-text-placeholder;
  line-height: 1.4;
}

.detail-contact {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.detail-contact__main {
  flex: 1;
  min-width: 0;
}

.detail-footer {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  flex-wrap: wrap;
  gap: 12rpx;
}

/* 详情缩略图点击由外层容器承接，避免 image 吞掉事件 */
.card__photo :deep(.sqx-image) {
  pointer-events: none;
}
</style>

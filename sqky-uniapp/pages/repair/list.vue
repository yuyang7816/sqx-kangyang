<template>
  <view class="repair-list-page">
    <sqx-nav-bar title="报修记录">
      <template v-if="!isStaffUser" #right>
        <view class="nav-repair-btn" @click="goRepair">去报修</view>
      </template>
    </sqx-nav-bar>

    <view class="filter-sticky">
      <view class="block-tabs">
        <u-tabs
          :list="tabs"
          :current="curTab"
          v-bind="tabProps"
          :inactiveStyle="tabInactiveStyle"
          lineHeight="4"
          lineWidth="48"
          :scrollable="false"
          @change="onTabChange"
        />
      </view>

      <view class="block-search">
        <view class="search-wrap">
          <u-icon name="search" size="32" color="var(--sqx-text-placeholder)" />
          <input
            v-model="keyword"
            class="search-input"
            type="text"
            placeholder="搜索地址或问题描述"
            placeholder-class="search-placeholder"
            confirm-type="search"
            @confirm="onSearchConfirm"
          />
          <view v-if="keyword" class="search-clear" @click="clearSearch">
            <u-icon name="close-circle-fill" size="32" color="var(--sqx-text-placeholder)" />
          </view>
        </view>
      </view>
    </view>

    <view v-if="loading && !displayList.length" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载中...</text>
    </view>

    <view v-else-if="!displayList.length" class="block-empty">
      <sqx-empty
        use-uicon
        icon="list"
        :text="emptyText"
        :btn-text="emptyBtnText"
        @action="goRepair"
      />
    </view>

    <view v-else class="block-repair-list">
      <view
        v-for="item in displayList"
        :key="item.repairNo || item.orderNo || item.id"
        class="repair-card"
        :class="[
          `repair-card--${statusTone(item.status)}`,
          item._expanded && 'repair-card--open',
        ]"
        hover-class="repair-card--active"
        @click="toggleExpand(item)"
      >
          <view class="repair-card__accent" />

          <view class="repair-card__main">
            <view class="repair-card__head">
              <view class="repair-card__tags">
                <sqx-tag
                  :text="typeText(item.repairType)"
                  :type="typeTagType(item.repairType)"
                  size="sm"
                />
              </view>
              <sqx-tag
                :text="item.statusLabel || statusText(item.status)"
                :type="statusTagType(item.status)"
                size="md"
              />
            </view>

            <view class="repair-card__body">
              <view class="repair-card__info">
                <text class="repair-card__title">{{ item.description || '暂无问题描述' }}</text>

                <view class="repair-card__loc">
                  <u-icon name="map-fill" size="22" color="#2979FF" />
                  <text class="repair-card__loc-text">{{ item.location || '地址待补充' }}</text>
                </view>

                <view class="repair-card__meta">
                  <text class="repair-card__time">
                    {{ formatDate(item.createTime || item.createdAt || item.submitTime, 'YYYY-MM-DD HH:mm') }}
                  </text>
                  <view
                    v-if="repairNoText(item)"
                    class="repair-card__no"
                    @click.stop="copyRepairNo(item)"
                  >
                    <text class="repair-card__no-text">{{ shortRepairNo(item) }}</text>
                    <u-icon name="file-text" size="22" color="var(--sqx-text-placeholder)" />
                  </view>
                </view>
              </view>

              <view
                v-if="repairImages(item).length"
                class="repair-card__thumb"
                @click.stop="previewRepairImages(item, repairImages(item)[0])"
              >
                <sqx-image
                  class="repair-card__thumb-img"
                  :src="repairImages(item)[0]"
                  :preview="false"
                  mode="aspectFill"
                />
                <view v-if="repairImages(item).length > 1" class="repair-card__thumb-badge">
                  {{ repairImages(item).length }}
                </view>
              </view>
            </view>

            <view
              v-if="item.handleNote && !item._expanded"
              class="repair-card__progress"
              :class="`repair-card__progress--${statusTone(item.status)}`"
            >
              <text class="repair-card__progress-label">处理进度</text>
              <text class="repair-card__progress-text">{{ item.handleNote }}</text>
            </view>

            <view v-if="item._expanded" class="repair-card__detail" @click.stop>
              <view class="detail-grid">
                <view class="detail-row">
                  <text class="detail-label">报修单号</text>
                  <view class="detail-no" @click.stop="copyRepairNo(item)">
                    <text class="detail-content">{{ repairNoText(item) || '—' }}</text>
                    <text class="detail-copy">复制</text>
                  </view>
                </view>
                <view v-if="item.handleNote" class="detail-row">
                  <text class="detail-label">处理说明</text>
                  <text class="detail-content">{{ item.handleNote }}</text>
                </view>
                <view v-if="item.handleTime" class="detail-row">
                  <text class="detail-label">处理时间</text>
                  <text class="detail-content">
                    {{ formatDate(item.handleTime, 'YYYY-MM-DD HH:mm') }}
                  </text>
                </view>
                <view v-if="item.handler || item.handlerName" class="detail-row">
                  <text class="detail-label">处理人员</text>
                  <text class="detail-content">{{ item.handler || item.handlerName }}</text>
                </view>
                <view v-if="repairImages(item).length" class="detail-row">
                  <text class="detail-label">现场照片（{{ repairImages(item).length }}）</text>
                  <view class="detail-images">
                    <view
                      v-for="(img, idx) in repairImages(item)"
                      :key="idx"
                      class="detail-img"
                      @click.stop="previewRepairImages(item, img)"
                    >
                      <sqx-image
                        class="detail-img__inner"
                        :src="img"
                        :preview="false"
                        mode="aspectFill"
                      />
                    </view>
                  </view>
                </view>
              </view>
            </view>

            <view class="repair-card__footer">
              <text class="repair-card__footer-hint">
                {{ item._expanded ? '点击收起' : '含单号与处理信息' }}
              </text>
              <view class="repair-card__action" @click.stop="toggleExpand(item)">
                <text>{{ item._expanded ? '收起' : '查看详情' }}</text>
                <u-icon
                  :name="item._expanded ? 'arrow-up' : 'arrow-down'"
                  size="22"
                  color="var(--sqx-brand-dark)"
                />
              </view>
            </view>
          </view>
        </view>

      <view class="loadmore-wrap">
        <u-loadmore :status="loadStatus" />
      </view>
    </view>

    <view class="bottom-spacer" />
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiRepairList, apiRepairTypes } from '@/api/index.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import { formatDate, showToast, copyText, checkLogin } from '@/utils/index.js'
import { isServiceStaff } from '@/utils/user.js'
import { useStore } from '@/store/index.js'
import { normalizeRepairOrders } from '@/utils/communityLife.js'
import { resolveMediaUrls } from '@/utils/staff.js'
import { previewImages } from '@/utils/previewImage.js'
import { UVIEW_TAB_PROPS } from '@/styles/shell-tokens.js'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'
import SqxTag from '@/components/sqx-tag/sqx-tag.vue'

const store = useStore()
const isStaffUser = computed(() => isServiceStaff(store.userInfo))

const tabProps = UVIEW_TAB_PROPS
const tabInactiveStyle = 'color:var(--sqx-text-secondary);font-size:28rpx'

const tabs = [
  { name: '全部' },
  { name: '待处理' },
  { name: '处理中' },
  { name: '已完成' },
]
const tabStatusMap = [null, 1, 2, 3]

const FALLBACK_TYPES = {
  water_electric: '水电',
  door_window: '门窗',
  elevator: '电梯',
  facility: '设施故障',
  sanitation: '环境卫生',
  noise: '噪音投诉',
  other: '其他',
}

const curTab = ref(0)
const list = ref([])
const page = ref(1)
const loading = ref(false)
const loadStatus = ref('loadmore')
const keyword = ref('')
const typeMap = ref({})

const emptyBtnText = computed(() => {
  if (isStaffUser.value) return ''
  return keyword.value.trim() ? '' : '去报修'
})

const emptyText = computed(() =>
  keyword.value.trim() ? '未找到相关报修' : '暂无报修记录',
)

const displayList = computed(() => {
  const kw = keyword.value.trim().toLowerCase()
  if (!kw) return list.value
  return list.value.filter((item) => {
    const location = String(item.location || '').toLowerCase()
    const description = String(item.description || '').toLowerCase()
    const no = String(item.repairNo || item.orderNo || '').toLowerCase()
    return location.includes(kw) || description.includes(kw) || no.includes(kw)
  })
})

function typeText(type) {
  if (!type) return '其他'
  return typeMap.value[type] || FALLBACK_TYPES[type] || type
}

function typeTagType(type) {
  const map = {
    water_electric: 'blue',
    door_window: 'purple',
    elevator: 'orange',
    facility: 'blue',
    sanitation: 'green',
    noise: 'orange',
    other: 'gray',
  }
  return map[type] || 'gray'
}

function normalizeStatus(status) {
  if (status === 'pending') return 1
  if (status === 'processing') return 2
  if (status === 'done' || status === 'finished') return 3
  return Number(status) || 1
}

function statusTone(status) {
  return ({ 1: 'pending', 2: 'processing', 3: 'done' })[normalizeStatus(status)] || 'pending'
}

function statusText(status) {
  return ({
    1: '待处理',
    2: '处理中',
    3: '已完成',
    pending: '待处理',
    processing: '处理中',
    done: '已完成',
    finished: '已完成',
  })[status] || '待处理'
}

function statusTagType(status) {
  return ({
    1: 'orange',
    2: 'blue',
    3: 'green',
    pending: 'orange',
    processing: 'blue',
    done: 'green',
    finished: 'green',
  })[status] || 'orange'
}

function repairNoText(item) {
  return item.repairNo || item.orderNo || item.ticketNo || String(item.id || '')
}

function shortRepairNo(item) {
  const no = repairNoText(item)
  if (!no) return ''
  if (no.length <= 12) return no
  return `${no.slice(0, 6)}…${no.slice(-4)}`
}

function repairImages(item) {
  return resolveMediaUrls(item)
}

function previewRepairImages(item, current) {
  const imgs = repairImages(item)
  if (!imgs.length) return
  previewImages(imgs, current || imgs[0])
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

async function loadList(reset = false) {
  if (loading.value) return
  if (!reset && loadStatus.value !== 'loadmore') return

  if (reset) {
    page.value = 1
    list.value = []
    loadStatus.value = 'loadmore'
  }

  loading.value = true
  try {
    await withListLoading(async () => {
      const status = tabStatusMap[curTab.value]
      const res = await apiRepairList(page.value, status, PAGE_LIMIT)
      if (res.code === 0) {
        const raw = res.data?.list || res.data || []
        const items = normalizeRepairOrders(raw).map((item) => ({
          ...item,
          repairNo: item.orderNo || item.ticketNo || item.repairNo || '',
          _expanded: false,
        }))
        list.value = reset ? items : [...list.value, ...items]
        if (items.length < PAGE_LIMIT) loadStatus.value = 'nomore'
        else {
          loadStatus.value = 'loadmore'
          page.value++
        }
      } else {
        showToast(res.msg || '加载失败')
      }
    })
  } catch (e) {
    showToast('加载失败，请重试')
  } finally {
    loading.value = false
  }
}

function onTabChange(e) {
  curTab.value = typeof e === 'object' ? e.index : e
  loadList(true)
}

function onSearchConfirm() {
  keyword.value = keyword.value.trim()
}

function clearSearch() {
  keyword.value = ''
}

function toggleExpand(item) {
  const next = !item._expanded
  list.value.forEach((row) => {
    row._expanded = false
  })
  item._expanded = next
}

function copyRepairNo(item) {
  const no = repairNoText(item)
  if (!no) return showToast('暂无报修单号')
  copyText(no)
}

function goRepair() {
  if (isStaffUser.value) {
    uni.navigateTo({ url: '/pages/staff/repair' })
    return
  }
  uni.navigateTo({ url: '/pages/repair/index' })
}

onLoad(async () => {
  uni.setNavigationBarTitle({ title: '报修记录' })
  if (!checkLogin()) {
    uni.navigateBack()
    return
  }
  if (isStaffUser.value) {
    uni.redirectTo({ url: '/pages/staff/repair' })
    return
  }
  await loadTypes()
  loadList(true)
})

onPullDownRefresh(() => {
  loadList(true)
})

onReachBottom(() => {
  if (loadStatus.value === 'loadmore') loadList(false)
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.repair-list-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;
}

.nav-repair-btn {
  margin-right: 8rpx;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  height: $sqx-btn-h-sm;
  min-width: 136rpx;
  padding: 0 $sqx-btn-px-sm;
  border-radius: $sqx-radius-round;
  background: $sqx-brand-light;
  color: $sqx-brand-dark;
  border: 1rpx solid rgba(29, 185, 84, 0.28);
  font-size: $sqx-btn-fs-sm;
  font-weight: 600;
  line-height: 1;
  white-space: nowrap;

  &:active {
    opacity: 0.85;
  }
}

.filter-sticky {
  position: sticky;
  top: 0;
  background: $sqx-bg-card;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.03);
  z-index: 2;
}

.block-tabs {
  padding: 0 $sqx-gap-page;
  border-bottom: 1rpx solid $sqx-border;
}

.block-search {
  padding: 16rpx $sqx-gap-page 18rpx;
}

.search-wrap {
  display: flex;
  align-items: center;
  gap: 12rpx;
  background: $sqx-bg-search;
  border: 2rpx solid transparent;
  border-radius: $sqx-radius-round;
  padding: 0 24rpx;
  min-height: 72rpx;
  box-sizing: border-box;
  transition: border-color 0.2s ease, background 0.2s ease;

  &:focus-within {
    border-color: rgba(29, 185, 84, 0.4);
    background: #fff;
  }
}

.search-input {
  flex: 1;
  min-width: 0;
  height: 72rpx;
  font-size: 28rpx;
  color: $sqx-text-body;
}

.search-placeholder {
  color: $sqx-text-placeholder;
  font-size: 28rpx;
}

.search-clear {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  padding: 8rpx;

  &:active {
    opacity: 0.72;
  }
}

.page-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 0;
  gap: 16rpx;
}

.page-loading__text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.block-empty {
  min-height: 60vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 80rpx $sqx-gap-page;
}

.block-repair-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  padding: 20rpx $sqx-gap-page;
  padding-bottom: calc(24rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(24rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
}

.repair-card {
  position: relative;
  display: flex;
  background: $sqx-bg-card;
  border-radius: $sqx-radius-xl;
  box-shadow: $sqx-shadow-card;
  overflow: hidden;
  box-sizing: border-box;
}

.repair-card--active {
  opacity: 0.97;
}

.repair-card--open {
  box-shadow: 0 6rpx 24rpx rgba(0, 0, 0, 0.08);
}

.repair-card__accent {
  width: 8rpx;
  flex-shrink: 0;
  background: $sqx-orange;
}

.repair-card--pending .repair-card__accent {
  background: $sqx-orange;
}

.repair-card--processing .repair-card__accent {
  background: $sqx-blue;
}

.repair-card--done .repair-card__accent {
  background: $sqx-brand;
}

.repair-card__main {
  flex: 1;
  min-width: 0;
  padding: 24rpx 24rpx 0;
  box-sizing: border-box;
}

.repair-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  margin-bottom: 16rpx;
}

.repair-card__tags {
  display: flex;
  align-items: center;
  gap: 10rpx;
  min-width: 0;
}

.repair-card__body {
  display: flex;
  align-items: flex-start;
  gap: 20rpx;
}

.repair-card__info {
  flex: 1;
  min-width: 0;
}

.repair-card__title {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  overflow: hidden;
  font-size: 32rpx;
  font-weight: 600;
  color: $sqx-text-primary;
  line-height: 1.4;
  letter-spacing: 0.2rpx;
}

.repair-card__loc {
  display: flex;
  align-items: center;
  gap: 8rpx;
  min-width: 0;
  margin-top: 12rpx;
}

.repair-card__loc-text {
  flex: 1;
  min-width: 0;
  font-size: 26rpx;
  color: $sqx-text-body;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.repair-card__meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  margin-top: 14rpx;
}

.repair-card__time {
  font-size: 24rpx;
  color: $sqx-text-placeholder;
  line-height: 1.4;
  flex-shrink: 0;
}

.repair-card__no {
  display: inline-flex;
  align-items: center;
  gap: 6rpx;
  min-width: 0;
  max-width: 56%;
  padding: 4rpx 0 4rpx 8rpx;

  &:active {
    opacity: 0.72;
  }
}

.repair-card__no-text {
  min-width: 0;
  font-size: 22rpx;
  color: $sqx-text-placeholder;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.repair-card__thumb {
  position: relative;
  width: 132rpx;
  height: 132rpx;
  border-radius: 16rpx;
  overflow: hidden;
  flex-shrink: 0;
  background: $sqx-bg-page;
}

.repair-card__thumb-img {
  width: 100%;
  height: 100%;
  display: block;
  pointer-events: none;
}

.repair-card__thumb-badge {
  position: absolute;
  right: 8rpx;
  bottom: 8rpx;
  min-width: 36rpx;
  height: 36rpx;
  padding: 0 8rpx;
  border-radius: $sqx-radius-round;
  background: rgba(0, 0, 0, 0.55);
  color: #fff;
  font-size: 20rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
}

.repair-card__progress {
  margin-top: 18rpx;
  border-radius: $sqx-radius-md;
  padding: 16rpx 18rpx;
  box-sizing: border-box;
  background: $sqx-brand-light;
  border-left: 4rpx solid $sqx-brand;
}

.repair-card__progress--pending {
  background: $sqx-orange-light;
  border-left-color: $sqx-orange;
}

.repair-card__progress--processing {
  background: #E8F0FE;
  border-left-color: $sqx-blue;
}

.repair-card__progress--done {
  background: $sqx-brand-light;
  border-left-color: $sqx-brand;
}

.repair-card__progress-label {
  display: block;
  font-size: 22rpx;
  font-weight: 600;
  color: $sqx-brand-dark;
  margin-bottom: 6rpx;
  letter-spacing: 0.5rpx;
}

.repair-card__progress--pending .repair-card__progress-label {
  color: $sqx-orange;
}

.repair-card__progress--processing .repair-card__progress-label {
  color: $sqx-blue;
}

.repair-card__progress-text {
  font-size: 26rpx;
  color: $sqx-text-body;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  overflow: hidden;
}

.repair-card__detail {
  margin-top: 18rpx;
  padding: 20rpx;
  border-radius: $sqx-radius-md;
  background: $sqx-bg-page;
  box-sizing: border-box;
}

.detail-grid {
  display: flex;
  flex-direction: column;
  gap: 18rpx;
}

.detail-row {
  min-width: 0;
}

.detail-label {
  display: block;
  font-size: 22rpx;
  color: $sqx-text-secondary;
  margin-bottom: 8rpx;
  letter-spacing: 0.4rpx;
}

.detail-content {
  font-size: 28rpx;
  color: $sqx-text-body;
  line-height: 1.55;
  word-break: break-all;
}

.detail-no {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16rpx;
}

.detail-copy {
  flex-shrink: 0;
  font-size: 24rpx;
  font-weight: 600;
  color: $sqx-brand;
  line-height: 1.55;
  padding: 0 4rpx;

  &:active {
    opacity: 0.72;
  }
}

.detail-images {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
}

.detail-img {
  width: 140rpx;
  height: 140rpx;
  border-radius: 12rpx;
  overflow: hidden;
  background: #fff;
}

.detail-img__inner {
  width: 100%;
  height: 100%;
  display: block;
  pointer-events: none;
}

.repair-card__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  margin-top: 18rpx;
  padding: 16rpx 0 20rpx;
  border-top: 1rpx solid $sqx-border;
}

.repair-card__footer-hint {
  flex: 1;
  min-width: 0;
  font-size: 22rpx;
  color: $sqx-text-placeholder;
  line-height: 1.4;
}

.repair-card__action {
  flex-shrink: 0;
  height: $sqx-btn-h-md;
  min-width: $sqx-btn-min-md;
  padding: 0 $sqx-btn-px-md;
  border-radius: $sqx-radius-round;
  font-size: $sqx-btn-fs-md;
  font-weight: 600;
  color: $sqx-brand-dark;
  background: $sqx-brand-light;
  border: 1rpx solid rgba(29, 185, 84, 0.28);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 4rpx;
  box-sizing: border-box;
  white-space: nowrap;

  &:active {
    opacity: 0.85;
  }
}

.loadmore-wrap {
  padding: 8rpx 0 0;
}

.bottom-spacer {
  height: 24rpx;
}
</style>

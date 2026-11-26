<template>
  <view class="message-page">
    <!-- block: nav · sqx-nav-bar -->
    <sqx-nav-bar title="消息中心">
      <template #right>
        <text
          class="nav-read-all"
          :class="{ 'nav-read-all--disabled': !hasUnread || readingAll }"
          @click.stop="readAll"
        >一键已读</text>
      </template>
    </sqx-nav-bar>

    <!-- block: tabs · u-tabs -->
    <view class="block-tabs tabs-wrap">
      <u-tabs
        :list="tabs"
        :current="tabIdx"
        :activeStyle="tabActiveStyle"
        :inactiveStyle="tabInactiveStyle"
        lineColor="var(--sqx-brand)"
        lineHeight="4"
        lineWidth="40"
        @change="onTabChange"
      ></u-tabs>
    </view>

    <!-- block: msg-list · message-item-list -->
    <view v-if="loading && !msgList.length" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载中...</text>
    </view>

    <!-- block: empty · sqx-empty -->
    <view v-else-if="msgList.length === 0" class="block-empty empty-wrap">
      <sqx-empty text="当前分类暂无消息" icon="💬" />
    </view>

    <view v-else class="block-msg-list" :style="timeColStyle">
      <view
        v-for="msg in msgList"
        :key="msg.id"
        class="msg-item"
        @click="handleMsgClick(msg)"
      >
        <view class="msg-item__inner">
          <view class="msg-icon-wrap">
            <view class="msg-icon" :style="{ background: getIconBg(msg.type) }">
              <sqx-uicon :name="getIconName(msg.type)" :color="getIconColor(msg.type)" size="22"></sqx-uicon>
            </view>
            <view v-if="!msg.isRead" class="unread-dot"></view>
          </view>
          <view class="msg-main">
            <view class="msg-top">
              <text class="msg-title" :class="{ unread: !msg.isRead }">{{ msg.title }}</text>
              <view class="msg-time">{{ relativeTime(msg.createTime) }}</view>
            </view>
            <text class="msg-summary">{{ msg.summary }}</text>
          </view>
        </view>
      </view>

      <view class="loadmore-wrap">
        <u-loadmore :status="loadStatus" />
      </view>
    </view>

    <view class="scroll-bottom-spacer"></view>

    <!-- 隐藏测量节点：按当前列表最长时间文案动态计算列宽 -->
    <view class="msg-time-measure" aria-hidden="true">
      <view
        v-for="(label, idx) in measureLabels"
        :key="idx"
        class="msg-time"
      >{{ label }}</view>
    </view>

    <!-- 系统/实名消息详情弹窗 -->
    <u-popup v-model:show="showDetail" mode="bottom" borderRadius="32" :safeAreaInsetBottom="true">
      <view class="detail-popup">
        <view class="popup-header">
          <text class="popup-title">{{ currentMsg.title }}</text>
          <u-icon name="close" color="#999" size="20" @click="showDetail = false"></u-icon>
        </view>
        <view class="popup-time">{{ currentMsg.createTime }}</view>
        <scroll-view scroll-y style="max-height: 50vh;">
          <u-parse class="popup-content" :content="currentMsg.content || ''" />
        </scroll-view>
      </view>
    </u-popup>
  </view>
</template>

<script setup>
import { ref, computed, watch, nextTick, onMounted, getCurrentInstance } from 'vue'
import { onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import {
  apiMessageList,
  apiMessageRead,
  apiMessageReadAll,
  apiUnreadCount,
} from '@/api/index.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import { checkLogin, showToast } from '@/utils/index.js'
import { showApiError } from '@/common/mock.js'
import { setUnreadCount } from '@/composables/useShellGate.js'
import SqxUicon from '@/components/sqx-uicon/sqx-uicon.vue'

const tabActiveStyle = 'color:var(--sqx-brand);font-weight:700;font-size:28rpx'
const tabInactiveStyle = 'color:var(--sqx-text-secondary);font-size:28rpx'

/** 对齐原型：全部 / 系统（社区与账号） / 健康 / 订单 */
const tabs = ref([
  { name: '全部', value: '', badge: { value: 0, showZero: false } },
  { name: '系统', value: 'system', badge: { value: 0, showZero: false } },
  { name: '健康', value: 'health', badge: { value: 0, showZero: false } },
  { name: '订单', value: 'order', badge: { value: 0, showZero: false } },
])
const tabIdx = ref(0)
const msgList = ref([])
const page = ref(1)
const loading = ref(false)
const showDetail = ref(false)
const currentMsg = ref({})
const timeColWidth = ref(0)
const measureLabels = ref(['00:00'])

const timeColStyle = computed(() => (
  timeColWidth.value > 0 ? { '--msg-time-width': `${timeColWidth.value}px` } : {}
))

const collectTimeLabels = (list) => {
  const set = new Set(
    (list || []).map((m) => relativeTime(m.createTime)).filter(Boolean),
  )
  return set.size ? [...set] : ['00:00']
}

const measureTimeColumn = async () => {
  measureLabels.value = collectTimeLabels(msgList.value)
  await nextTick()
  const instance = getCurrentInstance()
  const query = instance?.proxy
    ? uni.createSelectorQuery().in(instance.proxy)
    : uni.createSelectorQuery()
  query
    .selectAll('.msg-time-measure .msg-time')
    .boundingClientRect((rects) => {
      const list = Array.isArray(rects) ? rects : rects ? [rects] : []
      const max = Math.max(0, ...list.map((r) => r?.width || 0))
      if (max > 0) timeColWidth.value = Math.ceil(max)
    })
    .exec()
}

const loadStatus = computed(() => {
  if (loading.value) return 'loading'
  if (noMore.value) return 'nomore'
  return 'loadmore'
})
const noMore = ref(false)
const readingAll = ref(false)

const hasUnread = computed(() => {
  const total = Number(tabs.value[0]?.badge?.value || 0)
  if (total > 0) return true
  return msgList.value.some((m) => !m.isRead)
})

onMounted(() => {
  if (!checkLogin()) return
  loadTabBadges()
  loadMessages(true)
})

onShow(() => {
  if (!checkLogin(false)) return
  loadTabBadges()
  updateUnreadCount()
  measureTimeColumn()
})

watch(msgList, () => {
  measureTimeColumn()
}, { deep: true })

/** 各 Tab 未读角标 */
async function loadTabBadges() {
  try {
    const totalRes = await apiUnreadCount()
    if (totalRes.code === 0) {
      tabs.value[0].badge.value = totalRes.data || 0
      setUnreadCount(totalRes.data || 0)
    }
    const typeTabs = tabs.value.slice(1)
    const results = await Promise.allSettled(
      typeTabs.map(t => apiMessageList(t.value, 1, PAGE_LIMIT))
    )
    results.forEach((r, i) => {
      if (r.status === 'fulfilled' && r.value?.code === 0) {
        const list = r.value.data?.list || []
        const unread = list.filter(m => !m.isRead).length
        typeTabs[i].badge.value = unread
      }
    })
  } catch (e) {
    // 角标加载失败不阻塞列表
  }
}

function setTabBadge(type, delta) {
  const idx = tabs.value.findIndex(t => t.value === (type || ''))
  if (idx >= 0) {
    tabs.value[idx].badge.value = Math.max(0, (tabs.value[idx].badge.value || 0) + delta)
  }
  if (type) {
    tabs.value[0].badge.value = Math.max(0, (tabs.value[0].badge.value || 0) + delta)
  }
}

async function loadMessages(isRefresh = false) {
  if (loading.value) return
  if (!isRefresh && noMore.value) return
  if (isRefresh) {
    page.value = 1
    noMore.value = false
    msgList.value = []
  }
  loading.value = true
  try {
    await withListLoading(async () => {
      const type = tabs.value[tabIdx.value].value
      const res = await apiMessageList(type, page.value, PAGE_LIMIT)
      const list = (res && res.data && res.data.list) || []
      if (isRefresh) {
        msgList.value = list
      } else {
        msgList.value.push(...list)
      }
      if (list.length < PAGE_LIMIT) noMore.value = true
      else page.value++
    })
  } catch (e) {
    showApiError('消息加载失败')
  } finally {
    loading.value = false
    measureTimeColumn()
  }
}

async function handleMsgClick(msg) {
  if (!msg.isRead) {
    try {
      await apiMessageRead(msg.id)
      const item = msgList.value.find(m => m.id === msg.id)
      if (item) item.isRead = true
      setTabBadge(msg.type, -1)
      updateUnreadCount()
    } catch (e) {
      const item = msgList.value.find(m => m.id === msg.id)
      if (item) item.isRead = true
    }
  }
  currentMsg.value = msg
  if (msg.url) {
    uni.navigateTo({ url: msg.url })
    return
  }
  if (msg.subType === 'relative_bind' || (msg.type === 'health' && msg.requestId)) {
    showDetail.value = true
    return
  }
  switch (msg.type) {
    case 'system':
    case 'realname':
      showDetail.value = true
      break
    case 'health':
      uni.navigateTo({ url: '/pages/health/data' })
      break
    case 'order':
      if (msg.orderId) {
        uni.navigateTo({ url: `/pages/order/logistics?orderId=${msg.orderId}` })
      } else {
        uni.navigateTo({ url: '/pages/order/index' })
      }
      break
    case 'activity':
      if (msg.activityId) {
        uni.navigateTo({ url: `/pages/activity/detail?id=${msg.activityId}` })
      } else {
        uni.navigateTo({ url: '/pages/activity/index' })
      }
      break
    case 'consultation':
      if (msg.subType === 'consult_chat' && msg.targetId) {
        const peer = encodeURIComponent((msg.title || '').replace(/ 发来新消息$/, '') || '对方')
        uni.navigateTo({
          url: `/pages/workbench/consult-chat?consultId=${msg.targetId}&name=${peer}`,
        })
      } else if (msg.targetId) {
        uni.navigateTo({ url: `/pages/consultation/result?id=${msg.targetId}` })
      } else {
        uni.navigateTo({ url: '/pages/consultation/index' })
      }
      break
    default:
      showDetail.value = true
  }
}

function updateUnreadCount() {
  apiUnreadCount().then(res => {
    if (res.code === 0) {
      setUnreadCount(res.data || 0)
      tabs.value[0].badge.value = res.data || 0
    }
  }).catch(() => {})
}

async function readAll() {
  if (readingAll.value) return
  if (!hasUnread.value) {
    showToast('暂无未读消息')
    return
  }
  readingAll.value = true
  try {
    const res = await apiMessageReadAll()
    if (res && res.code !== 0 && res.code !== undefined) {
      showApiError(res.msg || '标记已读失败')
      return
    }
    msgList.value.forEach((m) => { m.isRead = true })
    tabs.value.forEach((t) => { t.badge.value = 0 })
    setUnreadCount(0)
    showToast('已全部标记已读')
  } catch (e) {
    showApiError('标记已读失败')
  } finally {
    readingAll.value = false
  }
}

function onTabChange(item) {
  tabIdx.value = item.index
  loadMessages(true)
}

onReachBottom(() => {
  if (!noMore.value && !loading.value) loadMessages(false)
})

onPullDownRefresh(() => {
  loadTabBadges()
  loadMessages(true)
})

/** 类型图标 · 对齐原型浅色底 + 彩色图标 */
function getIconBg(type) {
  const map = {
    system: '#E8F2FF',
    realname: '#E8F2FF',
    health: '#FFEBEE',
    order: '#E8F9EF',
    activity: '#F3E8FF',
    consultation: '#E8F5E9',
    job: '#E8F2FF',
    volunteer: '#F3E8FF',
    neighbor: '#FFF3E8',
    repair: '#E8F0FE',
  }
  return map[type] || '#F5F7F9'
}

function getIconColor(type) {
  const map = {
    system: '#2979FF',
    realname: '#2979FF',
    health: '#FF4444',
    order: '#1DB954',
    activity: '#7C3AED',
    consultation: '#2E7D32',
    job: '#2979FF',
    volunteer: '#7C3AED',
    neighbor: '#E65100',
    repair: '#1565C0',
  }
  return map[type] || '#999999'
}

function getIconName(type) {
  const map = {
    system: 'volume',
    realname: 'account-fill',
    health: 'heart-fill',
    order: 'bag',
    activity: 'account',
    consultation: 'chat',
    job: 'volume',
    volunteer: 'account',
    neighbor: 'chat',
    repair: 'setting',
  }
  return map[type] || 'bell'
}

function relativeTime(timeStr) {
  if (!timeStr) return ''
  const now = new Date()
  const t = new Date(String(timeStr).replace(/-/g, '/'))
  const today = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`
  const msgDay = `${t.getFullYear()}-${String(t.getMonth() + 1).padStart(2, '0')}-${String(t.getDate()).padStart(2, '0')}`
  const yesterday = new Date(now.getTime() - 86400000)
  const yDay = `${yesterday.getFullYear()}-${String(yesterday.getMonth() + 1).padStart(2, '0')}-${String(yesterday.getDate()).padStart(2, '0')}`
  if (msgDay === today) {
    const h = String(t.getHours()).padStart(2, '0')
    const m = String(t.getMinutes()).padStart(2, '0')
    return `${h}:${m}`
  }
  if (msgDay === yDay) return '昨天'
  const diff = now.getTime() - t.getTime()
  const day = 86400000
  if (diff < 7 * day) return `${Math.floor(diff / day)}天前`
  const mm = String(t.getMonth() + 1).padStart(2, '0')
  const dd = String(t.getDate()).padStart(2, '0')
  return `${mm}-${dd}`
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.message-page {
  min-height: 100vh;
  width: 100%;
  box-sizing: border-box;
  background: #fff;

  :deep(.sqx-nav-bar__side--right) {
    width: auto;
    min-width: 120rpx;
    padding-right: 8rpx;
  }
}

.nav-read-all {
  font-size: 26rpx;
  color: var(--sqx-brand, #1db954);
  font-weight: 600;
  padding: 8rpx 4rpx;
  line-height: 1.2;
  white-space: nowrap;

  &--disabled {
    color: #bbbbbb;
    font-weight: 500;
  }
}

.tabs-wrap {
  position: sticky;
  top: 0;
  z-index: 10;
  background: #fff;
  border-bottom: 1rpx solid $sqx-border;
  width: 100%;
  box-sizing: border-box;
}

.block-msg-list {
  display: flex;
  flex-direction: column;
  width: 100%;
  box-sizing: border-box;
}

.msg-item {
  width: 100%;
  max-width: 100%;
  box-sizing: border-box;
  padding: 28rpx $sqx-gap-page;
  border-bottom: 1rpx solid #f0f0f0;
  background: #fff;
  overflow: visible;

  &:active {
    background: #fafafa;
  }
}

.page-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  gap: 16rpx;
}

.page-loading__text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.empty-wrap {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 60vh;
  padding: 80rpx $sqx-gap-page;
}

.loadmore-wrap {
  padding: 8rpx 0 0;
}

.msg-item__inner {
  display: flex;
  align-items: flex-start;
  width: 100%;
  box-sizing: border-box;
}

.msg-icon-wrap {
  position: relative;
  flex: none;
  width: 80rpx;
  margin-right: 20rpx;

  .msg-icon {
    width: 80rpx;
    height: 80rpx;
    border-radius: 16rpx;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .unread-dot {
    position: absolute;
    top: 2rpx;
    right: 2rpx;
    width: 18rpx;
    height: 18rpx;
    background: $sqx-danger;
    border-radius: $sqx-radius-round;
    border: 3rpx solid $sqx-bg-card;
  }
}

.msg-main {
  flex: 1;
  width: 0;
  min-width: 0;
  overflow: visible;
}

.msg-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16rpx;
  margin-bottom: 10rpx;
}

.msg-title {
  flex: 1;
  width: 0;
  min-width: 0;
  font-size: 28rpx;
  color: $sqx-text-secondary;
  font-weight: 500;
  line-height: 1.35;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;

  &.unread {
    color: $sqx-text-primary;
    font-weight: 700;
  }
}

.msg-time {
  flex: none;
  flex-shrink: 0;
  width: var(--msg-time-width, auto);
  min-width: var(--msg-time-width, auto);
  font-size: 24rpx;
  color: $sqx-text-placeholder;
  line-height: 1.35;
  white-space: nowrap;
  text-align: right;
  box-sizing: border-box;
}

.msg-time-measure {
  position: fixed;
  left: -9999px;
  top: 0;
  visibility: hidden;
  pointer-events: none;
  z-index: -1;

  .msg-time {
    width: auto;
    min-width: auto;
  }
}

.msg-summary {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.45;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: block;
}

.scroll-bottom-spacer {
  height: 40rpx;
}

.detail-popup {
  padding: 40rpx $sqx-gap-page;
  min-height: 40vh;

  .popup-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 12rpx;
    gap: 16rpx;

    .popup-title {
      font-size: 32rpx;
      font-weight: 700;
      color: $sqx-text-primary;
      flex: 1;
      line-height: 1.35;
    }
  }

  .popup-time {
    font-size: 28rpx;
    color: $sqx-text-secondary;
    margin-bottom: 28rpx;
  }

  .popup-content {
    font-size: 28rpx;
    color: $sqx-text-body;
    line-height: 1.8;
  }
}
</style>

<template>
  <view class="page-container workbench-page">
    <sqx-nav-bar :title="pageTitle" />

    <!-- 医生可提现收益入口：收费关闭期间暂隐藏 -->
    <view
      v-if="false"
      class="income-bar"
      @click="goWithdraw"
    >
      <view class="income-bar__main">
        <text class="income-bar__label">可提现收益</text>
        <text class="income-bar__value">¥{{ formatMoney(withdrawable) }}</text>
      </view>
      <text class="income-bar__action">去提现</text>
    </view>

    <!-- 状态筛选 -->
    <view class="status-tabs">
      <view
        v-for="t in statusTabs"
        :key="t.value"
        :class="['status-tab', statusTab === t.value && 'status-tab--active']"
        @click="switchStatus(t.value)"
      >
        {{ t.label }}
      </view>
    </view>

    <scroll-view scroll-y class="task-scroll" @scrolltolower="noop">
      <view v-if="loading" class="state-wrap">
        <u-loading-icon size="28" color="var(--sqx-brand)" />
        <text class="state-text">加载中...</text>
      </view>

      <sqx-empty
        v-else-if="!displayTasks.length"
        icon="list"
        :use-uicon="true"
        :icon-size="80"
        :text="emptyText"
        compact
      />

      <view v-else class="task-list">
        <view v-for="item in displayTasks" :key="item.type + '-' + item.id" class="task-card">
          <view class="task-head">
            <view class="title-row">
              <text class="title">{{ item.title }}</text>
              <view v-if="item.type === 'consultation' && (item.unreadCount || 0) > 0" class="unread-dot" />
            </view>
            <sqx-tag
              v-if="item.statusName"
              :text="item.statusName"
              :type="statusTagType(item)"
              size="md"
            />
          </view>
          <text v-if="item.subtitle" class="subtitle">{{ item.subtitle }}</text>
          <view class="meta">
            <text v-if="item.userName">对象：{{ item.userName }}</text>
            <text
              v-if="item.contactPhone && canTalk(item)"
              class="meta-phone"
              @click.stop="callContact(item)"
            > · {{ item.contactPhone }}</text>
            <text
              v-else-if="item.contactPhone"
              class="meta-phone meta-phone--muted"
            > · {{ item.contactPhone }}</text>
          </view>
          <text v-if="item.address" class="address">{{ item.address }}</text>
          <text v-if="item.slotStart" class="slot">预约：{{ formatTime(item.slotStart) }}</text>
          <!-- 挂号费/收益：收费关闭期间暂隐藏 -->
          <text v-if="false" class="fee">{{ feeText(item) || '挂号费 --' }}</text>
          <text
            v-if="false"
            class="settle"
          >
            {{ settleText(item) }}
          </text>

          <view class="actions">
            <template v-if="item.type === 'consultation' && item.pending">
              <view class="btn btn--ghost btn--badge" @click="goChat(item)">
                发消息
                <view v-if="(item.unreadCount || 0) > 0" class="badge">
                  {{ (item.unreadCount || 0) > 99 ? '99+' : item.unreadCount }}
                </view>
              </view>
              <view
                v-if="item.contactPhone"
                class="btn btn--ghost"
                @click="callContact(item)"
              >打电话</view>
              <view class="btn btn--primary" @click="completeConsult(item)">完成</view>
            </template>
            <template v-else-if="item.type === 'consultation' && !item.pending && canTalk(item)">
              <view class="btn btn--ghost btn--badge" @click="goChat(item)">
                发消息
                <view v-if="(item.unreadCount || 0) > 0" class="badge">
                  {{ (item.unreadCount || 0) > 99 ? '99+' : item.unreadCount }}
                </view>
              </view>
              <view
                v-if="item.contactPhone"
                class="btn btn--ghost"
                @click="callContact(item)"
              >打电话</view>
            </template>
            <template v-else-if="item.type === 'consultation' && !item.pending">
              <text class="closed-tip">沟通已结束</text>
            </template>
            <template v-else-if="item.type === 'service' && item.pending">
              <view
                v-if="item.status === 3"
                class="btn btn--ghost"
                @click="startService(item)"
              >开始</view>
              <view class="btn btn--ghost" @click="callContact(item)">打电话</view>
              <view class="btn btn--primary" @click="completeService(item)">完成</view>
            </template>
          </view>
        </view>
      </view>
      <view class="bottom-spacer" />
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onShow, onPullDownRefresh } from '@dcloudio/uni-app'
import {
  apiWorkbenchRoles,
  apiWorkbenchTasks,
  apiWorkbenchConsultComplete,
  apiWorkbenchServiceStart,
  apiWorkbenchServiceComplete,
} from '@/api/index.js'
import { checkLogin, showToast } from '@/utils/index.js'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'

const statusTabs = [
  { label: '全部', value: 'all' },
  { label: '待履约', value: 'pending' },
  { label: '已完成', value: 'done' },
]

/** 入口锁定类型：consultation | service */
const lockedType = ref('')
const typeTab = ref('consultation')
const statusTab = ref('all')
const tasks = ref([])
const loading = ref(false)
const acting = ref(false)
const hasRole = ref(false)
const withdrawable = ref(0)

const pageTitle = computed(() => {
  if (lockedType.value === 'consultation' || typeTab.value === 'consultation') return '医生工作台'
  if (lockedType.value === 'service' || typeTab.value === 'service') return '服务工作台'
  return '我的工作台'
})

const displayTasks = computed(() =>
  tasks.value.filter((t) => t.type === typeTab.value)
)

const statusTagType = (item) => {
  const name = item?.statusName || ''
  if (name.includes('取消')) return 'red'
  if (name.includes('完成')) return 'blue'
  if (name.includes('服务中') || name.includes('派单')) return 'orange'
  if (name.includes('待')) return 'green'
  return 'blue'
}

const emptyText = computed(() => {
  if (typeTab.value === 'consultation') return '暂无问诊任务'
  if (typeTab.value === 'service') return '暂无上门任务'
  return '暂无履约任务'
})

const noop = () => {}

const formatTime = (v) => {
  if (!v) return ''
  return String(v).replace('T', ' ').slice(0, 16)
}

const formatMoney = (v) => {
  const n = Number(v)
  if (!Number.isFinite(n)) return '0.00'
  return n.toFixed(2)
}

const feeText = (item) => {
  if (!item || item.type !== 'consultation') return ''
  if (item.payAmount == null) {
    return item.payStatus === 0 ? '挂号费 免费' : ''
  }
  const amount = Number(item.payAmount)
  if (!Number.isFinite(amount) || amount <= 0) {
    return '挂号费 免费'
  }
  if (item.payStatus === 2) return `挂号费 ¥${amount.toFixed(2)}（已支付）`
  if (item.payStatus === 1) return `挂号费 ¥${amount.toFixed(2)}（待支付）`
  return `挂号费 ¥${amount.toFixed(2)}`
}

const settleText = (item) => {
  if (!item) return '收益 --'
  if (item.doctorAmount == null) {
    return item.settleStatusName ? `收益 -- · ${item.settleStatusName}` : '收益 未入账'
  }
  const amount = Number(item.doctorAmount)
  const money = Number.isFinite(amount) ? amount.toFixed(2) : '0.00'
  return item.settleStatusName
    ? `收益 ¥${money} · ${item.settleStatusName}`
    : `收益 ¥${money}`
}

const applyRoles = (roles) => {
  const isDoctor = !!roles?.isDoctor
  const isStaff = !!roles?.isServiceStaff
  hasRole.value = isDoctor || isStaff
  withdrawable.value = Number(roles?.withdrawable || 0)

  if (lockedType.value === 'consultation') {
    typeTab.value = isDoctor ? 'consultation' : ''
    return
  }
  if (lockedType.value === 'service') {
    typeTab.value = isStaff ? 'service' : ''
    return
  }
  // 无入口参数：按角色默认
  if (isDoctor) typeTab.value = 'consultation'
  else if (isStaff) typeTab.value = 'service'
  else typeTab.value = ''
}

const switchStatus = (v) => {
  statusTab.value = v
  loadTasks()
}

const loadRoles = async () => {
  try {
    const res = await apiWorkbenchRoles()
    if (res.code === 0) {
      applyRoles(res.data)
    } else {
      applyRoles(null)
    }
  } catch (e) {
    applyRoles(null)
  }
}

const loadTasks = async () => {
  if (!checkLogin()) return
  if (!hasRole.value || !typeTab.value) {
    tasks.value = []
    return
  }
  loading.value = true
  try {
    const res = await apiWorkbenchTasks(statusTab.value)
    if (res.code === 0) {
      tasks.value = Array.isArray(res.data) ? res.data : []
    } else {
      tasks.value = []
      showToast(res.msg || '加载失败')
    }
  } catch (e) {
    tasks.value = []
    showToast('加载失败')
  } finally {
    loading.value = false
  }
}

const refresh = async () => {
  await loadRoles()
  await loadTasks()
}

const goChat = (item) => {
  if (!canTalk(item)) {
    showToast('沟通已结束，无法继续聊天')
    return
  }
  uni.navigateTo({
    url: `/pages/workbench/consult-chat?consultId=${item.id}&name=${encodeURIComponent(item.userName || '患者')}`,
  })
}

const goWithdraw = () => {
  uni.navigateTo({ url: '/pages/distribution/withdraw' })
}

const canTalk = (item) => {
  if (!item || item.type !== 'consultation') return true
  if (item.pending) return true
  return item.canCommunicate !== false
}

const callContact = (item) => {
  if (item?.type === 'consultation' && !canTalk(item)) {
    showToast('沟通已结束，无法拨打电话')
    return
  }
  if (!item.contactPhone) {
    showToast('暂无联系电话')
    return
  }
  uni.makePhoneCall({ phoneNumber: String(item.contactPhone) })
}

const completeConsult = async (item) => {
  if (acting.value) return
  acting.value = true
  try {
    const res = await apiWorkbenchConsultComplete({ consultId: item.id })
    if (res.code === 0) {
      showToast('已完成')
      await refresh()
    } else {
      showToast(res.msg || '操作失败')
    }
  } catch (e) {
    showToast('操作失败')
  } finally {
    acting.value = false
  }
}

const startService = async (item) => {
  if (acting.value) return
  acting.value = true
  try {
    const res = await apiWorkbenchServiceStart({ bookingId: item.id })
    if (res.code === 0) {
      showToast('已开始服务')
      await loadTasks()
    } else {
      showToast(res.msg || '操作失败')
    }
  } catch (e) {
    showToast('操作失败')
  } finally {
    acting.value = false
  }
}

const completeService = async (item) => {
  if (acting.value) return
  acting.value = true
  try {
    const res = await apiWorkbenchServiceComplete({ bookingId: item.id })
    if (res.code === 0) {
      showToast('服务已完成')
      await loadTasks()
    } else {
      showToast(res.msg || '操作失败')
    }
  } catch (e) {
    showToast('操作失败')
  } finally {
    acting.value = false
  }
}

onLoad((opts) => {
  const type = opts?.type
  if (type === 'consultation' || type === 'service') {
    lockedType.value = type
    typeTab.value = type
  }
})

onShow(() => {
  refresh()
})

onPullDownRefresh(async () => {
  await refresh()
  uni.stopPullDownRefresh()
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.workbench-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  display: flex;
  flex-direction: column;
}

.status-tabs {
  display: flex;
  padding: 16rpx 24rpx;
  gap: 16rpx;
  background: $sqx-bg-card;
}

.income-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 16rpx 24rpx 0;
  padding: 22rpx 28rpx;
  background: $sqx-bg-card;
  border-radius: 16rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
}

.income-bar__main {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.income-bar__label {
  font-size: 24rpx;
  color: $sqx-text-secondary;
}

.income-bar__value {
  font-size: 36rpx;
  font-weight: 700;
  color: $sqx-brand;
}

.income-bar__action {
  font-size: 26rpx;
  color: $sqx-brand;
}

.status-tab {
  flex: 1;
  text-align: center;
  padding: 14rpx 0;
  font-size: 26rpx;
  color: $sqx-text-secondary;
  border-radius: 12rpx;
  background: $sqx-bg-page;
}

.status-tab--active {
  color: #fff;
  background: $sqx-brand;
  font-weight: 600;
}

.task-scroll {
  flex: 1;
  height: 0;
  padding: 24rpx;
  box-sizing: border-box;
}

.state-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 0;
  gap: 16rpx;
}

.state-text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.task-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.task-card {
  background: $sqx-bg-card;
  border-radius: 16rpx;
  padding: 28rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
}

.task-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  margin-bottom: 8rpx;
}

.title-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  min-width: 0;
  flex: 1;
}

.unread-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  background: #ff4444;
  flex-shrink: 0;
}

.title {
  font-size: 32rpx;
  font-weight: 600;
  color: $sqx-text-primary;
}

.subtitle,
.address,
.slot,
.fee,
.settle {
  display: block;
  font-size: 24rpx;
  color: $sqx-text-secondary;
  line-height: 1.5;
  margin-top: 4rpx;
}

.fee,
.settle {
  color: $sqx-brand;
}

.meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  font-size: 24rpx;
  color: $sqx-text-secondary;
  line-height: 1.5;
  margin-top: 4rpx;
}

.meta-phone {
  color: $sqx-brand;
}

.meta-phone--muted {
  color: $sqx-text-secondary;
}

.closed-tip {
  font-size: 24rpx;
  color: $sqx-text-secondary;
}

.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
  margin-top: 24rpx;
  justify-content: flex-end;
}

.btn {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  height: $sqx-btn-h-md;
  min-width: $sqx-btn-min-md;
  padding: 0 $sqx-btn-px-md;
  border-radius: $sqx-radius-round;
  font-size: $sqx-btn-fs-md;
  font-weight: 600;
  line-height: 1;
  white-space: nowrap;
}

.badge {
  position: absolute;
  top: -10rpx;
  right: -8rpx;
  min-width: 32rpx;
  height: 32rpx;
  padding: 0 8rpx;
  border-radius: 999rpx;
  background: #ff4444;
  color: #fff;
  font-size: 20rpx;
  line-height: 32rpx;
  text-align: center;
  box-sizing: border-box;
}

.btn--ghost {
  color: $sqx-brand;
  background: rgba($sqx-brand, 0.1);
}

.btn--primary {
  color: #fff;
  background: $sqx-brand;
}

.bottom-spacer {
  height: 48rpx;
}
</style>

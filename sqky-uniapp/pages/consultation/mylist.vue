<template>
  <view class="page">
    <sqx-nav-bar title="我的预约" />

    <view v-if="loading && !list.length" class="empty">加载中...</view>
    <view v-else-if="!list.length" class="empty">暂无预约记录</view>
    <view v-for="item in list" :key="item.id" class="card">
      <view class="row" @click="goResult(item.id)">
        <view class="title-wrap">
          <text class="title">{{ item.doctorName || '社区医生' }}</text>
          <view v-if="(item.unreadCount || 0) > 0" class="unread-dot" />
        </view>
        <sqx-tag
          :text="item.statusText || '已预约'"
          :type="statusType(item)"
          size="md"
        />
      </view>
      <text v-if="item.doctorTitle" class="meta">{{ item.doctorTitle }}</text>
      <text class="meta">
        {{ item.slotDate || '' }} {{ item.slotLabel || '' }}
      </text>
      <text v-if="item.symptomSummary" class="symptom">{{ item.symptomSummary }}</text>
      <text class="time">预约时间 {{ item.bookTime || '--' }}</text>
      <!-- 挂号费：收费关闭期间暂隐藏 -->
      <view class="actions">
        <view
          v-if="false && item.status === 5 && item.orderNo"
          class="btn"
          @click.stop="goPay(item)"
        >去支付</view>
        <template v-if="canTalk(item)">
          <view class="btn btn--badge" @click.stop="goChat(item)">
            发消息
            <view v-if="(item.unreadCount || 0) > 0" class="badge">
              {{ (item.unreadCount || 0) > 99 ? '99+' : item.unreadCount }}
            </view>
          </view>
          <view
            v-if="item.doctorPhone"
            class="btn"
            @click.stop="callDoctor(item)"
          >打电话</view>
        </template>
        <text v-else-if="item.status === 4" class="closed-tip">沟通已结束</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiMyAppointments } from '@/api/index.js'
import { showToast } from '@/utils/index.js'
import { isServiceStaff } from '@/utils/user.js'
import { useStore } from '@/store/index.js'
import { extractPageList } from '@/utils/mallOrder.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import {
  requestWxPay,
  requestAliPay,
  requestWalletPay,
  isMpWeixin,
  isH5,
} from '@/utils/pay.js'

const store = useStore()
const list = ref([])
const loading = ref(false)
const page = ref(1)
const hasMore = ref(true)
const isFirstShow = ref(true)

const statusType = (item) => {
  const s = item?.status
  if (s === 5) return 'orange'
  if (s === 4) return 'blue'
  if (s === 6) return 'gray'
  if (s === 3) return 'green'
  return 'blue'
}

const load = async (reset = false) => {
  if (loading.value) return
  if (reset) {
    page.value = 1
    hasMore.value = true
    list.value = []
  }
  if (!hasMore.value) return
  loading.value = true
  try {
    await withListLoading(async () => {
      const res = await apiMyAppointments(page.value)
      if (res.code === 0) {
        const rows = extractPageList(res.data)
        list.value = reset ? rows : list.value.concat(rows)
        if (rows.length < PAGE_LIMIT) hasMore.value = false
        else page.value += 1
      } else {
        showToast(res.msg || '加载失败')
      }
    })
  } catch (e) {
    showToast('加载失败')
  } finally {
    loading.value = false
  }
}

const goResult = (id) => {
  if (!id) return
  uni.navigateTo({ url: `/pages/consultation/result?id=${id}` })
}

const goChat = (item) => {
  if (!item?.id) return
  if (item.status === 5) {
    showToast('请先完成支付')
    return
  }
  if (!canTalk(item)) {
    showToast('沟通已结束，无法继续聊天')
    return
  }
  uni.navigateTo({
    url: `/pages/workbench/consult-chat?consultId=${item.id}&name=${encodeURIComponent(item.doctorName || '医生')}`,
  })
}

const canTalk = (item) => {
  if (!item) return false
  if (item.status === 5 || item.status === 6) return false
  if (item.status === 3) return true
  if (item.status === 4) return item.canCommunicate !== false
  return item.canCommunicate === true
}

const feeText = (item) => {
  if (!item) return ''
  if (item.payAmount == null) {
    return item.payStatus === 0 ? '挂号费 免费' : ''
  }
  const amount = Number(item.payAmount)
  if (!Number.isFinite(amount) || amount <= 0) {
    return '挂号费 免费'
  }
  if (item.payStatus === 2 || item.status === 3 || item.status === 4) {
    return `挂号费 ¥${amount.toFixed(2)}（已支付）`
  }
  if (item.payStatus === 1 || item.status === 5) {
    return `挂号费 ¥${amount.toFixed(2)}（待支付）`
  }
  if (item.payStatus === 3 || item.status === 6) {
    return `挂号费 ¥${amount.toFixed(2)}（已取消）`
  }
  return `挂号费 ¥${amount.toFixed(2)}`
}

const goPay = (item) => {
  if (!item?.orderNo) return
  const successUrl = '/pages/consultation/mylist'
  const actions = []
  if (isMpWeixin()) actions.push('微信支付')
  if (isH5()) actions.push('支付宝')
  actions.push('零钱支付')
  uni.showActionSheet({
    itemList: actions,
    success: async (res) => {
      const name = actions[res.tapIndex]
      if (name === '微信支付') {
        await requestWxPay(item.orderNo, { successUrl, cancelUrl: successUrl })
      } else if (name === '支付宝') {
        await requestAliPay(item.orderNo, { successUrl })
      } else {
        await requestWalletPay(item.orderNo, { successUrl })
      }
      await load(true)
    },
  })
}

const callDoctor = (item) => {
  if (!canTalk(item)) {
    showToast('沟通已结束，无法拨打电话')
    return
  }
  if (!item?.doctorPhone) {
    showToast('暂无医生电话')
    return
  }
  uni.makePhoneCall({ phoneNumber: String(item.doctorPhone) })
}

onShow(() => {
  if (isServiceStaff(store.userInfo)) {
    uni.redirectTo({ url: '/pages/consultation/index' })
    return
  }
  if (isFirstShow.value) {
    isFirstShow.value = false
    load(true)
    return
  }
  load(true)
})

onPullDownRefresh(() => load(true))
onReachBottom(() => load(false))
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.page { min-height: 100vh; background: #f5f7f9; padding: 24rpx; }
.empty { text-align: center; color: #999; padding: 100rpx 0; }
.card { background: #fff; border-radius: 16rpx; padding: 28rpx; margin-bottom: 20rpx; }
.row { display: flex; justify-content: space-between; align-items: center; }
.title-wrap { display: flex; align-items: center; gap: 12rpx; flex: 1; min-width: 0; }
.title { font-size: 30rpx; font-weight: 600; color: #222; }
.unread-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  background: #ff4444;
  flex-shrink: 0;
}
.meta { display: block; margin-top: 10rpx; color: #666; font-size: 26rpx; }
.symptom { display: block; margin-top: 10rpx; color: #888; font-size: 28rpx; }
.time { display: block; margin-top: 12rpx; color: #999; font-size: 26rpx; }
.fee { display: block; margin-top: 8rpx; color: #1db954; font-size: 26rpx; font-weight: 600; }
.actions { display: flex; justify-content: flex-end; align-items: center; gap: 16rpx; margin-top: 20rpx; }
.closed-tip { font-size: 24rpx; color: #999; }
.btn {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  height: $sqx-btn-h-md;
  min-width: $sqx-btn-min-md;
  padding: 0 $sqx-btn-px-md;
  font-size: $sqx-btn-fs-md;
  font-weight: 600;
  line-height: 1;
  color: #1db954;
  background: rgba(29, 185, 84, 0.1);
  border: 1rpx solid rgba(29, 185, 84, 0.22);
  border-radius: 999rpx;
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
</style>

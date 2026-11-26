<template>
  <view class="sessions-page">
    <sqx-nav-bar :title="navTitle" />

    <view v-if="loading && !list.length" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载中...</text>
    </view>

    <view v-else-if="!list.length" class="block-empty">
      <sqx-empty use-uicon icon="chat" text="暂无咨询会话" />
    </view>

    <view v-else class="block-session-list">
      <view
        v-for="item in list"
        :key="sessionKey(item)"
        class="session-item"
        @click="openSession(item)"
      >
        <view class="session-avatar">
          <view class="session-avatar__inner">
            <image
              v-if="item.peerAvatar"
              class="session-avatar__img"
              :src="item.peerAvatar"
              mode="aspectFill"
            />
            <text v-else class="session-avatar__text">{{ avatarLabel(item.peerName) }}</text>
          </view>
          <view v-if="item.unreadCount > 0" class="session-badge">
            <text class="session-badge__text">{{ badgeText(item.unreadCount) }}</text>
          </view>
        </view>
        <view class="session-main">
          <view class="session-top">
            <text class="session-name">{{ item.peerName || '邻居' }}</text>
            <text class="session-time">{{ relativeTime(item.lastTime) || '' }}</text>
          </view>
          <text class="session-post">关于「{{ item.postTitle || '邻里信息' }}」</text>
          <text class="session-preview">{{ previewText(item) }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onUnmounted } from 'vue'
import { onLoad, onShow, onHide, onPullDownRefresh } from '@dcloudio/uni-app'
import { apiNeighborChatSessions } from '@/api/index.js'
import { checkLogin, relativeTime, showToast } from '@/utils/index.js'
import { resolvePostCode } from '@/utils/communityLife.js'
import { subscribeNeighborChat } from '@/utils/consultChatSocket.js'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'

const filterPostCode = ref('')
const list = ref([])
const loading = ref(false)

const navTitle = computed(() => (filterPostCode.value ? '本条咨询' : '邻里咨询'))

const sessionKey = (item) => `${item.postCode}_${item.peerUserId}`

const avatarLabel = (name) => {
  const n = (name || '邻').trim()
  return n.slice(0, 1)
}

const badgeText = (n) => (n > 99 ? '99+' : String(n))

const previewText = (item) => {
  const raw = item?.lastContent || ''
  if (!raw) return '暂无消息'
  if (raw === '[图片]' || raw === '[语音]' || raw === '[视频]') return raw
  if (raw.startsWith('http') && /\.(png|jpe?g|gif|webp)(\?|$)/i.test(raw)) return '[图片]'
  if (typeof raw === 'string' && raw.trim().startsWith('{')) {
    try {
      const obj = JSON.parse(raw)
      if (obj?.url) return obj.duration != null ? '[语音/视频]' : '[媒体]'
    } catch (e) {}
  }
  return raw
}

/** @type {(() => void) | null} */
let unsubscribeSocket = null

const loadSessions = async (silent = false) => {
  if (!checkLogin()) {
    list.value = []
    return
  }
  if (!silent) loading.value = true
  try {
    const res = await apiNeighborChatSessions(filterPostCode.value || undefined)
    if (res.code === 0) {
      list.value = res.data || []
    } else if (!silent) {
      list.value = []
      showToast(res.msg || '加载失败')
    }
  } catch (e) {
    if (!silent) {
      list.value = []
      showToast('加载失败，请重试')
    }
  } finally {
    if (!silent) loading.value = false
  }
}

const openSession = (item) => {
  const postCode = encodeURIComponent(item.postCode || '')
  const name = encodeURIComponent(item.peerName || '邻居')
  const title = encodeURIComponent(item.postTitle || '')
  const peerUserId = item.peerUserId
  uni.navigateTo({
    url: `/pages/neighbor/chat?neighborId=${postCode}&name=${name}&title=${title}&peerUserId=${peerUserId}`,
  })
}

const onRealtime = (data) => {
  if (data?.biz !== 'neighbor_chat') return
  if (filterPostCode.value && data.postCode && data.postCode !== filterPostCode.value) return
  loadSessions(true)
}

const bindRealtime = () => {
  if (unsubscribeSocket) return
  unsubscribeSocket = subscribeNeighborChat(onRealtime)
}

const unbindRealtime = () => {
  if (unsubscribeSocket) {
    unsubscribeSocket()
    unsubscribeSocket = null
  }
}

onLoad((opts) => {
  filterPostCode.value = resolvePostCode(decodeURIComponent(opts?.postCode || ''))
})

onShow(() => {
  loadSessions()
  bindRealtime()
})

onHide(() => {
  unbindRealtime()
})

onUnmounted(() => {
  unbindRealtime()
})

onPullDownRefresh(async () => {
  await loadSessions()
  uni.stopPullDownRefresh()
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.sessions-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;
}

.page-loading {
  padding: 120rpx 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
}

.page-loading__text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.block-empty {
  padding: 80rpx 32rpx;
}

.block-session-list {
  margin: 16rpx 24rpx 48rpx;
  background: $sqx-bg-card;
  border-radius: $sqx-radius-lg;
  box-shadow: $sqx-shadow-card;
  overflow: hidden;
}

.session-item {
  display: flex;
  align-items: flex-start;
  gap: 20rpx;
  padding: 28rpx 24rpx;
  border-bottom: 1rpx solid $sqx-border;

  &:active {
    background: rgba(0, 0, 0, 0.02);
  }

  &:last-child {
    border-bottom: none;
  }
}

.session-avatar {
  position: relative;
  width: 88rpx;
  height: 88rpx;
  flex-shrink: 0;
}

.session-avatar__inner {
  width: 88rpx;
  height: 88rpx;
  border-radius: 44rpx;
  background: $sqx-brand-light;
  border: 1rpx solid rgba(29, 185, 84, 0.28);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  box-sizing: border-box;
}

.session-avatar__img {
  width: 100%;
  height: 100%;
}

.session-avatar__text {
  font-size: 32rpx;
  font-weight: 700;
  color: $sqx-brand;
}

.session-badge {
  position: absolute;
  top: -6rpx;
  right: -10rpx;
  min-width: 32rpx;
  height: 32rpx;
  padding: 0 8rpx;
  border-radius: 16rpx;
  background: #ff4d4f;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
}

.session-badge__text {
  font-size: 20rpx;
  line-height: 1;
  color: #fff;
  font-weight: 600;
}

.session-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  padding-top: 2rpx;
}

.session-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
}

.session-name {
  flex: 1;
  min-width: 0;
  font-size: 30rpx;
  font-weight: 600;
  color: $sqx-text-primary;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.session-time {
  flex-shrink: 0;
  font-size: 22rpx;
  color: $sqx-text-placeholder;
}

.session-post {
  font-size: 24rpx;
  color: $sqx-text-secondary;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.session-preview {
  font-size: 26rpx;
  color: $sqx-text-placeholder;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>

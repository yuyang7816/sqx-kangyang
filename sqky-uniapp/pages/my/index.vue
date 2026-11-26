<template>
  <view class="my-page">
    <scroll-view scroll-y class="page-scroll" @scrolltolower="onScrollBottom">
      <view class="header-bg">
        <!-- 顶栏单独通栏，避免被 header 左右 40rpx 内边距挡住 -->
        <sqx-safe-top :fixed="false" bg="transparent" :placeholder="false" :capsule-padding="true" :padding-left="12">
          <view class="nav-bar">
            <view class="setting-btn" @click="goSettings">
              <image class="setting-icon" src="/static/icons/setting-gear.png" mode="aspectFit" />
            </view>
          </view>
        </sqx-safe-top>

        <view class="header-body">
        <view class="user-info" @click="goProfile">
          <view class="avatar-wrap">
            <image
              class="avatar"
              :src="userInfo.avatar || defaultAvatar"
              mode="aspectFill"
            />
            <image
              v-if="showMemberBadge"
              class="vip-crown"
              src="/static/icons/vip-crown.png"
              mode="aspectFit"
            />
          </view>
          <view class="user-meta">
            <text class="nickname">{{ userInfo.nickname || '点击登录' }}</text>
            <text class="user-id">ID: {{ userInfo.userId || '------' }}</text>
          </view>
        </view>

        <view class="member-card">
          <view class="member-card-top">
            <text class="member-level-name">{{ memberInfo.levelName || '--' }}</text>
            <image class="member-diamond" src="/static/icons/vip-diamond.png" mode="aspectFit" />
          </view>
          <text class="growth-line">成长值: {{ growthDisplay }}</text>
          <u-line-progress
            :percentage="growthPercent"
            activeColor="#FFD700"
            inactiveColor="rgba(255,255,255,0.2)"
            :showText="false"
            height="8"
            borderRadius="4"
          />
          <text class="upgrade-hint">{{ upgradeHintText }}</text>
        </view>
        </view>
      </view>

      <view class="scroll-body">
        <view class="asset-row">
          <view class="asset-card" @click="goWallet">
            <text class="asset-card__value">{{ walletDisplay }}</text>
            <text class="asset-card__label">钱包余额</text>
          </view>
          <view class="asset-card" @click="goPoints">
            <text class="asset-card__value">{{ pointsDisplay }}</text>
            <text class="asset-card__label">我的积分</text>
          </view>
        </view>

        <view class="menu-list">
          <view
            v-for="(item, idx) in menuItems"
            :key="item.title"
          >
            <view class="menu-item" @click="goPage(item.url)">
              <sqx-uicon :name="item.icon" color="#666" size="22" />
              <text class="menu-title">{{ item.title }}</text>
              <view v-if="(item.badge || 0) > 0" class="menu-badge">
                {{ item.badge > 99 ? '99+' : item.badge }}
              </view>
              <u-icon name="arrow-right" color="#ccc" size="16" />
            </view>
            <view v-if="idx < menuItems.length - 1" class="menu-divider" />
          </view>
        </view>

        <view class="scroll-bottom" />
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { apiGetUserInfo, apiMemberInfo, apiWorkbenchRoles, apiWalletBalance } from '@/api/index.js'
import { normalizeUserInfo, isServiceStaff } from '@/utils/user.js'
import { showApiError } from '@/common/mock.js'
import { useDefaultAvatar } from '@/composables/useDefaultAvatar.js'
import { syncTabBarUnreadBadge, useShellGateOnShow } from '@/composables/useShellGate.js'
import { setUserInfo, useStore } from '@/store/index.js'
import SqxUicon from '@/components/sqx-uicon/sqx-uicon.vue'

const store = useStore()
const defaultAvatar = useDefaultAvatar()
const userInfo = ref({})
const memberInfo = ref({})
const walletBalance = ref(0)

const BASE_MENU = [
  { title: '我的订单', url: '/pages/order/index', icon: 'file-text' },
  { title: '我的收藏', url: '/pages/favorites/index', icon: 'heart' },
  { title: '收货地址', url: '/pages/address/index', icon: 'map' },
  { title: '我的预约', url: '/pages/consultation/mylist', icon: 'calendar' },
  { title: '我的志愿', url: '/pages/volunteer/mylist', icon: 'account' },
  { title: '我的报修', url: '/pages/repair/list', icon: 'setting' },
  { title: '我的投递', url: '/pages/job/mylist', icon: 'bag' },
  { title: '我的活动', url: '/pages/activity/mylist', icon: 'star' },
  { title: '分享好友', url: '/pages/distribution/qrcode', icon: 'share' },
  { title: '我的团队', url: '/pages/distribution/team', icon: 'man-add' },
  { title: '我的收益', url: '/pages/distribution/earnings', icon: 'rmb-circle' },
  { title: '帮助中心', url: '/pages/help/index', icon: 'question-circle' },
]

/** 员工不可使用的居民侧「我的」入口 */
const STAFF_HIDDEN_MENU_TITLES = new Set([
  '我的预约',
  '我的志愿',
  '我的报修',
  '我的投递',
  '我的活动',
])

function residentMenu(isStaff) {
  return BASE_MENU.filter((item) => !(isStaff && STAFF_HIDDEN_MENU_TITLES.has(item.title)))
}

const menuItems = ref(residentMenu(isServiceStaff(store.userInfo)))

function applyWorkbenchMenu(roles) {
  const isStaff = !!roles?.isServiceStaff || isServiceStaff(store.userInfo)
  // 仅真实医生（角色 + 已绑定医生档案）展示工作台
  const isDoctor = (roles?.isDoctor === true || roles?.isDoctor === 1) && !!roles?.doctorId
  const items = residentMenu(isStaff)
  const patientUnread = Number(roles?.patientConsultChatUnread || 0)
  const doctorUnread = Number(roles?.doctorConsultChatUnread || 0)

  // 先插医生、再插员工 → 员工中心在前，医生工作台在后
  if (isDoctor) {
    items.unshift({
      title: '医生工作台',
      url: '/pages/workbench/index?type=consultation',
      icon: 'chat',
      badge: doctorUnread > 0 ? doctorUnread : 0,
    })
  }
  if (isStaff) {
    items.unshift({
      title: '员工中心',
      url: '/pages/staff/index',
      icon: 'grid',
      badge: 0,
    })
  }

  if (!isStaff) {
    const apptIdx = items.findIndex((i) => i.title === '我的预约')
    if (apptIdx >= 0 && patientUnread > 0) {
      items[apptIdx] = { ...items[apptIdx], badge: patientUnread }
    }
  }

  menuItems.value = items
}

const formatGrowthNum = (v) => (v == null ? '--' : v)

const growthDisplay = computed(() => {
  const g = memberInfo.value.growth
  const n = memberInfo.value.nextGrowth
  return `${formatGrowthNum(g)} / ${formatGrowthNum(n)}`
})

const growthPercent = computed(() => {
  const g = memberInfo.value.growth ?? 0
  const total = memberInfo.value.nextGrowth
  if (total == null || total <= 0) {
    return memberInfo.value.growth != null ? 100 : 0
  }
  return Math.min(Math.round((g / total) * 100), 100)
})

const remainGrowth = computed(() => {
  const g = memberInfo.value.growth ?? 0
  const total = memberInfo.value.nextGrowth
  if (total == null) return '--'
  return Math.max(total - g, 0)
})

const upgradeHintText = computed(() => {
  const nextName = memberInfo.value.nextLevelName
  if (memberInfo.value.nextGrowth == null) {
    return nextName ? '已达最高等级' : '成长值 --'
  }
  return `再获得 ${remainGrowth.value} 成长值即可升级为 ${nextName || '--'}`
})

const pointsDisplay = computed(() => {
  const n = Number(memberInfo.value.points ?? 0)
  if (Number.isNaN(n)) return '0'
  return n.toLocaleString('en-US')
})

const walletDisplay = computed(() => {
  const n = Number(walletBalance.value) || 0
  return n.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
})

/** ???????????????????????? isVip ?? */
const showMemberBadge = computed(() => {
  return !!(memberInfo.value.levelName || userInfo.value.isVip)
})

const loadPageData = async () => {
  try {
    const [userRes, memberRes, rolesRes, walletRes] = await Promise.all([
      apiGetUserInfo(),
      apiMemberInfo(),
      apiWorkbenchRoles().catch(() => null),
      apiWalletBalance().catch(() => null),
    ])

    if (walletRes?.code === 0) {
      walletBalance.value = Number(walletRes.data?.amount) || 0
    } else {
      walletBalance.value = 0
    }

    if (userRes?.code === 0 && userRes.data) {
      const info = normalizeUserInfo(userRes.data)
      setUserInfo(info)
      userInfo.value = {
        nickname: info.nickname,
        avatar: info.avatar,
        userId: info.userId,
        isVip: info.isVip,
      }
    } else if (userRes?.code !== 0) {
      showApiError(userRes?.msg || '用户信息加载失败')
    }

    if (memberRes?.code === 0 && memberRes.data) {
      memberInfo.value = memberRes.data.memberInfo || {}
      const miUser = memberRes.data.userInfo
      if (miUser) {
        userInfo.value = {
          ...userInfo.value,
          nickname: userInfo.value.nickname || miUser.nickname,
          avatar: userInfo.value.avatar || miUser.avatar,
        }
      }
      if (memberInfo.value.isVip != null) {
        userInfo.value = { ...userInfo.value, isVip: memberInfo.value.isVip }
      }
    } else if (memberRes?.code !== 0) {
      showApiError(memberRes?.msg || '会员信息加载失败')
    }

    if (rolesRes?.code === 0 && rolesRes.data) {
      applyWorkbenchMenu(rolesRes.data)
    } else {
      applyWorkbenchMenu(null)
    }
  } catch (e) {
    showApiError('网络连接失败，请检查网络')
  }
}

onShow(() => {
  syncTabBarUnreadBadge()
  if (!useShellGateOnShow({ requireLogin: true, redirect: '/pages/my/index' })) return
  loadPageData()
})

function goProfile() {
  uni.navigateTo({ url: '/pages/my/profile' })
}
function goSettings() {
  uni.navigateTo({ url: '/pages/settings/index' })
}
function goPoints() {
  uni.navigateTo({ url: '/pages/points/index' })
}
function goWallet() {
  uni.navigateTo({ url: '/pages/wallet/index' })
}
function goPage(url) {
  if (url) uni.navigateTo({ url })
}
function onScrollBottom() {}
</script>

<style lang="scss" scoped>
.my-page {
  height: 100vh;
  min-height: 100vh;
  background: #f5f7f9;
  width: 100%;
  box-sizing: border-box;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.page-scroll {
  flex: 1;
  height: 0;
  width: 100%;
  box-sizing: border-box;
}

.header-bg {
  background: linear-gradient(180deg, #1db954 0%, #17a648 100%);
  padding: 0 0 48rpx;
  box-sizing: border-box;
}

.header-body {
  padding: 0 40rpx;
  box-sizing: border-box;
}

.nav-bar {
  flex: 1;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: flex-end;
}

.setting-btn {
  width: 80rpx;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  /* 齿轮无角标：抵消 contentRight 里的 BADGE_OVERHANG(10px)，再贴右一些 */
  margin-right: -10px;

  .setting-icon {
    width: 60rpx;
    height: 60rpx;
  }
}

.scroll-body {
  margin-top: -24rpx;
  padding: 0 40rpx;
  box-sizing: border-box;
  width: 100%;
}

.user-info {
  display: flex;
  align-items: center;
  padding: 8rpx 8rpx 28rpx;

  .avatar-wrap {
    position: relative;
    width: 120rpx;
    height: 120rpx;
    margin-right: 24rpx;
    flex-shrink: 0;

    .avatar {
      width: 120rpx;
      height: 120rpx;
      border-radius: 50%;
      border: 4rpx solid rgba(255, 255, 255, 0.85);
      background: #e8e8e8;
    }

    .vip-crown {
      position: absolute;
      bottom: -4rpx;
      right: -4rpx;
      width: 48rpx;
      height: 48rpx;
      z-index: 2;
    }
  }

  .user-meta {
    flex: 1;
    min-width: 0;

    .nickname {
      display: block;
      font-size: 40rpx;
      font-weight: 700;
      color: #fff;
      margin-bottom: 8rpx;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .user-id {
      font-size: 26rpx;
      color: rgba(255, 255, 255, 0.85);
    }
  }
}

.member-card {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  border-radius: 20rpx;
  padding: 28rpx 32rpx 32rpx;
  box-sizing: border-box;

  .member-card-top {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 16rpx;
  }

  .member-level-name {
    font-size: 34rpx;
    font-weight: 700;
    color: #ffd700;
  }

  .member-diamond {
    width: 56rpx;
    height: 56rpx;
    flex-shrink: 0;
  }

  .growth-line {
    display: block;
    font-size: 28rpx;
    color: rgba(255, 255, 255, 0.75);
    margin-bottom: 12rpx;
  }

  .upgrade-hint {
    display: block;
    font-size: 26rpx;
    color: rgba(255, 255, 255, 0.45);
    margin-top: 12rpx;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.asset-row {
  display: flex;
  gap: 20rpx;
  margin-bottom: 32rpx;
  position: relative;
  z-index: 2;
}

.asset-card {
  flex: 1;
  background: #fff;
  border-radius: 20rpx;
  padding: 32rpx 24rpx 28rpx;
  box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.06);
  box-sizing: border-box;
  min-width: 0;

  &:active {
    opacity: 0.92;
  }
}

.asset-card__value {
  display: block;
  font-size: 40rpx;
  font-weight: 700;
  color: #1db954;
  line-height: 1.2;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.asset-card__label {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #999;
}

.menu-list {
  background: #fff;
  border-radius: 20rpx;
  overflow: hidden;
  margin-bottom: 24rpx;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 32rpx 28rpx;
  gap: 20rpx;

  .menu-title {
    flex: 1;
    font-size: 30rpx;
    color: #333;
  }
}

.menu-badge {
  min-width: 36rpx;
  height: 36rpx;
  padding: 0 10rpx;
  margin-right: 12rpx;
  border-radius: 999rpx;
  background: #ff4444;
  color: #fff;
  font-size: 22rpx;
  line-height: 36rpx;
  text-align: center;
  box-sizing: border-box;
}

.menu-divider {
  height: 1rpx;
  background: #f0f0f0;
  margin: 0 28rpx;
}

.scroll-bottom {
  height: 120rpx;
}
</style>

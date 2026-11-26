<template>
  <view class="member-page">
    <u-navbar
      title="会员中心"
      leftIconColor="#fff"
      :autoBack="true"
      :placeholder="true"
      :safeAreaInsetTop="true"
      :customStyle="{ background: 'linear-gradient(135deg, #1DB954, #17a648)' }"
      titleStyle="color:#fff;font-weight:700;"
    ></u-navbar>

    <scroll-view scroll-y class="scroll-wrap">
      <!-- 当前等级展示 -->
      <view class="current-level-card">
        <view class="level-header">
          <view class="level-badge">
            <u-icon name="gift-fill" color="#FFD700" size="36"></u-icon>
          </view>
          <view class="level-info">
            <text class="level-name">{{ memberInfo.levelName || '--' }}</text>
            <text class="level-desc">{{ memberInfo.isVip ? (memberInfo.vipExpireText || 'VIP会员') : '当前等级' }}</text>
          </view>
          <view class="growth-badge">
            <text class="growth-val">{{ memberInfo.growth ?? 0 }}</text>
            <text class="growth-unit">成长值</text>
          </view>
        </view>
      </view>

      <!-- 等级进度可视化 -->
      <view class="level-progress-card">
        <view class="card-title">
          <text>等级体系</text>
        </view>
        <view class="levels-track" v-if="levelList.length">
          <view
            v-for="(level, idx) in levelList"
            :key="level.name || idx"
            class="level-node"
            :class="{ active: currentLevelIdx >= idx, current: currentLevelIdx === idx }"
          >
            <view class="node-circle">
              <sqx-uicon
                :name="level.icon || 'star'"
                :color="currentLevelIdx >= idx ? '#fff' : '#ccc'"
                size="22"
              ></sqx-uicon>
            </view>
            <text class="node-name">{{ level.name }}</text>
            <text class="node-range">{{ level.range }}</text>
            <view v-if="idx < levelList.length - 1" class="node-line" :class="{ active: currentLevelIdx > idx }"></view>
          </view>
        </view>
        <view v-else-if="!loading" class="empty-block">
          <sqx-empty compact text="暂无等级配置" />
        </view>

        <view class="progress-section" v-if="memberInfo.nextGrowth">
          <view class="progress-info">
            <text class="progress-label">距升级 {{ nextLevelName }} 还差</text>
            <text class="progress-remain">{{ remainGrowth }} 成长值</text>
          </view>
          <u-line-progress
            :percentage="growthPercent"
            activeColor="#1DB954"
            inactiveColor="#e8e8e8"
            :showText="false"
            height="12"
            borderRadius="6"
          ></u-line-progress>
          <view class="progress-nums">
            <text>{{ memberInfo.growth ?? 0 }}</text>
            <text>{{ memberInfo.nextGrowth }}</text>
          </view>
        </view>
        <view v-else-if="!loading" class="empty-block">
          <sqx-empty compact text="已达最高等级" icon="🏆" />
        </view>
      </view>

      <!-- 成长值获取途径 -->
      <view class="obtain-card" v-if="obtainWays.length">
        <view class="card-title">
          <text>如何获得成长值</text>
        </view>
        <view
          v-for="(item, idx) in obtainWays"
          :key="idx"
          class="obtain-item"
        >
          <view class="obtain-icon-wrap" :style="{ background: item.bgColor }">
            <u-icon :name="item.icon" color="#fff" size="18"></u-icon>
          </view>
          <view class="obtain-info">
            <text class="obtain-action">{{ item.action }}</text>
            <text class="obtain-val">+{{ item.growth }} 成长值</text>
          </view>
          <text class="obtain-tip">{{ item.tip }}</text>
        </view>
      </view>

      <!-- 当前等级权益 -->
      <view class="benefits-detail-card">
        <view class="card-title">
          <text>我的专属权益</text>
          <view class="level-tag">
            <text>{{ memberInfo.levelName || '--' }}</text>
          </view>
        </view>
        <view v-if="currentBenefits.length === 0 && !loading" class="empty-block">
          <sqx-empty compact text="暂无专属权益" />
        </view>
        <view
          v-for="(benefit, idx) in currentBenefits"
          :key="benefit.title || idx"
          class="benefit-detail-item"
        >
          <view class="benefit-left">
            <view class="check-circle">
              <u-icon name="checkmark" color="#1DB954" size="16"></u-icon>
            </view>
            <view class="benefit-content">
              <text class="benefit-title">{{ benefit.title }}</text>
              <text class="benefit-desc">{{ benefit.desc }}</text>
            </view>
          </view>
          <view class="benefit-tag" :style="{ background: benefit.tagColor + '20', color: benefit.tagColor }">
            <text>{{ benefit.tag }}</text>
          </view>
        </view>
      </view>

      <view style="height: 60rpx;"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { apiMemberInfo, apiMemberBenefits } from '@/api/index.js'
import { checkLogin } from '@/utils/index.js'
import { showApiError } from '@/common/mock.js'
import SqxUicon from '@/components/sqx-uicon/sqx-uicon.vue'

const memberInfo = ref({})
const levelList = ref([])
const currentBenefits = ref([])
const loading = ref(true)

const obtainWays = ref([])

const currentLevelIdx = computed(() => {
  const g = memberInfo.value.growth ?? 0
  const levels = levelList.value
  if (!levels.length) return 0
  let idx = 0
  levels.forEach((level, i) => {
    const threshold = level.threshold ?? 0
    if (g >= threshold) idx = i
  })
  return idx
})

const growthPercent = computed(() => {
  const g = memberInfo.value.growth ?? 0
  const total = memberInfo.value.nextGrowth
  if (!total || total <= 0) return 100
  return Math.min(Math.round((g / total) * 100), 100)
})

const remainGrowth = computed(() => {
  const g = memberInfo.value.growth ?? 0
  const total = memberInfo.value.nextGrowth
  if (!total) return 0
  return Math.max(total - g, 0)
})

const nextLevelName = computed(() => {
  return memberInfo.value.nextLevelName || '下一等级'
})

/** 按需拉取会员信息与权益（onShow 刷新，从子页返回可见最新 VIP/成长值） */
async function loadMemberData() {
  if (!checkLogin()) return
  loading.value = true
  try {
    const [infoRes, benefitsRes] = await Promise.all([
      apiMemberInfo(),
      apiMemberBenefits(),
    ])
    if (infoRes?.code === 0 && infoRes.data?.memberInfo) {
      memberInfo.value = infoRes.data.memberInfo
    } else if (infoRes?.code !== 0) {
      showApiError(infoRes?.msg || '会员信息加载失败')
    }
    if (benefitsRes?.code === 0 && benefitsRes.data) {
      levelList.value = benefitsRes.data.levels || []
      currentBenefits.value = benefitsRes.data.benefits || []
      obtainWays.value = benefitsRes.data.obtainWays || []
      if (!memberInfo.value.levelName && benefitsRes.data.levelName) {
        memberInfo.value.levelName = benefitsRes.data.levelName
      }
      if (memberInfo.value.growth == null && benefitsRes.data.growth != null) {
        memberInfo.value.growth = benefitsRes.data.growth
      }
    } else if (benefitsRes?.code !== 0) {
      showApiError(benefitsRes?.msg || '会员权益加载失败')
    }
  } catch (e) {
    showApiError('会员信息加载失败')
  } finally {
    loading.value = false
  }
}

onShow(() => {
  loadMemberData()
})
</script>

<style lang="scss" scoped>
.member-page {
  min-height: 100vh;
  height: 100vh;
  background: #F5F7F9;
  display: flex;
  flex-direction: column;
  width: 100%;
  box-sizing: border-box;
  overflow-x: hidden;
}

.scroll-wrap {
  flex: 1;
  height: 0;
  min-height: 0;
  padding: 24rpx;
  box-sizing: border-box;
  width: 100%;
  overflow-x: hidden;
}

.current-level-card {
  background: linear-gradient(135deg, #1DB954 0%, #17a648 100%);
  border-radius: 24rpx;
  padding: 40rpx 32rpx;
  margin-bottom: 24rpx;
  width: 100%;
  box-sizing: border-box;
  overflow: hidden;

  .level-header {
    display: flex;
    align-items: center;
    min-width: 0;
    gap: 8rpx;

    .level-badge {
      width: 80rpx;
      height: 80rpx;
      background: rgba(255, 255, 255, 0.2);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 16rpx;
      flex-shrink: 0;
    }

    .level-info {
      flex: 1;
      min-width: 0;

      .level-name {
        font-size: 36rpx;
        font-weight: 700;
        color: #fff;
        display: block;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .level-desc {
        font-size: 28rpx;
        color: rgba(255, 255, 255, 0.7);
        margin-top: 4rpx;
        display: block;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
    }

    .growth-badge {
      text-align: right;
      flex-shrink: 0;

      .growth-val {
        font-size: 48rpx;
        font-weight: 700;
        color: #FFD700;
        display: block;
      }

      .growth-unit {
        font-size: 26rpx;
        color: rgba(255, 255, 255, 0.7);
        display: block;
      }
    }
  }
}

.card-title {
  font-size: 30rpx;
  font-weight: 700;
  color: #333;
  margin-bottom: 28rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;

  .level-tag {
    background: #E8F8EE;
    border-radius: 20rpx;
    padding: 4rpx 16rpx;

    text {
      font-size: 26rpx;
      color: #1DB954;
      font-weight: 400;
    }
  }
}

.level-progress-card,
.obtain-card,
.benefits-detail-card {
  background: #fff;
  border-radius: 24rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
  width: 100%;
  box-sizing: border-box;
  overflow: hidden;
}

.levels-track {
  display: flex;
  justify-content: space-between;
  margin-bottom: 40rpx;
  position: relative;
  width: 100%;
  min-width: 0;
  box-sizing: border-box;

  .level-node {
    display: flex;
    flex-direction: column;
    align-items: center;
    flex: 1;
    min-width: 0;
    position: relative;

    .node-circle {
      width: 72rpx;
      height: 72rpx;
      border-radius: 50%;
      background: #e0e0e0;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 12rpx;
      z-index: 1;
    }

    .node-name {
      font-size: 28rpx;
      color: #999;
      font-weight: 600;
      max-width: 100%;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      text-align: center;
    }

    .node-range {
      font-size: 20rpx;
      color: #bbb;
      margin-top: 4rpx;
      max-width: 100%;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      text-align: center;
    }

    .node-line {
      position: absolute;
      top: 36rpx;
      left: 50%;
      width: 100%;
      height: 4rpx;
      background: #e0e0e0;
      z-index: 0;

      &.active {
        background: #1DB954;
      }
    }

    &.active {
      .node-circle {
        background: #1DB954;
      }

      .node-name {
        color: #1DB954;
      }
    }

    &.current {
      .node-circle {
        background: #FFD700;
        box-shadow: 0 0 0 6rpx rgba(255, 215, 0, 0.2);
      }

      .node-name {
        color: #e0a000;
      }
    }
  }
}

.progress-section {
  .progress-info {
    display: flex;
    justify-content: space-between;
    margin-bottom: 12rpx;

    .progress-label {
      font-size: 26rpx;
      color: #666;
    }

    .progress-remain {
      font-size: 26rpx;
      color: #1DB954;
      font-weight: 600;
    }
  }

  .progress-nums {
    display: flex;
    justify-content: space-between;
    margin-top: 8rpx;

    text {
      font-size: 26rpx;
      color: #bbb;
    }
  }
}

.obtain-item {
  display: flex;
  align-items: center;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
  min-width: 0;
  gap: 12rpx;

  &:last-child {
    border-bottom: none;
  }

  .obtain-icon-wrap {
    width: 64rpx;
    height: 64rpx;
    border-radius: 16rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 8rpx;
    flex-shrink: 0;
    overflow: hidden;
  }

  .obtain-info {
    flex: 1;
    min-width: 0;

    .obtain-action {
      font-size: 28rpx;
      color: #333;
      display: block;
      font-weight: 500;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .obtain-val {
      font-size: 28rpx;
      color: #1DB954;
      margin-top: 4rpx;
      display: block;
      font-weight: 600;
    }
  }

  .obtain-tip {
    font-size: 26rpx;
    color: #999;
    flex-shrink: 0;
    max-width: 160rpx;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.benefit-detail-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f5f5f5;

  &:last-child {
    border-bottom: none;
  }

  .benefit-left {
    display: flex;
    align-items: flex-start;
    flex: 1;
    min-width: 0;

    .check-circle {
      width: 44rpx;
      height: 44rpx;
      background: #E8F8EE;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 16rpx;
      flex-shrink: 0;
    }

    .benefit-content {
      flex: 1;
      min-width: 0;

      .benefit-title {
        font-size: 28rpx;
        font-weight: 600;
        color: #333;
        display: block;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .benefit-desc {
        font-size: 28rpx;
        color: #999;
        margin-top: 4rpx;
        display: -webkit-box;
        -webkit-box-orient: vertical;
        -webkit-line-clamp: 2;
        overflow: hidden;
        word-break: break-all;
      }
    }
  }

  .benefit-tag {
    padding: 6rpx 16rpx;
    border-radius: 20rpx;
    margin-left: 16rpx;
    flex-shrink: 0;

    text {
      font-size: 26rpx;
      font-weight: 500;
    }
  }
}

.empty-block {
  padding: 16rpx 0;
}
</style>

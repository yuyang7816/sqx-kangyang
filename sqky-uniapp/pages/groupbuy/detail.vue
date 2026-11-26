<template>
  <view class="detail-page">
  <sqx-nav-bar title="拼团详情" />

    <view v-if="loading" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载中...</text>
    </view>

    <view v-else-if="loadError" class="page-error">
      <sqx-empty use-uicon icon="warning" :text="loadError" btn-text="返回" @action="goBack" />
    </view>

    <template v-else-if="detail">
      <scroll-view scroll-y class="detail-scroll">
        <!-- block: product · product-hero -->
        <sqx-card padding="md" :radius="20" margin="24rpx 24rpx 16rpx" class="block-product">
          <view class="product-hero">
            <view class="product-hero__img">
              <sqx-image
                :src="detail.image || DEFAULT_PLACEHOLDER"
                mode="widthFix"
              />
            </view>
            <view class="product-hero__body">
              <text class="product-hero__name">{{ detail.name }}</text>
              <view class="product-hero__price-row">
                <text class="product-hero__price">¥{{ formatPrice(displayPrice) }}</text>
                <text v-if="originPrice" class="product-hero__origin">¥{{ formatPrice(originPrice) }}</text>
                <view v-if="!isSeckill && requiredCount" class="tag tag-orange">{{ requiredCount }}人团</view>
                <view v-if="isSeckill" class="tag tag-orange">秒杀</view>
              </view>
            </view>
          </view>
        </sqx-card>

        <!-- block: group-info · group-progress -->
        <sqx-card v-if="!isSeckill" padding="md" :radius="20" margin="0 24rpx 16rpx" class="block-group-info">
          <view class="group-progress">
            <view class="group-progress__head">
              <text class="group-progress__title">拼团进度</text>
              <text class="group-progress__count">
                已拼 <text class="group-progress__count--highlight">{{ currentCount }}</text>/{{ requiredCount }} 人
              </text>
            </view>
            <view class="group-progress__bar-wrap">
              <view
                class="group-progress__bar"
                :style="{ width: progressPercent + '%' }"
              />
            </view>
            <view class="group-progress__status">
              <template v-if="remainCount > 0">
                还差
                <text class="group-progress__remain">{{ remainCount }}</text>
                人即可成团
              </template>
              <template v-else>人数已满，等待成团发货</template>
            </view>
            <view class="group-progress__countdown">
              <text class="group-progress__countdown-label">剩余时间</text>
              <view class="cd-boxes">
                <view class="cd-box">{{ cdParts.h }}</view>
                <text class="cd-sep">:</text>
                <view class="cd-box">{{ cdParts.m }}</view>
                <text class="cd-sep">:</text>
                <view class="cd-box">{{ cdParts.s }}</view>
              </view>
            </view>
          </view>
        </sqx-card>

        <!-- block: members · avatar-row -->
        <sqx-card v-if="!isSeckill" padding="md" :radius="20" margin="0 24rpx 16rpx" class="block-members">
          <sqx-section-header title="参团成员" />
          <view class="avatar-row">
            <view
              v-for="i in requiredCount"
              :key="i"
              class="avatar-row__slot"
            >
              <view v-if="members[i - 1]" class="avatar-row__avatar">
                <sqx-image
                  :src="members[i - 1].avatar || defaultAvatar"
                  mode="aspectFill"
                />
              </view>
              <view v-else class="avatar-row__empty">
                <u-icon name="plus" color="var(--sqx-text-placeholder, #ccc)" size="36" />
              </view>
            </view>
          </view>
        </sqx-card>

        <view class="bottom-spacer" />
      </scroll-view>

      <!-- block: join-btn · primary-button fixed-bottom -->
      <view class="footer-bar">
        <view
          v-if="isSeckill || !hasJoined"
          class="join-btn"
          :class="{ 'join-btn--disabled': joining }"
          @click="joinGroup"
        >
          {{ joining ? (isSeckill ? '跳转中...' : '参团中...') : (isSeckill ? '立即抢' : '立即参团') }}
        </view>
        <view v-else class="btn-share" @click="shareGroup">
          <u-icon name="share" color="var(--sqx-brand)" size="36" />
          <text>邀请好友</text>
        </view>
      </view>
    </template>
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { useDefaultAvatar } from '@/composables/useDefaultAvatar.js'
import { ref, computed, onUnmounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiGroupBuyDetail, apiGroupJoin, apiAddressDefault } from '@/api/index.js'
import { checkLogin, checkRealname, formatPrice, formatCountdown, showToast } from '@/utils/index.js'
import { openShareLink } from '@/utils/shareLink.js'
import { showApiError } from '@/common/mock.js'
import SqxCard from '@/components/sqx-card/sqx-card.vue'
import SqxSectionHeader from '@/components/sqx-section-header/sqx-section-header.vue'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'

const defaultAvatar = useDefaultAvatar()


const detail = ref(null)
const members = ref([])
const hasJoined = ref(false)
const joining = ref(false)
const loading = ref(true)
const loadError = ref('')
let secondsLeft = 86400
const countdown = ref(formatCountdown(secondsLeft))
let timer = null

const requiredCount = computed(() => detail.value?.groupSize || detail.value?.requiredCount || 0)
const isSeckill = computed(() => detail.value?.type === 'seckill')
const displayPrice = computed(() => (
  isSeckill.value ? detail.value?.seckillPrice : detail.value?.groupPrice
))
const currentCount = computed(() => members.value.length || detail.value?.currentCount || 0)
const remainCount = computed(() => Math.max(0, requiredCount.value - currentCount.value))
const progressPercent = computed(() => {
  if (!requiredCount.value) return 0
  return Math.min(100, Math.round((currentCount.value / requiredCount.value) * 100))
})
const originPrice = computed(() => detail.value?.originalPrice || detail.value?.originPrice)
const cdParts = computed(() => {
  const parts = countdown.value.split(':')
  return {
    h: parts[0] || '00',
    m: parts[1] || '00',
    s: parts[2] || '00',
  }
})

const tickCountdown = () => {
  secondsLeft = Math.max(0, secondsLeft - 1)
  countdown.value = formatCountdown(secondsLeft)
}

const initCountdown = (data) => {
  const endStr = data?.endTime || data?.expireTime
  if (endStr) {
    const end = new Date(String(endStr).replace(/-/g, '/')).getTime()
    if (!Number.isNaN(end)) {
      secondsLeft = Math.max(0, Math.floor((end - Date.now()) / 1000))
    }
  } else {
    secondsLeft = 86400
  }
  countdown.value = formatCountdown(secondsLeft)
}

const startTimer = () => {
  if (timer) clearInterval(timer)
  timer = setInterval(tickCountdown, 1000)
}

onUnmounted(() => {
  if (timer) clearInterval(timer)
})

const loadDetail = async (id) => {
  loading.value = true
  loadError.value = ''
  try {
    const res = await apiGroupBuyDetail(id)
    if (res.code === 0 && res.data) {
      detail.value = res.data
      members.value = res.data.members || []
      hasJoined.value = res.data.hasJoined || false
      initCountdown(res.data)
      startTimer()
    } else {
      loadError.value = res.msg || '拼团详情加载失败'
      showApiError(loadError.value)
    }
  } catch (e) {
    loadError.value = '拼团详情加载失败'
    showApiError(loadError.value)
  } finally {
    loading.value = false
  }
}

onLoad(({ id }) => {
  if (!id) {
    loading.value = false
    loadError.value = '缺少拼团活动参数'
    return
  }
  loadDetail(id)
})

const goBack = () => {
  uni.navigateBack({ fail: () => uni.switchTab({ url: '/pages/mall/index' }) })
}

const joinGroup = async () => {
  if (!checkLogin() || !checkRealname()) return
  if (!detail.value || joining.value) return

  const orderType = detail.value.type === 'seckill' ? 'seckill' : 'groupbuy'
  const productId = detail.value.productId || ''
  const groupId = detail.value.id

  // 秒杀不走 join 接口，由 confirm-order 调 order/create type=seckill
  if (orderType === 'seckill') {
    joining.value = true
    uni.navigateTo({
      url: `/pages/confirm-order/index?orderType=seckill&groupId=${groupId}&qty=1`,
      complete: () => {
        joining.value = false
      },
    })
    return
  }

  joining.value = true
  try {
    let defaultAddressId = null
    try {
      const addrRes = await apiAddressDefault()
      if (addrRes.code === 0 && addrRes.data?.id) {
        defaultAddressId = addrRes.data.id
      }
    } catch (_) {
      /* 无默认地址时走 confirm-order，由 order/create 内含参团（createJoinInline） */
    }

    if (defaultAddressId) {
      // 有默认地址：显式 POST /app/groupbuy/join 参团下单，再进确认页支付（不再 create）
      const res = await apiGroupJoin({
        groupId,
        addressId: defaultAddressId,
        quantity: 1,
      })
      if (res.code !== 0) {
        showApiError(res.msg || '参团失败')
        return
      }
      const orderId = res.data?.orderId
      if (!orderId) {
        showToast('参团成功但未返回订单号')
        return
      }
      const query = [
        'orderType=groupbuy',
        `groupId=${groupId}`,
        productId ? `productId=${productId}` : '',
        `orderId=${orderId}`,
        'pendingPay=1',
        'qty=1',
      ].filter(Boolean).join('&')
      uni.navigateTo({ url: `/pages/confirm-order/index?${query}` })
      return
    }

    // 无默认地址：confirm-order 选址后 POST /app/order/create type=groupbuy（内含 join，见 confirm-order 注释）
    const query = [
      'orderType=groupbuy',
      `groupId=${groupId}`,
      productId ? `productId=${productId}` : '',
      'qty=1',
    ].filter(Boolean).join('&')
    uni.navigateTo({ url: `/pages/confirm-order/index?${query}` })
  } catch (e) {
    showApiError('参团失败')
  } finally {
    joining.value = false
  }
}

const shareGroup = () => {
  const id = detail.value?.id
  if (!id) return showToast('活动信息未加载')
  openShareLink({
    path: '/pages/groupbuy/detail',
    query: { id },
  })
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.detail-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  display: flex;
  flex-direction: column;
}

.page-loading,
.page-error {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  padding: $sqx-gap-page;
  box-sizing: border-box;
}

.page-loading__text {
  margin-top: 20rpx;
  font-size: 28rpx;
  color: $sqx-text-secondary;
}

.detail-scroll {
  flex: 1;
  height: 100vh;
  box-sizing: border-box;
}

/* block: product · product-hero（pass-2 对齐 mall/product 价格区 + groupbuy/index tag） */
.product-hero {
  &__img {
    width: 100%;
    border-radius: $sqx-radius-md;
    margin-bottom: $sqx-gap-section;
    display: block;
  }

  &__name {
    font-size: 34rpx;
    font-weight: 700;
    color: $sqx-text-body;
    line-height: 1.45;
    display: block;
    margin-bottom: 12rpx;
  }

  &__price-row {
    display: flex;
    align-items: flex-end;
    flex-wrap: wrap;
    gap: 12rpx 16rpx;
  }

  &__price {
    font-size: 52rpx;
    font-weight: 700;
    color: $sqx-orange;
    line-height: 1.1;
  }

  &__origin {
    font-size: 28rpx;
    color: $sqx-text-placeholder;
    text-decoration: line-through;
    padding-bottom: 6rpx;
  }
}

/* block: group-info · group-progress（pass-2 对齐 groupbuy/index 进度条 + cd-box 倒计时） */
.group-progress {
  &__head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16rpx;
    margin-bottom: $sqx-gap-section;
  }

  &__title {
    font-size: 30rpx;
    font-weight: 700;
    color: $sqx-text-primary;
  }

  &__count {
    font-size: 26rpx;
    color: $sqx-text-secondary;

    &--highlight {
      color: $sqx-orange;
      font-weight: 700;
    }
  }

  &__bar-wrap {
    height: 12rpx;
    background: $sqx-border;
    border-radius: 6rpx;
    overflow: hidden;
    margin-bottom: 16rpx;
  }

  &__bar {
    height: 100%;
    background: linear-gradient(90deg, $sqx-orange 0%, #ff9800 100%);
    border-radius: 6rpx;
    transition: width 0.3s ease;
  }

  &__status {
    font-size: 28rpx;
    color: $sqx-text-body;
    margin-bottom: $sqx-gap-section;
    line-height: 1.45;
  }

  &__remain {
    color: $sqx-orange;
    font-weight: 700;
    padding: 0 4rpx;
  }

  &__countdown {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16rpx;
    padding: 16rpx 20rpx;
    background: $sqx-orange-light;
    border-radius: $sqx-radius-md;
  }

  &__countdown-label {
    font-size: 26rpx;
    color: $sqx-orange;
    font-weight: 600;
    flex-shrink: 0;
  }
}

.cd-boxes {
  display: flex;
  align-items: center;
  gap: 6rpx;
}

.cd-box {
  background: $sqx-orange;
  color: #fff;
  font-size: 28rpx;
  font-weight: 700;
  padding: 6rpx 12rpx;
  border-radius: $sqx-radius-sm;
  min-width: 52rpx;
  text-align: center;
  line-height: 1.2;
}

.cd-sep {
  color: $sqx-orange;
  font-weight: 700;
  font-size: 28rpx;
}

/* block: members · avatar-row（pass-2 对齐 distribution/orders 卡片内 section 间距） */
.block-members {
  :deep(.sqx-section-header) {
    padding: 0 0 $sqx-gap-section;
  }

  :deep(.sqx-section-header__title) {
    font-size: 30rpx;
    font-weight: 700;
  }
}

.avatar-row {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;

  &__slot {
    width: 88rpx;
    height: 88rpx;
    border-radius: 44rpx;
    overflow: hidden;
    flex-shrink: 0;
  }

  &__avatar {
    width: 88rpx;
    height: 88rpx;
    border: 2rpx solid $sqx-bg-card;
    box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.08);
  }

  &__empty {
    width: 88rpx;
    height: 88rpx;
    border-radius: 44rpx;
    border: 2rpx dashed $sqx-divider;
    display: flex;
    align-items: center;
    justify-content: center;
    background: $sqx-bg-page;
  }
}

.bottom-spacer {
  height: calc(136rpx + constant(safe-area-inset-bottom));
  height: calc(136rpx + env(safe-area-inset-bottom));
}

/* block: join-btn · pass-2 对齐 consultation/index submit-bar + confirm-order pay-bar */
.footer-bar {
  z-index: 99;
  padding: 20rpx 32rpx;
  padding-bottom: calc(20rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  background: $sqx-bg-card;
  border-top: 1rpx solid $sqx-border;
  box-shadow: $sqx-shadow-footer;
}

.join-btn {
  flex: 1;
  height: 96rpx;
  background: $sqx-brand-gradient;
  color: #fff;
  font-size: 32rpx;
  font-weight: 700;
  border-radius: $sqx-radius-pill;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: opacity 0.2s;

  &--disabled {
    opacity: 0.6;
  }

  &:active:not(.join-btn--disabled) {
    opacity: 0.9;
  }
}

.btn-share {
  flex: 1;
  border: 2rpx solid $sqx-brand;
  border-radius: $sqx-radius-pill;
  height: 96rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  font-size: 28rpx;
  font-weight: 700;
  color: $sqx-brand;
  background: $sqx-bg-card;

  &:active {
    background: rgba(29, 185, 84, 0.08);
  }
}
</style>

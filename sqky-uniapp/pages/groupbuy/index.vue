<template>
  <view class="groupbuy-page">
  <sqx-nav-bar title="拼团活动" />

    <!-- block: banner · 倒计时 Banner（对齐原型 27 商城拼团） -->
    <view class="block-banner">
      <sqx-green-banner
        title="拼团特惠"
        :subtitle="bannerSubtitle"
      >
        <template #right>
          <view v-if="bannerCd.h" class="banner-cd">
            <view class="cd-box">{{ bannerCd.h }}</view>
            <text class="cd-sep">:</text>
            <view class="cd-box">{{ bannerCd.m }}</view>
            <text class="cd-sep">:</text>
            <view class="cd-box">{{ bannerCd.s }}</view>
          </view>
        </template>
      </sqx-green-banner>
    </view>

    <!-- block: product-list · groupbuy-card-list -->
    <view v-if="list.length" class="block-product-list">
      <sqx-card
        v-for="item in list"
        :key="item.id"
        padding="md"
        :radius="20"
        class="groupbuy-card"
        @click="goDetail(item)"
      >
        <view class="groupbuy-card__body">
          <view class="groupbuy-card__img">
            <sqx-image
              :src="item.image || DEFAULT_PLACEHOLDER"
              mode="aspectFill"
            />
          </view>
          <view class="groupbuy-card__info">
            <text class="groupbuy-card__name">{{ item.name }}</text>
            <view class="groupbuy-card__meta">
              <view v-if="getRequiredCount(item)" class="tag tag-orange groupbuy-card__tag">
                {{ getRequiredCount(item) }}人团
              </view>
              <text v-if="itemRemainText(item)" class="groupbuy-card__remain">
                剩余 {{ itemRemainText(item) }}
              </text>
            </view>
            <view class="groupbuy-card__price-row">
              <text class="groupbuy-card__price">¥{{ formatPrice(getDisplayPrice(item)) }}</text>
              <text v-if="getOriginPrice(item)" class="groupbuy-card__origin">
                ¥{{ formatPrice(getOriginPrice(item)) }}
              </text>
            </view>
            <view class="groupbuy-card__footer">
              <text class="groupbuy-card__sold">已拼 {{ getSoldCount(item) }} 件</text>
              <view class="groupbuy-card__btn" @click.stop="goJoin(item)">
                {{ item.type === 'seckill' ? '立即抢' : '去开团' }}
              </view>
            </view>
          </view>
        </view>
      </sqx-card>
      <view class="loadmore-wrap">
        <u-loadmore :status="loadStatus" />
      </view>
    </view>

    <!-- block: empty · empty-state -->
    <view v-else-if="!loading" class="block-empty">
      <sqx-empty use-uicon icon="gift" text="暂无拼团活动" />
    </view>

    <view v-if="loading && !list.length" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载中...</text>
    </view>

    <view class="bottom-spacer" />
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { ref, computed } from 'vue'
import { onLoad, onUnload, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiGroupBuyList } from '@/api/index.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import { formatPrice, formatCountdown, checkLogin } from '@/utils/index.js'
import { showApiError } from '@/common/mock.js'
import SqxGreenBanner from '@/components/sqx-green-banner/sqx-green-banner.vue'
import SqxCard from '@/components/sqx-card/sqx-card.vue'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'

const list = ref([])
const page = ref(1)
const loading = ref(false)
const loadStatus = ref('loadmore')
const nowTs = ref(Date.now())
let timer = null

const getRequiredCount = (item) => item.groupSize || item.requiredCount || 0
const getSoldCount = (item) => item.sold ?? item.soldCount ?? 0
const getDisplayPrice = (item) => {
  if (item.type === 'seckill') return item.seckillPrice
  return item.groupPrice
}
const getOriginPrice = (item) => item.originalPrice || item.originPrice

const remainSeconds = (endTime) => {
  if (!endTime) return 0
  const end = new Date(String(endTime).replace(/-/g, '/')).getTime()
  if (Number.isNaN(end)) return 0
  return Math.max(0, Math.floor((end - nowTs.value) / 1000))
}

const itemRemainText = (item) => {
  const sec = remainSeconds(item.endTime || item.expireTime)
  return sec > 0 ? formatCountdown(sec) : ''
}

const nearestEnd = computed(() => {
  let min = Infinity
  list.value.forEach((item) => {
    const sec = remainSeconds(item.endTime || item.expireTime)
    if (sec > 0 && sec < min) min = sec
  })
  return min === Infinity ? 0 : min
})

const bannerSubtitle = computed(() => (
  nearestEnd.value > 0 ? '距结束还剩' : '多人拼团 · 超低折扣'
))

const bannerCd = computed(() => {
  if (!nearestEnd.value) return {}
  const parts = formatCountdown(nearestEnd.value).split(':')
  return { h: parts[0] || '00', m: parts[1] || '00', s: parts[2] || '00' }
})

const loadData = async (reset = false) => {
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
      const res = await apiGroupBuyList(page.value, PAGE_LIMIT)
      if (res.code === 0) {
        const items = res.data?.list || []
        list.value = reset ? items : [...list.value, ...items]
        if (items.length < PAGE_LIMIT) {
          loadStatus.value = 'nomore'
        } else {
          loadStatus.value = 'loadmore'
          page.value++
        }
      } else {
        showApiError(res.msg || '拼团列表加载失败')
      }
    })
  } catch (e) {
    showApiError('拼团列表加载失败')
  } finally {
    loading.value = false
  }
}

onLoad(() => {
  loadData(true)
  timer = setInterval(() => { nowTs.value = Date.now() }, 1000)
})

onUnload(() => {
  if (timer) clearInterval(timer)
  timer = null
})

onPullDownRefresh(() => loadData(true))
onReachBottom(() => {
  if (loadStatus.value === 'loadmore') loadData()
})

const goDetail = (item) => {
  uni.navigateTo({ url: `/pages/groupbuy/detail?id=${item.id}` })
}

const goJoin = (item) => {
  if (!checkLogin()) return
  if (item.type === 'seckill') {
    uni.navigateTo({
      url: `/pages/confirm-order/index?orderType=seckill&groupId=${item.id}&qty=1`,
    })
    return
  }
  uni.navigateTo({
    url: `/pages/confirm-order/index?orderType=groupbuy&groupId=${item.id}&qty=1`,
  })
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.groupbuy-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;
}

/* block: banner · green-banner（pass-2 对齐 distribution/index income-card 顶区间距） */
.block-banner {
  padding: $sqx-gap-page $sqx-gap-page 0;
}

/* block: product-list · pass-2 对齐 distribution/orders 列表 gap + padding */
.block-product-list {
  display: flex;
  flex-direction: column;
  gap: $sqx-gap-section;
  padding: $sqx-gap-section $sqx-gap-page;
  padding-bottom: calc(40rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
}

.block-empty {
  min-height: 60vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 80rpx $sqx-gap-page;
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

.loadmore-wrap {
  padding: 8rpx 0 0;
}

.bottom-spacer {
  height: 40rpx;
}

/* block: product-list · groupbuy-card（pass-2 对齐 groupbuy/detail product-hero + distribution/orders 卡片） */
.groupbuy-card {
  width: 100%;

  &:active {
    opacity: 0.96;
  }
}

.groupbuy-card__body {
  display: flex;
  gap: 16rpx;
}

.groupbuy-card__img {
  width: 180rpx;
  height: 180rpx;
  border-radius: $sqx-radius-md;
  flex-shrink: 0;
  background: $sqx-bg-page;
  overflow: hidden;
}

.groupbuy-card__info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 8rpx;
}

.groupbuy-card__name {
  font-size: 26rpx;
  font-weight: 600;
  color: $sqx-text-primary;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.banner-cd {
  display: flex;
  align-items: center;
  flex-shrink: 0;
  gap: 4rpx;
}

.cd-box {
  min-width: 48rpx;
  height: 48rpx;
  padding: 0 8rpx;
  background: rgba(0, 0, 0, 0.22);
  border-radius: 8rpx;
  color: #fff;
  font-size: 26rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cd-sep {
  color: #fff;
  font-size: 26rpx;
  font-weight: 700;
}

.groupbuy-card__meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8rpx 12rpx;
}

.groupbuy-card__tag {
  align-self: flex-start;
}

.groupbuy-card__remain {
  font-size: 26rpx;
  color: $sqx-orange;
  font-weight: 600;
  line-height: 1.3;
}

.groupbuy-card__price-row {
  display: flex;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 8rpx 12rpx;
}

.groupbuy-card__price {
  font-size: 36rpx;
  font-weight: 700;
  color: $sqx-orange;
  line-height: 1.1;
}

.groupbuy-card__origin {
  font-size: 28rpx;
  color: $sqx-text-placeholder;
  text-decoration: line-through;
  padding-bottom: 2rpx;
}

.groupbuy-card__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12rpx;
  padding-top: 4rpx;
}

.groupbuy-card__sold {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.4;
}

.groupbuy-card__btn {
  flex-shrink: 0;
  min-width: $sqx-btn-min-md;
  height: $sqx-btn-h-md;
  padding: 0 $sqx-btn-px-md;
  background: $sqx-brand-gradient;
  color: #fff;
  border-radius: $sqx-radius-round;
  font-size: $sqx-btn-fs-md;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  box-shadow: $sqx-shadow-float;
  transition: opacity 0.2s;
  white-space: nowrap;

  &:active {
    opacity: 0.88;
  }
}
</style>

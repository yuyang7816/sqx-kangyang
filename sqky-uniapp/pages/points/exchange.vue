<template>
  <view class="exchange-page">
    <!-- custom nav · pages.json navigationStyle: custom -->
    <sqx-safe-top bg="#FFFFFF" :capsule-padding="true">
      <view class="nav-row">
        <view class="nav-back" @click="goBack">
          <u-icon name="arrow-left" color="#333" size="20" />
        </view>
        <text class="nav-title">积分兑换详情</text>
        <text class="nav-action" @click="goRecords">兑换记录</text>
      </view>
    </sqx-safe-top>

    <view v-if="loading" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载'..</text>
    </view>

    <view v-else-if="loadError" class="page-error">
      <sqx-empty use-uicon icon="warning" :text="loadError" btn-text="返回" @action="goBack" />
    </view>

    <template v-else-if="product.id">
      <scroll-view
        scroll-y
        class="exchange-scroll"
        refresher-enabled
        :refresher-triggered="refreshing"
        @refresherrefresh="onRefresh"
      >
        <!-- block: product · product-hero -->
        <view class="block-product">
          <view class="product-hero__banner">
            <sqx-image :src="product.image || DEFAULT_PLACEHOLDER" mode="aspectFit" />
          </view>
          <sqx-card padding="lg" :radius="20" margin="-40rpx 24rpx 16rpx" class="product-card">
            <view class="product-hero">
              <text class="product-hero__name">{{ product.name }}</text>
              <view class="product-hero__price-row">
                <u-icon name="star-fill" color="var(--sqx-orange)" size="20" />
                <text class="product-hero__points">{{ pointsPrice }}</text>
                <text class="product-hero__unit">积分</text>
              </view>
            </view>
          </sqx-card>
        </view>

        <!-- block: stock · info-row -->
        <sqx-card padding="md" :radius="20" margin="0 24rpx 16rpx" class="block-stock">
          <view class="info-row">
            <view class="meta-icon">
              <u-icon name="bag" size="20" color="var(--sqx-text-secondary, #999)" />
            </view>
            <text class="info-row__label">库存</text>
            <text class="info-row__value">{{ product.stock }} </text>
          </view>
          <view class="info-row">
            <view class="meta-icon">
              <u-icon name="clock" size="17" color="var(--sqx-text-secondary, #999)" />
            </view>
            <text class="info-row__label">限购</text>
            <text class="info-row__value">每人每月 {{ limitPerUser }} </text>
          </view>
        </sqx-card>

        <!-- block: address · pickup-info -->
        <sqx-card padding="md" :radius="20" margin="0 24rpx 16rpx" class="block-pickup">
          <view class="pickup-header">
            <view class="meta-icon">
              <u-icon name="map" size="20" color="var(--sqx-brand)" />
            </view>
            <text class="pickup-header__title">自提点信</text>
          </view>
          <text class="pickup-name">{{ pickupInfo.name }}</text>
          <view class="pickup-tip">
            <view class="pickup-row">
              <view class="meta-icon">
                <u-icon name="map" size="20" color="var(--sqx-text-secondary, #999)" />
              </view>
              <text class="pickup-row__text">{{ pickupInfo.address }}</text>
            </view>
            <view class="pickup-row">
              <view class="meta-icon">
                <u-icon name="clock" size="17" color="var(--sqx-text-secondary, #999)" />
              </view>
              <text class="pickup-row__text">{{ pickupInfo.hours }}</text>
            </view>
          </view>
        </sqx-card>

        <view class="bottom-spacer" />
      </scroll-view>

      <!-- block: exchange-btn · primary-button fixed-bottom -->
      <view class="footer-bar">
        <view class="footer-points">
          <text class="footer-points__label">
            我的积分'
            <text class="footer-points__num">{{ userPoints }}</text>
          </text>
          <text v-if="pointsDiff > 0" class="footer-points__diff">{{ pointsDiff }} 积分</text>
        </view>
        <view
          class="exchange-btn"
          :class="btnStatusClass"
          @click="onExchangeClick"
        >
          {{ btnText }}
        </view>
      </view>
    </template>

    <!-- 兑换确认弹窗 -->
    <u-modal
      v-model:show="showConfirm"
      title="确认兑换"
      :content="confirmContent"
      showCancelButton
      confirmText="立即兑换"
      :confirmColor="brandColor"
      @confirm="doExchange"
      @cancel="showConfirm = false"
    />
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiPointsProductDetail, apiMemberInfo, apiExchangePoints } from '@/api/index.js'
import { checkLogin, showToast } from '@/utils/index.js'
import { showApiError } from '@/common/mock.js'

const DEFAULT_LIMIT_PER_USER = 2
const brandColor = '#1DB954'

const productId = ref('')
const product = ref({
  id: '',
  name: '',
  image: '',
  points: 0,
  stock: 0,
  limitPerUser: DEFAULT_LIMIT_PER_USER,
})
const userPoints = ref(0)
const showConfirm = ref(false)
const loading = ref(true)
const loadError = ref('')
const refreshing = ref(false)
const exchanging = ref(false)

const pickupInfo = {
  name: '社区康养服务中心',
  address: '请到所属社区服务中心前台自提，凭兑换核销码领',
  hours: '自提时间：工作日 9:00-17:00',
}

const pointsPrice = computed(() => product.value.points ?? product.value.pointsPrice ?? 0)

const limitPerUser = computed(
  () => product.value.limitPerUser ?? product.value.limit_per_user ?? DEFAULT_LIMIT_PER_USER
)

const pointsDiff = computed(() => Math.max(pointsPrice.value - userPoints.value, 0))

const btnDisabled = computed(() => {
  if (exchanging.value) return true
  if (product.value.stock <= 0) return true
  if (pointsDiff.value > 0) return true
  return false
})

const btnStatusClass = computed(() => ({
  'exchange-btn--disabled': btnDisabled.value,
}))

const btnText = computed(() => {
  if (exchanging.value) return '兑换中...'
  if (product.value.stock <= 0) return '已兑'
  if (pointsDiff.value > 0) return '积分不足'
  return '立即兑换'
})

const confirmContent = computed(
  () => `确认消耗 ${pointsPrice.value} 积分兑换「${product.value.name}」吗？兑换成功后请到自提点凭核销码领取。`
)

const loadData = async () => {
  if (!productId.value) {
    loadError.value = '商品参数无效'
    loading.value = false
    return
  }

  if (!loading.value && !refreshing.value) {
    loading.value = true
  }
  loadError.value = ''

  try {
    const [memberRes, productRes] = await Promise.all([
      apiMemberInfo(),
      apiPointsProductDetail(productId.value),
    ])

    if (memberRes?.code === 0 && memberRes.data?.memberInfo) {
      userPoints.value = memberRes.data.memberInfo.points ?? 0
    } else if (memberRes?.code !== 0) {
      showApiError(memberRes?.msg || '积分信息加载失败')
    }

    if (productRes?.code === 0 && productRes.data) {
      const data = productRes.data
      product.value = {
        ...data,
        id: data.id,
        points: data.points ?? data.pointsPrice ?? data.pointsCost ?? 0,
        stock: data.stock ?? 0,
        limitPerUser: data.limitPerUser ?? data.limit_per_user ?? DEFAULT_LIMIT_PER_USER,
      }
    } else {
      product.value = { id: '', name: '', image: '', points: 0, stock: 0, limitPerUser: DEFAULT_LIMIT_PER_USER }
      loadError.value = productRes?.msg || '商品详情加载失败'
    }
  } catch (e) {
    product.value = { id: '', name: '', image: '', points: 0, stock: 0, limitPerUser: DEFAULT_LIMIT_PER_USER }
    loadError.value = '商品详情加载失败，请稍后重试'
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

onLoad((opts) => {
  productId.value = opts?.id || ''
  if (!checkLogin()) return
  loadData()
})

const onRefresh = async () => {
  if (refreshing.value) return
  refreshing.value = true
  await loadData()
}

const goBack = () => {
  uni.navigateBack({
    fail: () => uni.redirectTo({ url: '/pages/points/index' }),
  })
}

function onExchangeClick() {
  if (btnDisabled.value) return
  showConfirm.value = true
}

async function doExchange() {
  showConfirm.value = false
  if (exchanging.value) return
  exchanging.value = true
  uni.showLoading({ title: '兑换中...' })
  try {
    const res = await apiExchangePoints(product.value.id)
    uni.hideLoading()
    if (res?.code !== 0) {
      showToast(res?.msg || '兑换失败，请重试')
      return
    }
    showToast('兑换成功！请到自提点凭核销码领')
    userPoints.value = Math.max(0, userPoints.value - pointsPrice.value)
    product.value.stock = Math.max(0, product.value.stock - 1)
  } catch (e) {
    uni.hideLoading()
    showApiError('兑换失败，请重试')
  } finally {
    exchanging.value = false
  }
}

function goRecords() {
  uni.navigateTo({ url: '/pages/points/records' })
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.exchange-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  display: flex;
  flex-direction: column;
}

.nav-row {
  display: flex;
  align-items: center;
  height: 100%;
  position: relative;
}

.nav-back {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.nav-title {
  flex: 1;
  text-align: center;
  font-size: 34rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  padding: 0 8rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.nav-action {
  flex-shrink: 0;
  font-size: 28rpx;
  color: $sqx-brand;
  font-weight: 500;
  padding: 8rpx 0 8rpx 16rpx;
  transition: opacity 0.2s;

  &:active {
    opacity: 0.75;
  }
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

.exchange-scroll {
  flex: 1;
  height: 0;
  min-height: 0;
  box-sizing: border-box;
}

/* block: product · product-hero（pass-2 对齐 groupbuy/detail 价格'+ points/index 积分色） */
.block-product {
  position: relative;
  margin-bottom: 4rpx;
}

.product-hero__banner {
  width: 100%;
  height: 520rpx;
  overflow: hidden;
  background: $sqx-border;
}

.product-card {
  position: relative;
  z-index: 2;
}

.product-hero {
  &__name {
    display: block;
    font-size: 34rpx;
    font-weight: 700;
    color: $sqx-text-primary;
    line-height: 1.45;
    margin-bottom: 16rpx;
    overflow-wrap: anywhere;
  }

  &__price-row {
    display: flex;
    align-items: flex-end;
    gap: 8rpx 12rpx;
    flex-wrap: wrap;
  }

  &__points {
    font-size: 52rpx;
    font-weight: 700;
    color: $sqx-orange;
    line-height: 1.1;
  }

  &__unit {
    font-size: 28rpx;
    color: $sqx-orange;
    padding-bottom: 6rpx;
  }
}

/* block: stock · info-row（pass-2 对齐 job/detail company-info 间距 + 分隔线） */
.block-stock {
  display: flex;
  flex-direction: column;
  gap: 0;
}

.meta-icon {
  width: 32rpx;
  height: 32rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  min-width: 0;
  padding: 4rpx 0;

  & + & {
    margin-top: $sqx-gap-section;
    padding-top: $sqx-gap-section;
    border-top: 1rpx solid $sqx-border;
  }

  &__label {
    font-size: 26rpx;
    color: $sqx-text-secondary;
    flex-shrink: 0;
  }

  &__value {
    flex: 1;
    min-width: 0;
    text-align: right;
    font-size: 26rpx;
    color: $sqx-text-body;
    font-weight: 600;
    overflow-wrap: anywhere;
  }
}

/* block: address · pickup-info（pass-2 对齐 distribution/index rules-header + brand-light 提示区） */
.block-pickup {
  .pickup-header {
    display: flex;
    align-items: center;
    gap: 12rpx;
    margin-bottom: $sqx-gap-section;
  }

  .pickup-header__title {
    font-size: 30rpx;
    font-weight: 700;
    color: $sqx-text-primary;
  }
}

.pickup-name {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: $sqx-text-body;
  line-height: 1.5;
  margin-bottom: 16rpx;
}

.pickup-tip {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  padding: 16rpx 0;
  background: $sqx-brand-light;
  border-radius: $sqx-radius-md;
}

.pickup-row {
  display: flex;
  align-items: flex-start;
  gap: 12rpx;
  min-width: 0;

  &__text {
    flex: 1;
    min-width: 0;
    font-size: 26rpx;
    color: $sqx-text-body;
    line-height: 1.6;
    overflow-wrap: anywhere;
  }
}

.bottom-spacer {
  height: calc(136rpx + constant(safe-area-inset-bottom));
  height: calc(136rpx + env(safe-area-inset-bottom));
}

/* block: exchange-btn · fixed-bottom（pass-2 对齐 job/detail apply-btn + groupbuy/detail join-btn*/
.footer-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 99;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24rpx;
  padding: 20rpx 32rpx;
  padding-bottom: calc(20rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  background: $sqx-bg-card;
  border-top: 1rpx solid $sqx-border;
  box-shadow: $sqx-shadow-footer;
  box-sizing: border-box;
}

.footer-points {
  display: flex;
  flex-direction: column;
  min-width: 0;
  flex: 1;
  gap: 4rpx;

  &__label {
    font-size: 26rpx;
    color: $sqx-text-secondary;
    line-height: 1.4;
  }

  &__num {
    font-size: 30rpx;
    font-weight: 700;
    color: $sqx-orange;
  }

  &__diff {
    font-size: 28rpx;
    color: $sqx-danger;
    font-weight: 500;
  }
}

.exchange-btn {
  flex-shrink: 0;
  width: 280rpx;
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
    background: $sqx-text-placeholder;
    opacity: 1;
  }

  &:active:not(.exchange-btn--disabled) {
    opacity: 0.9;
  }
}
</style>

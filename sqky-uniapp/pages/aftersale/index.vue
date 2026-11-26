<template>
  <view class="page-container" :class="{ 'has-fixed-footer': showForm }">
  <sqx-nav-bar title="售后申请" />

    <!-- 加载中 -->
    <view class="load-tip" v-if="loading">
      <u-loading-icon text="加载中..." color="var(--sqx-brand)" />
    </view>

    <!-- 加载失败 / 无订单 -->
    <view class="load-tip" v-else-if="loadFailed">
      <sqx-empty
        :text="loadErrorText"
        icon="📦"
        btn-text="返回"
        @action="goBack"
      />
    </view>

    <template v-else>
      <view class="form-body">
      <!-- order-brief：关联订单摘要 -->
      <sqx-card padding="md" class="section-card">
        <view class="block-title">关联订单</view>
        <view class="order-no-row">
          <text class="order-no-label">订单号</text>
          <text class="order-no-val">{{ orderId }}</text>
        </view>
        <view
          v-for="item in orderItems"
          :key="item.id || item.productId"
          class="order-item"
        >
          <view class="item-img">
            <sqx-image :src="item.image || DEFAULT_PLACEHOLDER" mode="aspectFill" />
          </view>
          <view class="item-info">
            <view class="item-name">{{ item.name }}</view>
            <view class="item-sku" v-if="item.sku">{{ item.sku }}</view>
            <view class="item-pq">
              <text class="item-price">¥{{ formatPrice(item.price) }}</text>
              <text class="item-qty">x{{ item.quantity }}</text>
            </view>
          </view>
        </view>
        <view class="total-row">
          <text class="total-label">实付款</text>
          <text class="total-price">¥{{ formatPrice(totalAmount) }}</text>
        </view>
      </sqx-card>

      <!-- 售后类型 -->
      <sqx-card padding="md" class="section-card">
        <view class="block-title">售后类型</view>
        <view class="type-row">
          <view
            v-for="t in types"
            :key="t.value"
            :class="['type-item', aftersaleType === t.value ? 'type-item--active' : '']"
            @click="aftersaleType = t.value"
          >
            <u-icon
              :name="t.icon"
              :color="aftersaleType === t.value ? brandColor : 'var(--sqx-text-placeholder, #bbb)'"
              size="48"
            />
            <text>{{ t.label }}</text>
          </view>
        </view>
      </sqx-card>

      <!-- reason-picker：售后原因（接口 radio-group） -->
      <sqx-card padding="md" class="section-card">
        <view class="block-title">售后原因</view>
        <view v-if="reasons.length" class="reason-group">
          <u-radio-group
            v-model="reasonCode"
            placement="column"
            :activeColor="brandColor"
            iconPlacement="right"
          >
            <u-radio
              v-for="r in reasons"
              :key="r.code"
              :name="r.code"
              :label="r.text"
              class="reason-radio"
            />
          </u-radio-group>
        </view>
        <view v-else class="reason-empty">暂无可用原因，请稍后重试</view>
      </sqx-card>

      <!-- desc：问题描述 -->
      <sqx-card padding="md" class="section-card">
        <view class="block-title">
          问题描述
          <text class="required-mark">*</text>
        </view>
        <u-textarea
          v-model="description"
          placeholder="请详细描述问题（必填）"
          :maxlength="500"
          :showWordLimit="true"
          border="none"
          class="desc-textarea"
        />
      </sqx-card>

      <!-- images：上传凭证 -->
      <sqx-card padding="md" class="section-card">
        <view class="block-title">
          上传凭证
          <text class="hint">（最多3张）</text>
        </view>
        <view class="img-list">
          <view v-for="(img, i) in images" :key="i" class="img-item">
            <view class="img-thumb">
              <sqx-image :src="img" :urls="images" mode="aspectFill" />
            </view>
            <view class="img-del" @click.stop="removeImg(i)">✕</view>
          </view>
          <view v-if="images.length < 3" class="img-add" @click="addImg">
            <u-icon name="camera" size="60" color="var(--sqx-text-placeholder, #bbb)" />
            <text class="img-add-text">添加图片</text>
          </view>
        </view>
      </sqx-card>

      <view class="footer-placeholder" />
      </view>
    </template>

    <!-- submit：固定底栏 -->
    <view class="footer-bar" v-if="showForm">
      <view :class="['btn-primary', submitting ? 'disabled' : '']" @click="submit">
        {{ submitting ? '提交中...' : '提交申请' }}
      </view>
    </view>
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiOrderDetail, apiAftersaleReasons, apiSubmitAftersale } from '@/api/index.js'
import { formatPrice, showToast, chooseAndUploadImages } from '@/utils/index.js'
import { mapOrderDetail } from '@/utils/mallOrder.js'
import { SHELL_TOKENS } from '@/styles/shell-tokens.js'

const brandColor = SHELL_TOKENS.brand

const types = [
  { value: 'refund_return', label: '退货退款', icon: 'bag-fill' },
  { value: 'refund_only', label: '仅退款', icon: 'rmb-circle' },
]

const loading = ref(true)
const loadFailed = ref(false)
const loadErrorText = ref('订单加载失败')
const aftersaleType = ref('refund_return')
const reasonCode = ref('')
const description = ref('')
const images = ref([])
const submitting = ref(false)
const reasons = ref([])
const orderDetail = ref(null)
let orderId = ''

const orderItems = computed(() => orderDetail.value?.items || [])
const totalAmount = computed(() => orderDetail.value?.totalAmount || 0)
const reasonText = computed(() => {
  const hit = reasons.value.find((r) => r.code === reasonCode.value)
  return hit?.text || ''
})
const showForm = computed(() => !loading.value && !loadFailed.value)

onLoad(async ({ orderId: id }) => {
  if (!id) {
    loading.value = false
    loadFailed.value = true
    loadErrorText.value = '缺少订单号，无法申请售后'
    return
  }
  orderId = id
  try {
    const [orderRes, reasonRes] = await Promise.all([
      apiOrderDetail(id),
      apiAftersaleReasons(),
    ])
    if (orderRes.code === 0 && orderRes.data) {
      orderDetail.value = mapOrderDetail(orderRes.data)
      if (!orderItems.value.length) {
        loadFailed.value = true
        loadErrorText.value = '订单信息不完整'
      }
    } else {
      loadFailed.value = true
      loadErrorText.value = orderRes.msg || '订单加载失败'
    }
    if (reasonRes.code === 0) {
      reasons.value = (reasonRes.data || []).map((r) => ({
        code: r.code || r.value,
        text: r.name || r.label || r.text,
      }))
    }
  } catch (e) {
    loadFailed.value = true
    loadErrorText.value = '加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
})

const goBack = () => uni.navigateBack()

const addImg = async () => {
  try {
    const res = await chooseAndUploadImages(3 - images.value.length)
    images.value = [...images.value, ...res].slice(0, 3)
  } catch (e) {}
}

const removeImg = (i) => images.value.splice(i, 1)

const submit = async () => {
  if (!reasonCode.value) return showToast('请选择售后原因')
  if (!description.value.trim()) return showToast('请输入问题描述')
  submitting.value = true
  try {
    const res = await apiSubmitAftersale({
      orderId,
      aftersaleType: aftersaleType.value,
      reason: reasonText.value,
      description: description.value,
      images: images.value,
    })
    if (res.code === 0) {
      showToast('申请成功，等待审核', 'success')
      const aftersaleId = res.data?.id || res.data?.aftersaleId || ''
      setTimeout(() => {
        if (aftersaleId) {
          uni.redirectTo({ url: `/pages/aftersale/progress?id=${aftersaleId}` })
        } else {
          uni.navigateBack()
        }
      }, 800)
    } else {
      showToast(res.msg || '提交失败')
    }
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.page-container {
  min-height: 100vh;
  box-sizing: border-box;
}

.load-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  padding: $sqx-gap-page;
}

.form-body {
  padding: 16rpx $sqx-gap-page $sqx-gap-page;
  display: flex;
  flex-direction: column;
  gap: $sqx-gap-section;
  box-sizing: border-box;
}

.section-card {
  margin: 0;
  width: 100%;
  box-sizing: border-box;
}

.block-title {
  font-size: 28rpx;
  font-weight: bold;
  color: $sqx-text-primary;
  margin-bottom: 16rpx;
  line-height: 1.4;
}

.required-mark {
  color: $sqx-danger;
  margin-left: 4rpx;
  font-weight: normal;
}

.hint {
  font-size: 26rpx;
  color: $sqx-text-placeholder;
  font-weight: normal;
}

.order-no-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 16rpx;
  margin-bottom: 16rpx;
  border-bottom: 1rpx solid $sqx-border;
}

.order-no-label {
  font-size: 28rpx;
  color: $sqx-text-secondary;
}

.order-no-val {
  font-size: 28rpx;
  color: $sqx-text-body;
}

.order-item {
  display: flex;
  gap: 16rpx;
  padding: 16rpx 0;
  border-bottom: 1rpx solid $sqx-border;

  &:last-of-type {
    border-bottom: none;
  }
}

.item-img {
  width: 120rpx;
  height: 120rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
  overflow: hidden;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-name {
  font-size: 26rpx;
  font-weight: bold;
  color: $sqx-text-primary;
  margin-bottom: 8rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.item-sku {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  margin-bottom: 12rpx;
}

.item-pq {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.item-price {
  font-size: 28rpx;
  font-weight: bold;
  color: $sqx-orange;
}

.item-qty {
  font-size: 28rpx;
  color: $sqx-text-secondary;
}

.total-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 20rpx;
  margin-top: 12rpx;
  border-top: 1rpx solid $sqx-border;
}

.total-label {
  font-size: 26rpx;
  font-weight: bold;
  color: $sqx-text-body;
}

.total-price {
  font-size: 36rpx;
  font-weight: bold;
  color: $sqx-orange;
}

.type-row {
  display: flex;
  gap: 24rpx;
}

.type-item {
  flex: 1;
  border: 2rpx solid $sqx-border;
  border-radius: $sqx-radius-md;
  padding: 20rpx 24rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10rpx;
  font-size: 26rpx;
  color: $sqx-text-secondary;
  transition: border-color 0.2s, background 0.2s, color 0.2s;

  &--active {
    border-color: $sqx-brand;
    background: $sqx-brand-light;
    color: $sqx-brand;
    font-weight: bold;
  }
}

.reason-group {
  :deep(.u-radio) {
    padding: 24rpx 0;
    border-bottom: 1rpx solid $sqx-border;

    &:last-child {
      border-bottom: none;
      padding-bottom: 0;
    }

    &:first-child {
      padding-top: 0;
    }
  }

  :deep(.u-radio__text) {
    font-size: 26rpx;
    color: $sqx-text-body;
    line-height: 1.5;
  }
}

.reason-empty {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  padding: 16rpx 0;
}

.desc-textarea {
  background: $sqx-bg-page;
  border: 2rpx solid $sqx-border;
  border-radius: $sqx-radius-md;
  padding: 16rpx;
  box-sizing: border-box;

  :deep(.u-textarea__field) {
    font-size: 26rpx;
    color: $sqx-text-body;
    line-height: 1.6;
  }

  :deep(.u-textarea__count) {
    font-size: 26rpx;
    color: $sqx-text-secondary;
  }
}

.img-list {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
  margin-top: 8rpx;
}

.img-item {
  position: relative;
}

.img-thumb {
  width: 160rpx;
  height: 160rpx;
  border-radius: $sqx-radius-md;
  overflow: hidden;
}

.img-del {
  position: absolute;
  top: -12rpx;
  right: -12rpx;
  width: 36rpx;
  height: 36rpx;
  background: $sqx-danger;
  border-radius: 18rpx;
  color: #fff;
  font-size: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.img-add {
  width: 160rpx;
  height: 160rpx;
  border-radius: $sqx-radius-md;
  border: 2rpx dashed $sqx-divider;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  background: $sqx-bg-page;
}

.img-add-text {
  font-size: 26rpx;
  color: $sqx-text-placeholder;
}

.footer-placeholder {
  height: calc(128rpx + constant(safe-area-inset-bottom));
  height: calc(128rpx + env(safe-area-inset-bottom));
  flex-shrink: 0;
}

.has-fixed-footer {
  padding-bottom: 0;
}

.btn-primary.disabled {
  opacity: 0.6;
}
</style>

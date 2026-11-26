<template>
  <view class="recharge-page">
    <sqx-nav-bar title="充值" />

    <view class="hero-card">
      <text class="hero-card__label">账户充值</text>
      <view class="hero-card__amount-row">
        <text class="hero-card__currency">¥</text>
        <text class="hero-card__amount">{{ formatPrice(balance) }}</text>
      </view>
      <text class="hero-card__tip">充值后可用于咨询订单余额支付，支付成功后实时到账。</text>
    </view>

    <view class="panel">
      <text class="panel__title">充值金额</text>
      <view class="amount-field">
        <text class="amount-field__yen">¥</text>
        <input
          v-model="amount"
          class="amount-field__input"
          type="digit"
          placeholder="请输入充值金额"
          placeholder-class="amount-ph"
        />
      </view>
      <view class="quick-row">
        <view
          v-for="n in quickAmounts"
          :key="n"
          class="quick-chip"
          :class="{ 'is-active': Number(amount) === n }"
          @click="pickAmount(n)"
        >¥{{ n }}</view>
      </view>
      <text class="panel__hint">单次充值 ¥1 ~ ¥5000</text>
    </view>

    <view class="panel">
      <text class="panel__title">支付方式</text>
      <view
        v-for="m in payMethods"
        :key="m.value"
        class="pay-item"
        :class="{ 'is-active': payChannel === m.value }"
        @click="payChannel = m.value"
      >
        <view class="pay-item__icon" :style="{ background: m.bg }">
          <sqx-uicon :name="m.icon" :color="m.color" size="22" />
        </view>
        <view class="pay-item__main">
          <text class="pay-item__name">{{ m.name }}</text>
          <text class="pay-item__desc">{{ m.desc }}</text>
        </view>
        <u-icon
          :name="payChannel === m.value ? 'checkmark-circle-fill' : 'checkmark-circle'"
          :color="payChannel === m.value ? 'var(--sqx-brand)' : '#ddd'"
          size="22"
        />
      </view>
    </view>

    <view class="footer-safe">
      <view
        class="submit-btn"
        :class="{ 'is-disabled': submitting || !canSubmit }"
        @click="onSubmit"
      >{{ submitting ? '拉起支付...' : '确认充值' }}</view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { apiWalletBalance, apiWalletRecharge } from '@/api/index.js'
import { formatPrice, showToast, checkLogin } from '@/utils/index.js'
import { showApiError } from '@/common/mock.js'
import { requestWxPay, requestAliPay, listRechargePayMethods } from '@/utils/pay.js'
import SqxUicon from '@/components/sqx-uicon/sqx-uicon.vue'

const balance = ref(0)
const amount = ref('')
const submitting = ref(false)
const quickAmounts = [50, 100, 200, 500]

/** 充值：微信内置/小程序→微信；普通 H5→支付宝；APP→微信+支付宝（不可用零钱） */
const payMethods = computed(() => listRechargePayMethods())

const payChannel = ref(payMethods.value[0]?.value || 'alipay')

const canSubmit = computed(() => {
  const n = Number(amount.value)
  return n >= 1 && n <= 5000
})

function pickAmount(n) {
  amount.value = String(n)
}

async function loadBalance() {
  const res = await apiWalletBalance()
  if (res?.code === 0) balance.value = Number(res.data?.amount) || 0
}

async function onSubmit() {
  if (submitting.value || !canSubmit.value) {
    if (!canSubmit.value) showToast('请输入 1~5000 元充值金额')
    return
  }
  submitting.value = true
  try {
    const res = await apiWalletRecharge(Number(amount.value), payChannel.value)
    if (res?.code !== 0) {
      showApiError(res?.msg || '创建充值单失败')
      return
    }
    const orderId = res.data?.orderId
    const channel = res.data?.payChannel || payChannel.value
    if (!orderId) {
      showToast('未返回支付订单号')
      return
    }
    const successUrl = '/pages/wallet/index'
    if (channel === 'wxpay' || channel === 'wx') {
      await requestWxPay(orderId, { successUrl, cancelUrl: '/pages/wallet/recharge' })
    } else {
      await requestAliPay(orderId, {
        successUrl,
        returnUrl: typeof window !== 'undefined'
          ? `${window.location.origin}/#/pages/wallet/index`
          : '',
      })
    }
  } catch (e) {
    showApiError(e?.msg || '充值失败')
  } finally {
    submitting.value = false
  }
}

onShow(() => {
  if (!checkLogin()) return
  loadBalance()
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.recharge-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  padding: 24rpx 24rpx 180rpx;
  box-sizing: border-box;
}

.hero-card {
  background: $sqx-brand-gradient;
  border-radius: 28rpx;
  padding: 36rpx 32rpx;
  color: #fff;
  box-shadow: 0 14rpx 36rpx rgba(29, 185, 84, 0.25);
}

.hero-card__label {
  font-size: 26rpx;
  opacity: 0.9;
}

.hero-card__amount-row {
  display: flex;
  align-items: baseline;
  gap: 6rpx;
  margin-top: 10rpx;
}

.hero-card__currency {
  font-size: 34rpx;
  font-weight: 600;
}

.hero-card__amount {
  font-size: 60rpx;
  font-weight: 700;
  line-height: 1.1;
}

.hero-card__tip {
  display: block;
  margin-top: 18rpx;
  font-size: 22rpx;
  opacity: 0.8;
  line-height: 1.5;
}

.panel {
  margin-top: 24rpx;
  background: #fff;
  border-radius: 24rpx;
  padding: 28rpx 28rpx 24rpx;
}

.panel__title {
  display: block;
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  margin-bottom: 20rpx;
}

.amount-field {
  display: flex;
  align-items: center;
  background: #f5f7f9;
  border-radius: 16rpx;
  padding: 0 24rpx;
  height: 96rpx;
}

.amount-field__yen {
  font-size: 40rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  margin-right: 12rpx;
}

.amount-field__input {
  flex: 1;
  height: 96rpx;
  font-size: 36rpx;
  font-weight: 600;
  color: $sqx-text-primary;
}

.amount-ph {
  color: $sqx-text-placeholder;
  font-weight: 400;
  font-size: 30rpx;
}

.quick-row {
  display: flex;
  gap: 16rpx;
  margin-top: 20rpx;
}

.quick-chip {
  flex: 1;
  height: 68rpx;
  border-radius: 14rpx;
  background: #f5f7f9;
  color: $sqx-text-body;
  font-size: 26rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;

  &.is-active {
    background: $sqx-brand-light;
    color: $sqx-brand-dark;
    box-shadow: inset 0 0 0 2rpx $sqx-brand;
  }
}

.panel__hint {
  display: block;
  margin-top: 16rpx;
  font-size: 22rpx;
  color: $sqx-text-secondary;
}

.pay-item {
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 22rpx 20rpx;
  border-radius: 18rpx;
  background: #f8faf9;
  margin-bottom: 16rpx;
  box-shadow: inset 0 0 0 2rpx transparent;

  &.is-active {
    background: $sqx-brand-light;
    box-shadow: inset 0 0 0 2rpx rgba(29, 185, 84, 0.45);
  }

  &:last-child {
    margin-bottom: 0;
  }
}

.pay-item__icon {
  width: 72rpx;
  height: 72rpx;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.pay-item__main {
  flex: 1;
  min-width: 0;
}

.pay-item__name {
  display: block;
  font-size: 30rpx;
  font-weight: 600;
  color: $sqx-text-primary;
}

.pay-item__desc {
  display: block;
  margin-top: 6rpx;
  font-size: 22rpx;
  color: $sqx-text-secondary;
}

.footer-safe {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 20rpx 32rpx calc(20rpx + env(safe-area-inset-bottom));
  background: linear-gradient(180deg, rgba(245, 247, 249, 0), #f5f7f9 28%);
}

.submit-btn {
  height: 96rpx;
  border-radius: 999rpx;
  background: $sqx-brand-gradient;
  color: #fff;
  font-size: 32rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 12rpx 28rpx rgba(29, 185, 84, 0.35);

  &.is-disabled {
    opacity: 0.5;
  }

  &:active:not(.is-disabled) {
    opacity: 0.9;
  }
}
</style>

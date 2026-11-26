<template>
  <view class="withdraw-page">
    <sqx-nav-bar title="提现" />

    <view class="hero-card">
      <text class="hero-card__label">零钱提现</text>
      <view class="hero-card__amount-row">
        <text class="hero-card__currency">¥</text>
        <text class="hero-card__amount">{{ formatPrice(balance) }}</text>
      </view>
      <text class="hero-card__tip">提现需审核，通过后打款至选定收款账户</text>
    </view>

    <view class="panel">
      <view class="panel__head">
        <text class="panel__title">提现方式</text>
        <text class="panel__link" @click="openBind">管理收款账户</text>
      </view>
      <view class="channel-row">
        <view
          v-for="c in channels"
          :key="c.type"
          class="channel-chip"
          :class="{ 'is-active': accountType === c.type }"
          @click="switchChannel(c.type)"
        >
          <sqx-uicon :name="c.icon" :color="c.color" size="20" />
          <text>{{ c.name }}</text>
        </view>
      </view>
      <view class="bind-row">
        <template v-if="accountType === 2">
          <view v-if="currentAccount?.qrCode" class="bind-row__qr">
            <image class="bind-row__qr-img" :src="currentAccount.qrCode" mode="aspectFill" />
            <text class="bind-row__ok">已上传微信收款码</text>
          </view>
          <text v-else class="bind-row__warn">
            尚未上传微信收款二维码，
            <text class="bind-row__link" @click="openBind">去上传</text>
          </text>
        </template>
        <template v-else>
          <text v-if="currentAccount?.accountNumber" class="bind-row__ok">
            已绑定 {{ maskAccount(currentAccount.accountNumber) }}
          </text>
          <text v-else class="bind-row__warn">
            尚未绑定支付宝收款账户，
            <text class="bind-row__link" @click="openBind">去绑定</text>
          </text>
        </template>
      </view>
    </view>

    <view class="panel">
      <text class="panel__title">提现金额</text>
      <view class="amount-field">
        <text class="amount-field__yen">¥</text>
        <input
          v-model="amount"
          class="amount-field__input"
          type="digit"
          placeholder="请输入提现金额"
          placeholder-class="amount-ph"
        />
      </view>
      <view class="meta-row">
        <text class="meta-row__left">单次提现 ¥{{ minAmount }} ~ ¥{{ maxAmount }}</text>
        <text class="meta-row__all" @click="fillAll">全部提现</text>
      </view>
      <text class="fee-line">手续费 {{ feeRateText }}，实际到账 ¥{{ actualAmountText }}</text>
      <text class="panel__hint">提交后进入审核，通过后打款到收款账户</text>
    </view>

    <view class="footer-safe">
      <view
        class="submit-btn"
        :class="{ 'is-disabled': submitting || !canSubmit }"
        @click="onSubmit"
      >{{ submitting ? '提交中...' : '提交提现申请' }}</view>
    </view>

    <u-popup :show="bindShow" mode="bottom" round="16" @close="bindShow = false">
      <view class="bind-sheet">
        <text class="bind-sheet__title">
          {{ accountType === 2 ? '上传微信收款二维码' : '绑定支付宝收款账户' }}
        </text>

        <template v-if="accountType === 2">
          <view class="qr-upload" @click="pickQr">
            <image v-if="bindForm.qrCode" class="qr-upload__img" :src="bindForm.qrCode" mode="aspectFit" />
            <view v-else class="qr-upload__empty">
              <u-icon name="camera-fill" size="36" color="#bbb" />
              <text class="qr-upload__tip">点击上传微信收款码截图</text>
            </view>
          </view>
          <text class="qr-upload__hint">请上传本人微信「收款码」清晰截图，用于提现打款</text>
        </template>

        <template v-else>
          <view class="bind-field">
            <text class="bind-field__label">账户名称</text>
            <input v-model="bindForm.accountName" class="bind-field__input" placeholder="如：真实姓名" />
          </view>
          <view class="bind-field">
            <text class="bind-field__label">支付宝账号</text>
            <input v-model="bindForm.accountNumber" class="bind-field__input" placeholder="手机号 / 邮箱" />
          </view>
        </template>

        <view class="bind-sheet__btn" @click="saveBind">保存</view>
      </view>
    </u-popup>
  </view>
</template>

<script setup>
import { ref, computed, reactive } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import {
  apiWalletBalance,
  apiWalletWithdraw,
  apiWithdrawalAccount,
  apiSaveWithdrawalAccount,
} from '@/api/index.js'
import { formatPrice, showToast, checkLogin, chooseAndUploadImages } from '@/utils/index.js'
import { showApiError } from '@/common/mock.js'
import SqxUicon from '@/components/sqx-uicon/sqx-uicon.vue'

const balance = ref(0)
const amount = ref('')
const accountType = ref(1)
const accounts = reactive({ 1: null, 2: null })
const submitting = ref(false)
const bindShow = ref(false)
const bindForm = reactive({ accountName: '', accountNumber: '', qrCode: '' })
const minAmount = 10
const maxAmount = 5000
const feeRate = 0.01

const channels = [
  { type: 1, name: '支付宝', icon: 'zhifubao-circle-fill', color: '#1677FF' },
  { type: 2, name: '微信收款', icon: 'weixin-circle-fill', color: '#07C160' },
]

const currentAccount = computed(() => accounts[accountType.value])
const feeRateText = computed(() => `${Math.round(feeRate * 100)}%`)

const actualAmountText = computed(() => {
  const n = Number(amount.value)
  if (!n || n <= 0) return '0.00'
  const fee = Math.round(n * feeRate * 100) / 100
  return formatPrice(Math.max(0, n - fee))
})

const channelBound = computed(() => {
  const cur = currentAccount.value
  if (!cur) return false
  if (accountType.value === 2) return !!cur.qrCode
  return !!(cur.accountName && cur.accountNumber)
})

const canSubmit = computed(() => {
  const n = Number(amount.value)
  return channelBound.value && n >= minAmount && n <= maxAmount && n <= balance.value
})

function maskAccount(no) {
  const s = String(no || '')
  if (s.length <= 4) return s || '--'
  return `${s.slice(0, 2)}****${s.slice(-2)}`
}

function switchChannel(type) {
  accountType.value = type
}

function fillAll() {
  const v = Math.min(balance.value, maxAmount)
  amount.value = v > 0 ? String(v) : ''
}

function openBind() {
  const cur = currentAccount.value
  bindForm.accountName = cur?.accountName || ''
  bindForm.accountNumber = cur?.accountNumber || ''
  bindForm.qrCode = cur?.qrCode || ''
  bindShow.value = true
}

async function pickQr() {
  try {
    const urls = await chooseAndUploadImages(1)
    if (urls?.length) bindForm.qrCode = urls[0]
  } catch (e) {
    /* chooseAndUploadImages 已 toast */
  }
}

async function loadAccounts() {
  const [a1, a2] = await Promise.all([
    apiWithdrawalAccount(1),
    apiWithdrawalAccount(2),
  ])
  accounts[1] = a1?.code === 0 ? a1.data || null : null
  accounts[2] = a2?.code === 0 ? a2.data || null : null
}

async function loadBalance() {
  const res = await apiWalletBalance()
  if (res?.code === 0) balance.value = Number(res.data?.amount) || 0
}

async function saveBind() {
  if (accountType.value === 2) {
    if (!bindForm.qrCode) return showToast('请上传微信收款二维码')
  } else if (!bindForm.accountName.trim() || !bindForm.accountNumber.trim()) {
    return showToast('请填写完整账户信息')
  }
  const payload = {
    type: accountType.value,
    accountName: bindForm.accountName.trim() || (accountType.value === 2 ? '微信收款码' : ''),
    accountNumber: bindForm.accountNumber.trim() || (accountType.value === 2 ? 'qrcode' : ''),
    qrCode: accountType.value === 2 ? bindForm.qrCode : '',
  }
  const res = await apiSaveWithdrawalAccount(payload)
  if (res?.code !== 0) return showApiError(res?.msg || '绑定失败')
  showToast('保存成功', 'success')
  bindShow.value = false
  await loadAccounts()
}

async function onSubmit() {
  if (submitting.value) return
  if (!channelBound.value) {
    return showToast(accountType.value === 2 ? '请先上传微信收款二维码' : '请先绑定收款账户')
  }
  const n = Number(amount.value)
  if (!n || n < minAmount) return showToast(`单次提现不少于 ¥${minAmount}`)
  if (n > maxAmount) return showToast(`单次提现不超过 ¥${maxAmount}`)
  if (n > balance.value) return showToast('超出可用余额')

  submitting.value = true
  try {
    const res = await apiWalletWithdraw(n, accountType.value)
    if (res?.code !== 0) {
      showApiError(res?.msg || '提现失败')
      return
    }
    showToast('已提交提现申请', 'success')
    setTimeout(() => uni.navigateBack(), 500)
  } catch (e) {
    showApiError('提现失败')
  } finally {
    submitting.value = false
  }
}

onShow(async () => {
  if (!checkLogin()) return
  await Promise.all([loadBalance(), loadAccounts()])
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.withdraw-page {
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

.hero-card__label { font-size: 26rpx; opacity: 0.9; }
.hero-card__amount-row {
  display: flex;
  align-items: baseline;
  gap: 6rpx;
  margin-top: 10rpx;
}
.hero-card__currency { font-size: 34rpx; font-weight: 600; }
.hero-card__amount { font-size: 60rpx; font-weight: 700; line-height: 1.1; }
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
  padding: 28rpx;
}

.panel__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.panel__title {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
}

.panel__link {
  font-size: 24rpx;
  color: $sqx-brand;
  font-weight: 600;
}

.channel-row {
  display: flex;
  gap: 16rpx;
}

.channel-chip {
  flex: 1;
  height: 80rpx;
  border-radius: 16rpx;
  background: #f5f7f9;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
  font-size: 28rpx;
  font-weight: 600;
  color: $sqx-text-body;

  &.is-active {
    background: $sqx-brand-light;
    color: $sqx-brand-dark;
    box-shadow: inset 0 0 0 2rpx $sqx-brand;
  }
}

.bind-row {
  margin-top: 18rpx;
  font-size: 24rpx;
}

.bind-row__qr {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.bind-row__qr-img {
  width: 72rpx;
  height: 72rpx;
  border-radius: 12rpx;
  background: #f5f7f9;
}

.bind-row__ok { color: $sqx-text-secondary; }
.bind-row__warn { color: $sqx-text-secondary; }
.bind-row__link { color: $sqx-brand; font-weight: 600; }

.amount-field {
  display: flex;
  align-items: center;
  background: #f5f7f9;
  border-radius: 16rpx;
  padding: 0 24rpx;
  height: 96rpx;
  margin-top: 8rpx;
}

.amount-field__yen {
  font-size: 40rpx;
  font-weight: 700;
  margin-right: 12rpx;
}

.amount-field__input {
  flex: 1;
  height: 96rpx;
  font-size: 36rpx;
  font-weight: 600;
}

.amount-ph {
  color: $sqx-text-placeholder;
  font-weight: 400;
  font-size: 30rpx;
}

.meta-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16rpx;
}

.meta-row__left {
  font-size: 22rpx;
  color: $sqx-text-secondary;
}

.meta-row__all {
  font-size: 24rpx;
  color: $sqx-brand;
  font-weight: 600;
}

.fee-line {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  color: $sqx-text-secondary;
}

.panel__hint {
  display: block;
  margin-top: 12rpx;
  font-size: 22rpx;
  color: $sqx-text-placeholder;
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

  &.is-disabled { opacity: 0.5; }
  &:active:not(.is-disabled) { opacity: 0.9; }
}

.bind-sheet {
  padding: 32rpx 32rpx calc(32rpx + env(safe-area-inset-bottom));
}

.bind-sheet__title {
  display: block;
  text-align: center;
  font-size: 32rpx;
  font-weight: 700;
  margin-bottom: 28rpx;
}

.qr-upload {
  height: 360rpx;
  border-radius: 20rpx;
  background: #f5f7f9;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.qr-upload__img {
  width: 100%;
  height: 100%;
}

.qr-upload__empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
}

.qr-upload__tip {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.qr-upload__hint {
  display: block;
  margin-top: 16rpx;
  font-size: 22rpx;
  color: $sqx-text-placeholder;
  line-height: 1.5;
}

.bind-field { margin-bottom: 20rpx; }
.bind-field__label {
  display: block;
  font-size: 24rpx;
  color: $sqx-text-secondary;
  margin-bottom: 10rpx;
}
.bind-field__input {
  height: 84rpx;
  background: #f5f7f9;
  border-radius: 14rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
}

.bind-sheet__btn {
  margin-top: 12rpx;
  height: 88rpx;
  border-radius: 999rpx;
  background: $sqx-brand;
  color: #fff;
  font-size: 30rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>

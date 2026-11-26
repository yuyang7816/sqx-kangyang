<template>
  <view class="withdraw-page">
  <sqx-nav-bar title="提现" />

    <view v-if="loading" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载中...</text>
    </view>

    <template v-else>
      <!-- mustHave: 提现记录入口 -->
      <view class="block-records-entry">
        <text class="records-entry__link" @click="openRecords">提现记录</text>
        <u-icon name="arrow-right" color="var(--sqx-brand)" size="28" />
      </view>

      <!-- block: balance · amount-display · 对齐 distribution/index income-card -->
      <view class="block-balance">
        <view class="amount-display">
          <text class="amount-display__label">可提现金额（元）</text>
          <text class="amount-display__value">{{ formatPrice(availableAmount) }}</text>
        </view>
      </view>

      <view class="form-cards">
        <!-- block: amount-input · input-group -->
        <sqx-card padding="lg" :radius="20" margin="0" class="block-amount-input">
        <view class="input-group">
          <view class="input-label">提现金额</view>
          <view class="amount-input-row">
            <text class="amount-input-row__currency">¥</text>
            <input
              v-model="amount"
              type="digit"
              placeholder="请输入提现金额"
              class="amount-input-row__field"
              @input="validateAmount"
            />
            <text class="amount-input-row__all" @click="fillAll">全部提现</text>
          </view>
          <text class="amount-input-row__tips">单次提现 ≥ 1 元，T+1 到账，手续费 0%</text>
        </view>
        </sqx-card>

        <!-- block: bank-info · card -->
        <sqx-card padding="lg" :radius="20" margin="0" class="block-bank-info">
        <view class="bank-info">
          <view class="bank-info__header">
            <u-icon name="account-fill" color="var(--sqx-brand)" size="36" />
            <text class="bank-info__title">收款账户</text>
          </view>
          <view class="bank-info__row">
            <text class="bank-info__label">收款方式</text>
            <text class="bank-info__value">{{ bankName }}</text>
          </view>
          <view class="bank-info__divider" />
          <view class="bank-info__row">
            <text class="bank-info__label">账号</text>
            <text class="bank-info__value">{{ accountNo }}</text>
          </view>
        </view>
        </sqx-card>
      </view>
    </template>

    <view class="bottom-spacer" />

    <!-- block: submit · fixed-bottom primary-button -->
    <view class="footer-bar">
      <view
        :class="['btn-primary', submitting ? 'disabled' : '']"
        @click="doWithdraw"
      >
        {{ submitting ? '提交中...' : '申请提现' }}
      </view>
    </view>

    <!-- 提现记录弹层 -->
    <u-popup
      :show="recordsVisible"
      mode="bottom"
      round="24"
      :safeAreaInsetBottom="true"
      @close="recordsVisible = false"
    >
      <view class="records-popup">
        <view class="records-popup__header">
          <text class="records-popup__title">提现记录</text>
          <u-icon name="close" size="40" color="#999" @click="recordsVisible = false" />
        </view>
        <scroll-view
          scroll-y
          class="records-popup__scroll"
          @scrolltolower="loadMoreRecords"
        >
          <view v-if="recordsLoading && records.length === 0" class="records-popup__loading">
            <u-loading-icon size="40" color="var(--sqx-brand)" />
          </view>
          <view v-else-if="records.length === 0" class="records-popup__empty">
            <sqx-empty use-uicon icon="rmb-circle" text="暂无提现记录" />
          </view>
          <view v-else class="records-list">
            <view v-for="item in records" :key="item.id" class="records-item">
              <view class="records-item__main">
                <text class="records-item__amount">-¥{{ formatPrice(item.amount) }}</text>
                <sqx-tag
                  :text="recordStatusText(item.status)"
                  :type="recordStatusType(item.status)"
                  size="md"
                />
              </view>
              <text class="records-item__time">{{ item.createTime || '' }}</text>
              <text v-if="item.reason" class="records-item__reason">{{ item.reason }}</text>
            </view>
            <view v-if="recordsNoMore" class="records-popup__nomore">没有更多了</view>
          </view>
        </scroll-view>
      </view>
    </u-popup>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onPullDownRefresh } from '@dcloudio/uni-app'
import {
  apiDistributionInfo,
  apiWithdraw,
  apiWithdrawRecords,
  apiWithdrawalAccount,
} from '@/api/index.js'
import { formatPrice, showToast, checkRealname, checkLogin } from '@/utils/index.js'
import { showApiError } from '@/common/mock.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'

const loading = ref(true)
const availableAmount = ref(0)
const amount = ref('')
const submitting = ref(false)
const bankName = ref('微信零钱')
const accountNo = ref('未绑定')

const recordsVisible = ref(false)
const records = ref([])
const recordsPage = ref(1)
const recordsLoading = ref(false)
const recordsNoMore = ref(false)

onLoad(async () => {
  if (!checkLogin()) return
  await loadPageData()
  loading.value = false
})

onPullDownRefresh(async () => {
  await loadPageData()
})

async function loadPageData() {
  await withListLoading(async () => {
    try {
      const [infoRes, accountRes] = await Promise.all([
        apiDistributionInfo(),
        apiWithdrawalAccount(2),
      ])
      if (infoRes?.code === 0) {
        availableAmount.value = Number(infoRes.data?.withdrawable) || 0
      } else {
        showApiError(infoRes?.msg || '余额加载失败')
      }
      if (accountRes?.code === 0 && accountRes.data) {
        bankName.value = accountRes.data.accountName || '微信零钱'
        accountNo.value = maskAccountNo(accountRes.data.accountNumber)
      } else {
        bankName.value = '微信零钱'
        accountNo.value = '未绑定'
      }
    } catch (e) {
      showApiError('数据加载失败')
    }
  })
}

function maskAccountNo(no) {
  if (!no) return '未绑定'
  const s = String(no)
  if (s.length <= 4) return s
  return `**** **** ${s.slice(-4)}`
}

const validateAmount = () => {
  const v = Number(amount.value)
  if (v > availableAmount.value) amount.value = String(availableAmount.value)
}

const fillAll = () => {
  if (availableAmount.value > 0) amount.value = String(availableAmount.value)
}

const doWithdraw = async () => {
  if (submitting.value) return
  if (!checkRealname()) return
  const v = Number(amount.value)
  if (!v || v < 1) return showToast('提现金额不能少于1元')
  if (v > availableAmount.value) return showToast('超出可提现余额')

  uni.showModal({
    title: '确认提现',
    content: `是否确认提现 ¥${formatPrice(v)}？`,
    confirmText: '确认提现',
    cancelText: '取消',
    success: async (res) => {
      if (!res.confirm) return
      submitting.value = true
      try {
        const apiRes = await apiWithdraw(v)
        if (apiRes.code === 0) {
          showToast('申请已提交，T+1到账', 'success')
          amount.value = ''
          await loadPageData()
          setTimeout(() => uni.navigateBack(), 1500)
        } else {
          showToast(apiRes.msg || '提现失败')
        }
      } catch (e) {
        showApiError('提现请求失败')
      } finally {
        submitting.value = false
      }
    },
  })
}

function openRecords() {
  recordsVisible.value = true
  loadRecords(true)
}

async function loadRecords(refresh = false) {
  if (recordsLoading.value) return
  if (refresh) {
    recordsPage.value = 1
    recordsNoMore.value = false
    records.value = []
  }
  if (recordsNoMore.value && !refresh) return
  recordsLoading.value = true
  try {
    await withListLoading(async () => {
      const res = await apiWithdrawRecords(recordsPage.value, PAGE_LIMIT)
      const pageData = res?.data
      const list = pageData?.records || pageData?.list || []
      if (refresh) records.value = list
      else records.value.push(...list)
      const total = pageData?.total ?? 0
      const size = pageData?.size ?? PAGE_LIMIT
      if (records.value.length >= total || list.length < size) {
        recordsNoMore.value = true
      } else {
        recordsPage.value += 1
      }
      if (res?.code !== 0) showApiError(res?.msg || '记录加载失败')
    })
  } catch (e) {
    showApiError('记录加载失败')
  } finally {
    recordsLoading.value = false
  }
}

function loadMoreRecords() {
  if (!recordsNoMore.value) loadRecords(false)
}

function recordStatusText(status) {
  const map = { 1: '处理中', 2: '已到账', 3: '已拒绝' }
  return map[status] || '处理中'
}

function recordStatusType(status) {
  if (status === 2) return 'green'
  if (status === 3) return 'red'
  return 'orange'
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.withdraw-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;
  padding-bottom: calc(144rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(144rpx + env(safe-area-inset-bottom));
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

/* mustHave: 提现记录入口 · 对齐 distribution/index 页内间距 */
.block-records-entry {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 4rpx;
  padding: $sqx-gap-page $sqx-gap-page 0;
  box-sizing: border-box;
}

.records-entry__link {
  font-size: 26rpx;
  color: $sqx-brand;
  font-weight: 600;
  transition: opacity 0.2s;

  &:active {
    opacity: 0.75;
  }
}

/* block: balance · amount-display · 对齐 distribution/index income-card 渐变 */
.block-balance {
  padding: 12rpx $sqx-gap-page 0;
  box-sizing: border-box;
}

.amount-display {
  background: $sqx-brand-gradient;
  border-radius: $sqx-radius-xl;
  padding: 40rpx 32rpx 36rpx;
  text-align: center;
  box-shadow: $sqx-shadow-float;
}

.amount-display__label {
  display: block;
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 12rpx;
}

.amount-display__value {
  display: block;
  font-size: 72rpx;
  font-weight: 700;
  color: #fff;
  line-height: 1.1;
}

.form-cards {
  display: flex;
  flex-direction: column;
  gap: $sqx-gap-section;
  padding: $sqx-gap-section $sqx-gap-page 0;
  box-sizing: border-box;
}

/* block: amount-input · 对齐 auth/realname input-group */
.input-group {
  width: 100%;
  box-sizing: border-box;
}

.input-label {
  font-size: 28rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  margin-bottom: 16rpx;
  line-height: 1.4;
}

.amount-input-row {
  display: flex;
  align-items: center;
  border-bottom: 2rpx solid $sqx-brand;
  padding-bottom: 12rpx;
  margin-bottom: 16rpx;
}

.amount-input-row__currency {
  font-size: 40rpx;
  color: $sqx-text-primary;
  margin-right: 8rpx;
  font-weight: 600;
}

.amount-input-row__field {
  flex: 1;
  font-size: 48rpx;
  color: $sqx-text-primary;
  border: none;
  background: transparent;
  min-height: 64rpx;
}

.amount-input-row__all {
  font-size: 26rpx;
  color: $sqx-brand;
  font-weight: 600;
  flex-shrink: 0;
  padding-left: 12rpx;
  transition: opacity 0.2s;

  &:active {
    opacity: 0.75;
  }
}

.amount-input-row__tips {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.5;
}

/* block: bank-info · card */
.bank-info__header {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: $sqx-gap-section;
}

.bank-info__title {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
}

.bank-info__row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 72rpx;
}

.bank-info__label {
  font-size: 28rpx;
  color: $sqx-text-secondary;
  flex-shrink: 0;
}

.bank-info__value {
  font-size: 28rpx;
  color: $sqx-text-body;
  text-align: right;
  flex: 1;
  margin-left: 24rpx;
}

.bank-info__divider {
  height: 1rpx;
  background: $sqx-border;
  margin: 4rpx 0;
}

.bottom-spacer {
  height: 40rpx;
}

.footer-bar {
  box-shadow: $sqx-shadow-footer;
}

.footer-bar .btn-primary {
  transition: opacity 0.2s;

  &:not(.disabled):active {
    opacity: 0.88;
  }
}

.footer-bar .btn-primary.disabled {
  opacity: 0.6;
  background: $sqx-brand;
}

/* 提现记录弹层 */
.records-popup {
  background: $sqx-bg-card;
  border-radius: 24rpx 24rpx 0 0;
  max-height: 70vh;
  display: flex;
  flex-direction: column;
}

.records-popup__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx 32rpx;
  border-bottom: 1rpx solid $sqx-border;
}

.records-popup__title {
  font-size: 32rpx;
  font-weight: 700;
  color: $sqx-text-primary;
}

.records-popup__scroll {
  max-height: calc(70vh - 100rpx);
  padding: 0 32rpx;
  box-sizing: border-box;
}

.records-popup__loading,
.records-popup__empty {
  padding: 60rpx 0;
  display: flex;
  justify-content: center;
}

.records-list {
  padding: 16rpx 0 32rpx;
}

.records-item {
  padding: 24rpx 0;
  border-bottom: 1rpx solid $sqx-border;

  &:last-child {
    border-bottom: none;
  }
}

.records-item__main {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8rpx;
}

.records-item__amount {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-orange;
  line-height: 1.2;
}

.records-item__time {
  display: block;
  font-size: 28rpx;
  color: $sqx-text-secondary;
}

.records-item__reason {
  display: block;
  font-size: 28rpx;
  color: $sqx-danger;
  margin-top: 8rpx;
}

.records-popup__nomore {
  text-align: center;
  font-size: 28rpx;
  color: $sqx-text-secondary;
  padding: 24rpx 0;
}
</style>

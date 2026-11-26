<template>
  <view class="page-container">
  <sqx-nav-bar title="售后进度" />

    <!-- 加载中 -->
    <view class="load-tip" v-if="loading">
      <u-loading-icon text="加载中..." color="var(--sqx-brand)" />
    </view>

    <!-- 加载失败 / 无 id -->
    <view class="load-tip" v-else-if="loadFailed">
      <sqx-empty
        :text="loadErrorText"
        icon="📋"
        btn-text="返回"
        @action="goBack"
      />
    </view>

    <view v-else-if="detail" class="form-body">
      <!-- status-header：状态横幅 -->
      <sqx-card padding="md" class="section-card status-header">
        <view class="status-row">
          <view class="status-icon-wrap">
            <sqx-uicon :name="statusIcon" color="var(--sqx-brand)" size="56" />
          </view>
          <view class="status-info">
            <view class="status-title-row">
              <text class="status-title">{{ statusText }}</text>
              <sqx-tag :text="statusTagText" :type="statusTagType" size="md" />
            </view>
            <text class="status-desc">{{ statusDesc }}</text>
          </view>
        </view>
      </sqx-card>

      <!-- timeline：进度时间轴 -->
      <sqx-card padding="md" class="section-card">
        <view class="block-title">处理进度</view>
        <view class="steps">
          <view
            v-for="(s, i) in stepLabels"
            :key="i"
            class="step-item"
          >
            <view :class="['step-dot', i <= curStep ? 'step-dot--active' : 'step-dot--gray']">
              <u-icon v-if="i < curStep" name="checkmark" color="#fff" size="24" />
              <text v-else class="step-num">{{ i + 1 }}</text>
            </view>
            <text :class="['step-label', i <= curStep ? 'step-label--active' : '']">{{ s }}</text>
            <view
              v-if="i < stepLabels.length - 1"
              :class="['step-line', i < curStep ? 'step-line--active' : '']"
            />
          </view>
        </view>
        <view v-if="timelineNodes.length" class="event-timeline">
          <view
            v-for="(node, i) in timelineNodes"
            :key="i"
            class="event-node"
          >
            <view class="event-line-wrap">
              <view :class="['event-dot', i === 0 ? 'event-dot--active' : '']" />
              <view v-if="i < timelineNodes.length - 1" class="event-line" />
            </view>
            <view class="event-content">
              <text :class="['event-desc', i === 0 ? 'event-desc--active' : '']">{{ node.desc }}</text>
              <text v-if="node.time" class="event-time">{{ node.time }}</text>
            </view>
          </view>
        </view>
      </sqx-card>

      <!-- return-form：退货填单（需退货时显示） -->
      <sqx-card v-if="showReturnForm" padding="md" class="section-card">
        <view class="block-title">填写退货物流</view>
        <view class="form-field">
          <text class="field-label">快递公司</text>
          <picker
            mode="selector"
            :range="expressCompanies"
            :value="expressCompanyIndex"
            @change="onExpressCompanyChange"
          >
            <view class="field-picker">
              <text :class="expressCompany ? 'field-val' : 'field-placeholder'">
                {{ expressCompany || '请选择快递公司' }}
              </text>
              <u-icon name="arrow-right" color="var(--sqx-text-placeholder)" size="28" />
            </view>
          </picker>
        </view>
        <view class="form-field">
          <text class="field-label">物流单号</text>
          <u-input
            v-model="expressNo"
            placeholder="请输入物流单号"
            border="none"
            class="field-input"
          />
        </view>
        <view
          :class="['btn-primary', 'return-submit', submitting ? 'disabled' : '']"
          @click="submitReturn"
        >
          {{ submitting ? '提交中...' : '确认提交' }}
        </view>
      </sqx-card>

      <!-- detail-card：售后详情 -->
      <sqx-card padding="md" class="section-card">
        <view class="block-title">售后详情</view>
        <view class="info-row">
          <text class="info-label">订单号</text>
          <text class="info-val">{{ detail.orderId || '—' }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">售后单号</text>
          <text class="info-val">{{ detail.aftersaleNo || '—' }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">售后类型</text>
          <text class="info-val">{{ typeLabel }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">售后原因</text>
          <text class="info-val">{{ detail.reason || '—' }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">退款金额</text>
          <text class="info-val info-val--amount">{{ amountText }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">申请时间</text>
          <text class="info-val">{{ formatDate(detail.createTime) }}</text>
        </view>
        <view v-if="detail.returnTrackingNo" class="info-row">
          <text class="info-label">退货物流</text>
          <text class="info-val">{{ detail.returnTrackingNo }}</text>
        </view>
        <view v-if="detail.auditRemark" class="info-row info-row--column">
          <text class="info-label">审核备注</text>
          <text class="info-desc">{{ detail.auditRemark }}</text>
        </view>
        <view v-if="detail.description" class="info-row info-row--column">
          <text class="info-label">问题描述</text>
          <text class="info-desc">{{ detail.description }}</text>
        </view>
        <view v-if="detail.images?.length" class="img-list">
          <view
            v-for="(img, i) in detail.images"
            :key="i"
            class="img-thumb"
          >
            <sqx-image :src="img" :urls="detail.images" mode="aspectFill" />
          </view>
        </view>
      </sqx-card>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { apiAftersaleDetail, apiAftersaleExpressCompanies, apiAftersaleFillReturn } from '@/api/index.js'
import { showToast, formatDate } from '@/utils/index.js'
import SqxUicon from '@/components/sqx-uicon/sqx-uicon.vue'

/** 快递公司选项（GET /app/aftersale/expressCompanies，label 供 picker 展示） */
const expressCompanies = ref([])

const loading = ref(true)
const loadFailed = ref(false)
const loadErrorText = ref('售后信息加载失败')
const detail = ref(null)
const expressCompany = ref('')
const expressCompanyIndex = ref(0)
const expressNo = ref('')
const submitting = ref(false)
let aftersaleId = ''

const isReturnType = computed(() => {
  const t = detail.value?.aftersaleType || detail.value?.type
  return t === 'refund_return'
})

const stepLabels = computed(() => {
  if (isReturnType.value) {
    return ['提交申请', '商家审核', '退货寄回', '退款完成']
  }
  return ['提交申请', '商家审核', '退款完成']
})

const curStep = computed(() => {
  const status = detail.value?.status
  if (!status) return 0
  if (status === 'rejected') return 1
  if (isReturnType.value) {
    const map = { applying: 0, approved: 1, returning: 2, refunded: 3 }
    return map[status] ?? 0
  }
  const map = { applying: 0, approved: 1, refunded: 2 }
  return map[status] ?? 0
})

const statusText = computed(() => {
  if (detail.value?.statusName) return detail.value.statusName
  const map = {
    applying: '申请审核中',
    approved: isReturnType.value ? '审核通过，请寄回商品' : '审核通过，退款处理中',
    returning: '退货运输中',
    refunded: '退款已完成',
    rejected: '售后已拒绝',
  }
  return map[detail.value?.status] || '处理中'
})

const statusDesc = computed(() => {
  const status = detail.value?.status
  if (status === 'applying') return '商家将在 1-3 个工作日内完成审核，请耐心等待'
  if (status === 'approved' && isReturnType.value) return '请填写退货物流单号，以便商家确认收货'
  if (status === 'approved') return '商家已同意退款，款项将原路退回'
  if (status === 'returning') return '商家确认收货后将为您办理退款'
  if (status === 'refunded') return '退款已原路返回，请注意查收'
  if (status === 'rejected') return detail.value?.auditRemark || '如有疑问请联系客服'
  return ''
})

const statusIcon = computed(() => {
  const status = detail.value?.status
  if (status === 'refunded') return 'checkmark-circle'
  if (status === 'rejected') return 'close-circle'
  if (status === 'returning') return 'car'
  return 'clock'
})

const statusTagType = computed(() => {
  const status = detail.value?.status
  if (status === 'refunded') return 'green'
  if (status === 'rejected') return 'red'
  if (status === 'approved' || status === 'returning') return 'orange'
  return 'gray'
})

const statusTagText = computed(() => detail.value?.statusName || statusText.value)

const typeLabel = computed(() => {
  const t = detail.value?.aftersaleType || detail.value?.type
  return { refund_return: '退货退款', refund_only: '仅退款' }[t] || '—'
})

const amountText = computed(() => {
  const amt = detail.value?.amount ?? detail.value?.refundAmount
  if (amt != null && amt !== '') return `¥${Number(amt).toFixed(2)}`
  return '待商家确认'
})

const showReturnForm = computed(() => {
  if (!detail.value || !isReturnType.value) return false
  if (detail.value.status !== 'approved') return false
  return !detail.value.returnTrackingNo
})

const timelineNodes = computed(() => {
  if (!detail.value) return []
  const nodes = []
  if (detail.value.createTime) {
    nodes.push({ desc: '提交售后申请', time: formatDate(detail.value.createTime) })
  }
  if (detail.value.auditTime) {
    const auditDesc = detail.value.status === 'rejected'
      ? '商家拒绝售后'
      : '商家审核通过'
    nodes.push({ desc: auditDesc, time: formatDate(detail.value.auditTime) })
  }
  if (detail.value.returnTrackingNo) {
    const company = detail.value.returnExpressCompany
    const tracking = detail.value.returnTrackingNo
    nodes.push({
      desc: company ? `已填写退货物流：${company} ${tracking}` : `已填写退货物流：${tracking}`,
      time: '',
    })
  }
  if (detail.value.status === 'refunded') {
    nodes.push({ desc: '退款已完成', time: '' })
  }
  return nodes.reverse()
})

const loadExpressCompanies = async () => {
  try {
    const res = await apiAftersaleExpressCompanies()
    if (res.code === 0 && Array.isArray(res.data) && res.data.length) {
      expressCompanies.value = res.data.map((item) => item.label || item.name || item.code || '')
    } else {
      expressCompanies.value = []
      showToast(res.msg || '快递公司加载失败')
    }
  } catch (e) {
    expressCompanies.value = []
    showToast('快递公司加载失败')
  }
}

const loadAftersaleDetail = async (showLoading = true) => {
  if (!aftersaleId) return
  if (showLoading) {
    loading.value = true
    loadFailed.value = false
  }
  try {
    const res = await apiAftersaleDetail(aftersaleId)
    if (res.code === 0 && res.data) {
      detail.value = res.data
    } else if (showLoading) {
      loadFailed.value = true
      loadErrorText.value = res.msg || '售后信息加载失败'
    }
  } catch (e) {
    if (showLoading) {
      loadFailed.value = true
      loadErrorText.value = '加载失败，请稍后重试'
    }
  } finally {
    if (showLoading) loading.value = false
  }
}

onLoad(async ({ id }) => {
  loadExpressCompanies()
  if (!id) {
    loading.value = false
    loadFailed.value = true
    loadErrorText.value = '缺少售后单号'
    return
  }
  aftersaleId = id
  await loadAftersaleDetail(true)
})

onShow(() => {
  if (aftersaleId) loadAftersaleDetail(false)
})

const goBack = () => uni.navigateBack()

const onExpressCompanyChange = (e) => {
  const idx = Number(e.detail.value)
  expressCompanyIndex.value = idx
  expressCompany.value = expressCompanies.value[idx] || ''
}

const submitReturn = async () => {
  if (submitting.value) return
  if (!expressCompany.value) return showToast('请选择快递公司')
  if (!expressNo.value.trim()) return showToast('请输入物流单号')
  submitting.value = true
  try {
    const res = await apiAftersaleFillReturn(aftersaleId, expressNo.value.trim(), expressCompany.value)
    if (res.code === 0) {
      showToast('提交成功', 'success')
      await loadAftersaleDetail(false)
    } else {
      showToast(res.msg || '提交失败')
    }
  } catch (e) {
    showToast('提交失败')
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

/* status-header */
.status-row {
  display: flex;
  align-items: flex-start;
  gap: 20rpx;
}

.status-icon-wrap {
  flex-shrink: 0;
  width: 88rpx;
  height: 88rpx;
  border-radius: 44rpx;
  background: $sqx-brand-light;
  display: flex;
  align-items: center;
  justify-content: center;
}

.status-info {
  flex: 1;
  min-width: 0;
}

.status-title-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-bottom: 8rpx;
}

.status-title {
  font-size: 32rpx;
  font-weight: bold;
  color: $sqx-text-primary;
  line-height: 1.3;
}

.status-desc {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.5;
}

/* step-timeline */
.steps {
  display: flex;
  align-items: flex-start;
  padding: 8rpx 0 20rpx;
}

.step-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  position: relative;
}

.step-dot {
  width: 48rpx;
  height: 48rpx;
  border-radius: 24rpx;
  background: $sqx-brand;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1;

  &--gray {
    background: $sqx-divider;
  }
}

.step-num {
  font-size: 26rpx;
  color: #fff;
}

.step-label {
  font-size: 26rpx;
  text-align: center;
  color: $sqx-text-placeholder;
  line-height: 1.3;
  padding: 0 4rpx;

  &--active {
    color: $sqx-brand;
    font-weight: 600;
  }
}

.step-line {
  position: absolute;
  top: 24rpx;
  left: 50%;
  right: -50%;
  height: 4rpx;
  background: $sqx-border;
  z-index: 0;

  &--active {
    background: $sqx-brand;
  }
}

.event-timeline {
  border-top: 1rpx solid $sqx-border;
  padding-top: 20rpx;
}

.event-node {
  display: flex;
  gap: 20rpx;
}

.event-line-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex-shrink: 0;
}

.event-dot {
  width: 20rpx;
  height: 20rpx;
  border-radius: 10rpx;
  margin-top: 8rpx;
  background: $sqx-divider;

  &--active {
    background: $sqx-brand;
  }
}

.event-line {
  width: 2rpx;
  flex: 1;
  background: $sqx-border;
  margin: 8rpx 0;
  min-height: 40rpx;
}

.event-node:last-child .event-content {
  padding-bottom: 0;
}

.event-content {
  flex: 1;
  min-width: 0;
  padding-bottom: 32rpx;
}

.event-desc {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.5;
  display: block;

  &--active {
    color: $sqx-text-body;
    font-weight: 600;
  }
}

.event-time {
  font-size: 26rpx;
  color: $sqx-text-placeholder;
  margin-top: 8rpx;
  display: block;
}

/* return-form */
.form-field {
  margin-bottom: 24rpx;

  &:last-of-type {
    margin-bottom: 0;
  }
}

.field-label {
  font-size: 26rpx;
  color: $sqx-text-body;
  margin-bottom: 12rpx;
  display: block;
}

.field-picker {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: $sqx-bg-page;
  border: 2rpx solid $sqx-border;
  border-radius: $sqx-radius-md;
  padding: 20rpx 24rpx;
  box-sizing: border-box;
}

.field-val {
  font-size: 26rpx;
  color: $sqx-text-body;
}

.field-placeholder {
  font-size: 26rpx;
  color: $sqx-text-placeholder;
}

.field-input {
  background: $sqx-bg-page;
  border: 2rpx solid $sqx-border;
  border-radius: $sqx-radius-md;
  min-height: 88rpx;
  padding: 16rpx 24rpx;
  box-sizing: border-box;

  :deep(.u-input__content__field-wrapper__field) {
    font-size: 26rpx;
    color: $sqx-text-body;
  }
}

.return-submit {
  margin-top: 24rpx;
}

.return-submit.disabled {
  opacity: 0.6;
}

/* detail-card */
.info-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  padding: 16rpx 0;
  border-bottom: 1rpx solid $sqx-border;
  gap: 24rpx;

  &:last-of-type {
    border-bottom: none;
  }

  &--column {
    flex-direction: column;
    gap: 8rpx;
  }
}

.info-label {
  font-size: 28rpx;
  color: $sqx-text-secondary;
  flex-shrink: 0;
}

.info-val {
  font-size: 26rpx;
  color: $sqx-text-body;
  text-align: right;
  word-break: break-word;
  flex: 1;
  min-width: 0;

  &--amount {
    font-size: 28rpx;
    color: $sqx-orange;
    font-weight: bold;
  }
}

.info-desc {
  font-size: 26rpx;
  color: $sqx-text-body;
  line-height: 1.6;
}

.img-list {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
  margin-top: 8rpx;
}

.img-thumb {
  width: 120rpx;
  height: 120rpx;
  border-radius: 12rpx;
  overflow: hidden;
}
</style>

<template>
  <view class="result-page">
  <sqx-nav-bar title="问诊结果" />

    <!-- 加载中 -->
    <view v-if="loading" class="load-tip">
      <u-loading-icon size="60" color="var(--sqx-brand)" />
      <text class="load-tip__text">AI正在分析中，请稍候...</text>
    </view>

    <template v-else>
      <scroll-view scroll-y class="result-scroll">
        <view class="result-body">
          <!-- block: diagnosis · result-card -->
          <view class="block-diagnosis">
            <view class="diagnosis-header">
              <view class="diagnosis-header__left">
                <view class="diagnosis-icon">
                  <u-icon name="checkmark-circle-fill" color="#fff" size="40" />
                </view>
                <text class="diagnosis-label">AI辅助诊断结论</text>
              </view>
              <view class="risk-badge" :class="riskBadgeClass">
                <text class="risk-badge__text">{{ riskLabel }}</text>
              </view>
            </view>
            <text class="diagnosis-text">{{ displayDiagnosis }}</text>
            <view class="reliability">
              <view class="reliability__row">
                <text class="reliability__label">可靠性</text>
                <text class="reliability__num">{{ reliabilityPercent }}%</text>
              </view>
              <u-line-progress
                :percentage="reliabilityPercent"
                activeColor="#FFFFFF"
                inactiveColor="rgba(255,255,255,0.28)"
                :showText="false"
                height="10"
                borderRadius="6"
              />
            </view>
          </view>

          <!-- block: analysis · 症状分析 -->
          <sqx-card
            padding="lg"
            :radius="20"
            margin="0"
            class="block-advice"
          >
            <sqx-section-header title="症状分析" />
            <view class="advice-content">
              <u-parse :content="displayAnalysis" />
            </view>
          </sqx-card>

          <!-- block: advice · card -->
          <sqx-card padding="lg" :radius="20" margin="0" class="block-advice">
            <sqx-section-header title="健康建议" />
            <view class="advice-content">
              <u-parse :content="displayAdvice" />
            </view>
          </sqx-card>

          <!-- block: drugs · drug-list -->
          <sqx-card
            v-if="drugList.length"
            padding="lg"
            :radius="20"
            margin="0"
            class="block-drugs"
          >
            <sqx-section-header title="用药建议" />
            <view class="drug-list">
              <view
                v-for="drug in drugList"
                :key="drug.id || drug.drugCode || drug.name"
                class="drug-item"
                @click="showDrugDetail(drug)"
              >
                <view class="drug-item__info">
                  <text class="drug-item__name">{{ drug.name || drug.drugName }}</text>
                  <text class="drug-item__usage">{{ drug.usage || '用法用量请咨询医生' }}</text>
                </view>
                <u-icon name="info-circle" color="var(--sqx-blue)" size="32" />
              </view>
            </view>
          </sqx-card>

          <view class="bottom-spacer" />
        </view>
      </scroll-view>

      <!-- block: actions · button-group fixed-bottom -->
      <view class="action-bar">
        <view class="action-btn action-btn--outline" @click="goChat">继续咨询</view>
        <view class="action-btn action-btn--primary" @click="bookDoctor">在线预约医生</view>
      </view>
    </template>

    <!-- 药品详情弹窗 -->
    <u-popup v-model:show="showDrugPopup" mode="bottom" :round="20">
      <view class="popup-content">
        <view class="popup-header">
          <text class="popup-title">{{ drugDetail.name || drugDetail.drugName }}</text>
          <u-icon name="close" color="#999" size="40" @click="showDrugPopup = false" />
        </view>
        <view class="drug-detail-content">
          <view class="drug-detail-item">
            <text class="drug-detail-label">药品名称</text>
            <text class="drug-detail-val">{{ drugDetail.name || drugDetail.drugName }}</text>
          </view>
          <view class="drug-detail-item">
            <text class="drug-detail-label">用法用量</text>
            <text class="drug-detail-val">{{ drugDetail.usage || '---' }}</text>
          </view>
          <view class="drug-detail-item">
            <text class="drug-detail-label">适应症</text>
            <text class="drug-detail-val">{{ drugDetail.indication || '---' }}</text>
          </view>
          <view class="drug-detail-item">
            <text class="drug-detail-label">注意事项</text>
            <text class="drug-detail-val">{{ drugDetail.notes || '请遵医嘱使用' }}</text>
          </view>
        </view>
      </view>
    </u-popup>
  </view>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiConsultationDetail, apiDrugDetail } from '@/api/index.js'
import { showToast } from '@/utils/index.js'
import SqxCard from '@/components/sqx-card/sqx-card.vue'
import SqxSectionHeader from '@/components/sqx-section-header/sqx-section-header.vue'

const loading = ref(true)
const detail = reactive({
  diagnosis: '',
  conclusion: '',
  riskLevel: '',
  advice: '',
  analysis: '',
  medications: [],
})
const showDrugPopup = ref(false)
const drugDetail = reactive({})
const consultId = ref('')

const displayDiagnosis = computed(() => {
  return detail.diagnosis || detail.conclusion || '疑似无明显异常，建议定期体检'
})

const displayAdvice = computed(() => {
  return detail.advice || '请保持良好作息，如有不适请及时就医或预约社区医生。'
})

const displayAnalysis = computed(() => {
  return detail.analysis || '已根据您的症状完成初步分析，请结合健康建议持续观察。'
})

const reliabilityPercent = computed(() => {
  const n = Number(detail.reliability)
  if (Number.isNaN(n) || n < 0) return 80
  return Math.min(100, Math.round(n))
})

const drugList = computed(() => detail.medications || [])

const riskLabel = computed(() => {
  const map = { low: '低风险', medium: '中风险', high: '高风险' }
  return map[detail.riskLevel] || '低风险'
})

const riskBadgeClass = computed(() => {
  const level = detail.riskLevel
  if (level === 'low' || level === 'medium' || level === 'high') return `risk-badge--${level}`
  return 'risk-badge--low'
})

const loadDetail = async (id) => {
  loading.value = true
  try {
    const res = await apiConsultationDetail(id)
    if (res.code === 0 && res.data) {
      Object.assign(detail, res.data)
      if (!detail.diagnosis && detail.conclusion) {
        detail.diagnosis = detail.conclusion
      }
    } else {
      showToast(res.msg || '加载失败')
    }
  } catch (e) {
    showToast('网络异常，请重试')
  }
  loading.value = false
}

const showDrugDetail = async (drug) => {
  Object.assign(drugDetail, drug)
  showDrugPopup.value = true
  if (!drug.id) return
  try {
    const res = await apiDrugDetail(drug.id)
    if (res.code === 0) Object.assign(drugDetail, res.data)
  } catch (e) {}
}

const goChat = () => {
  uni.navigateTo({ url: '/pages/consultation/chat' })
}

const bookDoctor = () => {
  const q = consultId.value ? `?consultId=${consultId.value}` : ''
  uni.navigateTo({ url: `/pages/consultation/doctor${q}` })
}

onLoad((opts) => {
  if (opts?.id) {
    consultId.value = opts.id
    loadDetail(opts.id)
  } else if (opts?.mode === 'ai') {
    loading.value = false
    detail.diagnosis = '请先提交症状描述，AI将为您进行智能分析'
    detail.riskLevel = ''
    detail.advice = '请返回问诊页面，填写症状描述后提交。'
  } else {
    loading.value = false
  }
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.result-page {
  height: 100vh;
  min-height: 100vh;
  background: $sqx-bg-page;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.load-tip {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 24rpx;
  min-height: 60vh;

  &__text {
    font-size: 28rpx;
    color: $sqx-text-secondary;
  }
}

.result-scroll {
  flex: 1;
  height: 0;
  min-height: 0;
}

.result-body {
  padding: $sqx-gap-page $sqx-gap-page 0;
  display: flex;
  flex-direction: column;
  gap: $sqx-gap-section;
  box-sizing: border-box;
}

/* block: diagnosis · result-card（对齐 activity/detail cover-status 叠层标签） */
.block-diagnosis {
  padding: 32rpx 28rpx;
  border-radius: $sqx-radius-xl;
  background: $sqx-brand-gradient;
  box-shadow: $sqx-shadow-float;
}

.diagnosis-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  margin-bottom: 24rpx;

  &__left {
    display: flex;
    align-items: center;
    gap: 12rpx;
    flex: 1;
    min-width: 0;
  }
}

.diagnosis-icon {
  width: 72rpx;
  height: 72rpx;
  border-radius: 36rpx;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.diagnosis-label {
  font-size: 26rpx;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.92);
  line-height: 1.3;
}

.risk-badge {
  flex-shrink: 0;
  padding: 4rpx 14rpx;
  border-radius: $sqx-radius-sm;
  background: rgba(255, 255, 255, 0.28);

  &__text {
    font-size: 20rpx;
    font-weight: 700;
    color: #fff;
    line-height: 1.3;
  }

  &--low {
    background: rgba(255, 255, 255, 0.32);
  }

  &--medium {
    background: rgba(255, 107, 0, 0.88);
  }

  &--high {
    background: rgba(255, 68, 68, 0.92);
  }

  &--unknown {
    background: rgba(255, 255, 255, 0.22);
  }
}

.diagnosis-text {
  font-size: 34rpx;
  font-weight: 700;
  color: #fff;
  line-height: 1.5;
  display: block;
  overflow-wrap: anywhere;
  word-break: break-word;
}

.reliability {
  margin-top: 24rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid rgba(255, 255, 255, 0.22);
}

.reliability__row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12rpx;
}

.reliability__label {
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.85);
}

.reliability__num {
  font-size: 26rpx;
  font-weight: 700;
  color: #fff;
}

/* block: advice · 对齐 activity/detail desc-card + consultation/index section */
.block-advice {
  :deep(.sqx-section-header) {
    padding: 0 0 $sqx-gap-section;
  }

  :deep(.sqx-section-header__title) {
    font-size: 30rpx;
  }
}

.advice-content {
  max-width: 100%;
  overflow: hidden;
  overflow-wrap: anywhere;
  word-break: break-word;
  font-size: 26rpx;
  color: $sqx-text-body;
  line-height: 1.7;
}

.advice-content :deep(img),
.advice-content :deep(image) {
  max-width: 100% !important;
  height: auto !important;
}

/* block: drugs · drug-list */
.block-drugs {
  :deep(.sqx-section-header) {
    padding: 0 0 $sqx-gap-section;
  }

  :deep(.sqx-section-header__title) {
    font-size: 30rpx;
  }
}

.drug-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.drug-item {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 20rpx;
  background: $sqx-bg-page;
  border: 2rpx solid $sqx-border;
  border-radius: $sqx-radius-md;
  box-sizing: border-box;
  transition: border-color 0.2s, background 0.2s;

  &:active {
    border-color: rgba(29, 185, 84, 0.35);
    background: rgba(29, 185, 84, 0.04);
  }

  &__info {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 6rpx;
  }

  &__name {
    font-size: 28rpx;
    font-weight: 700;
    color: $sqx-text-primary;
    line-height: 1.3;
  }

  &__usage {
    font-size: 28rpx;
    color: $sqx-text-secondary;
    line-height: 1.4;
  }
}

.bottom-spacer {
  height: calc(136rpx + constant(safe-area-inset-bottom));
  height: calc(136rpx + env(safe-area-inset-bottom));
}

/* block: actions · 对齐 index submit-bar + doctor book-bar */
.action-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 99;
  display: flex;
  gap: 20rpx;
  padding: 20rpx 32rpx;
  padding-bottom: calc(20rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
  background: $sqx-bg-card;
  border-top: 1rpx solid $sqx-border;
  box-shadow: $sqx-shadow-footer;
}

.action-btn {
  flex: 1;
  height: 96rpx;
  border-radius: $sqx-radius-pill;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
  font-weight: 700;
  transition: opacity 0.2s, background 0.2s;

  &--outline {
    border: 2rpx solid $sqx-brand;
    color: $sqx-brand;
    background: $sqx-bg-card;

    &:active {
      background: rgba(29, 185, 84, 0.08);
    }
  }

  &--primary {
    background: $sqx-brand-gradient;
    color: #fff;

    &:active {
      opacity: 0.9;
    }
  }
}

.popup-content {
  padding: 32rpx $sqx-gap-page;
  padding-bottom: calc(32rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(32rpx + env(safe-area-inset-bottom));
}

.popup-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32rpx;
}

.popup-title {
  font-size: 32rpx;
  font-weight: 700;
  color: $sqx-text-primary;
}

.drug-detail-item {
  padding: 16rpx 0;
  border-bottom: 1rpx solid $sqx-border;

  &:last-child {
    border-bottom: none;
    padding-bottom: 0;
  }
}

.drug-detail-label {
  font-size: 28rpx;
  color: $sqx-text-secondary;
  display: block;
  margin-bottom: 6rpx;
}

.drug-detail-val {
  font-size: 28rpx;
  color: $sqx-text-body;
  line-height: 1.5;
}
</style>

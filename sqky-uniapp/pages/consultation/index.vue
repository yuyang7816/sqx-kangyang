<template>
  <view class="page-container consultation-page">
    <sqx-nav-bar title="在线问诊">
      <template v-if="!isStaffUser" #right>
        <view class="nav-mylist-btn" @click.stop="goMyList">我的预约</view>
      </template>
    </sqx-nav-bar>

    <view class="consultation-body">
      <!-- AI 智能问诊 Banner · 对齐原型 22 -->
      <view class="block-hero">
        <view class="hero-card">
          <view class="hero-card__icon-wrap">
            <u-icon name="grid-fill" color="#fff" size="48" />
          </view>
          <text class="hero-card__title">AI智能问诊</text>
          <text class="hero-card__sub">描述症状，获取诊断建议</text>
          <view class="hero-card__btn" @click="goChat">立即咨询</view>
        </view>
      </view>

      <view class="section-block">
        <text class="section-title">常见症状快速选择</text>
        <sqx-tag-grid
          :tags="symptomTags"
          :selected="selectedTagIds"
          multiple
          @toggle="onTagToggle"
        />
      </view>

      <view class="section-block">
        <text class="section-title">症状描述</text>
        <u-textarea
          v-model="description"
          placeholder="请详细描述您的症状、持续时间、既往病史等..."
          placeholder-class="symptom-input__placeholder"
          :maxlength="500"
          count
          border="none"
          :height="200"
          class="symptom-input__area"
        />
      </view>

      <view class="section-block">
        <text class="section-title">历史问诊记录</text>
        <view v-if="historyList.length > 0">
          <view
            v-for="item in historyList"
            :key="item.id"
            class="history-item"
            @click="goResult(item.id)"
          >
            <view class="history-item__top">
              <text class="history-item__date">{{ item.date }}</text>
              <view class="history-item__tag">已诊断</view>
            </view>
            <text class="history-item__symptoms">症状：{{ item.symptoms || item.description || '--' }}</text>
          </view>
        </view>
        <sqx-empty
          v-else-if="!historyLoading"
          compact
          use-uicon
          icon="chat"
          text="暂无问诊记录"
        />
        <view v-if="historyLoading" class="history-loading">
          <u-loading-icon size="28" color="var(--sqx-brand)" />
          <text>加载中...</text>
        </view>
      </view>

      <view class="bottom-spacer" />
    </view>

    <view class="submit-bar">
      <view
        class="submit-btn"
        :class="{ 'submit-btn--disabled': submitting || !canSubmit }"
        @click="submitConsultation"
      >
        <text>立即问诊</text>
      </view>
    </view>

    <!-- AI 分析中：页面中央遮罩，避免底部文案不易看见 -->
    <view v-if="submitting" class="ai-analyzing-mask">
      <view class="ai-analyzing-card">
        <u-loading-icon size="48" color="var(--sqx-brand)" />
        <text class="ai-analyzing-card__title">{{ submitHint }}</text>
        <text class="ai-analyzing-card__sub">请稍候，不要离开本页</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onUnmounted } from 'vue'
import { onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiSymptomTags, apiSubmitConsultation, apiConsultationHistory } from '@/api/index.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import { checkLogin, showToast } from '@/utils/index.js'
import { isServiceStaff } from '@/utils/user.js'
import { useStore } from '@/store/index.js'
import { showApiError } from '@/common/mock.js'
import SqxTagGrid from '@/components/sqx-tag-grid/sqx-tag-grid.vue'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'

const store = useStore()
const isStaffUser = computed(() => isServiceStaff(store.userInfo))
const description = ref('')
const symptomTags = ref([])
const selectedTagIds = ref([])
const historyList = ref([])
const historyLoading = ref(false)
const submitting = ref(false)
const page = ref(1)
const hasMore = ref(true)
const submitHint = ref('AI分析中，请稍候…')

const AI_SUBMIT_HINTS = [
  'AI分析中，请稍候…',
  '正在梳理症状，大约还要几秒…',
  '健康建议生成中，请勿离开…',
  '快好了，请再等一下…',
]
let hintTimer = null
let hintIndex = 0

const startSubmitHints = () => {
  clearSubmitHints()
  hintIndex = 0
  submitHint.value = AI_SUBMIT_HINTS[0]
  hintTimer = setInterval(() => {
    hintIndex = (hintIndex + 1) % AI_SUBMIT_HINTS.length
    submitHint.value = AI_SUBMIT_HINTS[hintIndex]
  }, 4000)
}

const clearSubmitHints = () => {
  if (hintTimer) {
    clearInterval(hintTimer)
    hintTimer = null
  }
}

onUnmounted(() => {
  clearSubmitHints()
})

const canSubmit = computed(() => {
  return selectedTagIds.value.length > 0 || description.value.trim().length > 0
})

const onTagToggle = ({ value }) => {
  const idx = selectedTagIds.value.indexOf(value)
  if (idx >= 0) selectedTagIds.value.splice(idx, 1)
  else selectedTagIds.value.push(value)
}

const buildSymptomText = () => {
  const tagNames = symptomTags.value
    .filter((t) => selectedTagIds.value.includes(t.id))
    .map((t) => t.name)
  const parts = [...tagNames]
  const desc = description.value.trim()
  if (desc) parts.push(desc)
  return parts.join('、')
}

const loadTags = async () => {
  try {
    const res = await apiSymptomTags()
    if (res.code === 0) symptomTags.value = res.data || []
  } catch (e) {
    showApiError('症状标签加载失败')
  }
}

const loadHistory = async (reset = false) => {
  if (historyLoading.value) return
  if (reset) {
    page.value = 1
    hasMore.value = true
  }
  if (!hasMore.value && !reset) return
  historyLoading.value = true
  try {
    await withListLoading(async () => {
      const res = await apiConsultationHistory(page.value, PAGE_LIMIT)
      if (res.code === 0) {
        const list = res.data?.list || []
        if (reset) historyList.value = list
        else historyList.value.push(...list)
        hasMore.value = list.length >= PAGE_LIMIT
        page.value++
      }
    })
  } catch (e) {
    showApiError('历史记录加载失败')
  }
  historyLoading.value = false
}

onReachBottom(() => {
  loadHistory()
})

onPullDownRefresh(async () => {
  await Promise.all([loadTags(), loadHistory(true)])
})

const submitConsultation = async () => {
  if (!checkLogin()) return
  const text = buildSymptomText()
  if (!text) return showToast('请选择症状或描述您的症状')
  if (submitting.value) return
  submitting.value = true
  startSubmitHints()
  try {
    const res = await apiSubmitConsultation({ description: text })
    if (res.code === 0) {
      const id = res.data?.id
      uni.navigateTo({ url: `/pages/consultation/result?id=${id}` })
      description.value = ''
      selectedTagIds.value = []
      loadHistory(true)
    } else {
      showApiError(res.msg || '提交失败，请重试')
    }
  } catch (e) {
    showApiError('网络异常，请重试')
  }
  clearSubmitHints()
  submitting.value = false
}

const goMyList = () => {
  if (isStaffUser.value) return
  uni.navigateTo({ url: '/pages/consultation/mylist' })
}

const goChat = () => {
  if (!checkLogin()) return
  uni.navigateTo({ url: '/pages/consultation/chat' })
}

const goResult = (id) => {
  uni.navigateTo({ url: `/pages/consultation/result?id=${id}` })
}

onShow(() => {
  loadTags()
  loadHistory(true)
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.page-container.consultation-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;

  :deep(.sqx-nav-bar__side--right) {
    width: auto;
    min-width: 120rpx;
    padding-right: 8rpx;
  }
}

.nav-mylist-btn {
  margin-right: 4rpx;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  height: $sqx-btn-h-md;
  padding: 0 $sqx-btn-px-md;
  border-radius: $sqx-radius-round;
  background: $sqx-brand-light;
  color: $sqx-brand-dark;
  border: 1rpx solid rgba(29, 185, 84, 0.22);
  font-size: $sqx-btn-fs-md;
  font-weight: 600;
  line-height: 1;
  white-space: nowrap;
  flex-shrink: 0;

  &:active {
    opacity: 0.85;
  }
}

.consultation-body {
  box-sizing: border-box;
}

.block-hero {
  padding: $sqx-gap-page $sqx-gap-page 0;
}

.hero-card {
  background: $sqx-brand-gradient;
  border-radius: $sqx-radius-xl;
  padding: 32rpx;
  box-sizing: border-box;
}

.hero-card__icon-wrap {
  width: 88rpx;
  height: 88rpx;
  border-radius: 20rpx;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20rpx;
}

.hero-card__title {
  display: block;
  font-size: 40rpx;
  font-weight: 800;
  color: #fff;
  margin-bottom: 8rpx;
}

.hero-card__sub {
  display: block;
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 24rpx;
}

.hero-card__btn {
  display: inline-flex;
  background: #fff;
  color: $sqx-brand;
  font-size: 28rpx;
  font-weight: 600;
  padding: 12rpx 36rpx;
  border-radius: $sqx-radius-pill;
}

.section-block {
  padding: 24rpx $sqx-gap-page 0;
}

.section-title {
  display: block;
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  margin-bottom: 20rpx;
}

.section-block :deep(.sqx-tag-grid__chip) {
  border: 1rpx solid #E8E8E8;
  border-radius: $sqx-radius-round;
  background: #fff;
  color: $sqx-text-body;
  font-weight: 500;
}

.section-block :deep(.sqx-tag-grid__chip--active) {
  border-color: $sqx-brand;
  background: $sqx-brand-light;
  color: $sqx-brand;
}

.symptom-input__area {
  background: #fff;
  border: 1rpx solid #E8E8E8;
  border-radius: $sqx-radius-xl;
  padding: 16rpx;
  box-sizing: border-box;

  :deep(.u-textarea__field) {
    font-size: 28rpx;
    color: $sqx-text-body;
    line-height: 1.6;
  }
}

:deep(.symptom-input__placeholder) {
  color: $sqx-text-placeholder;
  font-size: 28rpx;
}

.history-item {
  background: #fff;
  border: 1rpx solid $sqx-border;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
  box-sizing: border-box;

  &:active {
    opacity: 0.92;
  }
}

.history-item__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12rpx;
}

.history-item__date {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.history-item__tag {
  background: $sqx-brand-light;
  color: $sqx-brand;
  font-size: 22rpx;
  font-weight: 600;
  padding: 4rpx 12rpx;
  border-radius: 8rpx;
}

.history-item__symptoms {
  font-size: 28rpx;
  color: $sqx-text-body;
  line-height: 1.5;
}

.history-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 20rpx;
  font-size: 28rpx;
  color: $sqx-text-placeholder;
}

.bottom-spacer {
  height: calc(136rpx + env(safe-area-inset-bottom));
}

.submit-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 99;
  padding: 20rpx 32rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
  background: $sqx-bg-card;
  border-top: 1rpx solid $sqx-border;
}

.submit-btn {
  height: 96rpx;
  background: $sqx-brand-gradient;
  color: #fff;
  font-size: 32rpx;
  font-weight: 700;
  border-radius: $sqx-radius-pill;
  display: flex;
  align-items: center;
  justify-content: center;

  &--disabled {
    opacity: 0.6;
  }
}

.ai-analyzing-mask {
  position: fixed;
  inset: 0;
  z-index: 1000;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48rpx;
  box-sizing: border-box;
}

.ai-analyzing-card {
  width: 100%;
  max-width: 560rpx;
  background: #fff;
  border-radius: 24rpx;
  padding: 56rpx 40rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20rpx;
  box-shadow: 0 16rpx 48rpx rgba(0, 0, 0, 0.16);

  &__title {
    font-size: 32rpx;
    font-weight: 700;
    color: $sqx-text-primary;
    text-align: center;
    line-height: 1.4;
  }

  &__sub {
    font-size: 26rpx;
    color: $sqx-text-secondary;
    text-align: center;
  }
}
</style>

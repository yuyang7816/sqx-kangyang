<template>
  <view class="detail-page">
    <sqx-nav-bar title="岗位详情" />

    <view v-if="loading" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载中...</text>
    </view>

    <view v-else-if="loadError" class="page-error">
      <sqx-empty use-uicon icon="warning" :text="loadError" btn-text="返回" @action="goBack" />
    </view>

    <template v-else-if="detail">
      <scroll-view scroll-y class="detail-scroll" :show-scrollbar="false">
        <!-- 标题薪资卡 -->
        <sqx-card padding="md" :radius="20" margin="24rpx 24rpx 16rpx" class="hero-card">
          <text class="hero-card__title">{{ detail.title }}</text>
          <view class="hero-card__row">
            <text class="hero-card__salary">{{ detail.salary || '面议' }}</text>
            <view v-if="categoryLabel" class="hero-card__tag">{{ categoryLabel }}</view>
          </view>
        </sqx-card>

        <!-- 招聘信息 -->
        <sqx-card padding="md" :radius="20" margin="0 24rpx 16rpx" class="meta-card">
          <view class="meta-row">
            <view class="meta-row__icon">
              <u-icon name="home" size="20" color="var(--sqx-brand)" />
            </view>
            <view class="meta-row__body">
              <text class="meta-row__label">招聘方</text>
              <text class="meta-row__value">{{ companyName }}</text>
            </view>
          </view>
          <view class="meta-divider" />
          <view class="meta-row">
            <view class="meta-row__icon">
              <u-icon name="map-fill" size="20" color="var(--sqx-brand)" />
            </view>
            <view class="meta-row__body">
              <text class="meta-row__label">工作地点</text>
              <text class="meta-row__value">{{ detail.location || '工作地点待定' }}</text>
            </view>
          </view>
        </sqx-card>

        <!-- 详情与要求 -->
        <sqx-card padding="md" :radius="20" margin="0 24rpx 16rpx" class="desc-card">
          <view class="section-head">
            <view class="section-head__bar" />
            <text class="section-head__title">岗位详情</text>
          </view>
          <u-parse
            v-if="descriptionHtml"
            class="rich-content"
            :content="descriptionHtml"
          />
          <text v-else class="rich-content rich-content--empty">暂无岗位介绍</text>

          <view class="section-gap" />

          <view class="section-head">
            <view class="section-head__bar" />
            <text class="section-head__title">任职要求</text>
          </view>
          <u-parse
            v-if="requirementsHtml"
            class="rich-content"
            :content="requirementsHtml"
          />
          <text v-else class="rich-content rich-content--empty">暂无任职要求说明</text>
        </sqx-card>

        <view class="bottom-spacer" />
      </scroll-view>

      <view v-if="showApplyFooter" class="footer-bar job-footer">
        <view
          v-if="!applied"
          class="apply-btn"
          :class="{ 'apply-btn--disabled': applying }"
          @click="apply"
        >
          <text class="apply-btn__text">{{ applying ? '投递中...' : '立即投递' }}</text>
        </view>
        <view v-else class="apply-btn apply-btn--applied">
          <text class="apply-btn__text">已投递</text>
        </view>
      </view>
    </template>

    <u-modal
      v-model:show="confirmShow"
      title="确认投递"
      content="确认向该岗位投递简历？招聘方将通过您的注册手机号联系您。"
      showCancelButton
      @confirm="doApply"
      @cancel="confirmShow = false"
    />
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiJobDetail, apiJobApply, apiJobCategories } from '@/api/index.js'
import { checkLogin, showToast } from '@/utils/index.js'
import { isServiceStaff } from '@/utils/user.js'
import { useStore } from '@/store/index.js'
import { normalizeJobPosting, normalizeJobCategories } from '@/utils/communityLife.js'
import SqxCard from '@/components/sqx-card/sqx-card.vue'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'

const store = useStore()
const isStaffUser = computed(() => isServiceStaff(store.userInfo))
const detail = ref(null)
const applied = ref(false)
const applying = ref(false)
const confirmShow = ref(false)
const loading = ref(false)
const loadError = ref('')
const isStaffView = ref(false)
const categories = ref([])
let jobCode = ''

const showApplyFooter = computed(() => {
  if (isStaffView.value || isStaffUser.value) return false
  if (detail.value?.ownPost) return false
  return true
})

const categoryLabel = computed(() => {
  if (!detail.value) return ''
  const raw = detail.value.workType || detail.value.category || detail.value.tags?.[0] || ''
  if (!raw) return ''
  const hit = categories.value.find((c) => c.value === raw || c.name === raw)
  return hit?.name || raw
})

const companyName = computed(() => {
  if (!detail.value) return '招聘方待定'
  return detail.value.companyName || detail.value.company || '招聘方待定'
})

const descriptionHtml = computed(() => {
  if (!detail.value) return ''
  const raw = detail.value.content || detail.value.description || ''
  const text = String(raw).trim()
  if (!text || text === 'none' || text === 'null') return ''
  return raw
})

const requirementsHtml = computed(() => {
  const raw = detail.value?.requirements
  if (raw == null) return ''
  const text = String(raw).trim()
  if (!text || text === 'none' || text === 'null') return ''
  return raw
})

const loadCategories = async () => {
  try {
    const res = await apiJobCategories()
    if (res.code === 0 && res.data?.length) {
      categories.value = normalizeJobCategories(res.data)
    }
  } catch (e) {
    /* ignore */
  }
}

const loadDetail = async () => {
  if (!jobCode) {
    loadError.value = '岗位信息无效'
    return
  }
  loading.value = true
  loadError.value = ''
  try {
    const res = await apiJobDetail(jobCode)
    if (res.code === 0 && res.data) {
      detail.value = normalizeJobPosting(res.data)
      jobCode = detail.value.jobCode || jobCode
      applied.value = detail.value.hasApplied === true
    } else {
      detail.value = null
      loadError.value = res.msg || '加载失败'
    }
  } catch (e) {
    detail.value = null
    loadError.value = '加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

onLoad(async (opts) => {
  jobCode = decodeURIComponent(opts.code || opts.id || '')
  isStaffView.value = opts.from === 'staff'
  loadCategories()
  await loadDetail()
})

const goBack = () => {
  uni.navigateBack({
    fail: () => uni.redirectTo({ url: '/pages/job/index' }),
  })
}

const apply = () => {
  if (!checkLogin()) return
  if (isStaffUser.value) {
    showToast('员工不可投递岗位')
    return
  }
  if (detail.value?.ownPost) {
    showToast('不能投递自己发布的岗位')
    return
  }
  if (applied.value || applying.value) return
  confirmShow.value = true
}

const doApply = async () => {
  applying.value = true
  confirmShow.value = false
  try {
    const res = await apiJobApply(jobCode)
    if (res.code === 0) {
      applied.value = true
      showToast('投递成功，招聘方将联系您', 'success')
    } else {
      showToast(res.msg || '投递失败')
    }
  } catch (e) {
    showToast('网络异常，请重试')
  } finally {
    applying.value = false
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.detail-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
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
  height: 0;
  box-sizing: border-box;
}

.hero-card {
  &__title {
    display: block;
    font-size: 36rpx;
    font-weight: 700;
    color: $sqx-text-primary;
    line-height: 1.45;
    margin-bottom: 20rpx;
    overflow-wrap: anywhere;
  }

  &__row {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12rpx 16rpx;
  }

  &__salary {
    font-size: 34rpx;
    font-weight: 700;
    color: $sqx-orange;
    line-height: 1.2;
  }

  &__tag {
    display: inline-flex;
    align-items: center;
    padding: 6rpx 16rpx;
    border-radius: $sqx-radius-sm;
    font-size: 24rpx;
    font-weight: 600;
    background: $sqx-brand-light;
    color: $sqx-brand;
  }
}

.meta-card {
  padding-top: 8rpx;
  padding-bottom: 8rpx;
}

.meta-row {
  display: flex;
  align-items: flex-start;
  gap: 20rpx;
  padding: 20rpx 0;
  min-width: 0;

  &__icon {
    width: 56rpx;
    height: 56rpx;
    border-radius: 16rpx;
    background: $sqx-brand-light;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  &__body {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 6rpx;
  }

  &__label {
    font-size: 24rpx;
    color: $sqx-text-secondary;
    line-height: 1.3;
  }

  &__value {
    font-size: 28rpx;
    color: $sqx-text-primary;
    font-weight: 600;
    line-height: 1.45;
    overflow-wrap: anywhere;
  }
}

.meta-divider {
  height: 1rpx;
  background: $sqx-border;
  margin-left: 76rpx;
}

.section-head {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 20rpx;

  &__bar {
    width: 8rpx;
    height: 28rpx;
    border-radius: 8rpx;
    background: $sqx-brand-gradient;
    flex-shrink: 0;
  }

  &__title {
    font-size: 30rpx;
    font-weight: 700;
    color: $sqx-text-primary;
    line-height: 1.3;
  }
}

.section-gap {
  height: 1rpx;
  background: $sqx-border;
  margin: 28rpx 0;
}

.rich-content {
  max-width: 100%;
  overflow: hidden;
  overflow-wrap: anywhere;
  word-break: break-word;
  font-size: 28rpx;
  line-height: 1.75;
  color: $sqx-text-body;

  &--empty {
    display: block;
    color: $sqx-text-secondary;
    font-size: 26rpx;
  }

  :deep(img),
  :deep(image) {
    max-width: 100% !important;
    height: auto !important;
    border-radius: $sqx-radius-md;
  }

  :deep(p) {
    margin: 0 0 12rpx;
  }
}

.bottom-spacer {
  height: calc(160rpx + constant(safe-area-inset-bottom));
  height: calc(160rpx + env(safe-area-inset-bottom));
}

/* 覆盖全局 footer-bar 的 flex 收缩，保证通栏主按钮 */
.job-footer.footer-bar {
  display: flex;
  align-items: center;
  width: 100%;
  box-sizing: border-box;
  z-index: 99;
  padding: 20rpx 32rpx;
  padding-bottom: calc(20rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  background: $sqx-bg-card;
  border-top: 1rpx solid $sqx-border;
  box-shadow: $sqx-shadow-footer;
}

.apply-btn {
  flex: 1 1 auto;
  width: 100%;
  min-width: 0;
  height: $sqx-btn-h-lg;
  padding: 0 32rpx;
  box-sizing: border-box;
  background: $sqx-brand-gradient;
  border-radius: $sqx-radius-round;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 24rpx rgba(29, 185, 84, 0.28);
  transition: opacity 0.2s;

  &__text {
    color: #fff;
    font-size: $sqx-btn-fs-lg;
    font-weight: 700;
    line-height: 1;
    white-space: nowrap;
  }

  &--disabled {
    opacity: 0.6;
    box-shadow: none;
  }

  &--applied {
    background: #EEF1F4;
    box-shadow: none;

    .apply-btn__text {
      color: #5A6270;
    }
  }

  &:active:not(.apply-btn--disabled):not(.apply-btn--applied) {
    opacity: 0.9;
  }
}
</style>

<template>
  <view :class="['page-container', 'realname-page', formDisabled && 'realname-page--no-footer']">
  <sqx-nav-bar title="实名认证" />

    <view class="form-body">
      <!-- 审核状态横幅（待审核/已通过/驳回） -->
      <sqx-card v-if="statusTip" padding="md" :radius="24" class="block-status">
        <view class="status-row">
          <view :class="['status-icon-wrap', statusTip.type]">
            <sqx-uicon :name="statusTip.icon" :color="statusTip.color" size="48" />
          </view>
          <view class="status-info">
            <view class="status-title-row">
              <text class="status-title">{{ statusTip.title }}</text>
              <sqx-tag :text="statusTip.tag" :type="statusTip.tagType" size="sm" />
            </view>
            <text class="status-desc">{{ statusTip.desc }}</text>
          </view>
        </view>
      </sqx-card>

      <!-- block: tips · info-banner -->
      <view class="block-tips info-banner">
        <u-icon name="info-circle-fill" color="var(--sqx-brand)" size="36" />
        <text class="info-banner__text">实名后解锁邻里/报修等功能</text>
      </view>

      <sqx-card padding="lg" :radius="24" class="form-card">
        <!-- block: name · input-group -->
        <view class="input-group block-name">
          <view class="input-label">真实姓名</view>
          <view class="input-wrap">
            <u-input
              v-model="form.name"
              placeholder="请输入真实姓名"
              :disabled="formDisabled"
              :customStyle="inputStyle"
              clearable
            />
          </view>
        </view>

        <!-- block: idcard · input-group -->
        <view class="input-group block-idcard">
          <view class="input-label">身份证号</view>
          <view class="input-wrap">
            <u-input
              v-model="form.idCard"
              placeholder="请输入18位身份证号"
              maxlength="18"
              :disabled="formDisabled"
              :customStyle="inputStyle"
            />
          </view>
        </view>

        <!-- block: community · picker -->
        <view class="input-group block-community">
          <view class="input-label">所属社区</view>
          <view
            :class="['picker-wrap', formDisabled && 'picker-wrap--disabled']"
            @click="openCommunityPicker"
          >
            <text :class="['picker-value', !communityName && 'picker-placeholder']">
              {{ communityName || '请选择所属社区' }}
            </text>
            <u-icon name="arrow-right" :color="iconMuted" size="28" />
          </view>
        </view>

        <!-- 证件照片上传（接口必填，File Upload 组件） -->
        <view class="input-group block-id-upload">
          <view class="input-label">证件照片</view>
          <view class="id-upload-row">
            <view class="id-upload-item" @click="onIdCardClick('front')">
              <sqx-image
                v-if="form.idFront"
                :src="form.idFront"
                :urls="idCardUrls"
                mode="aspectFill"
                class="id-img"
              />
              <view v-else class="id-placeholder">
                <u-icon name="camera" size="56" :color="iconMuted" />
                <text class="id-placeholder__text">身份证正面</text>
              </view>
            </view>
            <view class="id-upload-item" @click="onIdCardClick('back')">
              <sqx-image
                v-if="form.idBack"
                :src="form.idBack"
                :urls="idCardUrls"
                mode="aspectFill"
                class="id-img"
              />
              <view v-else class="id-placeholder">
                <u-icon name="camera" size="56" :color="iconMuted" />
                <text class="id-placeholder__text">身份证背面</text>
              </view>
            </view>
          </view>
        </view>
      </sqx-card>
    </view>

    <!-- block: submit · fixed-bottom primary-button -->
    <view v-if="!formDisabled" class="footer-bar">
      <view :class="['btn-primary', submitting ? 'disabled' : '']" @click="submit">
        {{ submitting ? '提交中...' : '提交认证' }}
      </view>
    </view>

    <sqx-community-picker
      v-model:show="communityPickerShow"
      @success="onCommunitySuccess"
    />
  </view>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { apiSubmitRealname } from '@/api/index.js'
import { showToast, chooseAndUploadImages, previewImages } from '@/utils/index.js'
import { setUserInfo, useStore } from '@/store/index.js'
import { fetchAndSaveUserInfo, isRealnamePending, isRealnameVerified } from '@/utils/user.js'
import { SHELL_TOKENS } from '@/styles/shell-tokens.js'
import SqxCard from '@/components/sqx-card/sqx-card.vue'
import SqxTag from '@/components/sqx-tag/sqx-tag.vue'
import SqxCommunityPicker from '@/components/sqx-community-picker/sqx-community-picker.vue'
import SqxUicon from '@/components/sqx-uicon/sqx-uicon.vue'

const store = useStore()

const form = reactive({ name: '', idCard: '', idFront: '', idBack: '' })
const submitting = ref(false)
const realnameStatus = ref(store.userInfo?.realnameStatus ?? 0)
const communityId = ref(store.userInfo?.communityId ?? null)
const communityName = ref(store.userInfo?.communityName ?? '')
const communityPickerShow = ref(false)
const iconMuted = SHELL_TOKENS.textSecondary

const formDisabled = computed(() =>
  isRealnamePending({ realnameStatus: realnameStatus.value }) ||
  isRealnameVerified({ realnameStatus: realnameStatus.value })
)

const inputStyle = {
  background: 'transparent',
  borderRadius: '0',
  border: 'none',
  height: '88rpx',
  fontSize: '28rpx',
  color: SHELL_TOKENS.textBody,
}

const statusTip = computed(() => {
  const s = realnameStatus.value
  if (s === 1 || s === 'pending') {
    return {
      type: 'pending',
      icon: 'clock',
      color: SHELL_TOKENS.orange,
      tag: '审核中',
      tagType: 'orange',
      title: '实名认证审核中',
      desc: '您的实名认证正在审核，请耐心等待',
    }
  }
  if (s === 2 || s === 'verified') {
    return {
      type: 'verified',
      icon: 'checkmark-circle',
      color: SHELL_TOKENS.brand,
      tag: '已通过',
      tagType: 'green',
      title: '实名认证已通过',
      desc: '您已完成实名认证，可使用全部功能',
    }
  }
  if (s === 3) {
    const reason = store.userInfo?.realnameRejectReason
    return {
      type: 'rejected',
      icon: 'close-circle',
      color: SHELL_TOKENS.danger,
      tag: '已驳回',
      tagType: 'red',
      title: '实名认证被驳回',
      desc: reason ? `驳回原因：${reason}，请修改后重新提交` : '审核未通过，请修改后重新提交',
    }
  }
  return null
})

const syncCommunityFromUser = (info) => {
  if (!info) return
  communityId.value = info.communityId ?? null
  communityName.value = info.communityName || ''
}

onShow(async () => {
  const info = await fetchAndSaveUserInfo()
  if (info) {
    realnameStatus.value = info.realnameStatus ?? 0
    if (info.realName && !form.name) form.name = info.realName
    syncCommunityFromUser(info)
  }
})

const openCommunityPicker = () => {
  if (formDisabled.value) return
  communityPickerShow.value = true
}

const onCommunitySuccess = async () => {
  const info = await fetchAndSaveUserInfo()
  syncCommunityFromUser(info)
}

const uploadIdCard = async (side) => {
  if (formDisabled.value) return
  try {
    const urls = await chooseAndUploadImages(1)
    if (urls?.[0]) {
      if (side === 'front') form.idFront = urls[0]
      else form.idBack = urls[0]
    }
  } catch (e) {}
}

const submit = async () => {
  if (formDisabled.value) return
  if (!form.name.trim()) return showToast('请输入真实姓名')
  if (!/^\d{17}[\dXx]$/.test(form.idCard)) return showToast('请输入正确的身份证号')
  if (!communityId.value) {
    showToast('请选择所属社区')
    communityPickerShow.value = true
    return
  }
  if (!form.idFront) return showToast('请上传身份证正面')
  if (!form.idBack) return showToast('请上传身份证背面')
  submitting.value = true
  try {
    const res = await apiSubmitRealname(form)
    if (res.code === 0) {
      setUserInfo({ ...(store.userInfo || {}), realnameStatus: 1 })
      realnameStatus.value = 1
      showToast('提交成功，审核中', 'success')
      setTimeout(() => uni.navigateBack(), 1500)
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
  background: $sqx-bg-page;
}

.realname-page {
  padding-bottom: calc(144rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(144rpx + env(safe-area-inset-bottom));

  &--no-footer {
    padding-bottom: calc(#{$sqx-gap-page} + constant(safe-area-inset-bottom));
    padding-bottom: calc(#{$sqx-gap-page} + env(safe-area-inset-bottom));
  }
}

.form-body {
  padding: $sqx-gap-page;
  display: flex;
  flex-direction: column;
  gap: $sqx-gap-section;
  box-sizing: border-box;
}

/* block: status */
.status-row {
  display: flex;
  gap: 20rpx;
  align-items: flex-start;
}

.status-icon-wrap {
  flex-shrink: 0;
  width: 72rpx;
  height: 72rpx;
  border-radius: $sqx-radius-md;
  display: flex;
  align-items: center;
  justify-content: center;

  &.pending { background: $sqx-orange-light; }
  &.verified { background: $sqx-brand-light; }
  &.rejected { background: #FFF0F0; }
}

.status-info {
  flex: 1;
  min-width: 0;
}

.status-title-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 8rpx;
}

.status-title {
  font-size: 30rpx;
  font-weight: bold;
  color: $sqx-text-primary;
  line-height: 1.4;
}

.status-desc {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.5;
}

/* block: tips · info-banner */
.info-banner {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 20rpx 24rpx;
  background: $sqx-brand-light;
  border-radius: $sqx-radius-md;
  box-sizing: border-box;
}

.info-banner__text {
  flex: 1;
  font-size: 26rpx;
  color: $sqx-brand-dark;
  line-height: 1.5;
}

.form-card {
  margin: 0;
  width: 100%;
  box-sizing: border-box;
}

.input-group {
  margin-bottom: 28rpx;

  &:last-child {
    margin-bottom: 0;
  }
}

.input-label {
  font-size: 28rpx;
  font-weight: bold;
  color: $sqx-text-primary;
  margin-bottom: 16rpx;
  line-height: 1.4;
}

.input-wrap {
  background: $sqx-bg-page;
  border: 2rpx solid $sqx-border;
  border-radius: $sqx-radius-md;
  padding: 0 24rpx;
  min-height: 88rpx;
  display: flex;
  align-items: center;
  box-sizing: border-box;
}

.input-wrap :deep(.u-input__content__field-wrapper__field) {
  font-size: 28rpx;
  color: $sqx-text-body;
}

/* block: community · picker */
.picker-wrap {
  background: $sqx-bg-page;
  border: 2rpx solid $sqx-border;
  border-radius: $sqx-radius-md;
  padding: 0 24rpx;
  min-height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-sizing: border-box;

  &--disabled {
    opacity: 0.6;
  }

  &:not(.picker-wrap--disabled):active {
    opacity: 0.85;
  }
}

.picker-value {
  flex: 1;
  font-size: 28rpx;
  color: $sqx-text-body;
  line-height: 1.4;
}

.picker-placeholder {
  color: $sqx-text-placeholder;
}

/* block: id-upload */
.id-upload-row {
  display: flex;
  gap: 24rpx;
}

.id-upload-item {
  flex: 1;
  height: 200rpx;
  border-radius: $sqx-radius-md;
  border: 2rpx dashed $sqx-divider;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  background: $sqx-bg-page;
  box-sizing: border-box;

  &:active {
    border-color: $sqx-brand;
    background: $sqx-brand-light;
  }
}

.id-img {
  width: 100%;
  height: 100%;
}

.id-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  color: $sqx-text-placeholder;
}

.id-placeholder__text {
  font-size: 26rpx;
  line-height: 1.4;
  color: $sqx-text-placeholder;
}

.footer-bar {
  box-shadow: $sqx-shadow-footer;
}

.footer-bar .btn-primary.disabled {
  opacity: 0.6;
  background: $sqx-brand;
}
</style>

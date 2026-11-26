<template>
  <view class="page-container login-page">
    <sqx-nav-bar title="登录" bg="#1DB954" title-color="#ffffff" back-icon-color="#ffffff" />
    <!-- block: header · brand-header -->
    <view class="brand-header">
      <image class="brand-header__logo" :src="APP_LOGO" mode="aspectFit" />
      <text class="brand-header__title">社区康养</text>
      <text class="brand-header__subtitle">智慧康养 · 乐享晚年</text>
    </view>

    <view class="form-body">
      <sqx-card padding="lg" :radius="24" class="login-form-card">
        <!-- block: phone · input-group -->
        <view class="input-group block-phone">
          <view class="input-label">手机号</view>
          <view class="input-wrap">
            <u-input
              v-model="phone"
              type="number"
              maxlength="11"
              placeholder="请输入手机号"
              :customStyle="inputStyle"
              clearable
            />
          </view>
        </view>

        <!-- block: code · input-with-button -->
        <view class="input-group block-code">
          <view class="input-label">验证码</view>
          <view class="input-wrap code-wrap">
            <u-input
              v-model="code"
              type="number"
              maxlength="6"
              placeholder="请输入验证码"
              :customStyle="inputStyle"
            />
            <u-button
              :text="codeText"
              :disabled="codeSending || countdown > 0"
              size="mini"
              type="primary"
              :color="brandColor"
              :customStyle="codeBtnStyle"
              @click="sendCode"
            />
          </view>
        </view>
      </sqx-card>

      <!-- block: agreement · checkbox + text-link -->
      <view class="block-agreement agreement" @click="toggleAgreed">
        <view :class="['agreement__check', agreed && 'agreement__check--checked']">
          <u-icon v-if="agreed" name="checkmark" color="#fff" size="12" />
        </view>
        <view class="agreement__text">
          <text>{{ agreementPrefix }}</text>
          <text
            v-if="userAgreement.title"
            class="agreement__link"
            @click.stop="goAgreement(userAgreement.type)"
          >《{{ userAgreement.title }}》</text>
          <text>{{ agreementConj }}</text>
          <text
            v-if="privacyAgreement.title"
            class="agreement__link"
            @click.stop="goAgreement(privacyAgreement.type)"
          >《{{ privacyAgreement.title }}》</text>
        </view>
      </view>

      <view v-if="invitationCode" class="invite-bind-tip">
        <u-icon name="checkmark-circle" color="#1DB954" size="28" />
        <text>已识别邀请码 {{ invitationCode }}，注册后自动绑定</text>
      </view>

      <!-- block: login-btn · primary-button -->
      <view class="block-login-btn">
        <view :class="['btn-primary', loading ? 'disabled' : '']" @click="handleLogin">
          {{ loading ? '登录中...' : '立即登录' }}
        </view>
      </view>

      <!-- block: wx-login · wechat-button -->
      <!-- #ifdef MP-WEIXIN -->
      <view class="block-wx-login">
        <view class="wx-divider">
          <view class="wx-divider__line" />
          <text class="wx-divider__text">或</text>
          <view class="wx-divider__line" />
        </view>
        <button class="wx-login-btn" open-type="getPhoneNumber" @getphonenumber="handleWxLogin">
          <u-icon name="weixin-fill" color="#07C160" size="40" />
          <text>微信一键登录</text>
        </button>
      </view>
      <!-- #endif -->
    </view>

    <sqx-community-picker
      v-model:show="communityPickerShow"
      optional
      @success="navigateAfterLogin"
      @skip="navigateAfterLogin"
    />
  </view>
</template>

<script setup>
import { APP_LOGO } from '@/common/assets'
import { ref, computed, onUnmounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiSendSms, apiLoginByPhone, apiWxLogin, apiSettingsAgreementSummary } from '@/api/index.js'
import { setToken, setUserInfo } from '@/store/index.js'
import { showToast } from '@/utils/index.js'
import { normalizeUserInfo, fetchAndSaveUserInfo } from '@/utils/user.js'
import { TAB_PAGE_PATHS, refreshSessionData } from '@/composables/useShellGate.js'
import { SHELL_TOKENS } from '@/styles/shell-tokens.js'
import {
  captureInviteFromQuery,
  getPendingInviteCode,
  clearPendingInviteCode,
} from '@/utils/invite.js'
import SqxCard from '@/components/sqx-card/sqx-card.vue'
import SqxCommunityPicker from '@/components/sqx-community-picker/sqx-community-picker.vue'

const phone = ref('')
const code = ref('')
const loading = ref(false)
const codeSending = ref(false)
const countdown = ref(0)
const communityPickerShow = ref(false)
const agreed = ref(false)
const agreementPrefix = ref('我已阅读并同意')
const agreementConj = ref('和')
const userAgreement = ref({ type: 'user', title: '' })
const privacyAgreement = ref({ type: 'privacy', title: '' })
const invitationCode = ref('')
let timer = null
let redirectUrl = ''

const brandColor = SHELL_TOKENS.brand
const codeText = computed(() => (countdown.value > 0 ? `${countdown.value}s后重发` : '获取验证码'))
const ensureAgreed = () => {
  if (agreed.value) return true
  const names = [userAgreement.value.title, privacyAgreement.value.title].filter(Boolean).join('和')
  showToast(names ? `请先阅读并同意${names}` : '请先阅读并同意相关协议')
  return false
}
const toggleAgreed = () => {
  agreed.value = !agreed.value
}
const loadAgreementSummary = async () => {
  try {
    const res = await apiSettingsAgreementSummary()
    if (res.code !== 0 || !res.data) return
    agreementPrefix.value = res.data.prefix || agreementPrefix.value
    agreementConj.value = res.data.conjunction || agreementConj.value
    const items = res.data.items || []
    const userItem = items.find((item) => item.type === 'user')
    const privacyItem = items.find((item) => item.type === 'privacy')
    if (userItem?.title) userAgreement.value = { type: 'user', title: userItem.title }
    if (privacyItem?.title) privacyAgreement.value = { type: 'privacy', title: privacyItem.title }
  } catch (e) {}
}
const inputStyle = {
  background: 'transparent',
  borderRadius: '0',
  border: 'none',
  height: '88rpx',
  fontSize: '28rpx',
  color: SHELL_TOKENS.textBody,
}
const codeBtnStyle = {
  width: '200rpx',
  height: '64rpx',
  flexShrink: 0,
  borderRadius: '48rpx',
  fontSize: '26rpx',
  fontWeight: 'bold',
}

onLoad((options) => {
  const opts = options || {}
  if (opts.redirect) redirectUrl = decodeURIComponent(opts.redirect)
  invitationCode.value = captureInviteFromQuery(opts) || getPendingInviteCode()
  loadAgreementSummary()
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})

const sendCode = async () => {
  if (!/^1[3-9]\d{9}$/.test(phone.value)) {
    return showToast('请输入正确的手机号')
  }
  codeSending.value = true
  try {
    const res = await apiSendSms(phone.value)
    if (res.code === 0) {
      showToast('验证码已发送')
      countdown.value = 60
      timer = setInterval(() => {
        countdown.value--
        if (countdown.value <= 0) clearInterval(timer)
      }, 1000)
    } else {
      showToast(res.msg || '发送失败')
    }
  } finally {
    codeSending.value = false
  }
}

const handleLogin = async () => {
  if (!ensureAgreed()) return
  if (!/^1[3-9]\d{9}$/.test(phone.value)) return showToast('请输入正确的手机号')
  if (!code.value || code.value.length < 4) return showToast('请输入验证码')
  loading.value = true
  try {
    const invite = invitationCode.value || getPendingInviteCode()
    const res = await apiLoginByPhone(phone.value, code.value, invite)
    if (res.code === 0) {
      setToken(res.data.token)
      const user = res.data.user || res.data.userInfo
      if (user) setUserInfo(normalizeUserInfo(user))
      clearPendingInviteCode()
      await afterLogin()
    } else {
      showToast(res.msg || '登录失败')
    }
  } finally {
    loading.value = false
  }
}

const handleWxLogin = async (e) => {
  if (!ensureAgreed()) return
  if (e.detail.errMsg !== 'getPhoneNumber:ok') return
  const res = await apiWxLogin(e.detail.code)
  if (res.code === 0) {
    setToken(res.data.token)
    const user = res.data.user || res.data.userInfo
    if (user) setUserInfo(normalizeUserInfo(user))
    await afterLogin()
  } else {
    showToast(res.msg || '登录失败')
  }
}

const afterLogin = async () => {
  showToast('登录成功', 'success')
  const info = await fetchAndSaveUserInfo()
  refreshSessionData()
  if (info && !info.communityId) {
    communityPickerShow.value = true
    return
  }
  setTimeout(() => navigateAfterLogin(), 600)
}

let navigatingAfterLogin = false
const navigateAfterLogin = () => {
  if (navigatingAfterLogin) return
  navigatingAfterLogin = true
  if (redirectUrl) {
    if (TAB_PAGE_PATHS.includes(redirectUrl.split('?')[0])) {
      uni.switchTab({ url: redirectUrl.split('?')[0] })
    } else {
      uni.redirectTo({ url: redirectUrl })
    }
  } else {
    uni.switchTab({ url: '/pages/index/index' })
  }
}

const goAgreement = (type) => uni.navigateTo({ url: `/pages/settings/agreement?type=${type}` })
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.page-container {
  min-height: 100vh;
  box-sizing: border-box;
  background: $sqx-bg-page;
}

.login-page {
  padding-bottom: calc(40rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
}

/* block: brand-header */
.brand-header {
  background: $sqx-brand-gradient;
  padding: 120rpx 40rpx 96rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-sizing: border-box;
}

.brand-header__logo {
  width: 128rpx;
  height: 128rpx;
  border-radius: $sqx-radius-xl;
  margin-bottom: 24rpx;
  background: rgba(255, 255, 255, 0.15);
  box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.08);
}

.brand-header__title {
  color: #fff;
  font-size: 44rpx;
  font-weight: 800;
  margin-bottom: 12rpx;
  line-height: 1.3;
  letter-spacing: 1rpx;
}

.brand-header__subtitle {
  color: rgba(255, 255, 255, 0.85);
  font-size: 28rpx;
  line-height: 1.5;
  letter-spacing: 0.5rpx;
}

.form-body {
  padding: 16rpx $sqx-gap-page 0;
  margin-top: -40rpx;
  display: flex;
  flex-direction: column;
  gap: $sqx-gap-section;
  box-sizing: border-box;
}

.login-form-card {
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

.code-wrap {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding-right: 8rpx;
}

.code-wrap :deep(.u-input) {
  flex: 1;
  min-width: 0;
}

.block-login-btn {
  padding: 0;
  margin-top: 4rpx;
}

.block-login-btn .btn-primary.disabled {
  opacity: 0.6;
  background: $sqx-brand;
}

/* block: wx-login */
.block-wx-login {
  margin-top: 4rpx;
}

.wx-divider {
  display: flex;
  align-items: center;
  gap: 20rpx;
  margin: 4rpx 0 24rpx;
}

.wx-divider__line {
  flex: 1;
  height: 1rpx;
  background: $sqx-divider;
}

.wx-divider__text {
  color: $sqx-text-secondary;
  font-size: 28rpx;
  line-height: 1.4;
}

.wx-login-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
  width: 100%;
  height: 88rpx;
  border-radius: $sqx-radius-pill;
  border: 2rpx solid #07C160;
  background: $sqx-bg-card;
  color: #07C160;
  font-size: 30rpx;
  font-weight: bold;
  box-sizing: border-box;
}

.wx-login-btn::after {
  border: none;
}

/* block: agreement */
.agreement {
  margin-top: 0;
  padding: 0 8rpx;
  display: flex;
  align-items: flex-start;
  gap: 12rpx;
}

.agreement__check {
  width: 32rpx;
  height: 32rpx;
  margin-top: 4rpx;
  border-radius: 50%;
  border: 2rpx solid $sqx-text-placeholder;
  background: $sqx-bg-card;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-sizing: border-box;
}

.agreement__check--checked {
  background: $sqx-brand;
  border-color: $sqx-brand;
}

.agreement__text {
  flex: 1;
  font-size: 28rpx;
  color: $sqx-text-secondary;
  line-height: 1.6;
  word-break: break-all;
}

.agreement__link {
  color: $sqx-brand;
  font-weight: 500;
}

.invite-bind-tip {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-top: -8rpx;
  padding: 16rpx 20rpx;
  border-radius: $sqx-radius-md;
  background: rgba(29, 185, 84, 0.08);
  color: $sqx-brand-dark;
  font-size: 24rpx;
  line-height: 1.4;
}
</style>

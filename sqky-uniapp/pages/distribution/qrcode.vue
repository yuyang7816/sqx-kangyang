<template>
  <view class="invite-page">
    <sqx-nav-bar title="邀请好友" bg="transparent" title-color="#ffffff" back-icon-color="#ffffff" />

    <scroll-view
      scroll-y
      class="invite-scroll"
      refresher-enabled
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <view v-if="loading" class="page-loading">
        <u-loading-icon size="48" color="#fff" />
      </view>

      <template v-else>
        <view class="hero">
          <view class="hero__glow hero__glow--a" />
          <view class="hero__glow hero__glow--b" />
          <text class="hero__title">好友消费，你拿佣金</text>
        </view>

        <!-- 单一主卡：身份 + 二维码 + 主操作 + 流程收进卡内 -->
        <view class="invite-card">
          <view class="invite-card__user">
            <image class="invite-card__avatar" :src="avatar || defaultAvatar" mode="aspectFill" />
            <view class="invite-card__meta">
              <text class="invite-card__name">{{ displayName }}</text>
              <view class="invite-card__code" @click="copyInviteCode">
                <text class="invite-card__code-label">邀请码</text>
                <text class="invite-card__code-val">{{ inviteCode || '--' }}</text>
                <text class="invite-card__code-copy">复制</text>
              </view>
            </view>
          </view>

          <view class="invite-card__qr">
            <up-qrcode
              v-if="qrContent"
              ref="qrRef"
              :val="qrContent"
              :size="qrSizePx"
              foreground="#111111"
              background="#ffffff"
              :show-loading="true"
              loading-text=""
            />
            <view v-else class="invite-card__qr-empty">
              <u-loading-icon size="36" color="#1DB954" />
            </view>
          </view>

          <view class="invite-card__actions">
            <view class="invite-card__btn invite-card__btn--ghost" @click="copyShareText">复制文案</view>
            <view class="invite-card__btn" @click="generatePoster">生成海报</view>
          </view>
          <!-- #ifdef MP-WEIXIN -->
          <view class="invite-card__secondary">
            <button class="invite-card__share" open-type="share">分享好友</button>
          </view>
          <!-- #endif -->

          <view class="invite-card__flow">
            <text
              v-for="(step, idx) in steps"
              :key="step"
              class="invite-card__flow-piece"
            >
              <text class="invite-card__flow-text">{{ step }}</text>
              <text v-if="idx < steps.length - 1" class="invite-card__flow-dot">·</text>
            </text>
          </view>
        </view>

        <!-- 与主卡同宽：一栏两格，整格可点，去掉图标/绿条/查看 -->
        <view class="nav-bar">
          <view class="nav-bar__cell" @click="goTeam">
            <text class="nav-bar__title">我的团队</text>
            <text class="nav-bar__desc">邀请成员与层级</text>
          </view>
          <view class="nav-bar__divider" />
          <view class="nav-bar__cell" @click="goEarnings">
            <text class="nav-bar__title">收益明细</text>
            <text class="nav-bar__desc">返佣与结算记录</text>
          </view>
        </view>
      </template>

      <view class="bottom-spacer" />
    </scroll-view>

    <u-popup
      v-model:show="previewVisible"
      mode="center"
      round="24"
      bg-color="transparent"
      :safe-area-inset-bottom="false"
    >
      <view class="poster-preview">
        <view class="poster-preview__card">
          <image
            v-if="posterPreviewPath"
            class="poster-preview__img"
            :src="posterPreviewPath"
            mode="widthFix"
          />
          <view v-else class="poster-preview__empty">海报加载中...</view>
        </view>
        <view class="poster-preview__actions">
          <view class="poster-preview__btn poster-preview__btn--ghost" @click="closePreview">关闭</view>
          <view class="poster-preview__btn" @click="savePoster">保存海报</view>
        </view>
      </view>
    </u-popup>

    <canvas
      canvas-id="invitePoster"
      id="invitePoster"
      class="poster-canvas"
      :style="{ width: posterW + 'px', height: posterH + 'px' }"
    />
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow, onShareAppMessage } from '@dcloudio/uni-app'
import { apiMyQrCode } from '@/api/index.js'
import { copyText, checkLogin, showToast } from '@/utils/index.js'
import { buildInviteRegisterUrl } from '@/utils/shareLink.js'
import { saveImageToAlbum, toastSaveSuccess } from '@/utils/saveImage.js'
import { showApiError } from '@/common/mock.js'
import { useDefaultAvatar } from '@/composables/useDefaultAvatar.js'
import { useStore } from '@/store/index.js'

const store = useStore()
const defaultAvatar = useDefaultAvatar()

const loading = ref(true)
const refreshing = ref(false)
const pageReady = ref(false)
const inviteCode = ref('')
const inviteUrl = ref('')
const h5Domain = ref('')
const shareTextFromApi = ref('')
const nickname = ref('')
const phone = ref('')
const avatar = ref('')
const qrRef = ref(null)
const posterBusy = ref(false)
const saveBusy = ref(false)
const previewVisible = ref(false)
const posterPreviewPath = ref('')

const posterW = 375
const posterH = 560

const steps = ['分享海报', '好友注册', '消费返佣']

const qrSizePx = computed(() => {
  try {
    return Math.floor(uni.upx2px(268))
  } catch {
    return 134
  }
})

const qrContent = computed(() => {
  if (inviteUrl.value) return inviteUrl.value
  if (!inviteCode.value) return ''
  return buildInviteRegisterUrl(inviteCode.value, h5Domain.value)
})

const displayName = computed(() => {
  if (nickname.value) return nickname.value
  if (phone.value) return phone.value
  const u = store.userInfo || {}
  return u.nickname || u.phone || '社区用户'
})

function resolveInviteUrl(data = {}) {
  const code = inviteCode.value || data.invitationCode || data.inviteCode || ''
  // #ifdef H5
  const local = buildInviteRegisterUrl(code, '')
  if (local && /^https?:\/\//i.test(local)) return local
  // #endif
  const fromApi = String(data.inviteUrl || '').trim()
  if (fromApi && /^https?:\/\//i.test(fromApi)) return fromApi
  const domain = String(data.h5Domain || h5Domain.value || '').trim()
  return buildInviteRegisterUrl(code, domain)
}

async function loadPage(showPageLoading = false) {
  if (showPageLoading) loading.value = true
  try {
    const qrRes = await apiMyQrCode()
    if (qrRes?.code === 0) {
      const data = qrRes.data || {}
      inviteCode.value = data.inviteCode || data.invitationCode || ''
      h5Domain.value = data.h5Domain || ''
      shareTextFromApi.value = data.shareText || ''
      inviteUrl.value = resolveInviteUrl(data)
      nickname.value = data.nickname || ''
      phone.value = data.phone || ''
      avatar.value = data.avatar || store.userInfo?.avatar || ''
    } else {
      showApiError(qrRes?.msg || '邀请信息加载失败')
    }
  } catch (e) {
    showApiError('邀请信息加载失败')
  } finally {
    if (showPageLoading) loading.value = false
  }
}

onShow(async () => {
  if (!checkLogin()) return
  await loadPage(!pageReady.value)
  pageReady.value = true
})

// #ifdef MP-WEIXIN
onShareAppMessage(() => ({
  title: '【社区康养】邀请你一起加入',
  path: `/pages/auth/login?invitationCode=${encodeURIComponent(inviteCode.value || '')}`,
}))
// #endif

async function onRefresh() {
  refreshing.value = true
  await loadPage()
  refreshing.value = false
}

function copyInviteCode() {
  if (!inviteCode.value) return showToast('暂无邀请码')
  copyText(inviteCode.value)
}

function buildInviteCopy() {
  if (shareTextFromApi.value) return shareTextFromApi.value
  const link = qrContent.value
  return [
    '【社区康养】邀请你一起加入！',
    `我的邀请码：${inviteCode.value}`,
    '扫码或打开链接注册即可绑定，一起享受社区健康服务与分享收益。',
    link ? `链接：${link}` : '',
  ].filter(Boolean).join('\n')
}

function copyShareText() {
  if (!inviteCode.value) return showToast('邀请码加载中')
  copyText(buildInviteCopy())
}

function wait(ms) {
  return new Promise((r) => setTimeout(r, ms))
}

function getQrImagePath() {
  return new Promise(async (resolve, reject) => {
    if (!qrContent.value) {
      reject(new Error('二维码内容为空'))
      return
    }
    for (let i = 0; i < 12; i++) {
      if (qrRef.value?.toTempFilePath) break
      await wait(80)
    }
    if (!qrRef.value?.toTempFilePath) {
      reject(new Error('二维码未就绪'))
      return
    }
    qrRef.value.toTempFilePath({
      success: (res) => resolve(res.tempFilePath),
      fail: (err) => reject(err),
    })
  })
}

function roundRect(ctx, x, y, w, h, r) {
  const radius = Math.min(r, w / 2, h / 2)
  ctx.beginPath()
  ctx.moveTo(x + radius, y)
  ctx.arcTo(x + w, y, x + w, y + h, radius)
  ctx.arcTo(x + w, y + h, x, y + h, radius)
  ctx.arcTo(x, y + h, x, y, radius)
  ctx.arcTo(x, y, x + w, y, radius)
  ctx.closePath()
}

async function generatePoster() {
  if (!inviteCode.value) return showToast('邀请码加载中')
  if (!qrContent.value) {
    return showToast('缺少可扫码链接，请配置 H5 域名')
  }
  if (posterBusy.value) return
  posterBusy.value = true
  uni.showLoading({ title: '生成中...', mask: true })
  try {
    const qrPath = await getQrImagePath()
    const ctx = uni.createCanvasContext('invitePoster')
    ctx.setFillStyle('#1DB954')
    ctx.fillRect(0, 0, posterW, posterH)
    ctx.setFillStyle('rgba(255,255,255,0.08)')
    ctx.fillRect(0, 0, posterW, 180)

    ctx.setFillStyle('#ffffff')
    ctx.setFontSize(26)
    ctx.setTextAlign('center')
    ctx.fillText('好友消费，你拿佣金', posterW / 2, 70)

    ctx.setFillStyle('#FFF3B0')
    roundRect(ctx, posterW / 2 - 72, 90, 144, 26, 13)
    ctx.fill()
    ctx.setFillStyle('#1A5C32')
    ctx.setFontSize(12)
    ctx.fillText('扫码注册 · 自动绑定', posterW / 2, 108)

    roundRect(ctx, 28, 148, posterW - 56, 346, 18)
    ctx.setFillStyle('#ffffff')
    ctx.fill()

    ctx.setFillStyle('#222222')
    ctx.setFontSize(18)
    ctx.setTextAlign('left')
    const name = (displayName.value || '社区用户').slice(0, 16)
    ctx.fillText(name, 52, 196)

    ctx.setFillStyle('#999999')
    ctx.setFontSize(13)
    ctx.fillText(`邀请码：${inviteCode.value}`, 52, 224)

    const qrBox = 160
    const qrX = (posterW - qrBox) / 2
    const qrY = 248
    ctx.setFillStyle('#F5F7F9')
    ctx.fillRect(qrX - 8, qrY - 8, qrBox + 16, qrBox + 16)
    ctx.drawImage(qrPath, qrX, qrY, qrBox, qrBox)

    ctx.setFillStyle('#1DB954')
    ctx.setFontSize(12)
    ctx.setTextAlign('center')
    ctx.fillText('社区康养', posterW / 2, 460)

    await new Promise((resolve) => ctx.draw(false, resolve))
    await wait(120)

    const tempPath = await new Promise((resolve, reject) => {
      uni.canvasToTempFilePath({
        canvasId: 'invitePoster',
        width: posterW,
        height: posterH,
        destWidth: posterW * 2,
        destHeight: posterH * 2,
        success: (res) => resolve(res.tempFilePath),
        fail: reject,
      })
    })

    posterPreviewPath.value = tempPath
    previewVisible.value = true
  } catch (e) {
    const msg = String(e?.errMsg || e?.message || '')
    if (/二维码|qr/i.test(msg)) {
      showToast('二维码生成失败，请稍后重试')
    } else {
      showToast('海报生成失败，请重试')
    }
  } finally {
    uni.hideLoading()
    posterBusy.value = false
  }
}

function closePreview() {
  previewVisible.value = false
}

async function savePoster() {
  if (!posterPreviewPath.value) return showToast('请先生成海报')
  if (saveBusy.value) return
  saveBusy.value = true
  uni.showLoading({ title: '保存中...', mask: true })
  try {
    await saveImageToAlbum(posterPreviewPath.value, {
      fileName: `社区康养-邀请海报-${inviteCode.value}.png`,
    })
    toastSaveSuccess()
    previewVisible.value = false
  } catch (e) {
    const msg = String(e?.errMsg || e?.message || '')
    if (/permission|auth|相册/i.test(msg)) {
      showToast('请允许相册权限后重试')
    } else {
      showToast('保存失败，请重试')
    }
  } finally {
    uni.hideLoading()
    saveBusy.value = false
  }
}

const goTeam = () => uni.navigateTo({ url: '/pages/distribution/team' })
const goEarnings = () => uni.navigateTo({ url: '/pages/distribution/earnings' })
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.invite-page {
  min-height: 100vh;
  /* 柔和过渡，避免硬切绿头模板感 */
  background:
    radial-gradient(120% 60% at 50% -8%, rgba(29, 185, 84, 0.55) 0%, transparent 58%),
    linear-gradient(180deg, #149a42 0%, #1DB954 18%, #eef7f1 42%, $sqx-bg-page 62%);
}

.invite-scroll {
  height: 100vh;
  box-sizing: border-box;
}

.page-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 200rpx 0;
}

.hero {
  position: relative;
  padding: 8rpx 40rpx 36rpx;
  overflow: hidden;
}

.hero__glow {
  position: absolute;
  border-radius: 50%;
  pointer-events: none;

  &--a {
    width: 280rpx;
    height: 280rpx;
    right: -80rpx;
    top: -120rpx;
    background: rgba(255, 255, 255, 0.14);
  }

  &--b {
    width: 160rpx;
    height: 160rpx;
    left: -48rpx;
    bottom: -40rpx;
    background: rgba(255, 243, 176, 0.12);
  }
}

.hero__title {
  position: relative;
  display: block;
  font-size: 44rpx;
  font-weight: 700;
  color: #fff;
  letter-spacing: 2rpx;
  line-height: 1.35;
  text-shadow: 0 8rpx 24rpx rgba(0, 80, 30, 0.18);
}

.invite-card {
  margin: 0 32rpx;
  padding: 36rpx 32rpx 32rpx;
  border-radius: 32rpx;
  background: rgba(255, 255, 255, 0.96);
  box-shadow:
    0 24rpx 64rpx rgba(20, 120, 50, 0.14),
    0 2rpx 0 rgba(255, 255, 255, 0.8) inset;
  border: 1rpx solid rgba(255, 255, 255, 0.7);
}

.invite-card__user {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.invite-card__avatar {
  width: 84rpx;
  height: 84rpx;
  border-radius: 50%;
  background: $sqx-bg-page;
  flex-shrink: 0;
  box-shadow: 0 0 0 4rpx rgba(29, 185, 84, 0.12);
}

.invite-card__meta {
  flex: 1;
  min-width: 0;
}

.invite-card__name {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.invite-card__code {
  margin-top: 10rpx;
  display: inline-flex;
  align-items: center;
  gap: 10rpx;
  max-width: 100%;
}

.invite-card__code-label {
  font-size: 22rpx;
  color: $sqx-text-secondary;
}

.invite-card__code-val {
  font-size: 24rpx;
  font-weight: 700;
  color: $sqx-brand-dark;
  letter-spacing: 2rpx;
}

.invite-card__code-copy {
  margin-left: 4rpx;
  padding: 2rpx 12rpx;
  border-radius: $sqx-radius-pill;
  background: $sqx-brand-light;
  font-size: 20rpx;
  font-weight: 600;
  color: $sqx-brand-dark;
  line-height: 1.4;
}

.invite-card__qr {
  margin: 36rpx auto 8rpx;
  width: 300rpx;
  height: 300rpx;
  border-radius: 28rpx;
  background: linear-gradient(180deg, #fbfcfd 0%, #f3f6f8 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  box-shadow: inset 0 0 0 1rpx rgba(0, 0, 0, 0.04);
}

.invite-card__qr-empty {
  display: flex;
  align-items: center;
  justify-content: center;
}

.invite-card__actions {
  margin-top: 32rpx;
  display: flex;
  gap: 20rpx;
}

.invite-card__btn {
  flex: 1;
  height: $sqx-btn-h-lg;
  border-radius: $sqx-radius-pill;
  background: $sqx-brand-gradient;
  color: #fff;
  font-size: 30rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  letter-spacing: 1rpx;
  box-shadow: 0 12rpx 28rpx rgba(29, 185, 84, 0.26);

  &:active {
    opacity: 0.9;
  }

  &--ghost {
    background: #fff;
    color: $sqx-brand-dark;
    border: 2rpx solid rgba(29, 185, 84, 0.28);
    box-shadow: none;
  }
}

.invite-card__secondary {
  margin-top: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.invite-card__share {
  font-size: 26rpx;
  color: $sqx-brand-dark;
  font-weight: 600;
  background: transparent;
  border: none;
  padding: 0;
  margin: 0;
  line-height: 1.4;
  height: auto;

  &::after {
    border: none;
  }
}

.invite-card__flow {
  margin-top: 28rpx;
  padding-top: 24rpx;
  border-top: 1rpx solid rgba(0, 0, 0, 0.05);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
}

.invite-card__flow-piece {
  display: inline-flex;
  align-items: center;
}

.invite-card__flow-text {
  font-size: 22rpx;
  color: rgba(34, 34, 34, 0.45);
  letter-spacing: 1rpx;
}

.invite-card__flow-dot {
  margin: 0 14rpx;
  color: rgba(29, 185, 84, 0.4);
  font-size: 26rpx;
  line-height: 1;
}

/* 与主卡同宽同圆角语言，一栏两格 */
.nav-bar {
  margin: 24rpx 32rpx 0;
  border-radius: 28rpx;
  background: #fff;
  box-shadow: 0 12rpx 36rpx rgba(20, 120, 50, 0.08);
  display: flex;
  align-items: stretch;
  overflow: hidden;
}

.nav-bar__cell {
  flex: 1;
  min-width: 0;
  padding: 32rpx 28rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  gap: 8rpx;

  &:active {
    background: rgba(29, 185, 84, 0.04);
  }
}

.nav-bar__title {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  line-height: 1.2;
}

.nav-bar__desc {
  font-size: 22rpx;
  color: $sqx-text-secondary;
  line-height: 1.3;
}

.nav-bar__divider {
  width: 1rpx;
  margin: 28rpx 0;
  background: $sqx-border;
  flex-shrink: 0;
}

.poster-canvas {
  position: fixed;
  left: -9999px;
  top: -9999px;
  width: 375px;
  height: 560px;
}

.poster-preview {
  width: 620rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 28rpx;
}

.poster-preview__card {
  width: 100%;
  border-radius: 24rpx;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 20rpx 56rpx rgba(0, 0, 0, 0.28);
}

.poster-preview__img {
  display: block;
  width: 100%;
}

.poster-preview__empty {
  padding: 120rpx 0;
  text-align: center;
  color: $sqx-text-secondary;
  font-size: 26rpx;
}

.poster-preview__actions {
  width: 100%;
  display: flex;
  gap: 20rpx;
}

.poster-preview__btn {
  flex: 1;
  height: 84rpx;
  border-radius: $sqx-radius-pill;
  background: $sqx-brand-gradient;
  color: #fff;
  font-size: 28rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;

  &:active {
    opacity: 0.88;
  }

  &--ghost {
    background: rgba(255, 255, 255, 0.94);
    color: $sqx-brand-dark;
  }
}

.bottom-spacer {
  height: calc(48rpx + constant(safe-area-inset-bottom));
  height: calc(48rpx + env(safe-area-inset-bottom));
}
</style>

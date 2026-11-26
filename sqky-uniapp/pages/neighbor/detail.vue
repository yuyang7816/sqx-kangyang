<template>
  <view class="detail-page" :class="{ 'has-fixed-footer': detail }">
    <view v-if="loading" class="page-state">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-state__text">加载中...</text>
    </view>

    <view v-else-if="loadError" class="page-state">
      <sqx-empty use-uicon icon="warning" :text="loadError" btn-text="返回" @action="goBack" />
    </view>

    <template v-else-if="detail">
      <!-- 封面图 -->
      <view class="block-images">
        <sqx-safe-top bg="transparent" overlay :capsule-padding="true">
          <view class="nav-inner">
            <view class="nav-btn" @click="goBack">
              <u-icon name="arrow-left" size="20" color="#fff" />
            </view>
            <view class="nav-btn" @click="onShare">
              <u-icon name="share" size="32" color="#fff" />
            </view>
          </view>
        </sqx-safe-top>

        <sqx-cover-gallery
          v-if="swiperImages.length"
          :urls="swiperImages"
          @change="onGalleryChange"
        />
        <view v-else class="swiper-empty">
          <sqx-image :src="DEFAULT_NEIGHBOR" mode="widthFix" :preview="false" />
        </view>
        <view v-if="swiperImages.length > 1" class="image-counter">
          {{ currentImageIdx + 1 }}/{{ swiperImages.length }}
        </view>
      </view>

      <view class="detail-body">
        <!-- 价格 + 标题 + 元信息 -->
        <view class="hero-card">
          <view class="price-row">
            <template v-if="priceType === 'help'">
              <view class="type-pill type-pill--help">
                <text class="type-pill__text">求助互助</text>
              </view>
            </template>
            <template v-else-if="priceType === 'gift'">
              <text class="price-value">面议</text>
              <view v-if="priceTypeLabel" class="type-pill type-pill--sale">
                <text class="type-pill__text">{{ priceTypeLabel }}</text>
              </view>
            </template>
            <template v-else>
              <view class="price-value-wrap">
                <text class="price-currency">¥</text>
                <text class="price-value">{{ detail.price }}</text>
              </view>
              <view v-if="priceTypeLabel" class="type-pill type-pill--sale">
                <text class="type-pill__text">{{ priceTypeLabel }}</text>
              </view>
            </template>
          </view>

          <text class="info-title">{{ detail.title }}</text>

          <view class="meta-chips">
            <view class="meta-chip">
              <view class="meta-chip__icon">
                <u-icon name="clock" size="16" :color="iconColor" />
              </view>
              <text class="meta-chip__text">{{ relativeTime(detail.publishTime || detail.createdAt) || '刚刚' }}</text>
            </view>
            <view class="meta-chip">
              <view class="meta-chip__icon">
                <u-icon name="map-fill" size="16" :color="iconColor" />
              </view>
              <text class="meta-chip__text">{{ detail.location || detail.communityName || '本社区' }}</text>
            </view>
            <view class="meta-chip">
              <view class="meta-chip__icon">
                <u-icon name="eye" size="16" :color="iconColor" />
              </view>
              <text class="meta-chip__text">{{ detail.viewCount || 0 }}次浏览</text>
            </view>
          </view>
        </view>

        <!-- 发布人 -->
        <view class="publisher-card">
          <view class="publisher-avatar">
            <sqx-image :src="detail.userAvatar || defaultAvatar" mode="aspectFill" />
          </view>
          <view class="publisher-main">
            <text class="publisher-name">{{ publisherName }}</text>
            <text class="publisher-label">{{ detail.userTitle || '社区居民' }}</text>
          </view>
        </view>

        <!-- 描述 -->
        <view class="desc-card">
          <view class="section-head">
            <view class="section-head__bar" />
            <text class="section-head__title">详细描述</text>
          </view>
          <text class="desc-text">{{ detail.description || '暂无描述' }}</text>
        </view>

        <view class="footer-placeholder" />
      </view>

      <view v-if="!isOwner" class="footer-bar">
        <view class="contact-btn" @click="onContact">
          <view class="contact-btn__icon" aria-hidden="true">
            <view class="contact-btn__bubble">
              <view class="contact-btn__dot" />
              <view class="contact-btn__dot" />
              <view class="contact-btn__dot" />
            </view>
          </view>
          <text class="contact-btn__text">联系TA</text>
        </view>
      </view>
      <view v-else class="footer-bar">
        <view class="contact-btn" @click="goChatAsOwner">
          <view class="contact-btn__icon" aria-hidden="true">
            <view class="contact-btn__bubble">
              <view class="contact-btn__dot" />
              <view class="contact-btn__dot" />
              <view class="contact-btn__dot" />
            </view>
          </view>
          <text class="contact-btn__text">查看咨询</text>
        </view>
      </view>
    </template>
  </view>
</template>

<script setup>
import { DEFAULT_NEIGHBOR } from '@/common/assets'
import { useDefaultAvatar } from '@/composables/useDefaultAvatar.js'
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiNeighborDetail, apiNeighborContact } from '@/api/index.js'
import { relativeTime, showToast, checkLogin, checkRealname } from '@/utils/index.js'
import { openShareLink } from '@/utils/shareLink.js'
import { normalizeNeighborPost } from '@/utils/communityLife.js'
import { useStore } from '@/store/index.js'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'

const store = useStore()
const defaultAvatar = useDefaultAvatar()
const iconColor = '#999999'

const detail = ref(null)
const loading = ref(false)
const loadError = ref('')
const currentImageIdx = ref(0)
const neighborPostCode = ref('')

const swiperImages = computed(() => {
  const imgs = detail.value?.images || []
  return imgs.length ? imgs : [DEFAULT_NEIGHBOR]
})

const publisherName = computed(() => {
  if (!detail.value) return '发布者'
  return detail.value.userName || detail.value.publisherName || '发布者'
})

const isOwner = computed(() => {
  const d = detail.value
  if (!d) return false
  if (d.isOwner === true || d.isOwner === 1) return true
  const uid = store.userInfo?.userId ?? store.userInfo?.id
  const pub = d.userId ?? d.publisherUserId
  return uid != null && pub != null && String(uid) === String(pub)
})

const priceType = computed(() => {
  if (!detail.value) return 'sale'
  if (detail.value.type === 'help' || detail.value.postType === 'help') return 'help'
  const p = detail.value.price
  if (p == null || p === '' || Number(p) === 0) return 'gift'
  return detail.value.priceType || 'sale'
})

const priceTypeLabel = computed(() => {
  const map = { rent: '分享', secondhand: '闲置', idle: '闲置', share: '分享' }
  const t = detail.value?.type || detail.value?.postType
  return map[t] || ''
})

onLoad((options) => {
  neighborPostCode.value = decodeURIComponent(options.id || '')
  loadDetail()
})

const loadDetail = async () => {
  if (!neighborPostCode.value) {
    loadError.value = '信息不存在或参数无效'
    return
  }
  loading.value = true
  loadError.value = ''
  try {
    const res = await apiNeighborDetail(neighborPostCode.value)
    if (res.code === 0 && res.data) {
      detail.value = normalizeNeighborPost(res.data)
      neighborPostCode.value = detail.value.postCode || neighborPostCode.value
    } else {
      detail.value = null
      loadError.value = res.msg || '加载失败'
    }
  } catch (e) {
    detail.value = null
    loadError.value = '网络异常，请稍后重试'
  } finally {
    loading.value = false
  }
}

const onGalleryChange = (idx) => {
  currentImageIdx.value = idx
}

const goBack = () => {
  uni.navigateBack({ fail: () => uni.redirectTo({ url: '/pages/neighbor/index' }) })
}

const onShare = () => {
  const code = neighborPostCode.value || detail.value?.postCode
  if (!code) return showToast('信息不存在')
  openShareLink({
    path: '/pages/neighbor/detail',
    query: { id: code },
  })
}

const openChat = (peerName, peerUserId) => {
  const postCode = neighborPostCode.value || detail.value?.postCode
  if (!postCode) {
    showToast('信息不存在')
    return
  }
  const name = encodeURIComponent(peerName || '邻居')
  const title = encodeURIComponent(detail.value?.title || '')
  const code = encodeURIComponent(postCode)
  let url = `/pages/neighbor/chat?neighborId=${code}&name=${name}&title=${title}`
  if (peerUserId != null && peerUserId !== '') {
    url += `&peerUserId=${peerUserId}`
  }
  uni.navigateTo({ url })
}

/** 发布者查看本条信息下的咨询会话（多人分会话） */
const goChatAsOwner = () => {
  if (!checkLogin()) return
  const postCode = neighborPostCode.value || detail.value?.postCode
  if (!postCode) {
    showToast('信息不存在')
    return
  }
  uni.navigateTo({
    url: `/pages/neighbor/sessions?postCode=${encodeURIComponent(postCode)}`,
  })
}

const onContact = async () => {
  if (!checkLogin()) return
  if (!checkRealname()) return
  if (isOwner.value) {
    showToast('不能联系自己发布的信息')
    return
  }
  const postCode = neighborPostCode.value || detail.value?.postCode
  if (!postCode) {
    showToast('信息不存在')
    return
  }
  try {
    const res = await apiNeighborContact(postCode)
    if (res.code !== 0) {
      showToast(res.msg || '联系失败，请重试')
      return
    }
    const peerId = res.data?.publisherUserId ?? detail.value?.userId
    openChat(publisherName.value || res.data?.publisherName, peerId)
  } catch (e) {
    showToast('网络异常，请重试')
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.detail-page {
  min-height: 100vh;
  background: $sqx-bg-page;
}

.detail-page.has-fixed-footer {
  padding-bottom: 0;
}

.page-state {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  min-height: 60vh;
  gap: 16rpx;
}

.page-state__text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.block-images {
  position: relative;
  width: 100%;
  background: #f0f2f5;
}

.nav-inner {
  flex: 1;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.nav-btn {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.35);
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(8px);

  &:active {
    opacity: 0.85;
  }
}

.swiper-empty {
  width: 100%;
  background: #f0f2f5;
}

.image-counter {
  position: absolute;
  right: 24rpx;
  bottom: 28rpx;
  z-index: 2;
  padding: 6rpx 16rpx;
  border-radius: 20rpx;
  background: rgba(0, 0, 0, 0.45);
  color: #fff;
  font-size: 22rpx;
}

.detail-body {
  position: relative;
  z-index: 2;
  margin-top: -24rpx;
  padding: 0 $sqx-gap-page $sqx-gap-page;
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.hero-card,
.publisher-card,
.desc-card {
  background: $sqx-bg-card;
  border-radius: $sqx-radius-xl;
  box-shadow: $sqx-shadow-card;
  box-sizing: border-box;
}

.hero-card {
  padding: 28rpx 28rpx 24rpx;
  display: flex;
  flex-direction: column;
  gap: 18rpx;
}

.price-row {
  display: flex;
  align-items: center;
  gap: 14rpx;
  flex-wrap: wrap;
}

.price-value-wrap {
  display: flex;
  align-items: baseline;
  gap: 2rpx;
}

.price-currency {
  font-size: 28rpx;
  font-weight: 700;
  color: $sqx-orange;
  line-height: 1;
}

.price-value {
  font-size: 48rpx;
  font-weight: 700;
  color: $sqx-orange;
  line-height: 1.1;
}

.type-pill {
  padding: 6rpx 16rpx;
  border-radius: $sqx-radius-round;

  &--sale {
    background: $sqx-orange-light;

    .type-pill__text {
      color: $sqx-orange;
    }
  }

  &--help {
    background: $sqx-purple-light;

    .type-pill__text {
      color: $sqx-purple;
    }
  }

  &__text {
    font-size: 22rpx;
    font-weight: 600;
    line-height: 1.2;
  }
}

.info-title {
  font-size: 36rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  line-height: 1.4;
  overflow-wrap: anywhere;
  word-break: break-word;
}

.meta-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx 20rpx;
  padding-top: 4rpx;
}

.meta-chip {
  display: flex;
  align-items: center;
  gap: 8rpx;
  max-width: 100%;

  &__icon {
    width: 28rpx;
    height: 28rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  &__text {
    font-size: 24rpx;
    color: $sqx-text-secondary;
    line-height: 1.3;
  }
}

.publisher-card {
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 28rpx;
}

.publisher-avatar {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  flex-shrink: 0;
  overflow: hidden;
  background: $sqx-bg-page;
  box-shadow: 0 0 0 4rpx $sqx-brand-light;
}

.publisher-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.publisher-name {
  font-size: 30rpx;
  font-weight: 600;
  color: $sqx-text-primary;
  line-height: 1.25;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.publisher-label {
  font-size: 24rpx;
  color: $sqx-text-secondary;
  line-height: 1.25;
}

.desc-card {
  padding: 28rpx;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.section-head {
  display: flex;
  align-items: center;
  gap: 12rpx;

  &__bar {
    width: 8rpx;
    height: 28rpx;
    border-radius: 8rpx;
    background: $sqx-brand;
  }

  &__title {
    font-size: 30rpx;
    font-weight: 700;
    color: $sqx-text-primary;
    line-height: 1.3;
  }
}

.desc-text {
  font-size: 28rpx;
  color: $sqx-text-body;
  line-height: 1.75;
  overflow-wrap: anywhere;
  word-break: break-word;
  white-space: pre-wrap;
}

.footer-placeholder {
  height: calc(136rpx + constant(safe-area-inset-bottom));
  height: calc(136rpx + env(safe-area-inset-bottom));
}

.footer-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 99;
  background: $sqx-bg-card;
  border-top: 1rpx solid $sqx-border;
  padding: 20rpx 32rpx;
  padding-bottom: calc(20rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  box-shadow: $sqx-shadow-footer;
  box-sizing: border-box;
}

.contact-btn {
  width: 100%;
  height: 96rpx;
  border-radius: $sqx-radius-pill;
  background: $sqx-brand-gradient;
  box-shadow: 0 4rpx 16rpx rgba(29, 185, 84, 0.25);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 14rpx;
  box-sizing: border-box;

  &:active {
    opacity: 0.92;
  }

  &__icon {
    width: 40rpx;
    height: 40rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  &__bubble {
    position: relative;
    width: 36rpx;
    height: 28rpx;
    border: 3rpx solid #fff;
    border-radius: 16rpx 16rpx 16rpx 6rpx;
    box-sizing: border-box;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 5rpx;
  }

  &__dot {
    width: 5rpx;
    height: 5rpx;
    border-radius: 50%;
    background: #fff;
    flex-shrink: 0;
  }

  &__text {
    font-size: 32rpx;
    font-weight: 700;
    color: #fff;
    line-height: 1;
    letter-spacing: 2rpx;
  }
}
</style>

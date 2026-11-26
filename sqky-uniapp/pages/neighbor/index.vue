<template>
  <view class="neighbor-page">
    <sqx-nav-bar title="邻里信息">
      <template #right>
        <view class="nav-chat-entry" @click.stop="goSessions">
          <text class="nav-chat-entry__text">咨询</text>
          <view v-if="unreadCount > 0" class="nav-chat-entry__badge">
            <text class="nav-chat-entry__badge-text">{{ unreadBadge }}</text>
          </view>
        </view>
      </template>
    </sqx-nav-bar>

    <view class="neighbor-intro">
      <view class="neighbor-intro__copy">
        <text class="neighbor-intro__title">邻里闲置 · 互助分享</text>
        <text class="neighbor-intro__desc">同社区可信发布，闲置流转、互帮互助更安心</text>
      </view>
    </view>

    <view class="block-category-tabs">
      <sqx-chip-scroll
        :items="tabs"
        :active-index="curTab"
        label-key="name"
        value-key="value"
        @change="onTabChange"
      />
    </view>

    <view v-if="loading && list.length === 0" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载中...</text>
    </view>

    <view v-else-if="list.length" class="block-post-list">
      <view
        v-for="item in list"
        :key="item.postCode || item.id"
        class="neighbor-card"
        @click="goDetail(item)"
      >
        <view class="neighbor-card__cover">
          <sqx-image
            class="neighbor-card__img"
            :src="item.images?.[0] || item.cover || DEFAULT_NEIGHBOR"
            :urls="item.images?.length ? item.images : null"
            mode="aspectFill"
          />
          <view class="neighbor-card__badge" :class="badgeClass(item)">
            <text class="neighbor-card__badge-text">{{ typeLabel(item.type) }}</text>
          </view>
        </view>

        <view class="neighbor-card__info">
          <text class="neighbor-card__title">{{ item.title }}</text>

          <view class="neighbor-card__price-row">
            <template v-if="item.type === 'help'">
              <text class="neighbor-card__price neighbor-card__price--muted">互助求助</text>
            </template>
            <template v-else-if="item.price != null && item.price !== ''">
              <text class="neighbor-card__currency">¥</text>
              <text class="neighbor-card__price">{{ item.price }}</text>
            </template>
            <template v-else>
              <text class="neighbor-card__price">面议</text>
            </template>
          </view>

          <view class="neighbor-card__meta">
            <text class="neighbor-card__meta-text">{{ publisherName(item) }}</text>
            <view class="neighbor-card__dot" />
            <text class="neighbor-card__meta-text">{{ relativeTime(item.publishTime || item.createdAt) || '刚刚' }}</text>
          </view>
        </view>
      </view>

      <view class="loadmore-wrap">
        <u-loadmore :status="loadStatus" />
      </view>
    </view>

    <view v-else class="block-empty">
      <sqx-empty use-uicon icon="file-text" text="暂无相关信息" />
    </view>

    <view class="block-fab" @click="goPublish">
      <view class="publish-fab">
        <view class="publish-fab__icon" aria-hidden="true">
          <view class="publish-fab__plus-h" />
          <view class="publish-fab__plus-v" />
        </view>
        <text class="publish-fab__text">发布</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { DEFAULT_NEIGHBOR } from '@/common/assets'
import { ref, computed } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom, onShow } from '@dcloudio/uni-app'
import { useCommunityBind } from '@/composables/useCommunityBind.js'
import { apiNeighborList, apiDictItems, apiNeighborChatUnreadCount, DICT_TYPE } from '@/api/index.js'
import { showToast, checkLogin, checkRealname, relativeTime } from '@/utils/index.js'
import { useStore } from '@/store/index.js'
import {
  normalizeNeighborPosts,
  resolvePostCode,
  normalizeDictItems,
  dictLabel,
} from '@/utils/communityLife.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import SqxChipScroll from '@/components/sqx-chip-scroll/sqx-chip-scroll.vue'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'

const { communityId } = useCommunityBind()
const store = useStore()
const tabs = ref([
  { name: '全部', value: '' },
  { name: '闲置', value: 'secondhand' },
  { name: '求助', value: 'help' },
  { name: '分享', value: 'rent' },
])

const curTab = ref(0)
const list = ref([])
const loading = ref(false)
const loadStatus = ref('loadmore')
const page = ref(1)
const pageSize = PAGE_LIMIT
const isFirstShow = ref(true)
const unreadCount = ref(0)

const unreadBadge = computed(() => (unreadCount.value > 99 ? '99+' : String(unreadCount.value)))

const typeLabel = (type) => dictLabel(tabs.value.filter((t) => t.value), type) || '邻里'

const badgeClass = (item) => {
  if (item.type === 'help') return 'neighbor-card__badge--help'
  if (item.type === 'rent') return 'neighbor-card__badge--share'
  return 'neighbor-card__badge--sale'
}

async function loadNeighborTabs() {
  try {
    const res = await apiDictItems(DICT_TYPE.NEIGHBOR)
    if (res?.code === 0 && res.data?.length) {
      const items = normalizeDictItems(res.data).map((i) => ({ name: i.label, value: i.value }))
      tabs.value = [{ name: '全部', value: '' }, ...items]
    }
  } catch (e) {}
}

const publisherName = (item) =>
  item.userName || item.publisherName || item.nickName || '社区居民'

const loadList = async (reset = false) => {
  if (loading.value) return
  if (reset) {
    page.value = 1
    list.value = []
    loadStatus.value = 'loadmore'
  }
  loading.value = true
  try {
    await withListLoading(async () => {
      const type = tabs.value[curTab.value]?.value || ''
      const res = await apiNeighborList(type, page.value, communityId.value)
      if (res.code === 0) {
        const items = normalizeNeighborPosts(res.data?.list || res.data || [])
        list.value = reset ? items : [...list.value, ...items]
        if (items.length < pageSize) loadStatus.value = 'nomore'
        else {
          loadStatus.value = 'loadmore'
          page.value++
        }
      }
    })
  } catch (e) {
    showToast('加载失败，请重试')
  } finally {
    loading.value = false
  }
}

onLoad(() => {
  uni.setNavigationBarTitle({ title: '邻里信息' })
  loadNeighborTabs().finally(() => loadList(true))
})

onShow(() => {
  loadUnreadCount()
  if (isFirstShow.value) {
    isFirstShow.value = false
    return
  }
  loadList(true)
})

onPullDownRefresh(async () => {
  await Promise.all([loadList(true), loadUnreadCount()])
  uni.stopPullDownRefresh()
})

onReachBottom(() => {
  if (loadStatus.value === 'loadmore') loadList()
})

const onTabChange = ({ index }) => {
  if (curTab.value === index) return
  curTab.value = index
  loadList(true)
}

const goDetail = (item) => {
  const code = resolvePostCode(item)
  uni.navigateTo({ url: `/pages/neighbor/detail?id=${encodeURIComponent(code)}` })
}

const goPublish = () => {
  if (!checkLogin()) return
  if (!checkRealname()) return
  uni.navigateTo({ url: '/pages/neighbor/publish' })
}

const loadUnreadCount = async () => {
  if (!store.token) {
    unreadCount.value = 0
    return
  }
  try {
    const res = await apiNeighborChatUnreadCount()
    if (res.code === 0) {
      unreadCount.value = Number(res.data?.count ?? res.data ?? 0) || 0
    }
  } catch (e) {
    /* 角标失败不影响列表 */
  }
}

const goSessions = () => {
  if (!checkLogin()) return
  uni.navigateTo({ url: '/pages/neighbor/sessions' })
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.neighbor-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;
}

.nav-chat-entry {
  position: relative;
  margin-right: 8rpx;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  height: 56rpx;
  min-width: 120rpx;
  padding: 0 24rpx;
  border-radius: $sqx-radius-round;
  background: $sqx-brand-light;
  border: 1rpx solid rgba(29, 185, 84, 0.28);

  &:active {
    opacity: 0.85;
  }
}

.nav-chat-entry__text {
  font-size: 28rpx;
  font-weight: 600;
  color: $sqx-brand-dark;
  line-height: 1;
}

.nav-chat-entry__badge {
  position: absolute;
  top: -8rpx;
  right: -8rpx;
  min-width: 28rpx;
  height: 28rpx;
  padding: 0 6rpx;
  border-radius: 14rpx;
  background: #ff4d4f;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
}

.nav-chat-entry__badge-text {
  font-size: 18rpx;
  line-height: 1;
  color: #fff;
  font-weight: 600;
}

.neighbor-intro {
  margin: 20rpx 24rpx 0;
  padding: 28rpx 28rpx 30rpx;
  border-radius: $sqx-radius-xl;
  background: linear-gradient(135deg, #1db954 0%, #17a648 55%, #129a3f 100%);
  box-sizing: border-box;

  &__copy {
    display: flex;
    flex-direction: column;
    gap: 10rpx;
  }

  &__title {
    font-size: 34rpx;
    font-weight: 700;
    color: #fff;
    line-height: 1.3;
  }

  &__desc {
    font-size: 24rpx;
    color: rgba(255, 255, 255, 0.86);
    line-height: 1.45;
  }
}

.block-category-tabs {
  margin-top: 8rpx;
  padding: 16rpx 0 8rpx;
  position: sticky;
  top: 0;
  z-index: 10;
  background: $sqx-bg-page;
}

.page-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 50vh;
  padding: 120rpx $sqx-gap-page;
  gap: 16rpx;
}

.page-loading__text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.block-post-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  padding: 8rpx $sqx-gap-page 0;
  padding-bottom: calc(180rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(180rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
}

.neighbor-card {
  display: flex;
  flex-direction: row;
  gap: 20rpx;
  padding: 20rpx;
  background: $sqx-bg-card;
  border-radius: $sqx-radius-xl;
  box-shadow: $sqx-shadow-card;
  box-sizing: border-box;

  &:active {
    opacity: 0.96;
  }

  &__cover {
    position: relative;
    width: 196rpx;
    height: 196rpx;
    border-radius: $sqx-radius-lg;
    flex-shrink: 0;
    overflow: hidden;
    background: $sqx-bg-page;
  }

  &__img {
    width: 100%;
    height: 100%;
  }

  &__badge {
    position: absolute;
    left: 10rpx;
    top: 10rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    height: 36rpx;
    padding: 0 12rpx;
    border-radius: $sqx-radius-round;
    background: rgba(0, 0, 0, 0.45);
    box-sizing: border-box;

    &--sale {
      background: rgba(255, 107, 0, 0.92);
    }

    &--help {
      background: rgba(124, 58, 237, 0.92);
    }

    &--share {
      background: rgba(29, 185, 84, 0.92);
    }
  }

  &__badge-text {
    font-size: 20rpx;
    font-weight: 600;
    color: #fff;
    line-height: 1;
  }

  &__info {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    min-height: 196rpx;
    padding: 4rpx 0;
  }

  &__title {
    font-size: 30rpx;
    font-weight: 700;
    color: $sqx-text-primary;
    line-height: 1.4;
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
  }

  &__price-row {
    display: flex;
    align-items: baseline;
    gap: 2rpx;
    margin-top: 16rpx;
  }

  &__currency {
    font-size: 24rpx;
    font-weight: 700;
    color: $sqx-orange;
    line-height: 1;
  }

  &__price {
    font-size: 36rpx;
    font-weight: 700;
    color: $sqx-orange;
    line-height: 1.1;

    &--muted {
      font-size: 28rpx;
      color: $sqx-purple;
    }
  }

  &__meta {
    display: flex;
    align-items: center;
    gap: 10rpx;
    margin-top: auto;
    padding-top: 16rpx;
    min-width: 0;
  }

  &__meta-text {
    max-width: 46%;
    font-size: 22rpx;
    color: $sqx-text-secondary;
    line-height: 1.3;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__dot {
    width: 6rpx;
    height: 6rpx;
    border-radius: 50%;
    background: $sqx-divider;
    flex-shrink: 0;
  }
}

.loadmore-wrap {
  padding: 8rpx 0 0;
}

.block-empty {
  min-height: 50vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 80rpx $sqx-gap-page;
}

.block-fab {
  position: fixed;
  right: 32rpx;
  bottom: calc(40rpx + constant(safe-area-inset-bottom));
  bottom: calc(40rpx + env(safe-area-inset-bottom));
  z-index: 99;
}

.publish-fab {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  min-width: 176rpx;
  height: 96rpx;
  padding: 0 32rpx 0 28rpx;
  border-radius: $sqx-radius-round;
  background: $sqx-brand-gradient;
  box-shadow: $sqx-shadow-float;
  box-sizing: border-box;

  &:active {
    opacity: 0.92;
    transform: scale(0.97);
  }

  &__icon {
    position: relative;
    width: 32rpx;
    height: 32rpx;
    flex-shrink: 0;
  }

  &__plus-h,
  &__plus-v {
    position: absolute;
    left: 50%;
    top: 50%;
    background: #fff;
    border-radius: 4rpx;
  }

  &__plus-h {
    width: 28rpx;
    height: 4rpx;
    margin-left: -14rpx;
    margin-top: -2rpx;
  }

  &__plus-v {
    width: 4rpx;
    height: 28rpx;
    margin-left: -2rpx;
    margin-top: -14rpx;
  }

  &__text {
    font-size: 30rpx;
    font-weight: 700;
    color: #fff;
    line-height: 1;
    letter-spacing: 2rpx;
  }
}
</style>

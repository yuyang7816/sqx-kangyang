<template>
  <view class="job-page">
    <sqx-nav-bar title="灵活就业">
      <template v-if="!isStaffUser" #right>
        <view class="nav-mylist-btn" @click.stop="goMyList">我的投递</view>
      </template>
    </sqx-nav-bar>

    <view class="job-intro">
      <view class="job-intro__copy">
        <text class="job-intro__title">附近灵活岗位</text>
        <text class="job-intro__desc">家政、保洁、护理等，按社区就近匹配</text>
      </view>
    </view>

    <view class="block-category-chips">
      <view class="type-grid">
        <view
          v-for="(item, idx) in categories"
          :key="item.value || idx"
          :class="['type-chip', curCat === idx && 'type-chip--on']"
          @click="onCatChange({ index: idx })"
        >{{ item.name }}</view>
      </view>
    </view>

    <view v-if="loading && list.length === 0" class="page-loading">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-loading__text">加载中...</text>
    </view>

    <view v-else-if="list.length" class="block-job-list">
      <view
        v-for="item in list"
        :key="item.jobCode || item.id"
        class="job-card"
        @click="goDetail(item)"
      >
        <view class="job-card__head">
          <view class="job-card__main">
            <text class="job-card__title">{{ item.title }}</text>
            <view v-if="displayTags(item).length" class="job-card__tags">
              <view
                v-for="t in displayTags(item)"
                :key="t"
                class="job-card__tag"
              >
                <text class="job-card__tag-text">{{ t }}</text>
              </view>
            </view>
          </view>
          <text class="job-card__salary">{{ item.salary || '面议' }}</text>
        </view>

        <view class="job-card__meta">
          <view class="meta-item">
            <view class="meta-item__icon">
              <u-icon name="home" size="24" color="var(--sqx-brand)" />
            </view>
            <text class="meta-item__text">{{ companyLabel(item) }}</text>
          </view>
          <view class="meta-item">
            <view class="meta-item__icon">
              <u-icon name="map-fill" size="24" color="var(--sqx-brand)" />
            </view>
            <text class="meta-item__text">{{ item.location || '工作地点待定' }}</text>
          </view>
        </view>

        <view class="job-card__footer">
          <text class="job-card__time">{{ relativeTime(item.createdAt) || '刚刚发布' }}</text>
          <view
            v-if="canShowApply(item)"
            class="job-card__cta"
            :class="{ 'job-card__cta--done': item.hasApplied }"
            @click.stop="goDetail(item)"
          >
            <text class="job-card__cta-text">{{ item.hasApplied ? '已投递' : '立即投递' }}</text>
          </view>
          <text v-else-if="item.ownPost" class="job-card__own">我发布的</text>
        </view>
      </view>

      <view class="loadmore-wrap">
        <u-loadmore :status="loadStatus" />
      </view>
    </view>

    <view v-else class="block-empty">
      <sqx-empty use-uicon icon="bag" text="暂无岗位" />
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { useCommunityBind } from '@/composables/useCommunityBind.js'
import { apiJobList, apiJobCategories } from '@/api/index.js'
import { relativeTime } from '@/utils/index.js'
import { isServiceStaff } from '@/utils/user.js'
import { useStore } from '@/store/index.js'
import { normalizeJobPostings, normalizeJobCategories } from '@/utils/communityLife.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'

const store = useStore()
const isStaffUser = computed(() => isServiceStaff(store.userInfo))
const { communityId } = useCommunityBind()
const categories = ref([{ name: '全部', value: '' }])
const curCat = ref(0)
const list = ref([])
const page = ref(1)
const loading = ref(false)
const loadStatus = ref('loadmore')

const canShowApply = (item) => !isStaffUser.value && !item.ownPost

const companyLabel = (item) => item.companyName || item.company || '招聘方待定'

const categoryLabel = (codeOrName) => {
  if (!codeOrName) return ''
  const hit = categories.value.find(
    (c) => c.value === codeOrName || c.name === codeOrName,
  )
  return hit?.name || codeOrName
}

const displayTags = (item) => {
  const raw = item.tags?.length
    ? item.tags
    : (item.category ? [item.category] : [])
  return raw
    .map((t) => categoryLabel(t))
    .filter(Boolean)
    .slice(0, 3)
}

apiJobCategories().then((res) => {
  if (res.code === 0 && res.data?.length) {
    categories.value = [{ name: '全部', value: '' }, ...normalizeJobCategories(res.data)]
  }
})

const loadData = async (reset = false) => {
  if (loading.value) return
  if (reset) {
    page.value = 1
    list.value = []
    loadStatus.value = 'loadmore'
  }
  loading.value = true
  try {
    await withListLoading(async () => {
      const cat = curCat.value === 0
        ? ''
        : (categories.value[curCat.value]?.value || categories.value[curCat.value]?.name || '')
      const res = await apiJobList(cat, page.value, communityId.value)
      if (res.code === 0) {
        const items = normalizeJobPostings(res.data?.list || [])
        list.value = reset ? items : [...list.value, ...items]
        if (items.length < PAGE_LIMIT) loadStatus.value = 'nomore'
        else {
          loadStatus.value = 'loadmore'
          page.value++
        }
      }
    })
  } finally {
    loading.value = false
  }
}

onLoad(() => {
  uni.setNavigationBarTitle({ title: '灵活就业' })
  loadData(true)
})

onPullDownRefresh(async () => {
  await loadData(true)
})

onReachBottom(() => {
  if (loadStatus.value === 'loadmore') loadData()
})

const onCatChange = ({ index }) => {
  if (curCat.value === index) return
  curCat.value = index
  loadData(true)
}

const goDetail = (item) => {
  const code = item.jobCode || item.id
  uni.navigateTo({ url: `/pages/job/detail?code=${encodeURIComponent(code)}` })
}
const goMyList = () => {
  if (isStaffUser.value) return
  uni.navigateTo({ url: '/pages/job/mylist' })
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.job-page {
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

.job-intro {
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

.block-category-chips {
  margin: 8rpx $sqx-gap-page 0;
  padding: 20rpx;
  position: sticky;
  top: 0;
  z-index: 10;
  background: #fff;
  border: 1rpx solid #E8E8E8;
  border-radius: $sqx-radius-xl;
  box-sizing: border-box;
}

.type-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
}

.type-chip {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  height: 52rpx;
  padding: 0 16rpx;
  border-radius: $sqx-radius-round;
  background: $sqx-bg-page;
  color: $sqx-text-body;
  font-size: 26rpx;
  font-weight: 500;
  line-height: 1;
  border: 2rpx solid transparent;
  white-space: nowrap;
  flex-shrink: 0;

  &:active:not(.type-chip--on) {
    background: rgba(29, 185, 84, 0.1);
  }
}

.type-chip--on {
  background: $sqx-brand-light;
  color: $sqx-brand-dark;
  border-color: $sqx-brand;
  font-weight: 600;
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

.block-job-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  padding: 8rpx $sqx-gap-page 0;
  padding-bottom: calc(40rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
}

.job-card {
  background: $sqx-bg-card;
  border-radius: $sqx-radius-xl;
  padding: 28rpx;
  box-shadow: $sqx-shadow-card;
  box-sizing: border-box;

  &:active {
    opacity: 0.96;
  }

  &__head {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 20rpx;
  }

  &__main {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    align-items: flex-start;
  }

  &__title {
    width: 100%;
    font-size: 32rpx;
    font-weight: 700;
    color: $sqx-text-primary;
    line-height: 1.4;
    text-align: left;
    display: -webkit-box;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
    overflow: hidden;
  }

  &__salary {
    flex-shrink: 0;
    max-width: 40%;
    font-size: 32rpx;
    font-weight: 700;
    color: $sqx-orange;
    line-height: 1.3;
    text-align: right;
  }

  &__tags {
    display: flex;
    flex-direction: row;
    flex-wrap: wrap;
    justify-content: flex-start;
    align-items: center;
    align-self: stretch;
    gap: 10rpx;
    margin: 14rpx 0 0;
    padding: 0;
    width: 100%;
    box-sizing: border-box;
  }

  &__tag {
    display: flex;
    align-items: center;
    justify-content: flex-start;
    height: 40rpx;
    /* 左右内边距对称做胶囊；左移同等距离，让「字」和标题左缘对齐 */
    padding: 0 14rpx;
    margin: 0 0 0 -14rpx;
    border-radius: $sqx-radius-round;
    background: $sqx-brand-light;
    box-sizing: border-box;
  }

  &__tag-text {
    font-size: 22rpx;
    font-weight: 600;
    line-height: 1;
    color: $sqx-brand-dark;
    white-space: nowrap;
    text-align: left;
  }

  &__meta {
    display: flex;
    flex-direction: column;
    gap: 12rpx;
    margin-top: 22rpx;
  }

  &__footer {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16rpx;
    margin-top: 24rpx;
    padding-top: 22rpx;
    border-top: 1rpx solid $sqx-border;
  }

  &__time {
    flex: 1;
    min-width: 0;
    font-size: 24rpx;
    color: $sqx-text-placeholder;
  }

  &__own {
    flex-shrink: 0;
    font-size: 24rpx;
    font-weight: 600;
    color: $sqx-text-secondary;
  }

  &__cta {
    flex-shrink: 0;
    min-width: 152rpx;
    height: 56rpx;
    padding: 0 24rpx;
    border-radius: $sqx-radius-round;
    background: $sqx-brand-gradient;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 6rpx 16rpx rgba(29, 185, 84, 0.22);
    box-sizing: border-box;

    &--done {
      background: $sqx-brand-light;
      box-shadow: none;
    }

    &:active:not(.job-card__cta--done) {
      opacity: 0.9;
    }
  }

  &__cta-text {
    font-size: 26rpx;
    font-weight: 700;
    color: #fff;
    white-space: nowrap;
    line-height: 1;
  }

  &__cta--done &__cta-text {
    color: $sqx-brand-dark;
  }
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 12rpx;
  min-width: 0;

  &__icon {
    width: 44rpx;
    height: 44rpx;
    border-radius: 12rpx;
    background: $sqx-brand-light;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  &__text {
    flex: 1;
    min-width: 0;
    font-size: 26rpx;
    color: $sqx-text-secondary;
    line-height: 1.4;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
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
</style>

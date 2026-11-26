<template>
  <view class="page-container">
    <sqx-nav-bar title="社区活动">
      <template v-if="!isStaff" #right>
        <view class="nav-mylist-btn" @click.stop="goMyList">我的报名</view>
      </template>
    </sqx-nav-bar>

    <view class="activity-intro">
      <view class="activity-intro__copy">
        <text class="activity-intro__title">发现身边的精彩</text>
        <text class="activity-intro__desc">和邻里一起，参加有趣又有益的社区活动</text>
      </view>
    </view>

    <!-- 筛选栏 -->
    <view class="filter-bar">
      <view class="filter-item" @click="showTypeFilter = true">
        <text class="filter-text">{{ currentTypeName }}</text>
        <u-icon name="arrow-down" size="22" color="#17a648"></u-icon>
      </view>
      <view class="filter-divider"></view>
      <view class="filter-item" @click="showTimeFilter = true">
        <text class="filter-text">{{ currentTimeName }}</text>
        <u-icon name="arrow-down" size="22" color="#17a648"></u-icon>
      </view>
    </view>

    <!-- 活动列表 -->
    <view class="list-wrap" v-if="list.length">
      <view class="card activity-card" v-for="item in list" :key="item.id" @click="goDetail(item.id)">
        <view class="activity-cover" @click.stop>
          <sqx-image
            class="activity-cover__img"
            :src="item.cover || DEFAULT_ACTIVITY"
            mode="aspectFill"
          />
        </view>
        <view class="activity-cover__veil" @click.stop="previewActivityCover(item)">
          <text class="activity-cover__label">社区活动</text>
        </view>
        <view class="activity-body">
          <view class="activity-head">
            <text class="activity-title">{{ item.title }}</text>
            <view class="activity-tags">
              <view class="tag tag-green" v-if="item.status === 1">报名中</view>
              <view class="tag tag-orange" v-else-if="item.status === 2">名额紧张</view>
              <view class="tag tag-gray" v-else>已结束</view>
            </view>
          </view>
          <view class="activity-meta-group">
            <view class="activity-meta">
              <view class="meta-icon">
                <u-icon name="clock" size="14" color="#999999" />
              </view>
              <text class="meta-text">{{ formatDate(item.startTime, 'MM-DD HH:mm') }}</text>
            </view>
            <view class="activity-meta">
              <view class="meta-icon">
                <u-icon name="map" size="15" color="#999999" />
              </view>
              <text class="meta-text">{{ item.location }}</text>
            </view>
          </view>
          <view class="activity-footer">
            <view class="avatar-group">
              <image
                class="avatar-item"
                v-for="(av, idx) in (item.participants || []).slice(0, 5)"
                :key="idx"
                :src="av.avatar || defaultAvatar"
                mode="aspectFill"
              ></image>
              <text class="part-count text-gray text-sm">{{ item.registeredCount || 0 }}人已报名</text>
            </view>
            <view
              class="action-btn btn-register"
              v-if="canRegister(item)"
              :class="{ disabled: item.status === 2 && item.registeredCount >= item.maxCount, applied: item.hasRegistered }"
              @click.stop="onRegister(item)"
            >
              <text>{{ item.hasRegistered ? '已报' : '立即报名' }}</text>
            </view>
            <view class="action-btn btn-detail" v-else @click.stop="goDetail(item.id)">
              <text>查看详情</text>
            </view>
          </view>
        </view>
      </view>

      <view class="load-more-tip" v-if="!hasMore">
        <text class="text-gray text-sm">没有更多</text>
      </view>
    </view>

    <!-- 空态 -->
    <view class="empty-box" v-else-if="!loading && !communityBound">
      <sqx-empty
        text="绑定社区后查看本社区活动"
        btn-text="去绑定社区"
        @action="openCommunityPicker"
      />
    </view>

    <view class="empty-box" v-else-if="!loading">
      <u-icon name="file-text" size="120" color="#ddd"></u-icon>
      <text style="margin-top: 24rpx;">暂无相关活动</text>
    </view>

    <!-- 加载 -->
    <view class="load-tip" v-if="loading && list.length === 0 && communityBound">
      <u-loading-icon></u-loading-icon>
    </view>

    <!-- 类型筛选弹窗 -->
    <u-action-sheet
      :actions="typeActions"
      :show="showTypeFilter"
      title="选择活动类型"
      @close="showTypeFilter = false"
      @select="onTypeSelect"
    ></u-action-sheet>

    <!-- 时间筛选弹'-->
    <u-action-sheet
      :actions="timeActions"
      :show="showTimeFilter"
      title="选择时间范围"
      @close="showTimeFilter = false"
      @select="onTimeSelect"
    ></u-action-sheet>

    <sqx-community-picker
      v-model:show="communityPickerShow"
      optional
      @success="onCommunityBindSuccess"
    />
  </view>
</template>

<script setup>
import { DEFAULT_ACTIVITY } from '@/common/assets'
import { useDefaultAvatar } from '@/composables/useDefaultAvatar.js'
import { useCommunityBind } from '@/composables/useCommunityBind.js'
import { ref, computed } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom, onShow } from '@dcloudio/uni-app'
import { apiActivityList, apiActivityTypes, apiActivityRegister } from '@/api/index.js'
import { formatDate, showToast, checkLogin, previewImages } from '@/utils/index.js'
import { normalizeActivityType } from '@/utils/communityLife.js'
import { useStore } from '@/store/index.js'
import { isServiceStaff } from '@/utils/user.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'

const store = useStore()
const isStaff = computed(() => isServiceStaff(store.userInfo))
const isStaffUser = () => isStaff.value

const defaultAvatar = useDefaultAvatar()
const {
  communityId,
  bound: communityBound,
  communityPickerShow,
  openCommunityPicker,
  checkCommunityGate,
} = useCommunityBind()


const list = ref([])
const loading = ref(false)
const hasMore = ref(true)
const page = ref(1)
const pageSize = PAGE_LIMIT

const showTypeFilter = ref(false)
const showTimeFilter = ref(false)
const currentType = ref('')
const currentTypeName = ref('活动类型')
const currentTimeRange = ref('')
const currentTimeName = ref('时间范围')

const typeActions = ref([{ name: '全部', value: '' }])
const timeActions = [
  { name: '全部', value: '' },
  { name: '本周', value: 'week' },
  { name: '本月', value: 'month' }
]

const loadTypes = async () => {
  try {
    const res = await apiActivityTypes()
    if (res.code === 0 && res.data) {
      typeActions.value = [{ name: '全部', value: '' }, ...res.data.map(t => normalizeActivityType(t))]
    }
  } catch (e) {}
}

const loadList = async (isRefresh = false) => {
  if (loading.value) return
  if (!communityBound.value) {
    list.value = []
    hasMore.value = false
    loading.value = false
    uni.stopPullDownRefresh()
    return
  }
  if (!isRefresh && !hasMore.value) return
  loading.value = true
  try {
    await withListLoading(async () => {
      const currentPage = isRefresh ? 1 : page.value
      const res = await apiActivityList(
        currentType.value,
        currentTimeRange.value,
        currentPage,
        communityId.value,
        pageSize
      )
      if (res.code === 0) {
        const data = res.data?.list || res.data || []
        if (isRefresh) {
          list.value = data
          page.value = 1
        } else {
          list.value = [...list.value, ...data]
        }
        hasMore.value = data.length >= pageSize
        if (hasMore.value) page.value++
      }
    })
  } catch (e) {
    showToast('加载失败，请重试')
  } finally {
    loading.value = false
  }
}

const onCommunityBindSuccess = () => {
  loadTypes()
  loadList(true)
}

onLoad(() => {
  loadTypes()
  loadList(true)
})

onShow(() => {
  // 从绑定弹层返回后刷新
  if (communityBound.value && !list.value.length) {
    loadList(true)
  }
})

onPullDownRefresh(() => {
  loadList(true)
})

onReachBottom(() => {
  loadList(false)
})

const onTypeSelect = (item) => {
  currentType.value = item.value
  currentTypeName.value = item.name === '全部' ? '活动类型' : item.name
  showTypeFilter.value = false
  loadList(true)
}

const onTimeSelect = (item) => {
  currentTimeRange.value = item.value
  currentTimeName.value = item.name === '全部' ? '时间范围' : item.name
  showTimeFilter.value = false
  loadList(true)
}

const goDetail = (id) => {
  uni.navigateTo({ url: `/pages/activity/detail?id=${id}` })
}

const previewActivityCover = (item) => {
  previewImages(item.cover || DEFAULT_ACTIVITY)
}

const goMyList = () => {
  if (!checkLogin()) return
  if (isStaffUser()) {
    showToast('社区员工不可报名活动')
    return
  }
  uni.navigateTo({ url: '/pages/activity/mylist' })
}

const canRegister = (item) => {
  if (isStaffUser()) return false
  return item.status === 1 || item.status === 2
}

const onRegister = async (item) => {
  if (item.hasRegistered) return
  if (!checkLogin()) return
  if (isStaffUser()) {
    showToast('社区员工不可报名活动')
    return
  }
  if (!checkCommunityGate({ tip: '绑定社区后可报名本社区活动' })) return
  if (item.status === 2 && item.registeredCount >= item.maxCount) {
    showToast('名额已满，无法报')
    return
  }
  try {
    uni.showModal({
      title: '报名确认',
      content: `确认报名「${item.title}」？`,
      success: async (res) => {
        if (!res.confirm) return
        const apiRes = await apiActivityRegister(item.id)
        if (apiRes.code === 0) {
          showToast('报名成功', 'success')
          item.hasRegistered = true
          item.registeredCount = (item.registeredCount || 0) + 1
        } else {
          showToast(apiRes.msg || '报名失败')
        }
      }
    })
  } catch (e) {
    showToast('操作失败，请重试')
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.page-container {
  background: $sqx-bg-page;
  min-height: 100vh;

  :deep(.sqx-nav-bar__side--right) {
    width: auto;
    min-width: 120rpx;
    padding-right: 8rpx;
  }
}

.activity-intro {
  padding: 28rpx 32rpx 24rpx;
  background: #fff;
}

.activity-intro__copy {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.activity-intro__title {
  color: $sqx-text-primary;
  font-size: 38rpx;
  font-weight: 800;
  line-height: 50rpx;
}

.activity-intro__desc {
  margin-top: 4rpx;
  color: $sqx-text-secondary;
  font-size: 23rpx;
  line-height: 32rpx;
}

.filter-bar {
  display: flex;
  align-items: center;
  gap: 16rpx;
  background: $sqx-bg-page;
  padding: 20rpx 24rpx 16rpx;
  height: auto;
  box-sizing: border-box;
}

.filter-item {
  flex: 1;
  height: 72rpx;
  padding: 0 22rpx;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  background: #fff;
  border: 1rpx solid rgba(29, 185, 84, 0.16);
  border-radius: $sqx-radius-md;
  box-shadow: 0 6rpx 16rpx rgba(33, 67, 47, 0.05);
}

.filter-text {
  font-size: 27rpx;
  font-weight: 600;
  color: $sqx-text-body;
}

.filter-divider {
  display: none;
}

.list-wrap {
  padding: 0 24rpx;
  padding-bottom: calc(40rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
}

.activity-card {
  margin-bottom: 24rpx;
  padding: 0;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  position: relative;
  border: 1rpx solid rgba(29, 185, 84, 0.1);
  border-radius: 24rpx;
  box-shadow: 0 12rpx 28rpx rgba(29, 185, 84, 0.1);
}

.activity-cover {
  width: 100%;
  height: 300rpx;
  overflow: hidden;
  background: #f0f2f5;
}

.activity-cover__img {
  width: 100%;
  height: 100%;
  display: block;
}

.activity-cover__veil {
  position: absolute;
  left: 0;
  right: 0;
  top: 0;
  height: 300rpx;
  display: flex;
  align-items: flex-start;
  justify-content: flex-start;
  padding: 20rpx;
  box-sizing: border-box;
  background: linear-gradient(180deg, rgba(10, 65, 30, 0.28), rgba(10, 65, 30, 0) 42%);
}

.activity-cover__label {
  padding: 8rpx 16rpx;
  color: #fff;
  background: rgba(10, 65, 30, 0.5);
  border: 1rpx solid rgba(255, 255, 255, 0.28);
  border-radius: $sqx-radius-pill;
  font-size: 22rpx;
  font-weight: 600;
}

.activity-body {
  padding: 22rpx 24rpx 24rpx;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  min-width: 0;
}

.activity-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16rpx;
}

.activity-tags {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8rpx;
  flex-shrink: 0;
  padding-top: 4rpx;
}

.activity-title {
  flex: 1;
  min-width: 0;
  font-size: 31rpx;
  font-weight: 800;
  color: $sqx-text-primary;
  line-height: 1.4;
}

.activity-meta-group {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.activity-meta {
  display: flex;
  align-items: center;
  gap: 8rpx;
  min-height: 32rpx;
}

.meta-icon {
  width: 24rpx;
  height: 24rpx;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;

  :deep(.u-icon) {
    display: flex !important;
    align-items: center;
    justify-content: center;
  }

  :deep(.u-icon__icon) {
    line-height: 1 !important;
  }
}

.meta-text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.4;
  min-width: 0;
  overflow-wrap: anywhere;
}

.activity-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8rpx;
}

.avatar-group {
  display: flex;
  align-items: center;
  gap: 8rpx;
  min-width: 0;
}

.avatar-item {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  border: 2rpx solid #fff;
  margin-left: -12rpx;

  &:first-child {
    margin-left: 0;
  }
}

.part-count {
  margin-left: 8rpx;
}

.action-btn {
  height: $sqx-btn-h-md;
  min-width: $sqx-btn-min-md;
  padding: 0 $sqx-btn-px-md;
  border-radius: $sqx-radius-round;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: $sqx-btn-fs-md;
  font-weight: 600;
  box-sizing: border-box;
  white-space: nowrap;
}

.btn-register {
  background: $sqx-brand-gradient;
  color: #fff;

  &.disabled {
    background: #EEF1F4;
    color: #5A6270;
    border: 1rpx solid #D7DCE3;
  }

  &.applied {
    background: $sqx-brand-light;
    color: $sqx-brand-dark;
  }
}

.btn-detail {
  background: $sqx-brand-light;
  color: $sqx-brand-dark;
}

.load-more-tip {
  text-align: center;
  padding: 32rpx 0;
}

.load-tip {
  display: flex;
  justify-content: center;
  padding: 60rpx 0;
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
</style>

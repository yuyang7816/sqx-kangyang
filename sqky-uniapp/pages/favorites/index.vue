<template>
  <view class="page-container">
  <sqx-nav-bar title="我的收藏" />

    <u-tabs class="top-region" :list="[{name:'商品'},{name:'食堂'}]" :current="curTab" @change="onTabChange" lineColor="#1DB954" activeStyle="color:#1DB954;font-weight:bold" />

    <view v-if="list.length === 0 && !loading" class="empty-box">
      <view class="empty-icon">❤️</view>
      <text>暂无收藏</text>
      <view class="btn-primary" style="width:220rpx;margin-top:24rpx;" @click="goExplore">去逛逛</view>
    </view>

    <!-- 商品 Tab -->
    <template v-if="curTab === 0 && list.length">
      <view v-for="item in list" :key="item.id" class="fav-card card" @click="goProduct(item.targetId)">
        <view class="fav-img">
          <sqx-image :src="item.image || DEFAULT_PLACEHOLDER" mode="aspectFit" />
        </view>
        <view class="fav-info">
          <view class="fav-name">{{ item.name }}</view>
          <view class="fav-price" v-if="item.price">¥{{ formatPrice(item.price) }}</view>
        </view>
        <view class="fav-actions">
          <view class="btn-cancel" @click.stop="cancelFav(item)">取消收藏</view>
          <view class="btn-buy" @click.stop="goProduct(item.targetId)">立即购买</view>
        </view>
      </view>
    </template>

    <!-- 食堂 Tab -->
    <template v-else-if="curTab === 1 && list.length">
      <view v-for="item in list" :key="item.id" class="fav-card card" @click="goDish(item.targetId)">
        <view class="fav-img">
          <sqx-image :src="item.image || DEFAULT_PLACEHOLDER" mode="aspectFit" />
        </view>
        <view class="fav-info">
          <view class="fav-name">{{ item.name }}</view>
          <view class="fav-time">{{ formatDate(item.createTime) }}</view>
        </view>
        <view class="fav-actions">
          <view class="btn-cancel" @click.stop="cancelFav(item)">取消收藏</view>
          <view class="btn-detail" @click.stop="goDish(item.targetId)">查看详情</view>
        </view>
      </view>
    </template>
    <u-loadmore :status="loadStatus" v-if="list.length > 0" />
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { ref } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiFavoriteList, apiToggleFavorite } from '@/api/index.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import { formatPrice, showToast, formatDate } from '@/utils/index.js'
import { mapFavoriteItem, extractPageList } from '@/utils/mallOrder.js'

const curTab = ref(0)
const list = ref([])
const page = ref(1)
const loading = ref(false)
const loadStatus = ref('loadmore')
const typeMap = [{ type: 'product' }, { type: 'dish' }]

const loadData = async (reset = false) => {
  if (loading.value) return
  if (!reset && loadStatus.value !== 'loadmore') return
  if (reset) { page.value = 1; list.value = []; loadStatus.value = 'loadmore' }
  loading.value = true
  try {
    await withListLoading(async () => {
      const type = typeMap[curTab.value].type
      const res = await apiFavoriteList(type, page.value, PAGE_LIMIT)
      if (res.code === 0) {
        const items = extractPageList(res.data).map(mapFavoriteItem)
        list.value = reset ? items : [...list.value, ...items]
        if (items.length < PAGE_LIMIT) loadStatus.value = 'nomore'
        else { loadStatus.value = 'loadmore'; page.value++ }
      } else {
        showToast(res.msg || '加载失败')
      }
    })
  } catch (e) {
    showToast('加载失败')
  } finally {
    loading.value = false
  }
}

onLoad(() => loadData(true))
onPullDownRefresh(() => loadData(true))
onReachBottom(() => { if (loadStatus.value === 'loadmore') loadData() })

const onTabChange = (i) => { curTab.value = typeof i === 'object' ? i.index : i; loadData(true) }

const cancelFav = async (item) => {
  try {
    const res = await apiToggleFavorite(typeMap[curTab.value].type, item.targetId)
    if (res.code === 0) {
      list.value = list.value.filter(i => i.id !== item.id)
      showToast('已取消收藏', 'success')
    } else {
      showToast(res.msg || '操作失败')
    }
  } catch (e) {
    showToast('操作失败')
  }
}

const goProduct = (id) => uni.navigateTo({ url: `/pages/mall/product?id=${id}` })
const goDish = (id) => uni.navigateTo({ url: `/pages/canteen/dish?id=${id}` })
const goExplore = () => curTab.value === 0 ? uni.switchTab({ url: '/pages/mall/index' }) : uni.navigateTo({ url: '/pages/canteen/index' })
</script>

<style lang="scss" scoped>
.page-container {
  min-height: 100vh;
  box-sizing: border-box;
}
.top-region {
  position: sticky;
  top: 0;
  z-index: 10;
  background: #fff;
}
.fav-card { margin: 16rpx 24rpx 0; display: flex; gap: 16rpx; }
.fav-img { width: 160rpx; height: 160rpx; border-radius: 12rpx; flex-shrink: 0; overflow: hidden; }
.fav-info { flex: 1; min-width: 0; display: flex; flex-direction: column; justify-content: space-between; }
.fav-name { font-size: 26rpx; font-weight: bold; color: #222; display: -webkit-box; -webkit-box-orient: vertical; -webkit-line-clamp: 2; overflow: hidden; }
.fav-price { font-size: 28rpx; font-weight: bold; color: #FF6B00; }
.fav-time { font-size: 28rpx; color: #999; }
.fav-actions { display: flex; flex-direction: column; justify-content: center; gap: 16rpx; flex-shrink: 0; }
.btn-cancel { padding: 12rpx 20rpx; border-radius: 28rpx; border: 2rpx solid #ddd; font-size: 26rpx; color: #999; text-align: center; }
.btn-buy { padding: 12rpx 20rpx; border-radius: 28rpx; background: #1DB954; font-size: 26rpx; color: #fff; text-align: center; }
.btn-detail { padding: 12rpx 20rpx; border-radius: 28rpx; border: 2rpx solid #1DB954; font-size: 26rpx; color: #1DB954; text-align: center; }
.empty-box {
  min-height: 60vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
  color: #999;
  font-size: 28rpx;
}
.empty-icon { font-size: 64rpx; line-height: 1; }
</style>

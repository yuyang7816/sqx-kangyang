<template>
  <view class="page-container address-page">
    <sqx-nav-bar :title="fromOrder ? '选择收货地址' : '收货地址'" />

    <view v-if="loading && list.length === 0" class="page-state">
      <u-loading-icon size="48" color="var(--sqx-brand)" />
      <text class="page-state__text">加载中...</text>
    </view>

    <view v-else-if="list.length === 0" class="page-state">
      <sqx-empty use-uicon icon="map" text="暂无收货地址" btn-text="新增地址" @action="addAddr" />
    </view>

    <view v-else class="addr-list">
      <view
        v-for="addr in list"
        :key="addr.id"
        class="addr-card"
        :class="{
          'addr-card--default': addr.isDefault,
          'addr-card--pickable': fromOrder,
          'addr-card--selected': fromOrder && isSelected(addr),
        }"
        @click="selectAddr(addr)"
      >
        <view v-if="fromOrder" class="addr-check" aria-hidden="true">
          <view class="addr-check__ring" :class="{ 'addr-check__ring--on': isSelected(addr) }">
            <u-icon
              v-if="isSelected(addr)"
              name="checkmark"
              color="#fff"
              size="14"
            />
          </view>
        </view>

        <view class="addr-main">
          <view class="addr-head">
            <view class="addr-who">
              <text class="addr-name">{{ addr.name }}</text>
              <text class="addr-phone">{{ addr.phone }}</text>
            </view>
            <text v-if="addr.isDefault" class="addr-badge">默认</text>
          </view>

          <text class="addr-detail">{{ addr.fullAddress }}</text>

          <view class="addr-actions" @click.stop>
            <view
              v-if="!addr.isDefault"
              class="addr-btn addr-btn--brand"
              @click="setDefault(addr)"
            >设为默认</view>
            <view class="addr-btn" @click="editAddr(addr.id)">编辑</view>
            <view class="addr-btn addr-btn--muted" @click="deleteAddr(addr)">删除</view>
          </view>
        </view>
      </view>

      <view class="loadmore-wrap">
        <u-loadmore :status="loadStatus" />
      </view>
    </view>

    <view class="footer-bar">
      <view class="add-btn" @click="addAddr">新增地址</view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { apiAddressList, apiAddressSetDefault, apiAddressDelete } from '@/api/index.js'
import { showToast } from '@/utils/index.js'
import { formatAddressVo, saveOrderAddressPick, markAddressDefaultChanged } from '@/utils/user.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'

const list = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = PAGE_LIMIT
const loadStatus = ref('loadmore')
const isFirstShow = ref(true)
const fromOrder = ref(false)
/** 下单选址当前选中项 */
const selectedId = ref('')

let eventChannel = null

onLoad(({ from, selectedId: sid }) => {
  fromOrder.value = from === 'order'
  if (sid) selectedId.value = String(sid)
  const pages = getCurrentPages()
  const pageInst = pages[pages.length - 1]
  eventChannel = pageInst?.getOpenerEventChannel?.() || null
})

onShow(() => {
  if (isFirstShow.value) {
    isFirstShow.value = false
    loadList(true)
    return
  }
  loadList(true)
})

onPullDownRefresh(() => {
  loadList(true)
})

onReachBottom(() => {
  if (loadStatus.value === 'loadmore') loadList(false)
})

/** 默认地址置顶，其余保持原有相对顺序 */
function sortDefaultFirst(items) {
  const defaults = []
  const others = []
  items.forEach((item) => {
    if (item.isDefault) defaults.push(item)
    else others.push(item)
  })
  return defaults.concat(others)
}

/** 刷新时保留当前展示顺序，仅同步字段（避免设默认后列表跳动） */
function mergeAddressListPreserveOrder(prev, incoming) {
  if (!prev.length) return sortDefaultFirst(incoming)
  const map = new Map(incoming.map((item) => [String(item.id), item]))
  const merged = []
  const seen = new Set()
  prev.forEach((item) => {
    const next = map.get(String(item.id))
    if (next) {
      merged.push(next)
      seen.add(String(item.id))
    }
  })
  incoming.forEach((item) => {
    if (!seen.has(String(item.id))) merged.push(item)
  })
  return merged
}

function applyDefaultFlag(items, targetId) {
  const id = String(targetId)
  return sortDefaultFirst(
    items.map((item) => ({
      ...item,
      isDefault: String(item.id) === id,
    }))
  )
}

async function loadList(reset = false) {
  if (loading.value) return
  if (!reset && loadStatus.value !== 'loadmore') return

  const prevList = reset ? [...list.value] : []

  if (reset) {
    page.value = 1
    loadStatus.value = 'loadmore'
  }

  loading.value = true
  try {
    await withListLoading(async () => {
      const res = await apiAddressList(page.value, pageSize)
      if (res.code !== 0) {
        showToast(res.msg || '加载失败')
        return
      }

      const rows = (res.data?.list || []).map(formatAddressVo)
      const ordered = reset
        ? (prevList.length ? mergeAddressListPreserveOrder(prevList, rows) : sortDefaultFirst(rows))
        : [...list.value, ...rows]
      list.value = ordered
      if (fromOrder.value && !selectedId.value) {
        const def = ordered.find((item) => item.isDefault) || ordered[0]
        if (def) selectedId.value = String(def.id)
      }
      loadStatus.value = rows.length < pageSize ? 'nomore' : 'loadmore'
      if (loadStatus.value === 'loadmore') page.value++
    })
  } catch (e) {
    showToast('加载失败，请重试')
  } finally {
    loading.value = false
  }
}

const isSelected = (addr) => String(addr.id) === String(selectedId.value)

const selectAddr = (addr) => {
  if (!fromOrder.value) return
  selectedId.value = String(addr.id)
  const normalized = saveOrderAddressPick(addr)
  eventChannel?.emit('selectAddr', normalized)
  setTimeout(() => {
    uni.navigateBack()
  }, 160)
}

const setDefault = async (addr) => {
  if (addr.isDefault) return
  const res = await apiAddressSetDefault(addr.id)
  if (res.code === 0) {
    showToast('已设为默认地址', 'success')
    list.value = applyDefaultFlag(list.value, addr.id)
    markAddressDefaultChanged()
  } else {
    showToast(res.msg || '设置失败')
  }
}

const deleteAddr = (addr) => {
  uni.showModal({
    title: '删除地址',
    content: '确定删除该收货地址吗？',
    confirmColor: '#1DB954',
    success: async ({ confirm }) => {
      if (!confirm) return
      const res = await apiAddressDelete(addr.id)
      if (res.code === 0) {
        showToast('已删除', 'success')
        loadList(true)
      } else {
        showToast(res.msg || '删除失败')
      }
    },
  })
}

const editAddr = (id) => uni.navigateTo({ url: `/pages/address/edit?id=${id}` })
const addAddr = () => uni.navigateTo({ url: '/pages/address/edit' })
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.address-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  padding-bottom: calc(160rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(160rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
}

.page-state {
  min-height: 50vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
}

.page-state__text {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.addr-list {
  padding: 20rpx $sqx-gap-page 12rpx;
  box-sizing: border-box;
}

.addr-card {
  display: flex;
  align-items: flex-start;
  gap: 20rpx;
  background: $sqx-bg-card;
  border-radius: $sqx-radius-xl;
  padding: 28rpx 28rpx 24rpx;
  margin-bottom: 16rpx;
  box-sizing: border-box;
  box-shadow: $sqx-shadow-card;
  border: 2rpx solid transparent;

  &--default {
    border-color: rgba(29, 185, 84, 0.22);
    background: linear-gradient(180deg, #f7fcf9 0%, #ffffff 48%);
  }

  &--selected {
    border-color: $sqx-brand;
  }

  &--pickable:active {
    transform: scale(0.99);
    opacity: 0.96;
  }
}

.addr-check {
  padding-top: 6rpx;
  flex-shrink: 0;
}

.addr-check__ring {
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  border: 3rpx solid $sqx-divider;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;

  &--on {
    border-color: $sqx-brand;
    background: $sqx-brand;
  }
}

.addr-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.addr-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16rpx;
}

.addr-who {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  gap: 8rpx 16rpx;
}

.addr-name {
  font-size: 32rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  line-height: 1.3;
  word-break: break-all;
}

.addr-phone {
  font-size: 26rpx;
  color: $sqx-text-body;
  line-height: 1.3;
  letter-spacing: 0.5rpx;
}

.addr-badge {
  flex-shrink: 0;
  margin-top: 4rpx;
  height: 36rpx;
  padding: 0 14rpx;
  border-radius: $sqx-radius-round;
  background: $sqx-brand;
  color: #fff;
  font-size: 20rpx;
  font-weight: 600;
  line-height: 36rpx;
}

.addr-detail {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.55;
  word-break: break-all;
}

.addr-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: 10rpx;
}

.addr-btn {
  height: $sqx-btn-h-sm;
  min-width: 96rpx;
  padding: 0 $sqx-btn-px-sm;
  border-radius: $sqx-radius-round;
  border: 1rpx solid $sqx-divider;
  background: $sqx-bg-page;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: $sqx-btn-fs-sm;
  font-weight: 500;
  color: $sqx-text-body;
  line-height: 1;

  &:active {
    opacity: 0.82;
  }

  &--brand {
    margin-right: auto;
    border-color: rgba(29, 185, 84, 0.35);
    background: $sqx-brand-light;
    color: $sqx-brand-dark;
    font-weight: 600;
  }

  &--muted {
    color: $sqx-text-secondary;
  }
}

.loadmore-wrap {
  padding: 8rpx 0 20rpx;
}

.footer-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 20;
  width: 100%;
  padding: 16rpx 32rpx;
  padding-bottom: calc(16rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  background: $sqx-bg-card;
  box-shadow: $sqx-shadow-footer;
  box-sizing: border-box;
}

.add-btn {
  width: 100%;
  height: $sqx-btn-h-lg;
  border-radius: $sqx-radius-pill;
  background: $sqx-brand-gradient;
  color: #fff;
  font-size: $sqx-btn-fs-lg;
  font-weight: 700;
  letter-spacing: 2rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;

  &:active {
    opacity: 0.92;
  }
}
</style>

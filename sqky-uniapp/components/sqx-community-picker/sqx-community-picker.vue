<template>
  <u-popup :show="show" mode="bottom" round="24" :closeOnClickOverlay="optional" @close="onClose">
    <view class="picker-wrap">
      <view class="picker-header">
        <text class="picker-title">选择所属社区</text>
        <text class="picker-sub">{{ subtitle }}</text>
      </view>

      <view v-if="loading" class="picker-loading">
        <u-loading-icon color="#1DB954" />
        <text>加载中...</text>
      </view>

      <scroll-view v-else scroll-y class="picker-body">
        <!-- 社区 -->
        <view class="step-label">社区</view>
        <view
          v-for="item in communities"
          :key="item.id"
          :class="['pick-item', selected.communityId === item.id ? 'active' : '']"
          @click="selectCommunity(item)"
        >
          <view class="pick-item-main">
            <sqx-image
              v-if="item.logo"
              class="pick-item-logo"
              :src="item.logo"
              mode="aspectFill"
            />
            <view v-else class="pick-item-logo pick-item-logo--placeholder">
              <u-icon name="home-fill" color="#1DB954" size="28" />
            </view>
            <view class="pick-item-copy">
              <text class="pick-item-name">{{ item.communityName }}</text>
              <text v-if="item.distanceText" class="pick-item-distance">距您 {{ item.distanceText }}</text>
            </view>
          </view>
          <u-icon v-if="selected.communityId === item.id" name="checkmark" color="#1DB954" size="36" />
        </view>

        <!-- 楼栋（可选） -->
        <template v-if="selected.communityId && buildings.length">
          <view class="step-label">楼栋（选填）</view>
          <view
            v-for="item in buildings"
            :key="item.id"
            :class="['pick-item', selected.buildingId === item.id ? 'active' : '']"
            @click="selectBuilding(item)"
          >
            <text>{{ item.buildingName }}</text>
            <u-icon v-if="selected.buildingId === item.id" name="checkmark" color="#1DB954" size="36" />
          </view>
        </template>

        <!-- 房间（可选） -->
        <template v-if="selected.buildingId && rooms.length">
          <view class="step-label">房间（选填）</view>
          <view
            v-for="item in rooms"
            :key="item.id"
            :class="['pick-item', selected.roomId === item.id ? 'active' : '']"
            @click="selected.roomId = item.id"
          >
            <text>{{ item.roomNo }}</text>
            <u-icon v-if="selected.roomId === item.id" name="checkmark" color="#1DB954" size="36" />
          </view>
        </template>
      </scroll-view>

      <view class="picker-footer">
        <view :class="['btn-primary', binding ? 'disabled' : '']" @click="confirm">
          {{ binding ? '绑定中...' : '确认绑定' }}
        </view>
        <view v-if="optional" class="btn-skip" @click="skip">稍后选择</view>
      </view>
    </view>
  </u-popup>
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue'
import { apiCommunityList, apiCommunityBuildings, apiCommunityRooms, apiCommunityBind } from '@/api/index.js'
import { getCurrentLocation } from '@/utils/location.js'
import { fetchAndSaveUserInfo } from '@/utils/user.js'
import { showToast } from '@/utils/index.js'

const props = defineProps({
  show: { type: Boolean, default: false },
  /** 可选模式：可跳过绑定，关闭弹层也视为跳过 */
  optional: { type: Boolean, default: false },
})
const emit = defineEmits(['update:show', 'success', 'skip'])

const loading = ref(false)
const binding = ref(false)
const communities = ref([])
const buildings = ref([])
const rooms = ref([])
const selected = reactive({ communityId: null, buildingId: null, roomId: null })

const subtitle = computed(() =>
  props.optional
    ? '绑定后可享受本地化服务，也可稍后在设置中选择'
    : '请选择所属社区，便于享受本地化服务'
)

const resetSelection = () => {
  selected.communityId = null
  selected.buildingId = null
  selected.roomId = null
  buildings.value = []
  rooms.value = []
}

const loadCommunities = async () => {
  loading.value = true
  try {
    const loc = await getCurrentLocation()
    const params = loc ? { latitude: loc.latitude, longitude: loc.longitude } : {}
    const res = await apiCommunityList(params)
    if (res.code === 0) {
      communities.value = res.data || []
    } else {
      showToast(res.msg || '社区列表加载失败')
    }
  } finally {
    loading.value = false
  }
}

const selectCommunity = async (item) => {
  selected.communityId = item.id
  selected.buildingId = null
  selected.roomId = null
  rooms.value = []
  const res = await apiCommunityBuildings(item.id)
  buildings.value = res.code === 0 ? (res.data || []) : []
}

const selectBuilding = async (item) => {
  selected.buildingId = item.id
  selected.roomId = null
  const res = await apiCommunityRooms(item.id)
  rooms.value = res.code === 0 ? (res.data || []) : []
}

const confirm = async () => {
  if (!selected.communityId) return showToast('请选择社区')
  binding.value = true
  try {
    const payload = { communityId: selected.communityId }
    if (selected.buildingId) payload.buildingId = selected.buildingId
    if (selected.roomId) payload.roomId = selected.roomId
    const res = await apiCommunityBind(payload)
    if (res.code === 0) {
      await fetchAndSaveUserInfo()
      showToast('社区绑定成功', 'success')
      emit('update:show', false)
      emit('success')
    } else {
      showToast(res.msg || '绑定失败')
    }
  } finally {
    binding.value = false
  }
}

/** 避免「稍后选择」关闭弹层时 @close 再次触发 skip */
let skipEmitted = false

const skip = () => {
  if (skipEmitted) return
  skipEmitted = true
  emit('update:show', false)
  emit('skip')
}

const onClose = () => {
  emit('update:show', false)
  if (props.optional && !skipEmitted) {
    skipEmitted = true
    emit('skip')
  }
}

watch(() => props.show, (v) => {
  if (v) {
    skipEmitted = false
    resetSelection()
    loadCommunities()
  }
})
</script>

<style lang="scss" scoped>
.picker-wrap {
  max-height: 80vh;
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 24rpx 24rpx 0 0;
}
.picker-header { padding: 32rpx 32rpx 16rpx; }
.picker-title { font-size: 32rpx; font-weight: bold; color: #222; display: block; }
.picker-sub { font-size: 28rpx; color: #999; margin-top: 8rpx; display: block; }
.picker-loading { padding: 80rpx; display: flex; flex-direction: column; align-items: center; gap: 16rpx; color: #999; }
.picker-body { flex: 1; max-height: 50vh; padding: 0 24rpx; }
.step-label { font-size: 28rpx; color: #999; padding: 20rpx 8rpx 8rpx; }
.pick-item {
  display: flex; justify-content: space-between; align-items: center;
  padding: 24rpx; margin-bottom: 12rpx; border-radius: 12rpx; background: #F5F7F9;
  font-size: 28rpx; color: #333;
}
.pick-item-main { display: flex; flex-direction: row; align-items: center; gap: 16rpx; flex: 1; min-width: 0; }
.pick-item-logo {
  width: 64rpx;
  height: 64rpx;
  border-radius: 16rpx;
  flex-shrink: 0;
  overflow: hidden;
  background: #fff;
}
.pick-item-logo--placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #E8F9EF;
}
.pick-item-copy { display: flex; flex-direction: column; gap: 6rpx; min-width: 0; }
.pick-item-name { font-size: 28rpx; color: inherit; }
.pick-item-distance { font-size: 26rpx; color: #999; }
.pick-item.active .pick-item-distance { color: #5cb87a; }
.pick-item.active { background: #E8F9EF; color: #1DB954; }
.picker-footer { padding: 24rpx 32rpx; padding-bottom: calc(24rpx + env(safe-area-inset-bottom)); }
.btn-skip {
  margin-top: 16rpx;
  text-align: center;
  font-size: 28rpx;
  color: #999;
  line-height: 1.5;
  padding: 12rpx 0;
}
</style>

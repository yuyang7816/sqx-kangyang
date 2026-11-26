<template>
  <view class="page-container px-24 address-edit-page">
    <sqx-nav-bar :title="editId ? '编辑地址' : '新增地址'" />

    <view class="card mt-16">
      <u-form :model="form" labelWidth="80" :labelStyle="{ whiteSpace: 'nowrap' }">
        <u-form-item label="收货人" borderBottom>
          <u-input v-model="form.name" placeholder="请输入姓名" border="none" />
        </u-form-item>
        <u-form-item label="手机号码" borderBottom>
          <u-input v-model="form.phone" type="number" maxlength="11" placeholder="请输入手机号" border="none" />
        </u-form-item>

        <!-- 地图选点：定位当前位置 + 可拖动/搜索调整 -->
        <u-form-item label="所在位置" borderBottom>
          <view class="loc-row" @click="onPickLocation">
            <view class="loc-row__main">
              <text class="loc-row__region" :class="{ 'is-ph': !form.region }">
                {{ form.region || '点击地图选点 / 定位' }}
              </text>
              <text v-if="form.locationName" class="loc-row__poi">{{ form.locationName }}</text>
            </view>
            <view class="loc-row__action">
              <u-icon name="map-fill" color="#1DB954" size="36" />
              <text class="loc-row__action-text">{{ locating ? '定位中' : '选点' }}</text>
            </view>
          </view>
        </u-form-item>

        <u-form-item label="详细地址" borderBottom>
          <u-input
            v-model="form.detail"
            placeholder="街道、楼栋、门牌号（可修改）"
            border="none"
          />
        </u-form-item>

        <view class="manual-region" @click="openRegionPicker">
          <text class="manual-region__text">省市区不准？手动选择</text>
          <u-icon name="arrow-right" color="#bbb" size="24" />
        </view>

        <u-form-item label="设为默认">
          <template #right>
            <u-switch v-model="form.isDefault" activeColor="#1DB954" />
          </template>
        </u-form-item>
      </u-form>
    </view>

    <view class="footer-bar">
      <view :class="['btn-primary', submitting ? 'disabled' : '']" @click="save">
        {{ submitting ? '保存中...' : '保存地址' }}
      </view>
    </view>

    <u-picker
      ref="regionPickerRef"
      :show="showPicker"
      :columns="regionData"
      :defaultIndex="regionIndex"
      :loading="regionLoading"
      keyName="label"
      @confirm="onRegionConfirm"
      @cancel="showPicker = false"
      @change="onRegionChange"
    />
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import {
  apiAddressAdd,
  apiAddressEdit,
  apiAddressList,
  apiRegionTree,
  apiReverseGeocode,
} from '@/api/index.js'
import { showToast } from '@/utils/index.js'
import { mapFormToAddressBo, mapAddressToForm, formatAddressVo } from '@/utils/user.js'
import { chooseMapLocationNearMe, chooseMapLocation } from '@/utils/location.js'

const form = reactive({
  name: '',
  phone: '',
  region: '',
  detail: '',
  locationName: '',
  isDefault: false,
  latitude: null,
  longitude: null,
})
const submitting = ref(false)
const locating = ref(false)
const showPicker = ref(false)
const regionLoading = ref(false)
const regionTree = ref([])
const regionData = ref([[], [], []])
const regionIndex = ref([0, 0, 0])
const regionPickerRef = ref(null)
const editId = ref('')

function buildRegionColumns(tree, provIdx = 0, cityIdx = 0) {
  if (!tree?.length) return [[], [], []]
  const provinces = tree
  const cities = provinces[provIdx]?.children || []
  const districts = cities[cityIdx]?.children || []
  return [provinces, cities, districts]
}

async function loadRegionTree() {
  regionLoading.value = true
  try {
    const res = await apiRegionTree()
    if (res.code === 0 && Array.isArray(res.data) && res.data.length) {
      regionTree.value = res.data
      regionData.value = buildRegionColumns(res.data)
      regionIndex.value = [0, 0, 0]
    }
  } catch (e) {
    // 手动选省市区为兜底，失败不阻断地图选点
  } finally {
    regionLoading.value = false
  }
}

const openRegionPicker = () => {
  if (!regionTree.value.length) {
    showToast('省市区数据加载中，请稍后')
    return
  }
  showPicker.value = true
}

const onRegionChange = (e) => {
  const { columnIndex, index, indexs } = e
  const tree = regionTree.value
  const picker = regionPickerRef.value
  if (!tree.length || !picker?.setColumnValues) return

  if (columnIndex === 0) {
    const cities = tree[index]?.children || []
    const districts = cities[0]?.children || []
    picker.setColumnValues(1, cities)
    picker.setColumnValues(2, districts)
    regionIndex.value = [index, 0, 0]
  } else if (columnIndex === 1) {
    const provIdx = indexs?.[0] ?? 0
    const districts = tree[provIdx]?.children?.[index]?.children || []
    picker.setColumnValues(2, districts)
    regionIndex.value = [provIdx, index, 0]
  }
}

const onRegionConfirm = (e) => {
  form.region = e.value.map((v) => v.label).join(' ')
  showPicker.value = false
}

function stripRegionPrefix(text, province, city, district) {
  let s = String(text || '').trim()
  const parts = [province, city, district].filter(Boolean)
  for (const p of parts) {
    if (s.startsWith(p)) s = s.slice(p.length).trim()
  }
  return s
}

async function fillFromMapPoint(point) {
  if (!point) return
  form.latitude = point.latitude
  form.longitude = point.longitude
  form.locationName = point.name || ''

  let province = ''
  let city = ''
  let district = ''
  let street = ''
  let streetNo = ''

  try {
    const geo = await apiReverseGeocode(String(point.latitude), String(point.longitude))
    if (geo?.code === 0 && geo.data) {
      province = geo.data.province || ''
      city = geo.data.city || province
      district = geo.data.district || ''
      street = geo.data.town || ''
      streetNo = geo.data.road || ''
    }
  } catch (e) {}

  if (province || city || district) {
    form.region = [province, city, district].filter(Boolean).join(' ')
  }

  // 详细地址：优先 POI 名，否则街道门牌；去掉省市区前缀，方便补楼栋
  let detail =
    point.name ||
    [street, streetNo].filter(Boolean).join('') ||
    stripRegionPrefix(point.address, province, city, district) ||
    point.address ||
    ''
  detail = stripRegionPrefix(detail, province, city, district)
  if (detail) form.detail = detail
}

async function onPickLocation() {
  if (locating.value) return
  locating.value = true
  try {
    let point = null
    let located = true
    if (form.latitude != null && form.longitude != null) {
      point = await chooseMapLocation({
        latitude: form.latitude,
        longitude: form.longitude,
      })
    } else {
      const ret = await chooseMapLocationNearMe()
      point = ret.point
      located = ret.located
      if (!located) {
        // #ifdef H5
        showToast('未获取定位：请允许浏览器定位，或用 HTTPS / 真机预览')
        // #endif
        // #ifndef H5
        showToast('未获取定位，请在系统设置中允许位置权限')
        // #endif
      }
    }
    if (!point) {
      if (!form.region) {
        showToast('未选中位置，可点右侧定位按钮或手动选省市区')
      }
      return
    }
    uni.showLoading({ title: '解析地址...', mask: true })
    await fillFromMapPoint(point)
    uni.hideLoading()
    if (!form.region) {
      showToast('已选点，请核对详细地址或手动选省市区')
    } else {
      showToast('位置已更新', 'success')
    }
  } catch (e) {
    uni.hideLoading()
    showToast('定位失败，请重试或手动选择')
  } finally {
    locating.value = false
  }
}

onLoad(async ({ id }) => {
  loadRegionTree()
  if (id) {
    editId.value = id
    await loadAddress(id)
  }
})

async function loadAddress(id) {
  const res = await apiAddressList()
  if (res.code === 0) {
    const raw = res.data?.list || res.data || []
    const addr = raw.map(formatAddressVo).find((a) => String(a.id) === String(id))
    if (addr) {
      Object.assign(form, mapAddressToForm(addr))
      form.locationName = ''
      form.latitude = null
      form.longitude = null
    }
  }
}

const save = async () => {
  if (!form.name.trim()) return showToast('请输入收货人姓名')
  if (!/^1[3-9]\d{9}$/.test(form.phone)) return showToast('请输入正确的手机号')
  if (!form.region) return showToast('请在地图选点或手动选择省市区')
  if (!form.detail.trim()) return showToast('请输入详细地址（楼栋门牌）')
  submitting.value = true
  try {
    const data = mapFormToAddressBo(form, editId.value || undefined)
    const res = editId.value ? await apiAddressEdit(data) : await apiAddressAdd(data)
    if (res.code === 0) {
      showToast('保存成功', 'success')
      setTimeout(() => uni.navigateBack(), 1000)
    } else {
      showToast(res.msg || '保存失败')
    }
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.address-edit-page {
  padding-bottom: calc(160rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(160rpx + env(safe-area-inset-bottom));
}

.mt-16 {
  margin-top: 16rpx;
}

.loc-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  width: 100%;
}

.loc-row__main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.loc-row__region {
  font-size: 28rpx;
  color: $sqx-text-body;
  line-height: 1.4;

  &.is-ph {
    color: $sqx-text-placeholder;
  }
}

.loc-row__poi {
  font-size: 22rpx;
  color: $sqx-text-secondary;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.loc-row__action {
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2rpx;
}

.loc-row__action-text {
  font-size: 20rpx;
  color: $sqx-brand;
}

.manual-region {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8rpx 0 20rpx;
}

.manual-region__text {
  font-size: 24rpx;
  color: $sqx-text-secondary;
}

.footer-bar {
  padding-bottom: calc(16rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
}
</style>

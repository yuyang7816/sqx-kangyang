<script setup>
/**
 * 地图选点面板：可内嵌表单，也可作为弹层使用。
 * 布局：地图 → 搜索 → 附近/搜索结果列表
 */
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { mapApi } from '@/api/modules/map'
import { loadLeaflet, createChinaTileLayer } from '@/utils/leafletLoader'

const props = defineProps({
  /** dialog：弹层；inline：直接嵌在表单中 */
  mode: { type: String, default: 'inline' },
  modelValue: { type: Boolean, default: false },
  latitude: { type: [Number, String], default: null },
  longitude: { type: [Number, String], default: null },
  address: { type: String, default: '' },
})

const emit = defineEmits(['update:modelValue', 'confirm', 'change'])

const DEFAULT_CENTER = { lat: 34.2324, lng: 108.891 }
const mapElId = `admin-map-picker-${Math.random().toString(36).slice(2, 9)}`

const keyword = ref('')
const listLoading = ref(false)
const listError = ref('')
const places = ref([])
const selected = ref(null)
const center = ref({ ...DEFAULT_CENTER })

let map = null
let marker = null
let Lref = null
let searchTimer = null
let nearbyTimer = null
let emitTimer = null

const isDialog = computed(() => props.mode === 'dialog')
const visible = computed({
  get: () => props.modelValue,
  set: (v) => emit('update:modelValue', v),
})

function placeKey(item) {
  if (!item) return ''
  return `${item.title || ''}|${item.latitude}|${item.longitude}`
}

const selectedKey = computed(() => placeKey(selected.value))

function isSelected(item) {
  return selectedKey.value && placeKey(item) === selectedKey.value
}

function toNum(v) {
  // 注意：Number(null) === 0，不能把「未选点」当成 Null Island
  if (v == null || v === '') return null
  const n = Number(v)
  return Number.isFinite(n) ? n : null
}

function buildAddressText(item) {
  const title = String(item?.title || '').trim()
  const addr = String(item?.address || '').trim()
  if (title && addr) {
    if (addr.includes(title)) return addr
    return `${addr}${title}`
  }
  return addr || title
}

function formatDistance(meters) {
  if (meters == null || meters === '') return ''
  const m = Number(meters)
  if (!Number.isFinite(m)) return ''
  if (m < 100) return '<100m'
  if (m < 1000) return `${Math.round(m)}m`
  return `${(m / 1000).toFixed(1)}km`
}

function payloadFromItem(item) {
  return {
    title: item?.title || '',
    address: buildAddressText(item),
    latitude: toNum(item?.latitude),
    longitude: toNum(item?.longitude),
  }
}

function emitChange(item) {
  if (!item) return
  const payload = payloadFromItem(item)
  clearTimeout(emitTimer)
  emitTimer = setTimeout(() => {
    emit('change', payload)
  }, 0)
}

function closePicker() {
  visible.value = false
}

function confirmPick() {
  if (!selected.value) {
    ElMessage.warning('请先选择一个地点')
    return
  }
  emit('confirm', payloadFromItem(selected.value))
  visible.value = false
}

function setMarker(lat, lng) {
  if (!map || !Lref) return
  const latLng = Lref.latLng(lat, lng)
  if (!marker) {
    marker = Lref.marker(latLng, { draggable: true }).addTo(map)
    marker.on('dragend', () => {
      const p = marker.getLatLng()
      onMapPointChanged(p.lat, p.lng, true)
    })
  } else {
    marker.setLatLng(latLng)
  }
}

function panTo(lat, lng, zoom) {
  if (!map) return
  map.setView([lat, lng], zoom || map.getZoom() || 16)
  setMarker(lat, lng)
}

async function loadNearby(lat, lng, kw = '') {
  listLoading.value = true
  listError.value = ''
  try {
    const list = await mapApi.placeNearby(lat, lng, kw || undefined, 1000)
    places.value = Array.isArray(list) ? list : []
    if (!selected.value && places.value.length) {
      selectPlace(places.value[0], false)
    } else if (selected.value) {
      const latN = toNum(selected.value.latitude)
      const lngN = toNum(selected.value.longitude)
      const hit = places.value.find(
        (p) => Math.abs(toNum(p.latitude) - latN) < 1e-6 && Math.abs(toNum(p.longitude) - lngN) < 1e-6,
      )
      if (hit) selected.value = hit
    }
  } catch (e) {
    places.value = []
    listError.value = e?.msg || e?.message || '附近地点加载失败'
  } finally {
    listLoading.value = false
  }
}

async function onMapPointChanged(lat, lng, reverse = false) {
  center.value = { lat, lng }
  setMarker(lat, lng)
  if (reverse) {
    try {
      const geo = await mapApi.reverseGeocode(lat, lng)
      const title = geo?.address || '地图选点'
      const parts = [geo?.province, geo?.city, geo?.district, geo?.town, geo?.road].filter(Boolean)
      selected.value = {
        title,
        address: parts.join('') || title,
        latitude: lat,
        longitude: lng,
        distance: 0,
      }
    } catch (_) {
      selected.value = {
        title: '地图选点',
        address: `${lat.toFixed(6)}, ${lng.toFixed(6)}`,
        latitude: lat,
        longitude: lng,
        distance: 0,
      }
    }
    emitChange(selected.value)
  }
  clearTimeout(nearbyTimer)
  nearbyTimer = setTimeout(() => {
    loadNearby(lat, lng, keyword.value.trim())
  }, 280)
}

function selectPlace(item, moveMap = true) {
  if (!item) return
  selected.value = item
  const lat = toNum(item.latitude)
  const lng = toNum(item.longitude)
  if (lat == null || lng == null) return
  center.value = { lat, lng }
  if (moveMap) panTo(lat, lng, 17)
  else setMarker(lat, lng)
  emitChange(item)
}

function onSearchInput() {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(async () => {
    const q = keyword.value.trim()
    if (q.length >= 2) {
      listLoading.value = true
      listError.value = ''
      try {
        const [suggest, nearby] = await Promise.all([
          mapApi.placeSuggest(q).catch((e) => ({ __err: e })),
          mapApi.placeNearby(center.value.lat, center.value.lng, q, 1000).catch((e) => ({ __err: e })),
        ])
        const suggestList = Array.isArray(suggest) ? suggest : []
        const nearbyList = Array.isArray(nearby) ? nearby : []
        const merged = []
        const seen = new Set()
        for (const item of [...suggestList, ...nearbyList]) {
          const key = `${item.title}|${item.latitude}|${item.longitude}`
          if (seen.has(key)) continue
          seen.add(key)
          merged.push(item)
        }
        places.value = merged
        if (!merged.length) {
          const err = suggest?.__err || nearby?.__err
          listError.value = err?.msg || err?.message || '未找到相关地点'
        }
      } catch (e) {
        places.value = []
        listError.value = e?.msg || e?.message || '搜索失败'
      } finally {
        listLoading.value = false
      }
      return
    }
    loadNearby(center.value.lat, center.value.lng)
  }, 400)
}

/** 浏览器定位；失败返回 null（不弹窗，供初始化静默使用） */
function getBrowserLocation() {
  return new Promise((resolve) => {
    if (!navigator.geolocation) {
      resolve(null)
      return
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        const lat = Number(pos.coords.latitude)
        const lng = Number(pos.coords.longitude)
        if (!Number.isFinite(lat) || !Number.isFinite(lng)) {
          resolve(null)
          return
        }
        resolve({ lat, lng })
      },
      () => resolve(null),
      { enableHighAccuracy: true, timeout: 8000, maximumAge: 60000 },
    )
  })
}

async function locateMe() {
  const pos = await getBrowserLocation()
  if (!pos) {
    ElMessage.warning('定位失败，请允许浏览器定位权限或手动选点')
    return
  }
  panTo(pos.lat, pos.lng, 16)
  onMapPointChanged(pos.lat, pos.lng, true)
}

async function initMap() {
  try {
    Lref = await loadLeaflet()
    await nextTick()
    const el = document.getElementById(mapElId)
    if (!el) return

    const propLat = toNum(props.latitude)
    const propLng = toNum(props.longitude)
    // 0,0（Null Island）视为未选点，避免新增时 Number(null) 历史坑或脏数据
    const hasPropCoord =
      propLat != null &&
      propLng != null &&
      !(Math.abs(propLat) < 1e-8 && Math.abs(propLng) < 1e-8)

    let lat0 = hasPropCoord ? propLat : null
    let lng0 = hasPropCoord ? propLng : null
    let usedCurrentLocation = false

    // 新增（无经纬度）时优先用当前位置，失败再回退默认城市中心
    if (!hasPropCoord) {
      const pos = await getBrowserLocation()
      if (pos) {
        lat0 = pos.lat
        lng0 = pos.lng
        usedCurrentLocation = true
      } else {
        lat0 = DEFAULT_CENTER.lat
        lng0 = DEFAULT_CENTER.lng
      }
    }

    center.value = { lat: lat0, lng: lng0 }

    if (map) {
      map.remove()
      map = null
      marker = null
    }

    map = Lref.map(el, {
      center: [lat0, lng0],
      zoom: 16,
      zoomControl: true,
    })
    // 国内环境 OSM 常无法加载（灰图），改用国内可访问瓦片
    createChinaTileLayer(Lref).addTo(map)

    map.on('click', (e) => {
      onMapPointChanged(e.latlng.lat, e.latlng.lng, true)
    })

    setMarker(lat0, lng0)

    if (hasPropCoord) {
      selected.value = {
        title: props.address || '已选位置',
        address: props.address || '',
        latitude: lat0,
        longitude: lng0,
        distance: 0,
      }
    }
    // 先修正弹层尺寸再拉附近，避免灰图 + 错误时机叠加
    setTimeout(() => map?.invalidateSize(), 80)
    setTimeout(() => map?.invalidateSize(), 320)

    if (usedCurrentLocation) {
      // 回填地址并把经纬度写入表单
      await onMapPointChanged(lat0, lng0, true)
    } else {
      await loadNearby(lat0, lng0)
    }
  } catch (e) {
    ElMessage.error(e?.message || '地图初始化失败')
  }
}

function destroyMap() {
  clearTimeout(searchTimer)
  clearTimeout(nearbyTimer)
  clearTimeout(emitTimer)
  if (map) {
    map.remove()
    map = null
  }
  marker = null
  Lref = null
  places.value = []
  selected.value = null
  keyword.value = ''
  listError.value = ''
}

watch(
  () => props.modelValue,
  async (open) => {
    if (!isDialog.value) return
    if (open) {
      await nextTick()
      initMap()
    } else {
      destroyMap()
    }
  },
)

onMounted(async () => {
  if (!isDialog.value) {
    await nextTick()
    initMap()
  }
})

watch(
  () => [props.latitude, props.longitude],
  ([lat, lng]) => {
    const latN = toNum(lat)
    const lngN = toNum(lng)
    if (!map || latN == null || lngN == null) return
    const cur = center.value
    if (Math.abs(cur.lat - latN) < 1e-6 && Math.abs(cur.lng - lngN) < 1e-6) return
    panTo(latN, lngN, 16)
    selected.value = {
      title: props.address || selected.value?.title || '已选位置',
      address: props.address || selected.value?.address || '',
      latitude: latN,
      longitude: lngN,
      distance: 0,
    }
    loadNearby(latN, lngN)
  },
)

onBeforeUnmount(destroyMap)
</script>

<template>
  <!-- 弹层模式 -->
  <el-dialog
    v-if="isDialog"
    v-model="visible"
    title="选择地点"
    width="720px"
    top="6vh"
    destroy-on-close
    @closed="destroyMap"
  >
    <div class="map-picker">
      <div class="map-picker__map-wrap">
        <div :id="mapElId" class="map-picker__map" />
        <button type="button" class="map-picker__locate" title="定位到当前位置" @click="locateMe">◎</button>
      </div>
      <div class="map-picker__search">
        <el-input
          v-model="keyword"
          clearable
          placeholder="搜索地点"
          @input="onSearchInput"
          @clear="loadNearby(center.lat, center.lng)"
        />
      </div>
      <div v-loading="listLoading" class="map-picker__list">
        <div
          v-for="(item, idx) in places"
          :key="`${item.title}-${item.latitude}-${item.longitude}-${idx}`"
          :class="['map-picker__item', isSelected(item) && 'is-active']"
          @click="selectPlace(item)"
        >
          <div class="map-picker__item-main">
            <div class="map-picker__item-title">{{ item.title || '未命名地点' }}</div>
            <div class="map-picker__item-addr">
              <span v-if="item.distance != null" class="map-picker__item-dist-inline">{{ formatDistance(item.distance) }}</span>
              {{ item.address || `${item.province || ''}${item.city || ''}${item.district || ''}` }}
            </div>
          </div>
        </div>
        <div v-if="!listLoading && listError" class="map-picker__empty map-picker__empty--error">{{ listError }}</div>
        <div v-else-if="!listLoading && !places.length" class="map-picker__empty">暂无地点，试试搜索或点击地图</div>
      </div>
    </div>
    <template #footer>
      <el-space>
        <el-button @click="closePicker">取消</el-button>
        <el-button type="primary" :disabled="!selected" @click="confirmPick">确定</el-button>
      </el-space>
    </template>
  </el-dialog>

  <!-- 内嵌模式：直接显示在表单项下方 -->
  <div v-else class="map-picker map-picker--inline">
    <div class="map-picker__map-wrap">
      <div :id="mapElId" class="map-picker__map" />
      <button type="button" class="map-picker__locate" title="定位到当前位置" @click="locateMe">◎</button>
    </div>
    <div class="map-picker__search">
      <el-input
        v-model="keyword"
        clearable
        placeholder="搜索地点"
        @input="onSearchInput"
        @clear="loadNearby(center.lat, center.lng)"
      />
    </div>
    <div v-loading="listLoading" class="map-picker__list map-picker__list--inline">
      <div
        v-for="(item, idx) in places"
        :key="`${item.title}-${item.latitude}-${item.longitude}-${idx}`"
        :class="['map-picker__item', isSelected(item) && 'is-active']"
        @click="selectPlace(item)"
      >
        <div class="map-picker__item-main">
          <div class="map-picker__item-title">{{ item.title || '未命名地点' }}</div>
          <div class="map-picker__item-addr">
            <span v-if="item.distance != null" class="map-picker__item-dist-inline">{{ formatDistance(item.distance) }}</span>
            {{ item.address || `${item.province || ''}${item.city || ''}${item.district || ''}` }}
          </div>
        </div>
      </div>
      <div v-if="!listLoading && listError" class="map-picker__empty map-picker__empty--error">{{ listError }}</div>
      <div v-else-if="!listLoading && !places.length" class="map-picker__empty">暂无地点，试试搜索或点击地图</div>
    </div>
  </div>
</template>

<style scoped>
.map-picker {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 100%;
}

.map-picker--inline {
  min-height: 0;
}

.map-picker__map-wrap {
  position: relative;
  height: 240px;
  border-radius: 10px;
  overflow: hidden;
  background: #e8eef3;
  border: 1px solid var(--el-border-color-lighter);
}

.map-picker__map {
  width: 100%;
  height: 100%;
  z-index: 1;
}

.map-picker__locate {
  position: absolute;
  right: 12px;
  bottom: 12px;
  z-index: 500;
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  cursor: pointer;
  font-size: 16px;
  line-height: 36px;
  color: #303133;
}

.map-picker__search :deep(.el-input__wrapper) {
  border-radius: 10px;
  background: #f3f5f7;
  box-shadow: none;
}

.map-picker__list {
  flex: 1;
  min-height: 180px;
  max-height: 240px;
  overflow: auto;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 10px;
  background: #fff;
}

.map-picker__list--inline {
  max-height: 220px;
}

.map-picker__item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 14px;
  border-bottom: 1px solid var(--el-border-color-extra-light);
  cursor: pointer;
}

.map-picker__item:hover {
  background: #f7f9fb;
}

.map-picker__item.is-active {
  background: var(--el-color-primary-light-9);
}

.map-picker__item-main {
  flex: 1;
  min-width: 0;
}

.map-picker__item-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  line-height: 1.35;
}

.map-picker__item-addr {
  margin-top: 4px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
  line-height: 1.4;
}

.map-picker__item-dist-inline {
  margin-right: 8px;
  color: var(--el-text-color-secondary);
}

.map-picker__empty {
  padding: 28px 16px;
  text-align: center;
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.map-picker__empty--error {
  color: var(--el-color-danger);
  padding: 20px 16px;
  line-height: 1.5;
}
</style>

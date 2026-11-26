<script setup>
import { computed } from 'vue'
import MapLocationPicker from '@/components/common/MapLocationPicker.vue'

const props = defineProps({
  address: { type: String, default: '' },
  latitude: { type: [Number, String], default: null },
  longitude: { type: [Number, String], default: null },
  addressLabel: { type: String, default: '社区地址' },
})

const emit = defineEmits(['update:address', 'update:latitude', 'update:longitude'])

const hasCoord = computed(() => props.latitude != null && props.longitude != null
  && props.latitude !== '' && props.longitude !== '')

function formatCoord(v) {
  if (v == null || v === '') return ''
  const n = Number(v)
  return Number.isFinite(n) ? n.toFixed(7) : String(v)
}

function onAddressInput(val) {
  emit('update:address', val)
}

function clearLocation() {
  emit('update:address', '')
  emit('update:latitude', null)
  emit('update:longitude', null)
}

function onPickChange(payload) {
  if (!payload) return
  emit('update:address', payload.address || '')
  emit('update:latitude', payload.latitude ?? null)
  emit('update:longitude', payload.longitude ?? null)
}
</script>

<template>
  <el-form-item :label="addressLabel">
    <div class="loc-inline">
      <MapLocationPicker
        mode="inline"
        :latitude="latitude"
        :longitude="longitude"
        :address="address"
        @change="onPickChange"
      />
      <div class="loc-inline__meta">
        <el-tag v-if="hasCoord" type="success" effect="plain" size="small">
          纬度 {{ formatCoord(latitude) }} · 经度 {{ formatCoord(longitude) }}
        </el-tag>
        <el-tag v-else type="info" effect="plain" size="small">尚未选点</el-tag>
        <el-button v-if="hasCoord || address" link type="danger" @click="clearLocation">清除</el-button>
      </div>
    </div>
  </el-form-item>

  <el-form-item label="地址详情">
    <el-input
      :model-value="address"
      type="textarea"
      :rows="2"
      placeholder="在上方地图搜索或点选后自动回填，可再微调"
      @update:model-value="onAddressInput"
    />
  </el-form-item>
</template>

<style scoped>
.loc-inline {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.loc-inline__meta {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}
</style>

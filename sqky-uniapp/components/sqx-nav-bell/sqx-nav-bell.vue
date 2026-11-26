<template>
  <view class="sqx-nav-bell" :style="rootStyle" @click="$emit('click')">
    <view class="sqx-nav-bell__icon" :style="iconBoxStyle">
      <u-icon name="bell" :size="iconPx" :color="color" />
      <view v-if="displayCount" class="sqx-nav-bell__badge" :style="badgeStyle">
        {{ displayCount }}
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  /** 未读消息数 */
  count: { type: [Number, String], default: 0 },
  /** 铃铛尺寸，u-icon 按 px */
  iconSize: { type: [Number, String], default: 36 },
  color: { type: String, default: '#333333' },
  max: { type: Number, default: 99 },
})

defineEmits(['click'])

const displayCount = computed(() => {
  const n = Number(props.count)
  if (!Number.isFinite(n) || n <= 0) return ''
  return n > props.max ? `${props.max}+` : String(Math.floor(n))
})

const iconPx = computed(() => {
  const n = Number(props.iconSize)
  if (!Number.isFinite(n) || n <= 0) return 36
  return n
})

/** 按未读文案动态算角标尺寸（px） */
const badgeMetrics = computed(() => {
  const text = displayCount.value
  if (!text) return { w: 0, h: 0, font: 0, padX: 0 }
  const len = text.length
  const h = 20
  const font = len >= 3 ? 11 : 12
  const padX = len <= 1 ? 0 : 4
  const w = len <= 1 ? h : Math.max(h, len * 8 + padX * 2)
  return { w, h, font, padX }
})

/** 角标外伸量：一半压在图标上，一半在外侧 —— 根节点用同值 padding 吃掉外伸 */
const overhang = computed(() => {
  const { w, h } = badgeMetrics.value
  if (!w) return { x: 0, y: 0 }
  return { x: Math.ceil(w * 0.45), y: Math.ceil(h * 0.45) }
})

const rootStyle = computed(() => ({
  paddingTop: `${overhang.value.y}px`,
  paddingRight: `${overhang.value.x}px`,
  paddingBottom: '0px',
  paddingLeft: '0px',
}))

const iconBoxStyle = computed(() => ({
  width: `${iconPx.value}px`,
  height: `${iconPx.value}px`,
}))

const badgeStyle = computed(() => {
  const m = badgeMetrics.value
  if (!m.w) return {}
  return {
    width: m.padX ? 'auto' : `${m.w}px`,
    minWidth: `${m.w}px`,
    height: `${m.h}px`,
    lineHeight: `${m.h}px`,
    fontSize: `${m.font}px`,
    paddingLeft: `${m.padX}px`,
    paddingRight: `${m.padX}px`,
    borderRadius: `${m.h / 2}px`,
    // 锚在图标右上角，外伸由 root padding 承接，不会被裁切
    top: `${-overhang.value.y}px`,
    right: `${-overhang.value.x}px`,
  }
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.sqx-nav-bell {
  flex-shrink: 0;
  overflow: visible;
  z-index: 2;
  box-sizing: content-box;
}

.sqx-nav-bell__icon {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: visible;
}

.sqx-nav-bell__badge {
  position: absolute;
  z-index: 3;
  background: $sqx-danger;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  pointer-events: none;
  font-weight: 600;
}
</style>

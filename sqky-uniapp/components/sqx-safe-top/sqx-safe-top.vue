<template>
  <view class="sqx-safe-top-wrap">
    <view
      class="sqx-safe-top"
      :class="{ 'sqx-safe-top--fixed': fixed }"
      :style="{ background: bg, zIndex: wrapZIndex }"
    >
      <view class="sqx-safe-top__status" :style="{ height: nav.statusBarHeight + 'px' }" />
      <view
        class="sqx-safe-top__body"
        :style="bodyStyle"
      >
        <slot />
      </view>
    </view>
    <view v-if="fixed && placeholder && !overlay" class="sqx-safe-top__ph" :style="{ height: nav.totalHeight + 'px' }" />
  </view>
</template>

<script setup>
import { computed } from 'vue'
import { getNavBarInfo } from '@/utils/navBar.js'

const props = defineProps({
  /** 是否 fixed 定位 */
  fixed: { type: Boolean, default: true },
  /** fixed 时是否插入等高占位，避免内容被挡 */
  placeholder: { type: Boolean, default: true },
  /**
   * 背景色。顶栏角色约定：
   * - 内容型（首页/社区）：var(--sqx-bg-nav-soft) 极浅绿，不与下方 hero 叠绿
   * - 工具型（商城/服务）：var(--sqx-brand) 实心绿，搜索为主工具
   */
  bg: { type: String, default: '#ffffff' },
  /** 是否为右侧胶囊/安全区预留间距 */
  capsulePadding: { type: Boolean, default: true },
  /** 左侧内边距 px */
  paddingLeft: { type: Number, default: 12 },
  /**
   * 右侧内边距 px；不传则按 getNavBarInfo().contentRight 动态计算
   * （安全区 + 微信胶囊 + 铃铛角标外溢）
   */
  paddingRight: { type: Number, default: undefined },
  /**
   * 单控件顶栏（如仅搜索）：左右 padding 均分，总留白不变 → 宽度不变、整体右移居中
   * 右侧仍不低于 edgeRight，避免压胶囊
   */
  balancePadding: { type: Boolean, default: false },
  zIndex: { type: Number, default: 100 },
  /** fixed 浮层模式（不占位，盖在内容上方） */
  overlay: { type: Boolean, default: false },
})

const nav = getNavBarInfo()

const wrapZIndex = computed(() => props.overlay ? Math.max(props.zIndex, 999) : props.zIndex)

const bodyStyle = computed(() => {
  const dynamicRight = props.capsulePadding ? nav.contentRight : 12
  let left = props.paddingLeft
  let right = props.paddingRight != null
    ? Math.max(dynamicRight, props.paddingRight)
    : dynamicRight

  if (props.balancePadding) {
    const total = left + right
    const mid = Math.round(total / 2)
    const minRight = props.capsulePadding ? nav.edgeRight : 12
    right = Math.max(minRight, mid)
    left = Math.max(0, total - right)
  }

  return {
    height: nav.navBarHeight + 'px',
    paddingLeft: left + 'px',
    paddingRight: right + 'px',
  }
})
</script>

<style lang="scss" scoped>
.sqx-safe-top-wrap {
  flex-shrink: 0;
}

.sqx-safe-top {
  width: 100%;
  box-sizing: border-box;

  &--fixed {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
  }

  &__status {
    width: 100%;
    min-height: constant(safe-area-inset-top);
    min-height: env(safe-area-inset-top);
    box-sizing: border-box;
  }

  &__body {
    display: flex;
    align-items: center;
    box-sizing: border-box;
    width: 100%;
    overflow: visible;
  }

  &__ph {
    width: 100%;
    min-height: calc(44px + constant(safe-area-inset-top));
    min-height: calc(44px + env(safe-area-inset-top));
    flex-shrink: 0;
  }
}
</style>

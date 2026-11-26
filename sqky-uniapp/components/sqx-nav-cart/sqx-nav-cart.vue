<template>
  <view
    class="sqx-nav-cart"
    :class="{
      'sqx-nav-cart--on-green': onGreen,
      'sqx-nav-cart--bump': bump,
    }"
    @click="$emit('click')"
  >
    <!--
      对齐详情页 footer 购物车：热区兜住角标，角标落在热区右上角内侧
      不外探屏幕 / 不压住车标 / 尺寸可读
    -->
    <view class="sqx-nav-cart__hit">
      <view class="sqx-nav-cart__icon">
        <u-icon name="shopping-cart" :size="iconPx" :color="resolvedColor" />
      </view>
      <view v-if="displayCount" class="sqx-nav-cart__badge">
        {{ displayCount }}
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  count: { type: [Number, String], default: 0 },
  iconSize: { type: [Number, String], default: 36 },
  color: { type: String, default: '' },
  variant: { type: String, default: 'default' },
  max: { type: Number, default: 99 },
  bump: { type: Boolean, default: false },
})

defineEmits(['click'])

const onGreen = computed(() => props.variant === 'on-green')

const displayCount = computed(() => {
  const n = Number(props.count)
  if (!Number.isFinite(n) || n <= 0) return ''
  return n > props.max ? `${props.max}+` : String(Math.floor(n))
})

const iconPx = computed(() => {
  if (onGreen.value) return 24
  const n = Number(props.iconSize)
  if (!Number.isFinite(n) || n <= 0) return 36
  return n
})

const resolvedColor = computed(() => {
  if (props.color) return props.color
  return onGreen.value ? '#1DB954' : '#333333'
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.sqx-nav-cart {
  flex-shrink: 0;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: center;

  &:active {
    opacity: 0.88;
  }

  &--bump .sqx-nav-cart__hit {
    animation: sqx-cart-bump 420ms ease;
  }
}

/* 热区：与搜索胶囊同高，图标在热区内水平/垂直居中 */
.sqx-nav-cart__hit {
  position: relative;
  width: 72rpx;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
}

.sqx-nav-cart__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
}

.sqx-nav-cart--on-green .sqx-nav-cart__hit {
  width: 64rpx;
  height: 64rpx;
}

.sqx-nav-cart--on-green .sqx-nav-cart__icon {
  width: 64rpx;
  height: 64rpx;
  border-radius: $sqx-radius-round;
  background: #fff;
  box-shadow: 0 4rpx 12rpx rgba(8, 117, 48, 0.16);
}

.sqx-nav-cart__badge {
  position: absolute;
  top: -2rpx;
  right: -2rpx;
  z-index: 3;
  min-width: 32rpx;
  height: 32rpx;
  padding: 0 8rpx;
  border-radius: 16rpx;
  background: $sqx-danger;
  color: #fff;
  font-size: 20rpx;
  font-weight: 700;
  line-height: 28rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  pointer-events: none;
  border: 2rpx solid #fff;
  box-shadow: 0 2rpx 6rpx rgba(255, 68, 68, 0.35);
}

.sqx-nav-cart--on-green .sqx-nav-cart__badge {
  top: -6rpx;
  right: -6rpx;
}

@keyframes sqx-cart-bump {
  0% {
    transform: scale(1);
  }
  35% {
    transform: scale(1.08);
  }
  70% {
    transform: scale(0.97);
  }
  100% {
    transform: scale(1);
  }
}
</style>

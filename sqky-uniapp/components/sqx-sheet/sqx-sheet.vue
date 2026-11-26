<template>
  <!--
    底部表单面板（替代 u-popup）
    关键：
    1) 父页 .page 是 flex 列时必须 flex:none，否则 fixed 层命中盒错乱 → 未聚焦的 input 点不到，原生 textarea 仍可点
    2) 遮罩与面板必须拉开 z-index，避免遮罩盖住面板
    3) 不用 transform 动画、不在内容区绑 touchmove
  -->
  <view v-if="show" class="sqx-sheet" :style="{ zIndex: zIndex }">
    <view class="sqx-sheet__mask" @click="onMaskClick" @touchmove.stop.prevent />
    <view class="sqx-sheet__panel" :style="panelStyle" @click.stop>
      <view
        v-if="closeable"
        class="sqx-sheet__close"
        hover-class="sqx-sheet__close--hover"
        hover-stay-time="150"
        @click="close"
      >
        <u-icon name="close" color="#909399" size="18" bold />
      </view>
      <slot />
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  show: { type: Boolean, default: false },
  closeable: { type: Boolean, default: true },
  closeOnClickOverlay: { type: Boolean, default: true },
  round: { type: [String, Number], default: 20 },
  zIndex: { type: [String, Number], default: 10070 },
})

const emit = defineEmits(['update:show', 'close', 'open'])

const panelStyle = computed(() => {
  const r = typeof props.round === 'number' ? `${props.round}px` : String(props.round)
  const withUnit = /^\d+$/.test(r) ? `${r}px` : r
  return {
    borderTopLeftRadius: withUnit,
    borderTopRightRadius: withUnit,
  }
})

function close() {
  emit('update:show', false)
  emit('close')
}

function onMaskClick() {
  if (props.closeOnClickOverlay) close()
}
</script>

<style lang="scss" scoped>
.sqx-sheet {
  position: fixed;
  left: 0;
  right: 0;
  top: 0;
  bottom: 0;
  width: 100%;
  height: 100%;
  /* 与 App.vue 里 .u-popup 同理：父级 flex 列时不能参与 flex 分配 */
  flex: none !important;
  overflow: hidden;
}

.sqx-sheet__mask {
  position: absolute;
  left: 0;
  right: 0;
  top: 0;
  bottom: 0;
  z-index: 1;
  background: rgba(0, 0, 0, 0.5);
}

.sqx-sheet__panel {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 2;
  background: #fff;
  max-height: 85vh;
  width: 100%;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
  overflow: hidden;
}

.sqx-sheet__close {
  position: absolute;
  top: 15px;
  right: 15px;
  z-index: 3;
  padding: 6px;
}

.sqx-sheet__close--hover {
  opacity: 0.4;
}
</style>

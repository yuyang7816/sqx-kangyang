<script setup>
import { onLaunch, onShow } from '@dcloudio/uni-app'
import { enforceColdStartAuth, refreshSessionData, syncTabBarUnreadBadge } from '@/composables/useShellGate.js'
import { loadDefaultAvatar } from '@/utils/loadDefaultAvatar.js'
import { applyFontScale } from '@/utils/fontScale.js'
import { captureInviteFromQuery } from '@/utils/invite.js'

onLaunch((options) => {
  loadDefaultAvatar()
  applyFontScale()
  // #ifdef H5
  // #app 可能尚未挂载，下一帧再应用一次
  setTimeout(() => applyFontScale(), 50)
  // #endif
  captureInviteFromQuery(options?.query || options || {})
  if (enforceColdStartAuth()) return
  refreshSessionData()
})

onShow((options) => {
  captureInviteFromQuery(options?.query || {})
  syncTabBarUnreadBadge()
  applyFontScale()
})
</script>

<style lang="scss">
@import "@/styles/shell-tokens.scss";
@import "@/uni_modules/uview-plus/index.scss";

page {
  background-color: $sqx-bg-page;
  font-size: calc(28rpx * var(--sqx-font-scale, 1));
  color: $sqx-text-body;
  width: 100%;
  box-sizing: border-box;
  overflow-x: hidden;
}

/* 长辈模式 class 由 applyFontScale 切换；字号倍率写入 --sqx-font-scale（字体大小 × 长辈模式） */

/* 全局公共样式 */
.flex { display: flex; }
.flex-1 { flex: 1; }
.flex-row { display: flex; flex-direction: row; }
.flex-col { display: flex; flex-direction: column; }
.align-center { align-items: center; }
.justify-between { justify-content: space-between; }
.justify-center { justify-content: center; }
.text-center { text-align: center; }
.text-right { text-align: right; }
.text-primary { color: $sqx-brand; }
.text-orange { color: $sqx-orange; }
.text-gray { color: $sqx-text-secondary; }
.text-sm { font-size: calc(24rpx * var(--sqx-font-scale, 1)); }
.text-lg { font-size: calc(34rpx * var(--sqx-font-scale, 1)); }
.text-xl { font-size: calc(40rpx * var(--sqx-font-scale, 1)); }
.text-bold { font-weight: bold; }
.bg-white { background: #fff; }
.bg-green { background: $sqx-brand; }
.rounded { border-radius: $sqx-radius-md; }
.rounded-full { border-radius: 9999rpx; }
.p-24 { padding: 24rpx; }
.px-24 { padding-left: 24rpx; padding-right: 24rpx; }
.py-16 { padding-top: 16rpx; padding-bottom: 16rpx; }
.mb-16 { margin-bottom: 16rpx; }
.mt-16 { margin-top: 16rpx; }
.w-full { width: 100%; }
.shadow { box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.06); }

/* 页面容器 */
.page-container {
  min-height: 100vh;
  width: 100%;
  box-sizing: border-box;
  overflow-x: hidden;
  background: $sqx-bg-page;
  padding-bottom: 40rpx;
}

/* 通用卡片（逐步迁移至 sqx-card） */
.card {
  background: $sqx-bg-card;
  border-radius: $sqx-radius-lg;
  padding: $sqx-padding-card;
  box-shadow: $sqx-shadow-card;
  box-sizing: border-box;
  max-width: 100%;
}

/* 左右留白：配合 block 自动宽度，避免 100% 宽度 + margin 溢出 */
.mx-24 {
  margin-left: 24rpx;
  margin-right: 24rpx;
  box-sizing: border-box;
  max-width: 100%;
}

/* 绿色主按钮 */
.btn-primary {
  background: $sqx-brand;
  color: #fff;
  border-radius: $sqx-radius-round;
  height: $sqx-btn-h-lg;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: $sqx-btn-fs-lg;
  font-weight: bold;
  width: 100%;
  box-sizing: border-box;
}
.btn-primary.disabled {
  background: #EEF1F4;
  color: #5A6270;
  border: 1rpx solid #D7DCE3;
  opacity: 1;
}

/* 橙色按钮 */
.btn-orange {
  background: $sqx-orange;
  color: #fff;
  border-radius: $sqx-radius-pill;
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
  font-weight: bold;
}

/* 分割线 */
.divider {
  height: 1rpx;
  background: #F0F0F0;
  margin: 0 24rpx;
}

/* 固定底栏 */
.footer-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  padding: 16rpx 32rpx;
  padding-bottom: calc(16rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
  box-shadow: 0 -2rpx 16rpx rgba(0,0,0,0.08);
  display: flex;
  align-items: center;
  z-index: 99;
}

/* Tag 状态按钮：与 sqx-tag md 同规格 */
.tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  height: $sqx-btn-h-sm;
  padding: 0 $sqx-btn-px-sm;
  border-radius: $sqx-radius-round;
  font-size: $sqx-btn-fs-sm;
  font-weight: 600;
  line-height: 1;
  white-space: nowrap;
  border: 1rpx solid transparent;
}
.tag-green {
  background: $sqx-brand-light;
  color: $sqx-brand-dark;
  border-color: rgba(29, 185, 84, 0.22);
}
.tag-orange {
  background: $sqx-orange-light;
  color: $sqx-orange;
  border-color: rgba(255, 107, 0, 0.22);
}
.tag-gray {
  background: #EEF1F4;
  color: #5A6270;
  border-color: #D7DCE3;
}
.tag-red {
  background: #FEECEC;
  color: #F56C6C;
  border-color: rgba(245, 108, 108, 0.22);
}
.tag-blue {
  background: #E8F0FE;
  color: $sqx-blue;
  border-color: rgba(41, 121, 255, 0.22);
}
.tag-purple {
  background: $sqx-purple-light;
  color: $sqx-purple;
  border-color: rgba(124, 58, 237, 0.22);
}

/* 卡片/列表次要操作按钮 · 全站统一 md 规格 */
.sqx-btn-md {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  height: $sqx-btn-h-md;
  min-width: $sqx-btn-min-md;
  padding: 0 $sqx-btn-px-md;
  border-radius: $sqx-radius-round;
  font-size: $sqx-btn-fs-md;
  font-weight: 600;
  line-height: 1;
  white-space: nowrap;
  flex-shrink: 0;
}

/* 空状态 */
.empty-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 120rpx 40rpx;
  color: #bbb;
  font-size: 28rpx;
}
.empty-icon {
  font-size: 120rpx;
  margin-bottom: 24rpx;
}

/*
 * uview-plus u-popup 默认 flex:1；员工发布 sqx-sheet 同样挂在 flex 列 .page 下。
 * 不设 flex:none 时：关闭态 popup 会与 scroll-view 平分高度出现白块；
 * 打开态 sheet 的 fixed 命中盒错乱 → 未聚焦 input（WebView）点不到，原生 textarea 仍可输入。
 */
.u-popup,
.sqx-sheet {
  flex: none !important;
}

/*
 * H5：uni.showModal 默认 z-index≈999，会被 u-popup(10075)/sqx-sheet(10070) 盖住。
 * 与 uview 提升 uni-toast 同理，把 modal 提到弹层之上。
 */
/* #ifdef H5 */
uni-modal {
  z-index: 10100 !important;
}
/* #endif */
</style>

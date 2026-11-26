import { useStore } from '@/store/index.js'

/**
 * 字体大小档位（小/标准/大 ↔ 后端 0/1/2）
 * 存储 key 仍为 normal/large/xlarge
 * - normal(小) 0.85
 * - large(标准) 1：默认
 * - xlarge(大) 1.28
 * 长辈模式开启时由 ELDER_SCALE 统一接管，忽略手动档位
 */
const FONT_SIZE_SCALES = {
  normal: 0.85,
  large: 1,
  xlarge: 1.28,
}

/** 长辈模式固定倍率（开启后不再叠加手动字号） */
const ELDER_SCALE = 1.18

/** 当前 UI 字号倍率 */
export const getFontScale = () => {
  const store = useStore()
  if (store.elderMode) return ELDER_SCALE
  return FONT_SIZE_SCALES[store.fontSize] ?? 1
}

/**
 * 写入到 CSS calc 的倍率。
 * H5 已通过 html font-size 做全局 rpx 缩放，此处固定为 1，避免叠乘。
 * 小程序等无 rem 方案的端仍返回真实倍率。
 */
export const getCssFontScale = () => {
  // #ifdef H5
  return 1
  // #endif
  // #ifndef H5
  return getFontScale()
  // #endif
}

let remBasePx = 0
let resizeBound = false

const captureRemBase = () => {
  // #ifdef H5
  if (typeof document === 'undefined') return 16
  const root = document.documentElement
  const prev = root.style.fontSize
  root.style.fontSize = ''
  const base = parseFloat(window.getComputedStyle(root).fontSize) || 16
  root.style.fontSize = prev
  remBasePx = base
  return base
  // #endif
  return 16
}

const applyRemScale = (scale) => {
  // #ifdef H5
  if (typeof document === 'undefined') return
  const root = document.documentElement
  if (!remBasePx) captureRemBase()
  // 中档恢复 uni 默认；小/大改 html font-size，驱动全站 rpx
  if (Math.abs(scale - 1) < 0.001) {
    root.style.removeProperty('font-size')
  } else {
    root.style.fontSize = `${(remBasePx * scale).toFixed(4)}px`
  }
  // #endif
}

/**
 * 同步适老化状态到 DOM。
 * H5：用 html font-size 驱动全页 rpx 缩放；CSS 变量供非 H5 / 显式 calc 使用。
 */
export const applyFontScale = () => {
  const store = useStore()
  const scale = getFontScale()
  // #ifdef H5
  if (typeof document === 'undefined') return
  const root = document.documentElement
  // H5 用 rem 缩放，变量保持 1，避免与 calc(... * var) 叠乘
  root.style.setProperty('--sqx-font-scale', '1')
  root.classList.toggle('sqx-elder-mode', !!store.elderMode)

  ;[
    document.getElementById('app'),
    document.querySelector('uni-app'),
    document.querySelector('uni-page-body'),
    document.body,
  ].filter(Boolean).forEach((el) => {
    el.style.setProperty('--sqx-font-scale', '1')
  })

  applyRemScale(scale)

  // 清除历史 zoom / transform 残留
  ;[
    document.getElementById('app'),
    document.querySelector('uni-app'),
    document.body,
  ].filter(Boolean).forEach((el) => {
    el.style.removeProperty('zoom')
    if (el.style.transform && /scale\(/.test(el.style.transform)) {
      el.style.removeProperty('transform')
      el.style.removeProperty('transform-origin')
      el.style.removeProperty('width')
    }
  })

  if (!resizeBound && typeof window !== 'undefined') {
    resizeBound = true
    window.addEventListener('resize', () => {
      remBasePx = 0
      setTimeout(() => applyFontScale(), 50)
    })
  }
  // #endif
}

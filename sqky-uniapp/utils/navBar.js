/**
 * 跨端导航栏/状态栏尺寸（微信小程序胶囊、APP 刘海、H5 safe-area）
 * 右侧留白含未读角标外溢预留，避免铃铛红点被裁切
 */
const BASE_RIGHT_GAP = 12
/** 未读角标相对铃铛向右/上外溢的预留（px） */
const BADGE_OVERHANG = 10

export function getNavBarInfo() {
  const sys = uni.getSystemInfoSync()
  const statusBarHeight = sys.statusBarHeight || 0
  // 部分 Android / App 端会返回 safeArea.top = 0，但状态栏高度有效。
  // 取两者较大值，避免刘海屏首屏内容顶到状态栏下方。
  const safeAreaTop = Math.max(statusBarHeight, sys.safeArea?.top || 0)
  const windowWidth = sys.windowWidth || 375

  const safeAreaRight = Math.max(
    0,
    sys.safeAreaInsets?.right || 0,
    sys.safeArea ? Math.max(0, windowWidth - sys.safeArea.right) : 0,
  )

  let navBarHeight = 44
  let capsuleRight = 0
  let capsuleWidth = 0
  let capsuleHeight = 32
  let hasCapsule = false

  // #ifdef MP-WEIXIN
  try {
    const menu = uni.getMenuButtonBoundingClientRect()
    if (menu && menu.width > 0) {
      hasCapsule = true
      navBarHeight = (menu.top - statusBarHeight) * 2 + menu.height
      // 内容区右缘需停在胶囊左侧，再加少量间隙
      capsuleRight = Math.max(0, windowWidth - menu.left) + 8
      capsuleWidth = menu.width
      capsuleHeight = menu.height
    }
  } catch (e) {}
  // #endif

  // 无胶囊：安全区 + 基础边距；有胶囊：取胶囊避让与安全区较大值
  const edgeRight = hasCapsule
    ? Math.max(capsuleRight, safeAreaRight + BASE_RIGHT_GAP)
    : safeAreaRight + BASE_RIGHT_GAP
  // 再叠加角标外溢预留，保证铃铛红点不被裁切
  const contentRight = edgeRight + BADGE_OVERHANG

  const totalHeight = safeAreaTop + navBarHeight

  return {
    statusBarHeight: safeAreaTop,
    navBarHeight,
    totalHeight,
    /** @deprecated 兼容旧用法，等同 contentRight */
    capsuleRight: contentRight,
    capsuleWidth,
    capsuleHeight,
    windowWidth,
    safeAreaRight,
    hasCapsule,
    /** 右侧硬避让（胶囊/安全区，不含角标外溢） */
    edgeRight,
    /** 导航内容区右侧 padding（含安全区/胶囊/角标预留） */
    contentRight,
    badgeOverhang: BADGE_OVERHANG,
  }
}

/** Vue 组合式 API */
export function useNavBar() {
  return getNavBarInfo()
}

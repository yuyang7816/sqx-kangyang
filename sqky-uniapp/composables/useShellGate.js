/**
 * Shell 门禁：登录态 / 实名 / TabBar 角标 / 冷启动鉴权
 */
import { useStore, setUserInfo, setToken, setCartCount, setUnreadCount as setStoreUnreadCount } from '@/store/index.js'
import { apiGetUserInfo, apiUnreadCount, apiCartList } from '@/api/index.js'
import { cartTotalQty } from '@/utils/mallOrder.js'
import { normalizeUserInfo, isRealnameVerified, isRealnamePending } from '@/utils/user.js'

/** TabBar 页面路径（与 pages.json tabBar.list 一致） */
export const TAB_PAGE_PATHS = [
  '/pages/index/index',
  '/pages/community/index',
  '/pages/mall/index',
  '/pages/service/index',
  '/pages/my/index',
]

/** 「我的」Tab 在 tabBar.list 中的下标 */
export const MY_TAB_INDEX = 4

/** 无需登录即可访问的页面（冷启动白名单） */
export const PUBLIC_PAGE_PATHS = [
  '/pages/auth/login',
  '/pages/settings/agreement',
]

export function isTabPage(url) {
  if (!url) return false
  return TAB_PAGE_PATHS.includes(url.split('?')[0])
}

/** 统一路由：Tab 页 switchTab，其余 navigateTo */
export function navigateToPage(url) {
  if (!url) return
  const path = url.split('?')[0]
  if (TAB_PAGE_PATHS.includes(path)) {
    uni.switchTab({ url: path })
  } else {
    uni.navigateTo({ url })
  }
}

function currentPagePath() {
  const pages = getCurrentPages()
  const cur = pages[pages.length - 1]
  return cur ? `/${cur.route}` : ''
}

/** 登录门禁：未登录跳转 login 并携带回跳地址 */
export function checkLoginGate(redirect) {
  const store = useStore()
  if (store.token) return true
  const r = redirect || currentPagePath()
  const q = r ? `?redirect=${encodeURIComponent(r)}` : ''
  uni.navigateTo({ url: `/pages/auth/login${q}` })
  return false
}

/** 实名门禁：支付/发布/提现等场景复用 */
export function checkRealnameGate() {
  const store = useStore()
  if (!store.token) {
    uni.navigateTo({ url: '/pages/auth/login' })
    return false
  }
  const u = store.userInfo || {}
  if (isRealnameVerified(u)) return true
  if (isRealnamePending(u)) {
    uni.showModal({
      title: '实名审核中',
      content: '您的实名认证正在审核，请耐心等待',
      showCancel: false,
    })
    return false
  }
  const rejectHint = u.realnameRejectReason ? `\n驳回原因：${u.realnameRejectReason}` : ''
  uni.showModal({
    title: '需要实名认证',
    content: `使用该功能前请先完成实名认证${rejectHint}`,
    confirmText: '去认证',
    cancelText: '取消',
    success: (res) => {
      if (res.confirm) uni.navigateTo({ url: '/pages/auth/realname' })
    },
  })
  return false
}

/** 清除 TabBar「我的」角标（未读只展示在首页铃铛，不再挂 Tab） */
export function syncTabBarUnreadBadge() {
  if (!isTabPage(currentPagePath())) return
  try {
    uni.removeTabBarBadge({ index: MY_TAB_INDEX })
  } catch (e) {
    /* 无角标时部分端会抛错，忽略 */
  }
}

/** 更新未读数（供首页铃铛展示），并确保 TabBar 无角标 */
export function setUnreadCount(n) {
  setStoreUnreadCount(n)
  syncTabBarUnreadBadge()
}

/** 冷启动：无 token 时跳转登录页 */
export function enforceColdStartAuth() {
  const token = uni.getStorageSync('token')
  if (token) return false
  const path = currentPagePath()
  if (PUBLIC_PAGE_PATHS.some((p) => path.startsWith(p))) return false
  uni.reLaunch({
    url: `/pages/auth/login?redirect=${encodeURIComponent('/pages/index/index')}`,
  })
  return true
}

/** 已登录时刷新用户/未读/购物车 */
export function refreshSessionData() {
  const token = uni.getStorageSync('token')
  const userInfo = uni.getStorageSync('userInfo')
  if (!token) {
    syncTabBarUnreadBadge(0)
    return
  }
  setToken(token)
  if (userInfo) setUserInfo(normalizeUserInfo(userInfo))
  apiGetUserInfo()
    .then((res) => {
      if (res.code === 0 && res.data) setUserInfo(normalizeUserInfo(res.data))
    })
    .catch(() => {})
  apiUnreadCount()
    .then((res) => {
      if (res.code === 0) setUnreadCount(res.data || 0)
    })
    .catch(() => {
      syncTabBarUnreadBadge(0)
    })
  apiCartList()
    .then((res) => {
      if (res.code === 0) setCartCount(cartTotalQty(res.data || []))
    })
    .catch(() => {})
}

/**
 * 页面 onShow 门禁（登录 / 实名）
 * @param {{ requireLogin?: boolean, requireRealname?: boolean, redirect?: string }} options
 */
export function useShellGateOnShow(options = {}) {
  const { requireLogin = false, requireRealname = false, redirect } = options
  if (requireLogin && !checkLoginGate(redirect)) return false
  if (requireRealname && !checkRealnameGate()) return false
  return true
}

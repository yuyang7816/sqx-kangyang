import { reactive } from 'vue'
import { FALLBACK_DEFAULT_AVATAR } from '@/common/assets.js'

const store = reactive({
  // 用户信息
  userInfo: uni.getStorageSync('userInfo') || null,
  token: uni.getStorageSync('token') || '',
  // 购物车数量
  cartCount: 0,
  // 未读消息数
  unreadCount: 0,
  // 适老化设置
  elderMode: uni.getStorageSync('elderMode') || false,
  // normal=小 / large=中(默认) / xlarge=大
  fontSize: uni.getStorageSync('fontSize') || 'large',
  // sys_config.default_avatar
  defaultAvatar: uni.getStorageSync('defaultAvatar') || FALLBACK_DEFAULT_AVATAR,
})

export const useStore = () => store

export const setUserInfo = (info) => {
  store.userInfo = info
  uni.setStorageSync('userInfo', info)
}

export const setToken = (token) => {
  store.token = token
  uni.setStorageSync('token', token)
}

export const clearUser = () => {
  store.userInfo = null
  store.token = ''
  uni.removeStorageSync('userInfo')
  uni.removeStorageSync('token')
}

export const setCartCount = (n) => { store.cartCount = n }
export const setUnreadCount = (n) => { store.unreadCount = n }

/** 延迟应用，避免与 utils/fontScale 形成顶层循环依赖 */
const scheduleApplyFontScale = () => {
  setTimeout(() => {
    import('@/utils/fontScale.js').then((m) => m.applyFontScale()).catch(() => {})
  }, 0)
}

export const setElderMode = (v) => {
  store.elderMode = v
  uni.setStorageSync('elderMode', v)
  scheduleApplyFontScale()
}
export const setFontSize = (v) => {
  store.fontSize = v
  uni.setStorageSync('fontSize', v)
  scheduleApplyFontScale()
}

export const setDefaultAvatar = (url) => {
  if (!url) return
  store.defaultAvatar = url
  uni.setStorageSync('defaultAvatar', url)
}

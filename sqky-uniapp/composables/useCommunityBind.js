/**
 * 社区绑定门禁：本地化服务（活动/食堂/报修/邻里等）需绑定社区后使用
 */
import { ref, computed } from 'vue'
import { useStore } from '@/store/index.js'
import { resolvePageUrl } from '@/utils/jumpRoute.js'

/** 强社区属性页面（前缀匹配） */
export const COMMUNITY_LOCAL_PATH_PREFIXES = [
  '/pages/activity/',
  '/pages/canteen/',
  '/pages/repair/',
  '/pages/neighbor/',
  '/pages/volunteer/',
  '/pages/job/',
]

/** page 短键 / jumpUrl 中视为社区本地的入口 */
export const COMMUNITY_LOCAL_PAGE_KEYS = new Set([
  'activity',
  'canteen',
  'repair',
  'neighbor',
  'volunteer',
  'job',
  'community',
])

export function getCommunityId(userInfo) {
  const id = userInfo?.communityId
  if (id == null || id === '') return null
  return id
}

export function hasCommunityBound(userInfo) {
  return getCommunityId(userInfo) != null
}

export function isCommunityLocalPath(url) {
  if (!url) return false
  const path = String(url).split('?')[0]
  const normalized = path.startsWith('/') ? path : `/${path}`
  return COMMUNITY_LOCAL_PATH_PREFIXES.some((p) => normalized === p.slice(0, -1) || normalized.startsWith(p))
}

/** Banner / 金刚区 jump 是否社区本地 */
export function isCommunityLocalJump(item) {
  if (!item) return false
  const { jumpType, jumpUrl, jumpId, url, key } = item
  if (key && COMMUNITY_LOCAL_PAGE_KEYS.has(String(key))) return true
  if (jumpType === 'activity') return true
  if (jumpType === 'page' || (!jumpType && (jumpUrl || url))) {
    const raw = jumpUrl || url || ''
    if (COMMUNITY_LOCAL_PAGE_KEYS.has(String(raw))) return true
    const resolved = resolvePageUrl(raw)
    if (isCommunityLocalPath(resolved)) return true
  }
  if (url && isCommunityLocalPath(url)) return true
  return false
}

/**
 * 页面内复用：picker 显隐 + 门禁
 * @returns {{ communityId: import('vue').ComputedRef, bound: import('vue').ComputedRef, communityPickerShow: import('vue').Ref<boolean>, openCommunityPicker: Function, checkCommunityGate: Function, onCommunityBound: Function }}
 */
export function useCommunityBind() {
  const store = useStore()
  const communityPickerShow = ref(false)
  const communityId = computed(() => getCommunityId(store.userInfo))
  const bound = computed(() => communityId.value != null)

  const openCommunityPicker = () => {
    communityPickerShow.value = true
  }

  /**
   * @param {{ tip?: string }=} options
   * @returns {boolean} 已绑定 true；未绑定会弹窗引导，返回 false
   */
  const checkCommunityGate = (options = {}) => {
    if (bound.value) return true
    const tip = options.tip || '绑定社区后可使用本地化服务与活动'
    uni.showModal({
      title: '请先绑定社区',
      content: tip,
      confirmText: '去绑定',
      cancelText: '取消',
      success: (res) => {
        if (res.confirm) openCommunityPicker()
      },
    })
    return false
  }

  /** 绑定成功后由页面自行刷新 */
  const onCommunityBound = (cb) => {
    if (typeof cb === 'function') cb()
  }

  return {
    communityId,
    bound,
    communityPickerShow,
    openCommunityPicker,
    checkCommunityGate,
    onCommunityBound,
  }
}

/**
 * Banner / 金刚区 jumpType 路由映射（对齐服务端 HomeAggregationServiceImpl.mapJumpType）
 * jumpType: activity | news | product | page | url
 */
import { navigateToPage, isTabPage } from '@/composables/useShellGate.js'
import { isServiceStaff } from '@/utils/user.js'
import { useStore } from '@/store/index.js'

/** 智能设备模块暂隐藏，改 true 即可恢复入口与跳转 */
export const DEVICE_MODULE_ENABLED = false

/** 拼团模块暂隐藏，改 true 即可恢复入口与跳转 */
export const GROUPBUY_MODULE_ENABLED = false

/** 管理端配置的 page 类型短键 → uniapp 页面路径 */
const PAGE_ROUTE_MAP = {
  mall: '/pages/mall/index',
  service: '/pages/service/index',
  health_record: '/pages/health/record',
  health_data: '/pages/health/data',
  consultation: '/pages/consultation/index',
  activity: '/pages/activity/index',
  canteen: '/pages/canteen/index',
  volunteer: '/pages/volunteer/index',
  job: '/pages/job/index',
  repair: '/pages/repair/index',
  neighbor: '/pages/neighbor/index',
  // device / groupbuy：暂隐藏，见对应 *_MODULE_ENABLED
  ...(DEVICE_MODULE_ENABLED ? { device: '/pages/device/index' } : {}),
  points: '/pages/points/index',
  ...(GROUPBUY_MODULE_ENABLED ? { groupbuy: '/pages/groupbuy/index' } : {}),
  news: '/pages/news/index',
  community: '/pages/community/index',
  member: '/pages/member/index',
  my: '/pages/my/index',
  help: '/pages/help/index',
}

/** 是否为智能设备相关路径 / 短键 */
export function isDeviceModuleTarget(jumpUrl = '') {
  const raw = String(jumpUrl || '').trim()
  if (!raw) return false
  if (raw === 'device') return true
  const path = raw.startsWith('/') ? raw : `/${raw}`
  return path.startsWith('/pages/device/')
}

/** 是否为拼团相关路径 / 短键 */
export function isGroupbuyModuleTarget(jumpUrl = '') {
  const raw = String(jumpUrl || '').trim()
  if (!raw) return false
  if (raw === 'groupbuy') return true
  const path = raw.startsWith('/') ? raw : `/${raw}`
  return path.startsWith('/pages/groupbuy/')
}

/** 首页金刚区等是否应隐藏该跳转目标 */
export function isHiddenModuleTarget(jumpUrl = '') {
  if (!DEVICE_MODULE_ENABLED && isDeviceModuleTarget(jumpUrl)) return true
  if (!GROUPBUY_MODULE_ENABLED && isGroupbuyModuleTarget(jumpUrl)) return true
  return false
}

/** 解析 page 类型 jumpUrl 为 uniapp 路径 */
export function resolvePageUrl(jumpUrl) {
  if (!jumpUrl) return ''
  let url = ''
  if (jumpUrl.startsWith('/pages/')) url = jumpUrl
  else if (PAGE_ROUTE_MAP[jumpUrl]) url = PAGE_ROUTE_MAP[jumpUrl]
  else if (jumpUrl.startsWith('pages/')) url = '/' + jumpUrl
  else url = `/pages/${jumpUrl}`

  // 员工进入居民报修入口时，改走员工报修工单
  try {
    if (url.startsWith('/pages/repair/') && isServiceStaff(useStore().userInfo)) {
      return '/pages/staff/repair'
    }
  } catch (e) {
    /* store 未就绪时忽略 */
  }
  return url
}

/** 外链协议页（非 H5 平台 web-view 承载） */
function openExternalUrl(jumpUrl, title) {
  uni.navigateTo({
    url: `/pages/webView/webView?url=${encodeURIComponent(jumpUrl)}&title=${encodeURIComponent(title || '详情')}`,
  })
}

function blockHiddenModule(jumpUrl) {
  if (!DEVICE_MODULE_ENABLED && isDeviceModuleTarget(jumpUrl)) {
    uni.showToast({ title: '智能设备功能暂未开放', icon: 'none' })
    return true
  }
  if (!GROUPBUY_MODULE_ENABLED && isGroupbuyModuleTarget(jumpUrl)) {
    uni.showToast({ title: '拼团功能暂未开放', icon: 'none' })
    return true
  }
  return false
}

/** 按 jumpType 跳转（Banner、金刚区通用） */
export function navigateByJump(item) {
  if (!item) return
  const { jumpType, jumpId, jumpUrl, name } = item

  switch (jumpType) {
    case 'activity':
      if (jumpId) {
        uni.navigateTo({ url: `/pages/activity/detail?id=${jumpId}` })
      } else {
        uni.navigateTo({ url: '/pages/activity/index' })
      }
      break
    case 'news':
      if (jumpId) {
        uni.navigateTo({ url: `/pages/news/detail?id=${jumpId}` })
      } else {
        uni.navigateTo({ url: '/pages/news/index' })
      }
      break
    case 'product':
      if (jumpId) {
        uni.navigateTo({ url: `/pages/mall/product?id=${jumpId}` })
      } else {
        navigateToPage('/pages/mall/index')
      }
      break
    case 'page': {
      if (blockHiddenModule(jumpUrl)) return
      const url = resolvePageUrl(jumpUrl)
      if (url) navigateToPage(url)
      break
    }
    case 'url':
    default:
      if (!jumpUrl) return
      if (jumpUrl.startsWith('/pages/') || jumpUrl.startsWith('pages/')) {
        if (blockHiddenModule(jumpUrl)) return
        navigateToPage(resolvePageUrl(jumpUrl))
        return
      }
      // #ifdef H5
      window.open(jumpUrl, '_blank')
      // #endif
      // #ifndef H5
      openExternalUrl(jumpUrl, name)
      // #endif
      break
  }
}

export { isTabPage, navigateToPage }

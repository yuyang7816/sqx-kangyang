/** 子页面统一返回：有历史则 back，否则回首页 Tab */
export function goBack(fallbackUrl = '/pages/index/index') {
  const pages = getCurrentPages()
  if (pages.length > 1) {
    uni.navigateBack()
    return
  }
  const tabPaths = [
    '/pages/index/index',
    '/pages/community/index',
    '/pages/mall/index',
    '/pages/service/index',
    '/pages/my/index',
  ]
  const url = fallbackUrl || '/pages/index/index'
  if (tabPaths.includes(url.split('?')[0])) {
    uni.switchTab({ url: url.split('?')[0] })
  } else {
    uni.redirectTo({ url, fail: () => uni.switchTab({ url: '/pages/index/index' }) })
  }
}

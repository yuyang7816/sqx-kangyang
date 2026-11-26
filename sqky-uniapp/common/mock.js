/** 联调阶段关闭 Mock，API 失败须 toast 提示 */
export const MOCK_ENABLED = false

/** Mock 关闭时返回 null，开启时执行 mock 工厂 */
export function mockFallback(factory) {
  if (MOCK_ENABLED && typeof factory === 'function') {
    return factory()
  }
  return null
}

/** 统一 API 错误提示 */
export function showApiError(msg = '网络请求失败，请稍后重试') {
  uni.showToast({ title: msg, icon: 'none', duration: 2500 })
}

/**
 * 服务 Tab 聚合入口
 * GET /app/service/entries；失败返回空数组，页面展示空态/重试
 */

/** @typedef {{ id: string, name: string, icon: string, route: string, color?: string, enabled?: boolean }} ServiceEntry */

/**
 * 加载服务 Tab 入口（仅 API，失败返回空数组由页面展示空态/重试）
 * @param {() => Promise<{ code: number, data?: ServiceEntry[] }>} fetchEntries
 */
export async function loadServiceEntries(fetchEntries) {
  if (typeof fetchEntries !== 'function') {
    return []
  }
  try {
    const res = await fetchEntries()
    if (res?.code === 0 && Array.isArray(res.data) && res.data.length) {
      return res.data.filter((e) => e.enabled !== false)
    }
  } catch (e) {
    // 由调用方 toast + 空态重试
  }
  return []
}

/** 跳转服务入口 */
export function navigateServiceEntry(entry) {
  if (!entry?.route) return
  uni.navigateTo({ url: entry.route })
}

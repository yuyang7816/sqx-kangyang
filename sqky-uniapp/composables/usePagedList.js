import { ref } from 'vue'

/** 用户端列表统一每页条数 */
export const PAGE_LIMIT = 10

/**
 * 分页列表加载：page/limit + uni.showLoading + 下拉刷新收尾
 * @param {object} [opts]
 * @param {number} [opts.limit=10]
 * @param {string} [opts.loadingTitle='加载中...']
 */
export function usePagedList(opts = {}) {
  const limit = opts.limit ?? PAGE_LIMIT
  const loadingTitle = opts.loadingTitle || '加载中...'

  const list = ref([])
  const page = ref(1)
  const loading = ref(false)
  const hasMore = ref(true)
  const loadStatus = ref('loadmore')

  const beginLoad = () => {
    loading.value = true
    uni.showLoading({ title: loadingTitle, mask: true })
  }

  const endLoad = () => {
    loading.value = false
    try {
      uni.hideLoading()
    } catch (e) {}
    try {
      uni.stopPullDownRefresh()
    } catch (e) {}
  }

  /**
   * @param {Function} fetcher (page, limit) => Promise<{ list: any[], hasMore?: boolean }>
   * @param {boolean} isRefresh
   */
  const loadPage = async (fetcher, isRefresh = false) => {
    if (loading.value) return
    if (!isRefresh && !hasMore.value) return

    if (isRefresh) {
      page.value = 1
      hasMore.value = true
      loadStatus.value = 'loadmore'
    }

    beginLoad()
    try {
      const currentPage = page.value
      const result = await fetcher(currentPage, limit)
      const rows = result?.list || []
      const more =
        typeof result?.hasMore === 'boolean' ? result.hasMore : rows.length >= limit

      if (isRefresh) list.value = rows
      else list.value = [...list.value, ...rows]

      hasMore.value = more
      loadStatus.value = more ? 'loadmore' : 'nomore'
      if (more) page.value = currentPage + 1
    } finally {
      endLoad()
    }
  }

  const reset = () => {
    list.value = []
    page.value = 1
    hasMore.value = true
    loadStatus.value = 'loadmore'
  }

  return {
    list,
    page,
    limit,
    loading,
    hasMore,
    loadStatus,
    beginLoad,
    endLoad,
    loadPage,
    reset,
  }
}

/** 单次列表请求包装：统一 showLoading */
export async function withListLoading(task, title = '加载中...') {
  uni.showLoading({ title, mask: true })
  try {
    return await task()
  } finally {
    try {
      uni.hideLoading()
    } catch (e) {}
    try {
      uni.stopPullDownRefresh()
    } catch (e) {}
  }
}

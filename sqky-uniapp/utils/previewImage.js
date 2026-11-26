/**
 * 统一图片预览（支持多图左右滑动轮播）
 * @param {string|string[]} urls 单图或图集
 * @param {number|string} [current=0] 当前索引或当前 url
 */
export function previewImages(urls, current = 0) {
  const list = (Array.isArray(urls) ? urls : [urls])
    .map((u) => (typeof u === 'string' ? u : u?.url || u?.src || ''))
    .filter(Boolean)
  if (!list.length) return

  let currentUrl = list[0]
  if (typeof current === 'number') {
    currentUrl = list[current] || list[0]
  } else if (typeof current === 'string' && current) {
    currentUrl = list.includes(current) ? current : list[0]
  }

  uni.previewImage({
    urls: list,
    current: currentUrl,
  })
}

/**
 * 先关闭高 z-index 弹层再预览图片（H5/App 上 preview 会被 u-popup 盖住）。
 * 返回 reopen 函数，供页面在预览关闭后的 onShow 里恢复弹层。
 */
export function previewAboveSheets(sheetRefs, urls, current = 0) {
  const refs = (Array.isArray(sheetRefs) ? sheetRefs : [sheetRefs]).filter(Boolean)
  const wasOpen = refs.map((r) => {
    const open = !!r.value
    if (open) r.value = false
    return open
  })
  const reopen = () => {
    refs.forEach((r, i) => {
      if (wasOpen[i]) r.value = true
    })
  }
  setTimeout(() => {
    previewImages(urls, current)
  }, 60)
  return reopen
}

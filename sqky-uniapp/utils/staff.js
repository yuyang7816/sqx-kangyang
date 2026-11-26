/** 员工中心共用工具：确认弹窗、时间格式、列表解析 */

export function confirmAction({
  title = '确认操作',
  content = '',
  confirmText = '确定',
  cancelText = '取消',
} = {}) {
  return new Promise((resolve) => {
    uni.showModal({
      title,
      content,
      confirmText,
      cancelText,
      success: (res) => resolve(!!res.confirm),
      fail: () => resolve(false),
    })
  })
}

export function confirmDelete(name = '该项') {
  return confirmAction({
    title: '确认删除',
    content: `确定删除「${name}」吗？删除后不可恢复。`,
    confirmText: '删除',
  })
}

/**
 * 先关闭高 z-index 弹层（u-popup / sqx-sheet ≈10070+），再调 uni.showModal。
 * H5/App 上 native modal 默认约 999，不关弹层会被盖在详情后面。
 * 取消时自动恢复原先打开的弹层；确认后保持关闭，由调用方决定是否重开。
 * @param {import('vue').Ref<boolean>|Array<import('vue').Ref<boolean>>} sheetRefs
 */
export async function confirmAboveSheets(sheetRefs, options = {}) {
  const refs = (Array.isArray(sheetRefs) ? sheetRefs : [sheetRefs]).filter(Boolean)
  const wasOpen = refs.map((r) => {
    const open = !!r.value
    r.value = false
    return open
  })
  // 等弹层开始卸载，避免同帧仍盖住 modal
  await new Promise((r) => setTimeout(r, 50))
  const ok = await confirmAction(options)
  if (!ok) {
    refs.forEach((r, i) => {
      if (wasOpen[i]) r.value = true
    })
  }
  return ok
}

export function pad2(n) {
  return `${n}`.padStart(2, '0')
}

/** yyyy-MM-dd HH:mm:ss */
export function formatDateTime(input) {
  const d = input instanceof Date ? input : new Date(input)
  if (Number.isNaN(d.getTime())) return ''
  return `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())} ${pad2(d.getHours())}:${pad2(d.getMinutes())}:${pad2(d.getSeconds())}`
}

/** yyyy-MM-dd */
export function formatDateOnly(input = new Date()) {
  const d = input instanceof Date ? input : new Date(input)
  if (Number.isNaN(d.getTime())) return ''
  return `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())}`
}

export function extractPageList(res) {
  const data = res?.data
  if (Array.isArray(data)) return data
  return data?.records || data?.list || []
}

/**
 * 解析业务媒体 URL：cover / coverImage / image / images（数组、对象或 JSON 字符串）
 * 仅返回有效地址，无图时为空数组（列表按需展示，不强行占位）
 */
export function resolveMediaUrls(item = {}) {
  const urls = []
  const push = (u) => {
    if (u == null) return
    if (typeof u === 'object') {
      const nested = u.url || u.src || u.path || u.imageUrl || ''
      return push(nested)
    }
    const s = String(u).trim()
    if (s && s !== '[object Object]' && !urls.includes(s)) urls.push(s)
  }
  push(item.cover)
  push(item.coverImage)
  push(item.image)
  const imgs = item.images
  if (Array.isArray(imgs)) {
    imgs.forEach(push)
  } else if (typeof imgs === 'string' && imgs.trim()) {
    const raw = imgs.trim()
    try {
      const parsed = JSON.parse(raw)
      if (Array.isArray(parsed)) parsed.forEach(push)
      else if (parsed && typeof parsed === 'string') push(parsed)
      else if (parsed && typeof parsed === 'object') push(parsed)
    } catch {
      if (raw.includes(',')) raw.split(',').forEach(push)
      else push(raw)
    }
  }
  return urls
}

export function firstMediaUrl(item) {
  return resolveMediaUrls(item)[0] || ''
}

export const MEAL_OPTIONS = [
  { label: '早餐', value: 'breakfast' },
  { label: '午餐', value: 'lunch' },
  { label: '晚餐', value: 'dinner' },
]

export const DISH_CATEGORY_OPTIONS = [
  { label: '热菜', value: 'hot' },
  { label: '凉菜', value: 'cold' },
  { label: '主食', value: 'staple' },
  { label: '汤品', value: 'soup' },
]

/** @deprecated 优先用字典接口；常量仅作兜底 */
export function mealLabel(v, options = MEAL_OPTIONS) {
  return options.find((i) => i.value === v)?.label || v || '-'
}

export function dishCategoryLabel(v, options = DISH_CATEGORY_OPTIONS) {
  return options.find((i) => i.value === v)?.label || v || '-'
}

/** 富文本转纯文本，供员工端 textarea 编辑 */
export function htmlToPlainText(html = '') {
  return String(html || '')
    .replace(/<\s*br\s*\/?\s*>/gi, '\n')
    .replace(/<\/\s*(p|div|li|h[1-6]|tr)\s*>/gi, '\n')
    .replace(/<[^>]+>/g, '')
    .replace(/&nbsp;/gi, ' ')
    .replace(/&lt;/gi, '<')
    .replace(/&gt;/gi, '>')
    .replace(/&amp;/gi, '&')
    .replace(/&quot;/gi, '"')
    .replace(/\r\n/g, '\n')
    .replace(/\n{3,}/g, '\n\n')
    .trim()
}

/** 纯文本转简单 HTML，保证详情页 u-parse 可渲染 */
export function plainTextToHtml(text = '') {
  const raw = String(text || '').trim()
  if (!raw) return ''
  if (/<[a-z][\s\S]*>/i.test(raw)) return raw
  return raw
    .split(/\n+/)
    .map((line) => line.trim())
    .filter(Boolean)
    .map((line) => `<p>${escapeHtml(line)}</p>`)
    .join('')
}

function escapeHtml(s) {
  return String(s)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
}

/**
 * uview-plus 图标名规范化（无效名称会原样渲染成文字，遮挡 UI）
 */
import icons from '@/uni_modules/uview-plus/components/u-icon/icons.js'

const VALID_ICONS = new Set(
  Object.keys(icons).map((key) => key.replace(/^uicon-/, ''))
)

/** 历史/数据库中的别名 → uview-plus 内置名 */
const ICON_ALIASES = {
  'more-dot': 'question',
  'more-dot-fill': 'question',
  'question-circle': 'question',
  'question-circle-fill': 'question',
  'map-pin': 'map-fill',
  'shopping-bag': 'bag',
  'shopping-bag-fill': 'bag-fill',
  diamond: 'gift-fill',
  activity: 'heart-fill',
  droplet: 'info-circle-fill',
  box: 'bag-fill',
  'bar-chart': 'grid-fill',
  people: 'plus-people-fill',
  robot: 'server-fill',
  copy: 'file-text',
  shield: 'lock-fill',
  chart: 'arrow-upward',
  flag: 'calendar',
}

/**
 * @param {string} name
 * @param {string} [fallback='question-circle']
 */
export function normalizeUiconName(name, fallback = 'question-circle') {
  const raw = String(name || '').trim()
  if (!raw) return fallback
  if (VALID_ICONS.has(raw)) return raw
  const alias = ICON_ALIASES[raw]
  if (alias && VALID_ICONS.has(alias)) return alias
  return VALID_ICONS.has(fallback) ? fallback : 'question-circle'
}

export function isValidUiconName(name) {
  return VALID_ICONS.has(String(name || '').trim())
}

/** 健康档案/数据 API 字段归一化（对齐 server VO） */

export function isPresentStr(v) {
  return v != null && String(v).trim() !== ''
}

export function isPresentAge(v) {
  if (v == null || v === '') return false
  const n = Number(v)
  return Number.isInteger(n) && n > 0 && n <= 150
}

export function userGenderLabel(sex) {
  if (sex === 1 || sex === '1') return '男'
  if (sex === 2 || sex === '2') return '女'
  return ''
}

/** 姓名是否为手机号占位（不应作为档案姓名展示） */
export function isPhoneLikeName(name, phone = '') {
  const s = String(name || '').trim()
  if (!s) return false
  if (phone && s === String(phone).trim()) return true
  return /^1[3-9]\d{9}$/.test(s)
}

/** 个人资料中可用于档案回显的姓名 */
export function resolveUserProfileName(user = {}) {
  const name = String(user.realName || user.userName || user.nickname || '').trim()
  if (!name) return ''
  if (isPhoneLikeName(name, user.phone)) return ''
  return name
}

/**
 * 健康档案身份字段：档案为空/无效时，用个人资料（非空非 null）回显
 */
export function mergeHealthIdentityFromUser(health = {}, user = {}) {
  const merged = { ...health }
  const profileName = resolveUserProfileName(user)
  const healthName = String(health.name || '').trim()
  const userPhone = user.phone || health.userPhone || health.phone || ''

  if (
    profileName
    && (!healthName || isPhoneLikeName(healthName, userPhone))
  ) {
    merged.name = profileName
  }

  if (!isPresentAge(health.age) && isPresentAge(user.age)) {
    merged.age = user.age
  }

  const healthGender = String(health.gender || '').trim()
  const fromUser = userGenderLabel(user.sex)
  if (!healthGender && fromUser) {
    merged.gender = fromUser
  }

  if (!isPresentStr(merged.avatar) && isPresentStr(user.avatar)) {
    merged.avatar = user.avatar
  }

  return merged
}

export function sanitizeIntegerInput(v, maxLen = 3) {
  const s = String(v ?? '').trim()
  if (!s || /e/i.test(s)) return ''
  return s.replace(/\D/g, '').slice(0, maxLen)
}

/** 身高/体重：允许一位小数，禁止科学计数法 */
export function sanitizeMeasureInput(v, maxLen = 6) {
  const s = String(v ?? '').trim()
  if (!s || /e/i.test(s)) return ''
  let cleaned = s.replace(/[^\d.]/g, '')
  const dot = cleaned.indexOf('.')
  if (dot >= 0) {
    cleaned = `${cleaned.slice(0, dot + 1)}${cleaned.slice(dot + 1).replace(/\./g, '')}`
  }
  return cleaned.slice(0, maxLen)
}

export function buildProfileSavePayload(form = {}) {
  const payload = {
    name: (form.name || '').trim(),
    gender: form.gender || '男',
    bloodType: form.bloodType || '',
    allergies: (form.allergies || '').trim(),
    phone: form.phone || '',
    diseases: form.chronicDiseases || form.diseases || [],
    chronicDiseases: form.chronicDiseases || form.diseases || [],
  }
  const age = parseInt(form.age, 10)
  if (!Number.isNaN(age)) payload.age = age
  const height = parseFloat(form.height)
  if (!Number.isNaN(height)) payload.height = height
  const weight = parseFloat(form.weight)
  if (!Number.isNaN(weight)) payload.weight = weight
  return payload
}

export function formatTrendLabel(dateStr) {
  if (!dateStr) return ''
  const datePart = String(dateStr).split(' ')[0]
  const parts = datePart.split('-')
  if (parts.length >= 3) return `${parts[1]}/${parts[2]}`
  return datePart
}

export function normalizeTrendPoint(point = {}, metricType) {
  const value = point.value != null ? Number(point.value) : null
  const item = {
    date: point.date || '',
    label: point.label || formatTrendLabel(point.date),
    value,
  }
  if (metricType === 'blood_pressure') {
    item.diastolic = point.diastolic != null ? Number(point.diastolic) : null
    item.systolic = point.systolic != null ? Number(point.systolic) : value
  }
  return item
}

export function normalizeTrendList(trend = [], metricType) {
  return (trend || []).map((p) => normalizeTrendPoint(p, metricType))
}

export function normalizeHealthRecord(record = {}) {
  return {
    ...record,
    systolic: record.systolic != null ? Number(record.systolic) : null,
    diastolic: record.diastolic != null ? Number(record.diastolic) : null,
    value: record.value != null ? Number(record.value) : null,
    status: record.status || 'normal',
  }
}

export function normalizeHealthRecords(records = []) {
  return (records || []).map(normalizeHealthRecord)
}

export const METRIC_Y_AXIS = {
  blood_pressure: ['180', '150', '120', '90', '60'],
  blood_sugar: ['10', '7', '5', '3', '1'],
  heart_rate: ['120', '100', '80', '60', '40'],
  sleep: ['10', '8', '6', '4', '2'],
}

export const METRIC_RANGE = {
  blood_pressure: { min: 60, max: 200 },
  blood_sugar: { min: 0, max: 15 },
  heart_rate: { min: 40, max: 150 },
  sleep: { min: 0, max: 12 },
}

/** 与 sys_config 分项阈值对齐的默认值（health_threshold_*） */
export const DEFAULT_METRIC_THRESHOLDS = {
  bloodPressure: {
    maxSystolic: 140,
    maxDiastolic: 90,
    minSystolic: 90,
    minDiastolic: 60,
  },
  bloodSugar: { maxValue: 7.0, minValue: 3.9 },
  heartRate: { maxValue: 100, minValue: 60 },
  sleep: { minValue: 5.0 },
}

let runtimeThresholds = { ...DEFAULT_METRIC_THRESHOLDS }

export function applyMetricThresholds(raw) {
  if (!raw || typeof raw !== 'object') return getMetricThresholds()
  const next = {
    bloodPressure: { ...DEFAULT_METRIC_THRESHOLDS.bloodPressure, ...(raw.bloodPressure || raw.blood_pressure || {}) },
    bloodSugar: { ...DEFAULT_METRIC_THRESHOLDS.bloodSugar, ...(raw.bloodSugar || raw.blood_sugar || {}) },
    heartRate: { ...DEFAULT_METRIC_THRESHOLDS.heartRate, ...(raw.heartRate || raw.heart_rate || {}) },
    sleep: { ...DEFAULT_METRIC_THRESHOLDS.sleep, ...(raw.sleep || {}) },
  }
  runtimeThresholds = next
  return next
}

export function getMetricThresholds() {
  return runtimeThresholds
}

function thresholdOf(type) {
  const t = getMetricThresholds()
  if (type === 'blood_pressure') return t.bloodPressure
  if (type === 'blood_sugar') return t.bloodSugar
  if (type === 'heart_rate') return t.heartRate
  if (type === 'sleep') return t.sleep
  return null
}

/** 客户端预判录入是否可能触发偏高预警（读取运行时阈值） */
export function isLikelyHighRecord(type, payload = {}) {
  const th = thresholdOf(type)
  if (!th) return false
  if (type === 'blood_pressure') {
    const maxSys = Number(th.maxSystolic)
    const maxDia = Number(th.maxDiastolic)
    const sys = toFiniteNumber(payload.systolic)
    const dia = toFiniteNumber(payload.diastolic)
    return (sys != null && Number.isFinite(maxSys) && sys > maxSys)
      || (dia != null && Number.isFinite(maxDia) && dia > maxDia)
  }
  const val = toFiniteNumber(payload.value)
  if (val == null || th.maxValue == null || th.maxValue === '') return false
  return val > Number(th.maxValue)
}

/** 客户端预判偏低/不足（读取运行时阈值） */
export function isLikelyLowRecord(type, payload = {}) {
  const th = thresholdOf(type)
  if (!th) return false
  if (type === 'blood_pressure') {
    const minSys = Number(th.minSystolic)
    const minDia = Number(th.minDiastolic)
    const sys = toFiniteNumber(payload.systolic)
    const dia = toFiniteNumber(payload.diastolic)
    return (sys != null && Number.isFinite(minSys) && sys < minSys)
      || (dia != null && Number.isFinite(minDia) && dia < minDia)
  }
  const val = toFiniteNumber(payload.value)
  if (val == null || th.minValue == null || th.minValue === '') return false
  return val < Number(th.minValue)
}

/** null/undefined/'' 不转成 0，避免血压单项判定误伤 */
function toFiniteNumber(v) {
  if (v == null || v === '') return null
  const n = Number(v)
  return Number.isFinite(n) ? n : null
}

/**
 * 统一解析指标状态。优先按数值 + 配置阈值重算，
 * 再回退到服务端 status。
 */
export function resolveMetricStatus(type, item = {}) {
  if (isLikelyHighRecord(type, item)) return 'high'
  if (isLikelyLowRecord(type, item)) return 'low'
  if (item?.status === 'high' || item?.status === 'low') return item.status
  return 'normal'
}

/** 指标状态展示文案（睡眠不足/过长等语义化） */
export function metricStatusLabel(type, status) {
  if (!status || status === 'normal') return '正常'
  if (type === 'sleep') {
    if (status === 'low') return '睡眠不足'
    if (status === 'high') return '睡眠过长'
  }
  if (type === 'heart_rate') {
    if (status === 'high') return '偏快'
    if (status === 'low') return '偏慢'
  }
  if (status === 'high') return '偏高'
  if (status === 'low') return '偏低'
  return '正常'
}

/**
 * 健康记录时间展示规范：
 * - 今天：今天 HH:mm（日视图列表可仅 HH:mm）
 * - 昨天：昨天 HH:mm
 * - 前天：前天 HH:mm
 * - 本年内更早（一周前/一月前等）：MM-DD HH:mm
 * - 跨年（一年前等）：YYYY-MM-DD HH:mm
 *
 * @param {string} t 原始时间
 * @param {{ mode?: 'full' | 'listDay' }} [opts]
 */
export function formatHealthRecordTime(t, opts = {}) {
  const mode = opts.mode || 'full'
  const parts = parseHealthRecordTime(t)
  if (!parts) return ''
  if (mode === 'listDay') return parts.clock || parts.md || ''

  const dayDiff = calendarDayDiff(parts.ymd)
  if (dayDiff === 0) return `今天 ${parts.clock}`.trim()
  if (dayDiff === 1) return `昨天 ${parts.clock}`.trim()
  if (dayDiff === 2) return `前天 ${parts.clock}`.trim()

  const thisYear = new Date().getFullYear()
  if (parts.year && parts.year !== thisYear) {
    return `${parts.ymd} ${parts.clock}`.trim()
  }
  return `${parts.md} ${parts.clock}`.trim()
}

function parseHealthRecordTime(t) {
  if (!t) return null
  const s = String(t).trim()
  const m = s.match(/(\d{4})-(\d{2})-(\d{2})(?:\s+(\d{2}):(\d{2}))?/)
  if (m) {
    return {
      year: Number(m[1]),
      ymd: `${m[1]}-${m[2]}-${m[3]}`,
      md: `${m[2]}-${m[3]}`,
      clock: m[4] && m[5] ? `${m[4]}:${m[5]}` : '',
    }
  }
  const m2 = s.match(/(\d{2})-(\d{2})\s+(\d{2}):(\d{2})/)
  if (m2) {
    const year = new Date().getFullYear()
    return {
      year,
      ymd: `${year}-${m2[1]}-${m2[2]}`,
      md: `${m2[1]}-${m2[2]}`,
      clock: `${m2[3]}:${m2[4]}`,
    }
  }
  const m3 = s.match(/^(\d{2}):(\d{2})$/)
  if (m3) {
    const now = new Date()
    const y = now.getFullYear()
    const mo = String(now.getMonth() + 1).padStart(2, '0')
    const d = String(now.getDate()).padStart(2, '0')
    return { year: y, ymd: `${y}-${mo}-${d}`, md: `${mo}-${d}`, clock: s }
  }
  return null
}

/** 相对今天的日历日差：今天=0，昨天=1，前天=2；无法解析返回 -1 */
function calendarDayDiff(ymd) {
  if (!ymd) return -1
  const m = String(ymd).match(/(\d{4})-(\d{2})-(\d{2})/)
  if (!m) return -1
  const target = new Date(Number(m[1]), Number(m[2]) - 1, Number(m[3]))
  const now = new Date()
  const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())
  const diffMs = today.getTime() - target.getTime()
  if (diffMs < 0) return -1
  return Math.round(diffMs / 86400000)
}

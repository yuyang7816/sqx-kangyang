/** 社区生活模块 API 字段归一化（对齐 server VO） */

const NEIGHBOR_TYPE_TO_API = {
  secondhand: 'idle',
  rent: 'share',
  help: 'help',
  idle: 'idle',
  share: 'share',
}

const NEIGHBOR_TYPE_FROM_API = {
  idle: 'secondhand',
  share: 'rent',
  help: 'help',
}

/** 页面 Tab 类型 → 服务端 postType */
export function mapNeighborTypeToApi(uiType) {
  if (!uiType) return ''
  return NEIGHBOR_TYPE_TO_API[uiType] || uiType
}

/** 服务端 postType → 页面展示 type */
export function mapNeighborTypeFromApi(postType) {
  if (!postType) return ''
  return NEIGHBOR_TYPE_FROM_API[postType] || postType
}

/** 列表/详情统一使用 postCode 作为路由参数 */
export function resolvePostCode(itemOrCode) {
  if (!itemOrCode) return ''
  if (typeof itemOrCode === 'string' || typeof itemOrCode === 'number') {
    return String(itemOrCode)
  }
  return itemOrCode.postCode || (itemOrCode.id != null ? String(itemOrCode.id) : '')
}

export function normalizeNeighborPost(raw = {}) {
  const type = mapNeighborTypeFromApi(raw.postType || raw.type)
  const ownerFlag = raw.isOwner ?? raw.owner
  return {
    ...raw,
    postCode: raw.postCode || (raw.id != null ? String(raw.id) : ''),
    type,
    userId: raw.userId ?? raw.publisherUserId ?? null,
    publishTime: raw.publishTime || raw.createTime,
    createdAt: raw.createTime || raw.createdAt,
    isOwner: ownerFlag === true || ownerFlag === 1 || ownerFlag === 'true',
  }
}

export function normalizeNeighborPosts(list = []) {
  return (list || []).map(normalizeNeighborPost)
}

export function buildNeighborPublishPayload(form = {}) {
  return {
    postType: mapNeighborTypeToApi(form.type),
    title: (form.title || '').trim(),
    description: (form.description || '').trim(),
    images: form.images || [],
    price: form.type !== 'help' && form.price ? Number(form.price) : undefined,
  }
}

export function normalizeChatMessage(msg = {}, idx = 0) {
  const timeStr = msg.createTime || msg.time || ''
  const time = timeStr.includes(' ') ? timeStr.slice(11, 16) : timeStr.slice(0, 5)
  const messageType = Number(msg.messageType || 1)
  let mediaUrl = ''
  let duration = 1
  let poster = ''
  let displayText = msg.content || ''
  if (messageType === 2) {
    mediaUrl = String(msg.content || '')
    displayText = '[图片]'
  } else if (messageType === 3 || messageType === 4) {
    try {
      const obj =
        typeof msg.content === 'string' && msg.content.trim().startsWith('{')
          ? JSON.parse(msg.content)
          : null
      if (obj) {
        mediaUrl = obj.url || obj.path || ''
        duration = Number(obj.duration) || 1
        poster = obj.poster || obj.thumb || ''
      } else {
        mediaUrl = String(msg.content || '')
      }
    } catch (e) {
      mediaUrl = String(msg.content || '')
    }
    displayText = messageType === 3 ? '[语音]' : '[视频]'
  }
  return {
    id: msg.chatCode || msg.id || `msg-${idx}`,
    content: msg.content || '',
    displayText,
    messageType,
    mediaUrl,
    duration,
    poster,
    isMine: msg.isSelf === true || msg.isMine === true,
    senderName: msg.senderName || '',
    senderAvatar: msg.senderAvatar || '',
    peerUserId: msg.peerUserId != null ? Number(msg.peerUserId) : null,
    postCode: msg.postCode || '',
    time: time || '',
    createTime: timeStr,
  }
}

export function parseChatTimestamp(value) {
  if (value == null || value === '') return 0
  if (typeof value === 'number') {
    return value < 1e12 ? value * 1000 : value
  }
  const s = String(value).trim()
  if (!s) return 0
  const normalized = s.replace('T', ' ').replace(/-/g, '/')
  const t = new Date(normalized).getTime()
  return Number.isFinite(t) ? t : 0
}

/** 聊天时间：首条显示；之后仅与上一条间隔超过 10 分钟再显示 */
export function withChatTimeVisibility(list = [], gapMs = 10 * 60 * 1000) {
  let prevTs = 0
  return (list || []).map((msg, index) => {
    const ts = parseChatTimestamp(msg.createTime)
    const showTime = Boolean(msg.time) && (index === 0 || !prevTs || ts - prevTs >= gapMs)
    if (ts) prevTs = ts
    return { ...msg, showTime }
  })
}

export function normalizeChatList(data) {
  const list = data?.list || data || []
  return withChatTimeVisibility(list.map((m, i) => normalizeChatMessage(m, i)))
}

export function normalizeRepairOrder(raw = {}) {
  return {
    ...raw,
    repairNo: raw.orderNo || raw.ticketNo || raw.repairNo || '',
    ticketNo: raw.ticketNo || raw.orderNo || '',
    createdAt: raw.createTime || raw.createdAt || raw.submitTime,
    submitTime: raw.createTime || raw.submitTime,
    handleNote: raw.handleRemark || raw.handleNote,
    handler: raw.handlerName || raw.handler,
    statusLabel: raw.statusLabel || '',
  }
}

export function normalizeRepairOrders(list = []) {
  return (list || []).map(normalizeRepairOrder)
}

export function normalizeVolunteerActivity(raw = {}) {
  const hours = raw.serviceHours != null ? Number(raw.serviceHours) : raw.duration
  return {
    ...raw,
    activityCode: raw.activityCode || (raw.id != null ? String(raw.id) : ''),
    appliedCount: raw.registeredCount != null ? raw.registeredCount : raw.appliedCount,
    duration: hours,
    rewardPoints: raw.rewardPoints != null ? Number(raw.rewardPoints) : undefined,
    hasApplied: raw.hasApplied === true,
  }
}

export function normalizeVolunteerActivities(list = []) {
  return (list || []).map(normalizeVolunteerActivity)
}

export function normalizeVolunteerStats(raw = {}) {
  return {
    totalHours: raw.totalHours != null ? Number(raw.totalHours) : 0,
    activityCount: raw.activityCount || 0,
    badges: raw.badges || [],
  }
}

/** 岗位薪资展示：3000 + month → 3000元/月 */
export function formatJobSalary(salary, salaryUnit, fallbackText = '') {
  const amountRaw = salary != null && salary !== '' ? String(salary).trim() : ''
  const unitRaw = salaryUnit != null ? String(salaryUnit).trim() : ''
  const unitMap = {
    month: '元/月',
    mon: '元/月',
    m: '元/月',
    月: '元/月',
    day: '元/天',
    d: '元/天',
    天: '元/天',
    日: '元/天',
    hour: '元/时',
    h: '元/时',
    时: '元/时',
    小时: '元/时',
  }

  const join = (amount, unit) => {
    if (!amount) return ''
    if (!unit) return amount
    const key = unit.toLowerCase()
    if (unitMap[key] || unitMap[unit]) return `${amount}${unitMap[key] || unitMap[unit]}`
    if (/^元\//.test(unit) || unit.startsWith('/')) return `${amount}${unit.replace(/^\//, '元/')}`
    if (unit.includes('元')) return `${amount}${unit}`
    return `${amount}${unit}`
  }

  if (amountRaw && unitRaw) return join(amountRaw, unitRaw)

  const glued = amountRaw || (fallbackText != null ? String(fallbackText).trim() : '')
  if (!glued) return ''
  const m = glued.match(/^(\d+(?:\.\d+)?)\s*(month|mon|day|hour|月|天|时|小时)$/i)
  if (m) return join(m[1], m[2])
  if (amountRaw) return amountRaw
  return glued
}

export function normalizeJobPosting(raw = {}) {
  const salaryText = formatJobSalary(raw.salary, raw.salaryUnit, raw.salaryText || '')
  const tags = raw.tags || (raw.category ? [raw.category] : [])
  return {
    ...raw,
    jobCode: raw.jobCode || (raw.id != null ? String(raw.id) : ''),
    company: raw.companyName || raw.company || '',
    publisherName: raw.companyName || raw.publisherName || '',
    salary: salaryText,
    salaryText,
    tags,
    createdAt: raw.createTime || raw.createdAt || '',
    hasApplied: raw.hasApplied === true,
    ownPost: raw.ownPost === true,
  }
}

export function normalizeJobPostings(list = []) {
  return (list || []).map(normalizeJobPosting)
}

export function normalizeJobCategories(list = []) {
  return (list || []).map((c) => ({
    name: c.label || c.name || c.value || c.code || '',
    value: c.code || c.value || c.label || c.name || '',
  }))
}

export function normalizeActivityType(t = {}) {
  return {
    name: t.label || t.name || t.value || t.code || '',
    value: t.code || t.value || t.label || '',
  }
}

/** 字典项 → { label, value }，发布 chips / 下拉通用 */
export function normalizeDictItems(list = []) {
  return (list || []).map((t) => ({
    label: t.label || t.name || t.value || t.code || '',
    value: t.code || t.value || t.label || '',
  }))
}

/** 编码转展示名；找不到则回退原值 */
export function dictLabel(items, code) {
  if (code == null || code === '') return ''
  const hit = (items || []).find((i) => i.value === code || i.label === code || i.code === code)
  return hit?.label || hit?.name || String(code)
}

export function normalizeMyActivity(raw = {}) {
  return {
    ...raw,
    activityId: raw.activityId || raw.id,
    activityTitle: raw.activityTitle || raw.title,
    activityStartTime: raw.activityStartTime || raw.startTime,
    registerTime: raw.registerTime || raw.createTime || raw.createdAt || '',
    activityStatus: raw.activityStatus != null ? raw.activityStatus : raw.status,
  }
}

export function normalizeMyActivities(list = []) {
  return (list || []).map(normalizeMyActivity)
}

export function normalizeNewsCategories(list = []) {
  return (list || []).map((c) => ({
    name: c.name || c.categoryName || '',
    value: c.categoryCode || c.name || '',
  }))
}

export function normalizeHelpCategories(list = []) {
  return (list || []).map((c) => ({
    id: c.id,
    name: c.name || '',
    icon: c.icon || 'question-circle',
    color: c.color || '#1DB954',
  }))
}

/** 扫码/分享带来的待绑定邀请码（注册成功后清除） */
const PENDING_INVITE_KEY = 'pendingInvitationCode'

export function normalizeInviteCode(raw) {
  return String(raw || '').trim()
}

export function savePendingInviteCode(code) {
  const v = normalizeInviteCode(code)
  if (!v) return ''
  try {
    uni.setStorageSync(PENDING_INVITE_KEY, v)
  } catch (_) {}
  return v
}

export function getPendingInviteCode() {
  try {
    return normalizeInviteCode(uni.getStorageSync(PENDING_INVITE_KEY))
  } catch (_) {
    return ''
  }
}

export function clearPendingInviteCode() {
  try {
    uni.removeStorageSync(PENDING_INVITE_KEY)
  } catch (_) {}
}

/**
 * 从启动参数 / 页面 query 提取邀请码并持久化
 * @param {Record<string, any>} [query]
 */
export function captureInviteFromQuery(query = {}) {
  const q = query || {}
  const code = normalizeInviteCode(
    q.invitationCode || q.inviteCode || q.superiorInvitationCode || q.inviterCode
  )
  if (code) savePendingInviteCode(code)
  return code
}

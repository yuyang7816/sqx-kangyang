import { copyText, showToast } from '@/utils/index.js'
import { useStore } from '@/store/index.js'
import config from '@/common/config.js'
import { getPendingInviteCode } from '@/utils/invite.js'

/** 当前用户邀请码（有则写入分享链接） */
export function getShareInviteCode() {
  try {
    const store = useStore()
    const u = store.userInfo || uni.getStorageSync('userInfo') || {}
    return String(u.inviteCode || u.invitationCode || u.invite_code || '').trim()
  } catch {
    return ''
  }
}

/** H5 公开域名：优先接口返回，其次本地配置，H5 运行时用当前 origin */
export function resolveH5PublicBase(h5Domain = '') {
  const fromApi = String(h5Domain || '').trim().replace(/\/+$/, '')
  if (fromApi) return fromApi

  const fromCfg = String(config.H5_PUBLIC_URL || '').trim().replace(/\/+$/, '')
  if (fromCfg) return fromCfg

  // #ifdef H5
  if (typeof window !== 'undefined' && window.location?.origin) {
    const path = String(window.location.pathname || '/').replace(/\/pages\/.*$/, '/')
    const basePath = path === '/' ? '' : path.replace(/\/$/, '')
    return `${window.location.origin}${basePath}`
  }
  // #endif

  return ''
}

/**
 * 生成可复制的页面分享链接（history 路由，可扫码打开注册页）
 * @param {string} pagePath 如 /pages/auth/login
 * @param {Record<string, string|number>} query
 * @param {{ h5Domain?: string }} [options]
 */
export function buildShareUrl(pagePath = '', query = {}, options = {}) {
  const path = String(pagePath || '').startsWith('/') ? String(pagePath) : `/${pagePath || ''}`
  const params = { ...query }
  const invite = getShareInviteCode() || getPendingInviteCode()
  if (invite && params.invitationCode == null && params.inviteCode == null) {
    params.invitationCode = invite
  }
  const qs = Object.entries(params)
    .filter(([, v]) => v != null && v !== '')
    .map(([k, v]) => `${encodeURIComponent(k)}=${encodeURIComponent(String(v))}`)
    .join('&')
  const pageWithQuery = qs ? `${path}?${qs}` : path

  const base = resolveH5PublicBase(options.h5Domain)
  if (base) {
    return `${base}${pageWithQuery}`
  }

  // #ifdef H5
  if (typeof window !== 'undefined' && window.location) {
    return `${window.location.origin}${pageWithQuery}`
  }
  // #endif

  return pageWithQuery
}

/** 邀请注册链接（二维码内容） */
export function buildInviteRegisterUrl(invitationCode, h5Domain = '') {
  const code = String(invitationCode || '').trim()
  if (!code) return ''
  return buildShareUrl('/pages/auth/login', { invitationCode: code }, { h5Domain })
}

/**
 * 弹出「分享链接」对话框，确认后复制（对齐产品设计：标题 + 链接 + 取消/复制）
 * @param {string|{ path: string, query?: Record<string, any>, url?: string }} options
 */
export function openShareLink(options) {
  let url = ''
  if (typeof options === 'string') {
    url = options
  } else if (options?.url) {
    url = options.url
  } else if (options?.path) {
    url = buildShareUrl(options.path, options.query || {}, { h5Domain: options.h5Domain })
  }
  if (!url) {
    showToast('暂无可分享链接')
    return
  }

  uni.showModal({
    title: '分享链接',
    content: url,
    confirmText: '复制',
    cancelText: '取消',
    success: (res) => {
      if (res.confirm) copyText(url)
    },
  })
}

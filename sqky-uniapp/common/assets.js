/**
 * 业务默认图：均经项目 /file/upload 入库。
 * 来源：e2e/seed-upload-images.js → seed-upload-images.manifest.json
 * APP_LOGO：品牌标识（社区康养），本地打包副本见 static/logo.png
 * 默认头像优先读 sys_config.default_avatar（见 store / loadDefaultAvatar）
 */
export const APP_LOGO = 'https://tu.mianyazuju.com/2026/08/28/c8b17afc-9a74-47a2-91b9-5f9ac1db9022.png'
/** sys_config.default_avatar 未拉取到时的回退（与种子图一致） */
export const FALLBACK_DEFAULT_AVATAR =
  'https://tu.mianyazuju.com/2026/08/28/eb5b0cdf-5b62-4066-a8fd-acc30fedeaed.png'
/** @deprecated 请用 getDefaultAvatar() / useDefaultAvatar()，保留兼容 */
export const DEFAULT_AVATAR = FALLBACK_DEFAULT_AVATAR
/** @deprecated 同 DEFAULT_AVATAR，统一走系统配置 */
export const EMPTY_AVATAR = FALLBACK_DEFAULT_AVATAR
export const DEFAULT_PLACEHOLDER = 'https://tu.mianyazuju.com/2026/09/07/7455038e-9263-482e-920e-6c73de949335.png'
export const DEFAULT_ACTIVITY = 'https://tu.mianyazuju.com/2026/09/07/26a75044-5c18-4f3e-8fa0-ba83dccb74af.png'
export const DEFAULT_DISH = 'https://tu.mianyazuju.com/2026/09/07/033ade6f-7347-4666-a48d-07504cb01b2a.png'
export const DEFAULT_VOLUNTEER = 'https://tu.mianyazuju.com/2026/09/07/a4e8b0a3-bbfe-4102-94e7-178ff0ceae37.png'
export const DEFAULT_NEIGHBOR = 'https://tu.mianyazuju.com/2026/09/07/7455038e-9263-482e-920e-6c73de949335.png'
export const HERO_BANNER = 'https://tu.mianyazuju.com/2026/08/28/eb581e85-5bc1-4a3e-9ae6-0dbd1b999ff0.png'

/** 同步读取当前默认头像（store / 本地缓存 / 回退） */
export function getDefaultAvatar() {
  try {
    const cached = uni.getStorageSync('defaultAvatar')
    if (cached) return cached
  } catch (e) {
    /* ignore */
  }
  return FALLBACK_DEFAULT_AVATAR
}

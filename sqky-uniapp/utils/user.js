import { apiGetUserInfo } from '@/api/index.js'
import { setUserInfo } from '@/store/index.js'

/** 字号：后端 0/1/2 ↔ 本地 normal(小)/large(中)/xlarge(大)；默认中=1 */
export const FONT_SIZE_KEYS = ['normal', 'large', 'xlarge']
export const FONT_SIZE_DEFAULT_IDX = 1

export const fontSizeToIdx = (v) => {
  if (typeof v === 'number') {
    if (v >= 0 && v <= 2) return v
    return FONT_SIZE_DEFAULT_IDX
  }
  const idx = FONT_SIZE_KEYS.indexOf(v)
  return idx >= 0 ? idx : FONT_SIZE_DEFAULT_IDX
}

export const fontSizeFromIdx = (idx) => FONT_SIZE_KEYS[idx] ?? FONT_SIZE_KEYS[FONT_SIZE_DEFAULT_IDX]

/** 归一化用户信息（兼容登录与 /app/user/info 字段） */
export const normalizeUserInfo = (raw) => {
  if (!raw) return null
  const u = { ...raw }
  u.userName = u.userName || ''
  u.nickname = u.nickname || u.userName || u.phone || ''
  u.phone = u.phone || ''
  u.avatar = u.avatar || ''
  u.sex = u.sex == null ? null : Number(u.sex)
  u.age = u.age == null || u.age === '' ? null : Number(u.age)
  u.isVip = u.isVip === 1 || u.isVip === true
  u.isServiceStaff = u.isServiceStaff === 1 || u.isServiceStaff === true
  u.isDoctor = u.isDoctor === 1 || u.isDoctor === true
  return u
}

/** 是否社区员工（仅可管理，不可报名活动/志愿） */
export const isServiceStaff = (u) => {
  if (!u) return false
  return u.isServiceStaff === true || u.isServiceStaff === 1
}

/** 实名已通过：后端 2=已通过 */
export const isRealnameVerified = (u) => {
  if (!u) return false
  return u.realnameStatus === 2 || u.realnameStatus === 'verified' || u.isRealname === true || u.realNameVerified === true
}

/** 实名审核中 */
export const isRealnamePending = (u) => u?.realnameStatus === 1 || u?.realnameStatus === 'pending'

/** 拉取并缓存用户信息 */
export const fetchAndSaveUserInfo = async () => {
  const res = await apiGetUserInfo()
  if (res.code === 0 && res.data) {
    const info = normalizeUserInfo(res.data)
    setUserInfo(info)
    return info
  }
  return null
}

/** 地址 VO 转页面展示结构 */
export const formatAddressVo = (addr) => {
  if (!addr) return null
  const fullAddress = [addr.province, addr.city, addr.district, addr.detailAddress].filter(Boolean).join('')
  return {
    ...addr,
    name: addr.receiverName || addr.name,
    phone: addr.receiverPhone || addr.phone,
    fullAddress: addr.fullAddress || fullAddress,
    isDefault: addr.isDefault === 1 || addr.isDefault === true,
  }
}

/** 下单页选址回传（eventChannel + storage 双通道，避免部分端 getOpenerEventChannel 失败） */
const ORDER_ADDRESS_PICK_KEY = 'sqx_order_address_pick'
const ADDRESS_DEFAULT_REV_KEY = 'sqx_address_default_rev'

export const saveOrderAddressPick = (addr) => {
  const normalized = formatAddressVo(addr)
  if (!normalized) return null
  try {
    uni.setStorageSync(ORDER_ADDRESS_PICK_KEY, normalized)
  } catch (e) {}
  return normalized
}

export const consumeOrderAddressPick = () => {
  try {
    const picked = uni.getStorageSync(ORDER_ADDRESS_PICK_KEY)
    if (!picked) return null
    uni.removeStorageSync(ORDER_ADDRESS_PICK_KEY)
    return formatAddressVo(picked)
  } catch (e) {
    return null
  }
}

export const markAddressDefaultChanged = () => {
  try {
    uni.setStorageSync(ADDRESS_DEFAULT_REV_KEY, Date.now())
  } catch (e) {}
}

export const consumeAddressDefaultRevision = (lastRev) => {
  try {
    const rev = uni.getStorageSync(ADDRESS_DEFAULT_REV_KEY)
    if (!rev || rev === lastRev) return { changed: false, rev: lastRev || 0 }
    return { changed: true, rev }
  } catch (e) {
    return { changed: false, rev: lastRev || 0 }
  }
}

/** 编辑表单 → 后端 AddressSaveBo */
export const mapFormToAddressBo = (form, editId) => {
  const parts = (form.region || '').trim().split(/\s+/)
  const bo = {
    receiverName: form.name.trim(),
    receiverPhone: form.phone.trim(),
    province: parts[0] || '',
    city: parts[1] || parts[0] || '',
    district: parts[2] || '',
    detailAddress: form.detail.trim(),
    isDefault: form.isDefault ? 1 : 0,
  }
  if (editId) bo.id = editId
  return bo
}

/** 地址 VO → 编辑表单 */
export const mapAddressToForm = (addr) => {
  const region = [addr.province, addr.city, addr.district].filter(Boolean).join(' ')
  return {
    name: addr.receiverName || addr.name || '',
    phone: addr.receiverPhone || addr.phone || '',
    region,
    detail: addr.detailAddress || '',
    isDefault: addr.isDefault === 1 || addr.isDefault === true,
  }
}

/** 用户偏好 VO → 页面状态 */
export const mapPreferenceToLocal = (pref) => {
  if (!pref) return null
  return {
    elderMode: pref.elderMode === 1,
    fontSizeIdx: pref.fontSize != null ? pref.fontSize : 1,
    notifyEnabled: pref.notifyEnabled !== 0,
    healthVisible: pref.healthVisible !== 0,
    locationEnabled: pref.locationEnabled !== 0,
    pushEnabled: pref.pushEnabled !== 0,
  }
}

/** 页面状态 → UserPreferenceUpdateBo */
export const mapLocalToPreferenceBo = (data) => {
  const bo = {}
  if (data.elderMode != null) bo.elderMode = data.elderMode ? 1 : 0
  if (data.fontSizeIdx != null) bo.fontSize = data.fontSizeIdx
  if (data.notifyEnabled != null) bo.notifyEnabled = data.notifyEnabled ? 1 : 0
  if (data.healthVisible != null) bo.healthVisible = data.healthVisible ? 1 : 0
  if (data.locationEnabled != null) bo.locationEnabled = data.locationEnabled ? 1 : 0
  if (data.pushEnabled != null) bo.pushEnabled = data.pushEnabled ? 1 : 0
  return bo
}

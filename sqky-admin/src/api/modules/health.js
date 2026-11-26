import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi, resolvePageData } from '@/api/admin'

const base = 'admin/base/health'

/** 健康档案分页（只读） */
export function healthProfilePageApi(data = {}) {
  return post(`${base}/profile/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 健康档案详情 */
export function healthProfileInfoApi(id) {
  return post(`${base}/profile/info`, { id }).then(resolveBusinessResponse)
}

/** 家属绑定分页（只读） */
export function healthRelativePageApi(data = {}) {
  return post(`${base}/relative/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 健康数据记录分页（只读） */
export function healthRecordPageApi(data = {}) {
  return post(`${base}/record/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 预警规则 CRUD */
export const healthAlertRuleApi = createPageApi(`${base}/alertRule`)

/** 预警事件分页（只读） */
export function healthAlertEventPageApi(data = {}) {
  return post(`${base}/alertEvent/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

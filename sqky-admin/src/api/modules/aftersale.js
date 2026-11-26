import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

const prefix = 'admin/aftersale'

/** 售后单分页 */
export function aftersalePageApi(data = {}) {
  return post(`${prefix}/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 售后审核 */
export function aftersaleAuditApi(data) {
  return post(`${prefix}/audit`, data).then(resolveBusinessResponse)
}

/** 确认退款（退货退款：用户已寄回） */
export function aftersaleConfirmRefundApi(data) {
  return post(`${prefix}/confirmRefund`, data).then(resolveBusinessResponse)
}

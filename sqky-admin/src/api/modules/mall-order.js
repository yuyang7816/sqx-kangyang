import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

const prefix = 'admin/order'

/** 订单分页（按订单号/类型/状态/用户手机筛选） */
export function orderPageApi(data = {}) {
  return post(`${prefix}/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 用户支付明细（支付成功 / 退款） */
export function userPaymentPageApi(data = {}) {
  return post(`${prefix}/payment/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 订单详情（业务键 orderNo） */
export function orderInfoApi(orderNo) {
  return post(`${prefix}/info`, { orderNo }).then(resolveBusinessResponse)
}

/** 订单发货 */
export function orderShipApi(data) {
  return post(`${prefix}/ship`, data).then(resolveBusinessResponse)
}

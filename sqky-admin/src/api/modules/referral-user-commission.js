import { post, resolveBusinessResponse } from '@/api/http'

const prefix = 'admin/referral/userCommission'

/** 按用户ID查询佣金汇总 */
export function referralUserCommissionInfoApi(userId) {
  return post(`${prefix}/info`, null, { params: { userId } }).then(resolveBusinessResponse)
}

/** 更新用户佣金余额 */
export function referralUserCommissionUpdateApi(data) {
  return post(`${prefix}/update`, data).then(resolveBusinessResponse)
}

import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi, resolvePageData } from '@/api/admin'

const prefix = 'admin/base/activity'

export const activityApi = createPageApi(prefix)

/** 结束活动 */
export function activityEndApi(data) {
  return post(`${prefix}/end`, data).then(resolveBusinessResponse)
}

/** 活动报名名单分页 */
export function activityRegistrationsApi(data = {}) {
  return post(`${prefix}/registrations`, data).then(resolveBusinessResponse).then(resolvePageData)
}

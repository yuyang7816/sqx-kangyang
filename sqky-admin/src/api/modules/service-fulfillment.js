import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

const prefix = 'admin/service'

/** 服务项目分页 */
export function serviceItemPageApi(data = {}) {
  return post(`${prefix}/item/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

export function serviceItemInfoApi(id) {
  return post(`${prefix}/item/info`, { id }).then(resolveBusinessResponse)
}

export function serviceItemSaveApi(data) {
  return post(`${prefix}/item/save`, data).then(resolveBusinessResponse)
}

export function serviceItemUpdateApi(data) {
  return post(`${prefix}/item/update`, data).then(resolveBusinessResponse)
}

export function serviceItemDeleteApi(id) {
  return post(`${prefix}/item/delete`, { id }).then(resolveBusinessResponse)
}

/** 预约单分页 */
export function serviceBookingPageApi(data = {}) {
  return post(`${prefix}/booking/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 服务派单 */
export function serviceAcceptApi(data) {
  return post(`${prefix}/accept`, data).then(resolveBusinessResponse)
}

/** 服务人员评价均分 */
export function serviceStaffStatsApi() {
  return post(`${prefix}/staff/stats`, {}).then(resolveBusinessResponse)
}

export const serviceItemApi = {
  page: serviceItemPageApi,
  info: serviceItemInfoApi,
  save: serviceItemSaveApi,
  update: serviceItemUpdateApi,
  delete: (data) => serviceItemDeleteApi(data.id),
}

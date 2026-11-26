import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

const prefix = 'admin/repair'

export function repairPageApi(data = {}) {
  return post(`${prefix}/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

export function repairHandleApi(data) {
  return post(`${prefix}/handle`, data).then(resolveBusinessResponse)
}

import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

const prefix = 'admin/base/hotSearch'

export const hotSearchApi = {
  page(data = {}) {
    return post(`${prefix}/page`, data).then(resolveBusinessResponse).then(resolvePageData)
  },
  save(data) {
    return post(`${prefix}/save`, data).then(resolveBusinessResponse)
  },
  update(data) {
    return post(`${prefix}/update`, data).then(resolveBusinessResponse)
  },
  delete(data) {
    return post(`${prefix}/delete`, data).then(resolveBusinessResponse)
  },
}

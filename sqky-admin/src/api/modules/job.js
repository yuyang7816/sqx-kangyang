import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi, resolvePageData } from '@/api/admin'

export const jobPostingApi = createPageApi('admin/job')

export function jobApplicationPageApi(data = {}) {
  return post('admin/job/application/page', data).then(resolveBusinessResponse).then(resolvePageData)
}

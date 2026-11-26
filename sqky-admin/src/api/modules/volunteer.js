import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi, resolvePageData } from '@/api/admin'

export const volunteerActivityApi = createPageApi('admin/volunteer/activity')

export function volunteerActivityEndApi(data) {
  return post('admin/volunteer/activity/end', data).then(resolveBusinessResponse)
}

export function volunteerApplyPageApi(data = {}) {
  return post('admin/volunteer/apply/page', data).then(resolveBusinessResponse).then(resolvePageData)
}

export function volunteerCheckinApi(data) {
  return post('admin/volunteer/checkin', data).then(resolveBusinessResponse)
}

import { createPageApi } from '@/api/admin'
import { post, resolveBusinessResponse } from '@/api/http'

export const groupBuyApi = createPageApi('admin/groupbuy')

export function dissolveGroupBuyApi(data) {
  return post('admin/groupbuy/dissolve', data).then(resolveBusinessResponse)
}

import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi, resolvePageData } from '@/api/admin'

const base = 'admin/base/device'

/** 设备型号 CRUD */
export const deviceModelApi = createPageApi(`${base}/model`)

/** 设备绑定分页（只读） */
export function deviceBindingPageApi(data = {}) {
  return post(`${base}/binding/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

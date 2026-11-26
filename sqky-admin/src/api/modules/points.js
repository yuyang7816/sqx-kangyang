import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi, resolvePageData } from '@/api/admin'

const prefix = 'admin/points'

/** 积分商品 CRUD */
export const pointsProductApi = {
  page(data = {}) {
    return post(`${prefix}/product/page`, data).then(resolveBusinessResponse).then(resolvePageData)
  },
  info(id) {
    return post(`${prefix}/product/info`, { id }).then(resolveBusinessResponse)
  },
  save(data) {
    return post(`${prefix}/product/save`, data).then(resolveBusinessResponse)
  },
  update(data) {
    return post(`${prefix}/product/update`, data).then(resolveBusinessResponse)
  },
  delete(data) {
    return post(`${prefix}/product/delete`, data).then(resolveBusinessResponse)
  },
}

/** 积分兑换单分页 */
export function pointsExchangePageApi(data = {}) {
  return post(`${prefix}/exchange/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 自提核销 */
export function pointsExchangeVerifyApi(data) {
  return post(`${prefix}/exchange/verify`, data).then(resolveBusinessResponse)
}

/** 积分变动明细 */
export function pointsLogPageApi(data = {}) {
  return post(`${prefix}/log/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 管理端调整用户积分 */
export function pointsAdjustApi(data) {
  return post(`${prefix}/adjust`, data).then(resolveBusinessResponse)
}

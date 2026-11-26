import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

const prefix = 'admin/canteen'

/** 菜品分页 */
export function canteenDishPageApi(data = {}) {
  return post(`${prefix}/dish/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

export function canteenDishInfoApi(id) {
  return post(`${prefix}/dish/info`, { id }).then(resolveBusinessResponse)
}

export function canteenDishSaveApi(data) {
  return post(`${prefix}/dish/save`, data).then(resolveBusinessResponse)
}

export function canteenDishUpdateApi(data) {
  return post(`${prefix}/dish/update`, data).then(resolveBusinessResponse)
}

export function canteenDishDeleteApi(id) {
  return post(`${prefix}/dish/delete`, { id }).then(resolveBusinessResponse)
}

/** 餐饮订单分页 */
export function canteenOrderPageApi(data = {}) {
  return post(`${prefix}/order/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 备餐核销 */
export function canteenVerifyApi(data) {
  return post(`${prefix}/verify`, data).then(resolveBusinessResponse)
}

/** 送餐确认送达 */
export function canteenDeliverApi(data) {
  return post(`${prefix}/deliver`, data).then(resolveBusinessResponse)
}

/** 每日排菜分页 */
export function canteenDailyMenuPageApi(data = {}) {
  return post(`${prefix}/daily/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

export function canteenDailyMenuSaveApi(data) {
  return post(`${prefix}/daily/save`, data).then(resolveBusinessResponse)
}

export function canteenDailyMenuUpdateApi(data) {
  return post(`${prefix}/daily/update`, data).then(resolveBusinessResponse)
}

export function canteenDailyMenuDeleteApi(id) {
  return post(`${prefix}/daily/delete`, { id }).then(resolveBusinessResponse)
}

export const canteenDishApi = {
  page: canteenDishPageApi,
  info: canteenDishInfoApi,
  save: canteenDishSaveApi,
  update: canteenDishUpdateApi,
  delete: (data) => canteenDishDeleteApi(data.id),
}

export const canteenDailyMenuApi = {
  page: canteenDailyMenuPageApi,
  save: canteenDailyMenuSaveApi,
  update: canteenDailyMenuUpdateApi,
  delete: (data) => canteenDailyMenuDeleteApi(data.id),
}

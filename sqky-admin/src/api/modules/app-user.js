import { get, post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

export function getAppUserPage(params = {}) {
  return post('admin/base/user/list', params)
    .then(resolveBusinessResponse)
    .then(resolvePageData)
}

export function getAppUserInfo(userId) {
  return get('admin/base/user/info', { userId }).then(resolveBusinessResponse)
}

export function updateAppUserApi(data) {
  return post('admin/base/user/update', data).then(resolveBusinessResponse)
}

export function deleteAppUserApi(data) {
  return post('admin/base/user/delete', data).then(resolveBusinessResponse)
}

/** 管理端实名审核：2通过 3驳回 */
export function realnameAuditApi(data) {
  return post('admin/base/user/realnameAudit', data).then(resolveBusinessResponse)
}

/** 上门员账号列表（派单下拉，可按社区过滤） */
export function getStaffUserList(params = {}) {
  return get('admin/base/user/staffList', params).then(resolveBusinessResponse)
}

/** 按手机号 + 社区添加/升级为员工 */
export function upsertStaffApi(data) {
  return post('admin/base/user/upsertStaff', data).then(resolveBusinessResponse)
}

/** 用户收藏（只读） */
export function userFavoritesPageApi(data = {}) {
  return post('admin/favorites/page', data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 用户收货地址（只读） */
export function userAddressPageApi(data = {}) {
  return post('admin/address/page', data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 用户分销团队概览 */
export function userTeamSummaryApi(userId) {
  return get('admin/base/user/distribution/teamSummary', { userId }).then(resolveBusinessResponse)
}

/** 用户分销团队成员分页 */
export function userTeamMembersApi(data = {}) {
  return post('admin/base/user/distribution/teamMembers', data)
    .then(resolveBusinessResponse)
    .then(resolvePageData)
}

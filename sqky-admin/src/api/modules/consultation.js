import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi, resolvePageData } from '@/api/admin'

const base = 'admin/base/consultation'

/** 症状标签 CRUD */
export const symptomTagApi = createPageApi(`${base}/symptomTag`)

/** 药品库 CRUD */
export const drugApi = createPageApi(`${base}/drug`)

/** 问诊记录分页/详情（只读） */
export function consultationRecordPageApi(data = {}) {
  return post(`${base}/record/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

export function consultationRecordInfoApi(id) {
  return post(`${base}/record/info`, { id }).then(resolveBusinessResponse)
}

/** 问诊医患聊天记录 */
export function consultationChatListApi(id) {
  return post(`${base}/record/chatList`, { id }).then(resolveBusinessResponse)
}

/** AI 参数 CRUD */
export const aiConfigApi = createPageApi(`${base}/aiConfig`)

/** 医生分页（排班表单下拉） */
export function doctorPageApi(data = {}) {
  return post(`${base}/doctor/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 医生档案 CRUD */
export const doctorApi = createPageApi(`${base}/doctor`)

/** 医生排班 CRUD */
export const doctorScheduleApi = createPageApi(`${base}/doctorSchedule`)

/** 医生休息/停诊 CRUD */
export const doctorLeaveApi = {
  ...createPageApi(`${base}/doctorLeave`),
  conflictCheck(data = {}) {
    return post(`${base}/doctorLeave/conflictCheck`, data).then(resolveBusinessResponse)
  },
}
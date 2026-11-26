import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

const prefix = 'admin/neighbor'

export function neighborPageApi(data = {}) {
  return post(`${prefix}/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

export function neighborAuditApi(data) {
  return post(`${prefix}/audit`, data).then(resolveBusinessResponse)
}

/** 邻里互助聊天会话列表（两人一条） */
export function neighborChatPageApi(data = {}) {
  return post(`${prefix}/chat/page`, data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 某一会话的全部聊天消息 */
export function neighborChatMessagesApi(data) {
  return post(`${prefix}/chat/messages`, data).then(resolveBusinessResponse)
}


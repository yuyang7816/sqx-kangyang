import { post, resolveBusinessResponse } from '@/api/http'

/** 普通文件上传，返回可访问 URL */
export function uploadFileApi(file) {
  const formData = new FormData()
  formData.append('file', file)
  return post('file/upload', formData).then(resolveBusinessResponse)
}

import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi } from '@/api/admin'

export const newsCategoryApi = createPageApi('admin/base/news/category')
export const newsArticleApi = createPageApi('admin/base/news/article')

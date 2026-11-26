import { createPageApi } from '@/api/admin'

/** 社区 CRUD */
export const communityApi = createPageApi('admin/base/community')

/** 楼栋 CRUD */
export const buildingApi = createPageApi('admin/base/building')

/** 房间 CRUD */
export const roomApi = createPageApi('admin/base/room')

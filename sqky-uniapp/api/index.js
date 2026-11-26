import { get, post, postJson } from '@/common/httpRequest.js'
import {
  mapNeighborTypeToApi,
  buildNeighborPublishPayload,
  resolvePostCode,
} from '@/utils/communityLife.js'

/* ========== 模块0：认证 ========== */
export const apiSendSms = (phone) => postJson('/app/user/sendSms', { phone })
export const apiLoginByPhone = (phone, code, invitationCode) =>
  postJson('/app/user/loginByPhone', {
    phone,
    code,
    invitationCode: invitationCode || undefined,
    superiorInvitationCode: invitationCode || undefined,
  })
export const apiWxLogin = (code) => postJson('/app/user/wxLogin', { code })
export const apiSubmitRealname = (data) => postJson('/app/user/realname', data)
export const apiGetUserInfo = () => get('/app/user/info')
export const apiUpdateUserProfile = (data) => postJson('/app/user/update', data)

/* ========== 社区绑定 ========== */
export const apiCommunityList = (params) => get('/app/community/list', params || {})
export const apiCommunityInfo = (params) => get('/app/community/info', params)
export const apiCommunityBuildings = (communityId) => get('/app/community/buildings', { communityId })
export const apiCommunityRooms = (buildingId) => get('/app/community/rooms', { buildingId })
export const apiCommunityBind = (data) => postJson('/app/community/bind', data)
/** 社区 Tab 聚合：公告/活动/资讯（无 overview 时 utils 多接口拼装） */
export const apiCommunityOverview = (communityId) => {
  const params = communityId != null && communityId !== '' ? { communityId } : {}
  return get('/app/community/overview', params)
}
export { loadCommunityOverview } from '@/utils/communityOverview.js'

/* ========== 设置与偏好 ========== */
export const apiSettingsAgreement = (type = 'user') => get('/app/settings/agreement', { type })
export const apiSettingsAgreementSummary = () => get('/app/settings/agreement/summary')
export const apiSettingsVersion = () => get('/app/settings/version')
export const apiSettingsPreference = () => get('/app/settings/preference')
export const apiSettingsUpdatePreference = (data) => postJson('/app/settings/preference', data)

/* ========== 模块1：首页 ========== */
export const apiHomeConfig = () => get('/app/home/config')
export const apiHotActivities = (communityId) => {
  const params = communityId != null && communityId !== '' ? { communityId } : {}
  return get('/app/activity/hot', params)
}
export const apiSearchHot = () => get('/app/search/hot')
export const apiSearch = (keyword, page = 1, limit = 10, scope = 'all', communityId) => {
  const params = { keyword, page, limit, scope }
  if (communityId != null && communityId !== '') params.communityId = communityId
  return get('/app/search', params)
}
/** 系统配置（sys_config），如 default_avatar */
export const apiGetSysConfig = (key) => postJson('/app/config/info', { key })

/* ========== 模块2：消息 ========== */
export const apiMessageList = (type, page = 1, limit = 10) => get('/app/message/list', { type, page, limit })
export const apiMessageRead = (id) => postJson('/app/message/read', { id })
export const apiMessageReadAll = () => postJson('/app/message/readAll', {})
export const apiUnreadCount = () => get('/app/message/unread')

/* ========== 模块3：健康档案 ========== */
export const apiGetHealthProfile = () => get('/app/health/profile')
export const apiSaveHealthProfile = (data) => postJson('/app/health/profile/save', data)
export const apiGetRelativeList = () => get('/app/health/relative/list')
export const apiGetRelativePending = () => get('/app/health/relative/pending')
export const apiGetRelativeHealth = (userId) => get('/app/health/relative/detail', { userId })
export const apiBindRelative = (phone) => postJson('/app/health/relative/bind', { phone })
export const apiUnbindRelative = (userId) => postJson('/app/health/relative/unbind', { userId })
export const apiConfirmRelativeBind = (requestId) => postJson('/app/health/relative/confirm', { requestId })
export const apiRejectRelativeBind = (requestId) => postJson('/app/health/relative/reject', { requestId })

/* ========== 模块4：健康数据 ========== */
export const apiHealthData = (type, range, userId) =>
  get('/app/health/data', { type, range, userId, _t: Date.now() })
export const apiHealthDetail = (type, startDate, endDate) => get('/app/health/detail', { type, startDate, endDate })
export const apiAddHealthRecord = (data) => postJson('/app/health/record/add', data)

/* ========== 模块5：智能设备 ========== */
export const apiDeviceList = () => get('/app/device/list')
export const apiBindDevice = (data) => postJson('/app/device/bind', data)
export const apiUnbindDevice = (deviceId) => postJson('/app/device/unbind', { deviceId })
export const apiAlertList = (page = 1, limit = 10) => get('/app/device/alerts', { page, limit })

/* ========== 模块6：AI问诊 ========== */
export const apiSymptomTags = () => get('/app/consultation/tags')
export const apiConsultationAiBootstrap = () => get('/app/consultation/aiBootstrap')
export const apiSubmitConsultation = (data) => postJson('/app/consultation/submit', data)
export const apiConsultationHistory = (page = 1, limit = 10) => get('/app/consultation/history', { page, limit })
export const apiConsultationDetail = (id) => get('/app/consultation/detail', { id })
export const apiDrugDetail = (drugId) => get('/app/drug/detail', { drugId })
export const apiConsultationChat = (data) => postJson('/app/consultation/chat', data)
export const apiDoctorList = (date, communityId) => {
  const params = {}
  if (date) params.date = date
  if (communityId != null && communityId !== '') params.communityId = communityId
  return get('/app/consultation/doctors', params)
}
export const apiDoctorBook = (data) => postJson('/app/consultation/book', data)
export const apiMyAppointments = (page = 1, limit = 10) => get('/app/consultation/myAppointments', { page, limit })

/* ========== 模块7：健康资讯 ========== */
export const apiNewsList = (category, page = 1, communityId, limit = 10) => {
  const params = { category, page, limit }
  if (communityId != null && communityId !== '') params.communityId = communityId
  return get('/app/news/list', params)
}
export const apiNewsDetail = (id) => get('/app/news/detail', { id })
export const apiNewsCategories = () => get('/app/news/categories')

/* ========== 模块8：社区活动 ========== */
export const apiActivityList = (type, timeRange, page = 1, communityId, limit = 10) => {
  const params = { type, timeRange, page, limit }
  if (communityId != null && communityId !== '') params.communityId = communityId
  return get('/app/activity/list', params)
}
export const apiActivityDetail = (id) => get('/app/activity/detail', { id })
export const apiActivityRegister = (id) => postJson('/app/activity/register', { id: Number(id) || id })
export const apiMyActivities = (page = 1, limit = 10) => get('/app/activity/mine', { page, limit })
export const apiActivityTypes = () => get('/app/activity/types')

/** 平台业务字典：type 用中文名，如 活动类型 / 岗位分类 / 菜品分类 / 餐次 / 邻里分类 */
export const apiDictItems = (type) => get('/app/dict/items', { type })
export const DICT_TYPE = {
  ACTIVITY: '活动类型',
  JOB: '岗位分类',
  DISH: '菜品分类',
  MEAL: '餐次',
  NEIGHBOR: '邻里分类',
  REPAIR: 'repair_type',
}

/* ========== 模块9：邻里信息 ========== */
export const apiNeighborList = (type, page = 1, communityId, limit = 10) => {
  const params = { postType: mapNeighborTypeToApi(type), page, limit }
  if (communityId != null && communityId !== '') params.communityId = communityId
  return get('/app/neighbor/list', params)
}
export const apiNeighborDetail = (postCode) =>
  get('/app/neighbor/detail', { postCode: resolvePostCode(postCode) })
export const apiNeighborPublish = (data) =>
  postJson('/app/neighbor/publish', buildNeighborPublishPayload(data))
export const apiNeighborContact = (postCode) =>
  postJson('/app/neighbor/contact', { postCode: resolvePostCode(postCode) })
export const apiNeighborChatList = (postCode, peerUserId, page = 1, limit = 50) => {
  const params = { postCode: resolvePostCode(postCode), page, limit }
  if (peerUserId != null && peerUserId !== '') params.peerUserId = peerUserId
  return get('/app/neighbor/chat/list', params)
}
export const apiNeighborSendMessage = (data) => {
  const payload = {
    postCode: resolvePostCode(data.postCode || data.neighborId),
    content: data.content,
    messageType: data.messageType || 1,
  }
  if (data.peerUserId != null && data.peerUserId !== '') {
    payload.peerUserId = Number(data.peerUserId)
  }
  return postJson('/app/neighbor/chat/send', payload)
}
export const apiNeighborChatSessions = (postCode) => {
  const params = {}
  if (postCode) params.postCode = resolvePostCode(postCode)
  return get('/app/neighbor/chat/sessions', params)
}
export const apiNeighborChatRead = (postCode, peerUserId) =>
  postJson('/app/neighbor/chat/read', {
    postCode: resolvePostCode(postCode),
    peerUserId: Number(peerUserId),
  })
export const apiNeighborChatUnreadCount = () => get('/app/neighbor/chat/unread-count')

/* ========== 模块10：社区报修 ========== */
export const apiRepairTypes = () => get('/app/repair/types')
export const apiSubmitRepair = (data) => postJson('/app/repair/submit', data)
export const apiRepairList = (page = 1, status, limit = 10) => {
  const params = { page, limit }
  if (status != null && status !== '') params.status = status
  return get('/app/repair/list', params)
}

/* ========== 模块11：志愿服务 ========== */
export const apiVolunteerStats = () => get('/app/volunteer/stats')
export const apiVolunteerActivities = (page = 1, communityId, limit = 10) => {
  const params = { page, limit }
  if (communityId != null && communityId !== '') params.communityId = communityId
  return get('/app/volunteer/activities', params)
}
export const apiVolunteerDetail = (activityCode) => get('/app/volunteer/detail', { activityCode })
export const apiVolunteerApply = (activityCode) =>
  postJson('/app/volunteer/apply', { activityCode: String(activityCode) })
export const apiVolunteerMyRecords = (page = 1, limit = 10) => get('/app/volunteer/myRecords', { page, limit })

/* ========== 模块12：灵活就业 ========== */
export const apiJobList = (category, page = 1, communityId, limit = 10) => {
  const params = { category, page, limit }
  if (communityId != null && communityId !== '') params.communityId = communityId
  return get('/app/job/list', params)
}
export const apiJobDetail = (jobCode) => get('/app/job/detail', { jobCode: String(jobCode) })
export const apiJobApply = (jobCode, intro = '') =>
  postJson('/app/job/apply', { jobCode: String(jobCode), intro })
export const apiJobCategories = () => get('/app/job/categories')
export const apiJobMyApplications = (page = 1, limit = 10) => get('/app/job/myApplications', { page, limit })

/* ========== 模块13：食堂订餐 ========== */
export const apiCanteenMenu = (dateOrOpts, meal, page = 1, limit = 10) => {
  if (dateOrOpts && typeof dateOrOpts === 'object') {
    const o = dateOrOpts
    const lim = o.limit || o.pageSize || 10
    const params = {
      date: o.date,
      meal: o.meal,
      category: o.category,
      page: o.page || 1,
      limit: lim,
      pageSize: lim,
    }
    if (o.communityId != null && o.communityId !== '') params.communityId = o.communityId
    return get('/app/canteen/menu', params)
  }
  return get('/app/canteen/menu', { date: dateOrOpts, meal, page, limit })
}
export const apiDishDetail = (id) => get('/app/canteen/dish', { id })
export const apiCanteenOrder = (data) => postJson('/app/canteen/order', data)

/* ========== 模块14：上门服务 ========== */
/** 服务 Tab 聚合入口 */
export const apiServiceEntries = () => get('/app/service/entries')
export const apiServiceItems = (communityId) => {
  const params = {}
  if (communityId != null && communityId !== '') params.communityId = communityId
  return get('/app/service/items', params)
}
export const apiServiceSlots = (serviceId, date) => get('/app/service/slots', { serviceId, date })
export const apiServiceBook = (data) => postJson('/app/service/book', data)
export const apiServiceReview = (data) => postJson('/app/service/review', data)
export const apiServiceReviewDetail = (orderId) => get('/app/service/review/detail', { orderId })

/* ========== 履约工作台（医生/上门员） ========== */
export const apiWorkbenchRoles = () => get('/app/workbench/roles')
export const apiWorkbenchTasks = (tab = 'all') => get('/app/workbench/tasks', { tab })
export const apiWorkbenchConsultComplete = (data) => postJson('/app/workbench/consultation/complete', data)
export const apiWorkbenchServiceStart = (data) => postJson('/app/workbench/service/start', data)
export const apiWorkbenchServiceComplete = (data) => postJson('/app/workbench/service/complete', data)
export const apiConsultChatList = (consultId, page = 1, limit = 10) =>
  get('/app/workbench/consult-chat/list', { consultId, page, limit })
export const apiConsultChatRead = (consultId) =>
  post('/app/workbench/consult-chat/read', { consultId })
export const apiConsultChatSend = (data) => postJson('/app/workbench/consult-chat/send', data)

/* ========== 员工中心（社区员工） ========== */
export const apiStaffHome = () => get('/app/staff/home')
export const apiStaffActivityPage = (data = {}) => postJson('/app/staff/activity/page', data)
export const apiStaffActivitySave = (data) => postJson('/app/staff/activity/save', data)
export const apiStaffActivityUpdate = (data) => postJson('/app/staff/activity/update', data)
export const apiStaffActivityDelete = (data) => postJson('/app/staff/activity/delete', data)
export const apiStaffActivityEnd = (data) => postJson('/app/staff/activity/end', data)
export const apiStaffActivityRegistrations = (data) => postJson('/app/staff/activity/registrations', data)
export const apiStaffRepairPage = (data = {}) => postJson('/app/staff/repair/page', data)
export const apiStaffRepairHandle = (data) => postJson('/app/staff/repair/handle', data)
export const apiStaffVolunteerPage = (data = {}) => postJson('/app/staff/volunteer/page', data)
export const apiStaffVolunteerSave = (data) => postJson('/app/staff/volunteer/save', data)
export const apiStaffVolunteerUpdate = (data) => postJson('/app/staff/volunteer/update', data)
export const apiStaffVolunteerDelete = (data) => postJson('/app/staff/volunteer/delete', data)
export const apiStaffVolunteerEnd = (data) => postJson('/app/staff/volunteer/end', data)
export const apiStaffVolunteerApplyPage = (data) => postJson('/app/staff/volunteer/apply/page', data)
export const apiStaffVolunteerCheckin = (data) => postJson('/app/staff/volunteer/checkin', data)
export const apiStaffJobPage = (data = {}) => postJson('/app/staff/job/page', data)
export const apiStaffJobSave = (data) => postJson('/app/staff/job/save', data)
export const apiStaffJobUpdate = (data) => postJson('/app/staff/job/update', data)
export const apiStaffJobDelete = (data) => postJson('/app/staff/job/delete', data)
export const apiStaffJobApplicationPage = (data) => postJson('/app/staff/job/application/page', data)
export const apiStaffDishPage = (data = {}) => postJson('/app/staff/canteen/dish/page', data)
export const apiStaffDishSave = (data) => postJson('/app/staff/canteen/dish/save', data)
export const apiStaffDishUpdate = (data) => postJson('/app/staff/canteen/dish/update', data)
export const apiStaffDishDelete = (data) => postJson('/app/staff/canteen/dish/delete', data)
export const apiStaffDailyPage = (data = {}) => postJson('/app/staff/canteen/daily/page', data)
export const apiStaffDailySave = (data) => postJson('/app/staff/canteen/daily/save', data)
export const apiStaffDailyUpdate = (data) => postJson('/app/staff/canteen/daily/update', data)
export const apiStaffDailyDelete = (data) => postJson('/app/staff/canteen/daily/delete', data)
export const apiStaffCanteenOrderPage = (data = {}) => postJson('/app/staff/canteen/order/page', data)
export const apiStaffCanteenVerify = (data) => postJson('/app/staff/canteen/verify', data)
export const apiStaffCanteenDeliver = (data) => postJson('/app/staff/canteen/deliver', data)
export const apiStaffNewsPage = (data = {}) => postJson('/app/staff/news/page', data)
export const apiStaffNewsSave = (data) => postJson('/app/staff/news/save', data)
export const apiStaffNewsUpdate = (data) => postJson('/app/staff/news/update', data)
export const apiStaffNewsDelete = (data) => postJson('/app/staff/news/delete', data)
export const apiStaffNewsCategories = () => get('/app/staff/news/categories')

/* ========== 模块15：商城 ========== */
/** 商品列表：支持对象 { category, categoryId, page, keyword, limit } 或 positional(category, page, keyword, limit) */
export const apiProductList = (categoryOrOpts, page = 1, keyword = '', limit = 10) => {
  if (categoryOrOpts && typeof categoryOrOpts === 'object') {
    const { category, categoryId, page: p = 1, keyword: kw = '', limit: lim = 10 } = categoryOrOpts
    const params = { page: p, keyword: kw, limit: lim }
    if (categoryId) params.categoryId = categoryId
    if (category) params.category = category
    return get('/app/mall/products', params)
  }
  return get('/app/mall/products', { category: categoryOrOpts, page, keyword, limit })
}
export const apiProductDetail = (id) => {
  const productId = id && typeof id === 'object' ? id.id : id
  return get('/app/mall/product/detail', { id: productId })
}
export const apiProductCategories = () => get('/app/mall/categories')
export const apiAddCart = (data) => postJson('/app/cart/add', data)
export const apiCartList = () => get('/app/cart/list')
export const apiUpdateCart = (id, quantity) => postJson('/app/cart/update', { id, quantity })
export const apiDeleteCart = (ids) => postJson('/app/cart/delete', { ids })

/* ========== 确认订单/支付 ========== */
export const apiAddressDefault = () => get('/app/address/default')
export const apiAddressList = (page = 1, limit = 10) => get('/app/address/list', { page, limit })
export const apiRegionTree = () => get('/app/region/tree')
export const apiAddressAdd = (data) => postJson('/app/address/add', data)
export const apiAddressEdit = (data) => postJson('/app/address/edit', data)
export const apiAddressSetDefault = (id) => postJson('/app/address/set-default', { id })
export const apiAddressDelete = (id) => postJson('/app/address/delete', { id })
/** 逆地理：经纬度 → 省市区等 */
export const apiReverseGeocode = (lat, lng) => get('/app/map/reverseGeocode', { lat, lng })
export const apiCreateOrder = (data) => postJson('/app/order/create', data)
export const apiWxPay = (orderId, payScene = 'ma') => postJson('/app/order/wxpay', { orderId, payScene })
export const apiAliPay = (orderId, returnUrl, payScene = 'h5') =>
  postJson('/app/order/alipay', { orderId, returnUrl, payScene })
export const apiWalletPay = (orderId) => postJson('/app/order/walletPay', { orderId })
export const apiWalletBalance = () => get('/app/userWallet/wallet')
export const apiWalletRecharge = (amount, payChannel = 'alipay') =>
  postJson('/app/userWallet/recharge', { amount, payChannel })
export const apiWalletWithdraw = (amount, accountType = 1) =>
  postJson('/app/userWallet/withdraw', { amount, accountType })
export const apiWalletTransactions = (data = {}) =>
  postJson('/app/userWalletTransaction/page', { page: 1, limit: 10, ...data })
export const apiSaveWithdrawalAccount = (data) => postJson('/app/withdrawalAccount/save', data)
export const apiMockPay = (orderId) => postJson('/app/order/mockPay', { orderId })

/* ========== 模块16：订单 ========== */
export const apiOrderList = (status, page = 1, limit = 10) => get('/app/order/list', { status, page, limit })
export const apiOrderDetail = (orderId) => get('/app/order/detail', { orderId })
export const apiConfirmReceive = (orderId) => postJson('/app/order/confirm', { orderId })
export const apiCancelOrder = (orderId) => postJson('/app/order/cancel', { orderId })
export const apiLogistics = (orderId) => get('/app/order/logistics', { orderId })
export const apiOrderVoucher = (orderId) => get('/app/order/voucher', { orderId })

/* ========== 模块17：售后 ========== */
export const apiAftersaleReasons = () => get('/app/aftersale/reasons')
export const apiAftersaleExpressCompanies = () => get('/app/aftersale/expressCompanies')
export const apiSubmitAftersale = (data) => postJson('/app/aftersale/submit', data)
export const apiAftersaleDetail = (id) => get('/app/aftersale/detail', { id })
export const apiAftersaleFillReturn = (id, trackNo, expressCompany) =>
  postJson('/app/aftersale/fillReturn', { id, trackNo, expressCompany })

/* ========== 模块18：拼团 ========== */
export const apiGroupBuyList = (page = 1, limit = 10) => get('/app/groupbuy/list', { page, limit })
export const apiGroupBuyDetail = (id) => get('/app/groupbuy/detail', { id })
export const apiGroupJoin = (data) => postJson('/app/groupbuy/join', typeof data === 'object' ? data : { groupId: data })

/* ========== 模块19：会员 ========== */
export const apiMemberInfo = () => get('/app/member/info')
export const apiMemberBenefits = () => get('/app/member/benefits')

/* ========== 模块20：积分 ========== */
export const apiPointsProducts = (page = 1, categoryId = '', limit = 10) => {
  const params = { page, limit }
  if (categoryId) params.categoryId = categoryId
  return get('/app/points/products', params)
}
export const apiPointsProductDetail = (id) => get('/app/points/product/detail', { id })
export const apiExchangePoints = (productId) => postJson('/app/points/exchange', { productId })
export const apiExchangeRecords = (page = 1, limit = 10) => get('/app/points/records', { page, limit })
/** 积分变动明细：direction 1获得 2消耗，不传为全部 */
export const apiPointsLedger = (page = 1, limit = 10, direction) => {
  const params = { page, limit }
  if (direction === 1 || direction === 2) params.direction = direction
  return get('/app/points/ledger', params)
}

/* ========== 模块21：分销 ========== */
export const apiDistributionInfo = () => get('/app/distribution/info')
export const apiDistributionOrders = (page = 1, limit = 10) => get('/app/distribution/orders', { page, limit })
export const apiWithdraw = (amount) => postJson('/app/distribution/withdraw', { amount })
export const apiWithdrawRecords = (page = 1, limit = 10) =>
  postJson('/app/withdrawRecord/page', { page, limit })
export const apiWithdrawalAccount = (type = 2) =>
  get('/app/withdrawalAccount/getUserWithdrawalAccount', { type })
export const apiMyQrCode = () => get('/app/distribution/qrcode')
export const apiDistributionTeamSummary = () => get('/app/distribution/team/summary')
export const apiDistributionTeamMembers = (level = 1, page = 1, limit = 10) =>
  get('/app/distribution/team/members', { level, page, limit })
export const apiDistributionEarningsSummary = () => get('/app/distribution/earnings/summary')
export const apiDistributionEarningsList = (level = 1, page = 1, limit = 10) =>
  get('/app/distribution/earnings/list', { level, page, limit })

/* ========== 模块22：收藏 ========== */
export const apiFavoriteList = (type, page = 1, limit = 10) => get('/app/favorites/list', { type, page, limit })
export const apiToggleFavorite = (type, targetId, extra = {}) =>
  postJson('/app/favorites/toggle', { type, targetId, ...extra })
export const apiFavoriteCheck = (type, targetId) => get('/app/favorites/check', { type, targetId })

/* ========== 模块23：帮助中心 ========== */
export const apiHelpCategories = () => get('/app/help/categories')
export const apiHelpList = (categoryId, keyword, page = 1, limit = 10) =>
  get('/app/help/list', { categoryId, keyword, page, limit })
export const apiHelpDetail = (id) => get('/app/help/detail', { id })
export const apiHotFaqs = () => get('/app/help/faqs/hot')

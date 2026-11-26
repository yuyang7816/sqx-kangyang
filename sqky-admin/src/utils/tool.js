export function getUUID() {
  return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, (c) => {
    const random = (Math.random() * 16) | 0
    const value = c === 'x' ? random : (random & 0x3) | 0x8
    return value.toString(16)
  })
}

export function getApiBaseUrl() {
  // const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:9140/sqx_fast/'
  const baseUrl = import.meta.env.VITE_API_BASE_URL || 'https://sqkyadmin.xianmxkj.com/sqx_fast/'
  return baseUrl.endsWith('/') ? baseUrl : `${baseUrl}/`
}

export function getCaptchaUrl(uuid) {
  return `${getApiBaseUrl()}captcha.jpg?uuid=${uuid}`
}

export function isAuth(key) {
  const permissions = JSON.parse(window.sessionStorage.getItem('permissions') || '[]')
  if (permissions.indexOf(key) !== -1) return true
  // 兼容旧菜单权限标识
  const legacyMap = {
    'sys:config:list': 'allocationList:list',
    'sys:config:update': 'allocationList:update',
    'sys:config:save': 'allocationList:update',
    'sys:config:delete': 'allocationList:update',
    'sys:user:list': 'sys:user:list',
  }
  const legacy = legacyMap[key]
  return legacy ? permissions.indexOf(legacy) !== -1 : false
}

export function setPermissions(permissions = []) {
  window.sessionStorage.setItem('permissions', JSON.stringify(permissions))
}

export function clearPermissions() {
  window.sessionStorage.removeItem('permissions')
}

export function clearAuthCache() {
  window.sessionStorage.removeItem('admin-auth')
  clearPermissions()
}

const routePathMap = {
  home: '/dashboard',
  dashboard: '/dashboard',
  user: '/system/admins',
  role: '/system/roles',
  menu: '/system/menus',
  dict: '/system/dicts',
  log: '/system/logs',
  permission: '/system/permissions',
  perms: '/system/permissions',
  'sys/user': '/system/admins',
  'sys/role': '/system/roles',
  'sys/menu': '/system/menus',
  'sys/dict': '/system/dicts',
  'sys/config': '/system/configs',
  'sys/log': '/system/logs',
  userList: '/users',
  bannerList: '/operations/banners',
  message: '/operations/messages',
  messageList: '/operations/messages',
  userWallet: '/business/wallets',
  walletTransaction: '/business/wallet-transactions',
  vipPlan: '/member-mgmt/vip-plans',
  vipRights: '/member-mgmt/vip-rights',
  referralCommission: '/member-mgmt/referral-commissions',
  withdrawRecord: '/member-mgmt/withdraw-records',
  /** 框架菜单「财务中心」：本项目用作用户提现审核 */
  financeList: '/member-mgmt/withdraw-records',
  /** 框架菜单「订单中心」：商品订单 + 食堂订单 */
  orderCenter: '/order-mgmt',
  orderList: '/order-mgmt/orders',
  mallOrder: '/order-mgmt/orders',
  canteenOrder: '/order-mgmt/canteen-orders',
  pointsOrder: '/order-mgmt/points-orders',
  pointsExchange: '/order-mgmt/points-orders',
  withdrawalAccount: '/business/withdrawal-accounts',
  smsTemplate: '/business/sms-templates',
  allocationList: '/system/configs',
  common: '/system/configs',
  agreementConfig: '/system/configs',
  communityBuilding: '/community-mgmt/communities',
  communityList: '/community-mgmt/communities',
  communityCommunities: '/community-mgmt/communities',
  'sys/agreement': '/system/configs',
  'sys/community': '/community-mgmt/communities',
  operationsBanners: '/operations/banners',
  operationsQuickEntry: '/operations/quick-entry',
  operationsHomeRecommend: '/operations/home-recommend',
  operationsSearchHot: '/operations/search-hot',
  operationsMessages: '/operations/messages',
  operationsActivities: '/operations/activities',
  communityNeighborAudit: '/community-mgmt/neighbor-audit',
  communityNeighborChats: '/community-mgmt/neighbor-chats',
  communityRepairOrders: '/community-mgmt/repair-orders',
  communityVolunteer: '/community-mgmt/volunteer-activities',
  communityJobPostings: '/community-mgmt/job-postings',
  communityBizDicts: '/community-mgmt/biz-dicts',
  contentNewsCategories: '/content/news-categories',
  contentNewsArticles: '/content/news-articles',
  contentHelpCategories: '/content/help-categories',
  contentHelpArticles: '/content/help-articles',
  mallProducts: '/mall-mgmt/products',
  'mall/products': '/mall-mgmt/products',
  productList: '/mall-mgmt/products',
  mallPointsProducts: '/mall-mgmt/points-products',
  mallPointsLogs: '/mall-mgmt/points-logs',
  memberPointsProducts: '/mall-mgmt/points-products',
  serviceCanteenMenu: '/service-mgmt/canteen-menu',
  serviceCanteenDaily: '/service-mgmt/canteen-daily',
  serviceItems: '/service-mgmt/service-items',
  serviceBookings: '/service-mgmt/service-bookings',
  healthProfiles: '/health-mgmt/profiles',
  healthDoctors: '/health-mgmt/doctors',
  'health/doctors': '/health-mgmt/doctors',
  healthDoctorLeaves: '/health-mgmt/doctor-leaves',
  'health/doctor-leaves': '/health-mgmt/doctor-leaves',
  consultationRecords: '/health-mgmt/consultation-records',
  'health/consultation-records': '/health-mgmt/consultation-records',
  'health/records': '/health-mgmt/consultation-records',
}

export function mapMenuUrlToPath(url) {
  const key = String(url || '').trim()
  return routePathMap[key] || ''
}

export function buildMissingPagePath(menuUrl = '', title = '') {
  const query = new URLSearchParams({
    menuUrl,
    title,
  })
  return `/404?${query.toString()}`
}

function isGarbledMenuName(name = '') {
  const text = String(name).trim()
  return !text || /^[?？]+$/.test(text)
}

/** 框架遗留 / 已合并入口：不进侧边栏 */
function isUnusedLegacyMenu(item = {}) {
  const title = String(item.title || '').trim()
  const path = String(item.path || '').trim()
  return (
    title === '充值管理' ||
    title === '安全中心' ||
    title === '协议版本' ||
    title === '社区楼栋' ||
    title === '升级配置' ||
    title === '会员管理' ||
    title === '上门服务项目' ||
    title === '服务预约' ||
    title === '家属绑定' ||
    title === '设备型号' ||
    title === '设备绑定' ||
    title === 'IoT 配置' ||
    title === 'AI 参数' ||
    path === '/member-mgmt' ||
    path === '/service-mgmt/service-items' ||
    path === '/service-mgmt/service-bookings' ||
    path === '/health-mgmt/relatives' ||
    path === '/health-mgmt/device-models' ||
    path === '/health-mgmt/device-bindings' ||
    path === '/health-mgmt/iot-config' ||
    path === '/health-mgmt/ai-config' ||
    path === '/system/agreement-config' ||
    path === '/system/community-building' ||
    path === '/system/app-upgrade'
  )
}

const ORDER_CENTER_CHILDREN = [
  { title: '商品订单', path: '/order-mgmt/orders' },
  { title: '食堂订单', path: '/order-mgmt/canteen-orders' },
  { title: '积分订单', path: '/order-mgmt/points-orders' },
]

export function normalizeMenuTree(menuList = []) {
  return menuList
    .map((item) => {
      const rawTitle = String(item.name || '').trim()
      const urlKey = String(item.url || '').trim()
      const children = normalizeMenuTree(item.list || [])

      // 框架「订单中心」展开为可操作的商品 / 食堂 / 积分订单
      if (urlKey === 'orderCenter' || (rawTitle === '订单中心' && (!children.length || item.type === 1))) {
        return {
          id: item.menuId,
          title: '订单中心',
          icon: item.icon,
          type: 0,
          perms: item.perms || '',
          path: '/order-mgmt',
          children: ORDER_CENTER_CHILDREN.map((child, idx) => ({
            id: `${item.menuId || 'order'}-${idx}`,
            title: child.title,
            icon: '',
            type: 1,
            perms: '',
            path: child.path,
            children: [],
          })),
        }
      }

      const path =
        item.type === 1 ? mapMenuUrlToPath(item.url) || buildMissingPagePath(item.url, item.name) : ''
      // 框架「财务中心」在本项目即用户提现审核
      const title =
        urlKey === 'financeList' || (rawTitle === '财务中心' && path === '/member-mgmt/withdraw-records')
          ? '用户提现'
          : rawTitle
      return {
        id: item.menuId,
        title,
        icon: item.icon,
        type: item.type,
        perms: item.perms || '',
        path,
        children,
      }
    })
    .filter((item) => item.type !== 2 && !isGarbledMenuName(item.title) && !isUnusedLegacyMenu(item))
    .filter((item) => item.path !== '/operations/home-recommend')
    .filter((item) => item.path !== '/service-mgmt/service-items' && item.path !== '/service-mgmt/service-bookings')
    .map((item) => ({
      ...item,
      children: (item.children || []).filter(
        (child) =>
          child.path !== '/operations/home-recommend' &&
          child.path !== '/service-mgmt/service-items' &&
          child.path !== '/service-mgmt/service-bookings',
      ),
    }))
}

/** 侧边栏图标：按 path / 标题区分，避免大量复用 Files */
const MENU_ICON_BY_PATH = {
  '/dashboard': 'DataBoard',
  '/users': 'User',
  '/operations': 'Promotion',
  '/operations/banners': 'Picture',
  '/operations/quick-entry': 'Grid',
  '/operations/home-recommend': 'Present',
  '/operations/search-hot': 'Search',
  '/operations/messages': 'Bell',
  '/operations/activities': 'Flag',
  '/community-mgmt': 'OfficeBuilding',
  '/community-mgmt/communities': 'House',
  '/community-mgmt/neighbor-audit': 'Stamp',
  '/community-mgmt/neighbor-chats': 'ChatDotRound',
  '/community-mgmt/repair-orders': 'Tools',
  '/community-mgmt/volunteer-activities': 'Present',
  '/community-mgmt/job-postings': 'Briefcase',
  '/community-mgmt/biz-dicts': 'Collection',
  '/mall-mgmt': 'ShoppingCart',
  '/mall-mgmt/products': 'Goods',
  '/mall-mgmt/points-products': 'Coin',
  '/mall-mgmt/points-logs': 'List',
  '/order-mgmt': 'List',
  '/order-mgmt/orders': 'ShoppingBag',
  '/order-mgmt/canteen-orders': 'Dish',
  '/order-mgmt/points-orders': 'Coin',
  '/order-mgmt/aftersale': 'RefreshLeft',
  '/member-mgmt': 'Medal',
  '/member-mgmt/vip-plans': 'Medal',
  '/member-mgmt/vip-rights': 'Present',
  '/member-mgmt/member-levels': 'Medal',
  '/member-mgmt/groupbuy': 'ShoppingBag',
  '/member-mgmt/referral-commissions': 'Coin',
  '/member-mgmt/user-commission': 'Wallet',
  '/member-mgmt/distribution-rules': 'Collection',
  '/member-mgmt/withdraw-records': 'CreditCard',
  '/content': 'Reading',
  '/content/news-categories': 'Collection',
  '/content/news-articles': 'Document',
  '/content/help-categories': 'QuestionFilled',
  '/content/help-articles': 'Notebook',
  '/business': 'Wallet',
  '/business/wallets': 'Wallet',
  '/business/wallet-transactions': 'CreditCard',
  '/business/withdrawal-accounts': 'CreditCard',
  '/business/sms-templates': 'Message',
  '/health-mgmt': 'FirstAidKit',
  '/health-mgmt/profiles': 'Document',
  '/health-mgmt/relatives': 'User',
  '/health-mgmt/data': 'Monitor',
  '/health-mgmt/alert-rules': 'Warning',
  '/health-mgmt/alert-events': 'Bell',
  '/health-mgmt/device-models': 'Monitor',
  '/health-mgmt/device-bindings': 'Monitor',
  '/health-mgmt/iot-config': 'Setting',
  '/health-mgmt/symptom-tags': 'CollectionTag',
  '/health-mgmt/drugs': 'FirstAidKit',
  '/health-mgmt/consultation-records': 'ChatLineRound',
  '/health-mgmt/doctors': 'Avatar',
  '/health-mgmt/doctor-leaves': 'Clock',
  '/health-mgmt/doctor-schedules': 'Calendar',
  '/health-mgmt/ai-config': 'Setting',
  '/service-mgmt': 'Service',
  '/service-mgmt/canteen-menu': 'Dish',
  '/service-mgmt/canteen-daily': 'Calendar',
  '/service-mgmt/canteen-orders': 'Dish',
  '/service-mgmt/service-items': 'Service',
  '/service-mgmt/service-bookings': 'Calendar',
  '/system': 'Setting',
  '/system/admins': 'User',
  '/system/roles': 'Stamp',
  '/system/menus': 'Grid',
  '/system/permissions': 'Stamp',
  '/system/dicts': 'Collection',
  '/system/configs': 'Setting',
  '/system/logs': 'Document',
}

const MENU_ICON_BY_TITLE = {
  数据统计: 'DataBoard',
  数据中心: 'DataBoard',
  用户管理: 'User',
  用户中心: 'User',
  运营管理: 'Promotion',
  社区管理: 'OfficeBuilding',
  商城管理: 'ShoppingCart',
  订单中心: 'List',
  会员管理: 'Medal',
  内容管理: 'Reading',
  业务管理: 'Wallet',
  钱包财务: 'Wallet',
  财务中心: 'Wallet',
  健康管理: 'FirstAidKit',
  服务管理: 'Service',
  系统管理: 'Setting',
}

function resolveMenuIcon(item = {}, fallback = '') {
  const path = String(item.path || '').trim()
  if (path && MENU_ICON_BY_PATH[path]) return MENU_ICON_BY_PATH[path]
  const title = String(item.title || '').trim()
  if (title && MENU_ICON_BY_TITLE[title]) return MENU_ICON_BY_TITLE[title]
  return item.icon || fallback
}

/** 统一纠正侧边栏图标（含缓存菜单 / 服务端下发的 Files 占位） */
export function applyMenuIcons(menuList = []) {
  return menuList.map((item) => ({
    ...item,
    icon: resolveMenuIcon(item, item.icon || 'Setting'),
    children: (item.children || []).map((child) => ({
      ...child,
      icon: resolveMenuIcon(child, child.icon || ''),
    })),
  }))
}

/** 二开扩展菜单：服务端 nav 未下发时合并到侧边栏 */
const extensionMenuGroups = [
  {
    path: '/mall-mgmt',
    title: '商城管理',
    icon: 'ShoppingCart',
    children: [
      { path: '/mall-mgmt/products', title: '商品管理', icon: 'Goods' },
      { path: '/mall-mgmt/points-products', title: '积分商品', icon: 'Coin' },
      { path: '/mall-mgmt/points-logs', title: '积分明细', icon: 'List' },
    ],
  },
  {
    path: '/order-mgmt',
    title: '订单中心',
    icon: 'List',
    children: [
      { path: '/order-mgmt/orders', title: '商品订单', icon: 'ShoppingBag' },
      { path: '/order-mgmt/canteen-orders', title: '食堂订单', icon: 'Dish' },
      { path: '/order-mgmt/points-orders', title: '积分订单', icon: 'Coin' },
      { path: '/order-mgmt/aftersale', title: '售后审核', icon: 'RefreshLeft' },
    ],
  },
  {
    path: '/service-mgmt',
    title: '服务管理',
    icon: 'Service',
    children: [
      { path: '/service-mgmt/canteen-menu', title: '食堂菜品库', icon: 'Dish' },
      { path: '/service-mgmt/canteen-daily', title: '每日排菜', icon: 'Calendar' },
    ],
  },
  {
    path: '/operations',
    title: '运营管理',
    icon: 'Promotion',
    children: [
      { path: '/operations/banners', title: '轮播图管理', icon: 'Picture' },
      { path: '/operations/quick-entry', title: '金刚区入口', icon: 'Grid' },
      { path: '/operations/search-hot', title: '热搜词配置', icon: 'Search' },
      { path: '/operations/messages', title: '消息管理', icon: 'Bell' },
      { path: '/operations/activities', title: '社区活动', icon: 'Flag' },
    ],
  },
  {
    path: '/community-mgmt',
    title: '社区管理',
    icon: 'OfficeBuilding',
    children: [
      { path: '/community-mgmt/communities', title: '社区', icon: 'House' },
      { path: '/community-mgmt/neighbor-audit', title: '邻里审核', icon: 'Stamp' },
      { path: '/community-mgmt/neighbor-chats', title: '邻里互助聊天', icon: 'ChatDotRound' },
      { path: '/community-mgmt/repair-orders', title: '报修工单', icon: 'Tools' },
      { path: '/community-mgmt/volunteer-activities', title: '志愿活动', icon: 'Present' },
      { path: '/community-mgmt/job-postings', title: '岗位管理', icon: 'Briefcase' },
      { path: '/community-mgmt/biz-dicts', title: '业务字典', icon: 'Collection' },
    ],
  },
  {
    path: '/content',
    title: '内容管理',
    icon: 'Reading',
    children: [
      { path: '/content/news-categories', title: '资讯分类', icon: 'Collection' },
      { path: '/content/news-articles', title: '资讯与公告', icon: 'Document' },
      { path: '/content/help-categories', title: '帮助分类', icon: 'QuestionFilled' },
      { path: '/content/help-articles', title: '帮助文章', icon: 'Notebook' },
    ],
  },
  {
    path: '/health-mgmt',
    title: '健康管理',
    icon: 'FirstAidKit',
    children: [
      { path: '/health-mgmt/profiles', title: '健康档案', icon: 'Document' },
      { path: '/health-mgmt/data', title: '健康数据', icon: 'Monitor' },
      { path: '/health-mgmt/alert-rules', title: '预警规则', icon: 'Warning' },
      { path: '/health-mgmt/alert-events', title: '预警记录', icon: 'Bell' },
      { path: '/health-mgmt/symptom-tags', title: '症状库', icon: 'CollectionTag' },
      { path: '/health-mgmt/drugs', title: '药品库', icon: 'FirstAidKit' },
      { path: '/health-mgmt/consultation-records', title: '问诊记录', icon: 'ChatLineRound' },
      { path: '/health-mgmt/doctors', title: '医生档案', icon: 'Avatar' },
      { path: '/health-mgmt/doctor-leaves', title: '医生休息/停诊', icon: 'Clock' },
      { path: '/health-mgmt/doctor-schedules', title: '医生排班', icon: 'Calendar' },
    ],
  },
]

const extensionMenuItems = []

function findMenuGroupParent(merged, group) {
  return (
    merged.find((item) => item.path === group.path) ||
    merged.find((item) => String(item.title || '').trim() === group.title) ||
    null
  )
}

function ensureMenuGroup(merged, group) {
  if (group.children.every((child) => menuHasPath(merged, child.path))) {
    return findMenuGroupParent(merged, group)
  }
  let parent = findMenuGroupParent(merged, group)
  if (!parent) {
    parent = {
      id: `ext-group-${group.path}`,
      title: group.title,
      icon: group.icon,
      type: 0,
      perms: '',
      path: group.path,
      children: [],
    }
    merged.unshift(parent)
  } else if (!parent.path) {
    // 框架目录菜单 path 常为空，补齐便于路由高亮与去重
    parent.path = group.path
  }
  if (!parent.children) parent.children = []
  group.children.forEach((child) => {
    if (menuHasPath(merged, child.path)) return
    parent.children.push({
      id: `ext-${child.path}`,
      title: child.title,
      icon: child.icon || group.icon,
      type: 1,
      perms: '',
      path: child.path,
      children: [],
    })
  })
  return parent
}

function menuHasPath(items, targetPath) {
  return items.some((item) => {
    if (item.path === targetPath) return true
    return menuHasPath(item.children || [], targetPath)
  })
}

function isDataCenterMenu(item = {}) {
  const title = String(item.title || '').trim()
  if (title === '数据中心' || title === '数据统计') return true
  if (item.path === '/dashboard') return true
  return (item.children || []).some(
    (child) => child.path === '/dashboard' || String(child.title || '').trim() === '数据统计',
  )
}

function isUserCenterMenu(item = {}) {
  const title = String(item.title || '').trim()
  return title === '用户中心' || title === '用户' || item.path === '/user' || item.path === '/user-mgmt'
}

function isFinanceCenterMenu(item = {}) {
  const title = String(item.title || '').trim()
  return (
    title === '财务中心' ||
    title === '财务' ||
    title === '用户提现' ||
    item.path === '/finance' ||
    item.path === '/finance-mgmt' ||
    item.path === '/member-mgmt/withdraw-records'
  )
}

const WALLET_FINANCE_CHILD_PATHS = new Set([
  '/business/wallets',
  '/business/wallet-transactions',
  '/business/withdrawal-accounts',
  '/business/sms-templates',
])

/** 侧边栏下线「钱包财务」及其子入口（含缓存残留） */
function stripWalletFinanceMenus(menuList = []) {
  return menuList
    .filter((item) => {
      const title = String(item.title || '').trim()
      if (title === '钱包财务') return false
      if (item.path === '/business') return false
      return true
    })
    .map((item) => ({
      ...item,
      children: (item.children || []).filter((child) => !WALLET_FINANCE_CHILD_PATHS.has(child.path)),
    }))
}

/** 将指定菜单置顶（保持相对顺序） */
export function pinMenusFirst(menuList = [], predicate) {
  const pinned = []
  const rest = []
  menuList.forEach((item) => {
    if (predicate(item)) pinned.push(item)
    else rest.push(item)
  })
  return [...pinned, ...rest]
}

/** 按给定匹配器顺序置顶多组菜单（每组取第一个匹配项） */
export function pinMenusInOrder(menuList = [], predicates = []) {
  const remaining = [...menuList]
  const ordered = []
  predicates.forEach((predicate) => {
    const idx = remaining.findIndex((item) => predicate(item))
    if (idx >= 0) {
      ordered.push(remaining.splice(idx, 1)[0])
    }
  })
  return [...ordered, ...remaining]
}

/** 侧边栏：数据中心 → 用户中心 → 财务中心 置顶，并统一纠正图标 */
export function pinDataCenterFirst(menuList = []) {
  return applyMenuIcons(
    pinMenusInOrder(stripWalletFinanceMenus(menuList), [
      isDataCenterMenu,
      isUserCenterMenu,
      isFinanceCenterMenu,
    ]),
  )
}

export function mergeExtensionMenus(menuList = []) {
  const merged = menuList.map((item) => ({
    ...item,
    children: [...(item.children || [])],
  }))

  extensionMenuGroups.forEach((group) => ensureMenuGroup(merged, group))

  extensionMenuItems.forEach((ext) => {
    if (menuHasPath(merged, ext.path)) return
    let parent = merged.find((item) => item.path === ext.parentPath)
    if (!parent && ext.parentPath === '/system') {
      parent = merged.find((item) => item.title === '系统管理' || item.path === '/system')
    }
    if (!parent && ext.parentPath === '/community-mgmt') {
      parent = merged.find((item) => item.title === '社区管理' || item.path === '/community-mgmt')
    }
    if (!parent) {
      parent = {
        id: `ext-group-${ext.parentPath}`,
        title: ext.parentPath === '/health-mgmt' ? '健康管理' : '扩展菜单',
        icon: ext.icon || 'Setting',
        type: 0,
        perms: '',
        path: ext.parentPath,
        children: [],
      }
      merged.push(parent)
    }
    if (!parent.children) parent.children = []
    parent.children.push({
      id: `ext-${ext.path}`,
      title: ext.title,
      icon: ext.icon,
      type: 1,
      perms: '',
      path: ext.path,
      children: [],
    })
  })

  // 扩展合并后再次剔除已下线入口（避免历史会话残留）
  const pruned = merged
    .map((item) => ({
      ...item,
      children: (item.children || []).filter(
        (child) =>
          child.path !== '/service-mgmt/service-items' &&
          child.path !== '/service-mgmt/service-bookings',
      ),
    }))
    .filter(
      (item) =>
        item.path !== '/service-mgmt/service-items' &&
        item.path !== '/service-mgmt/service-bookings',
    )

  return pinDataCenterFirst(pruned)
}

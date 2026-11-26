/**
 * 社区 Tab 聚合数据（优先 /app/community/overview，无则多接口拼装）
 */
import { get, postJson } from '@/common/httpRequest.js'
import {
  apiHotActivities,
  apiHomeConfig,
  apiNeighborList,
  apiNewsList,
  apiCommunityList,
} from '@/api/index.js'
import { normalizeNeighborPosts } from '@/utils/communityLife.js'

/** 管理端 jump_type → uniapp jumpType */
function mapBannerJumpType(jumpType) {
  const map = { 2: 'activity', 3: 'product', 4: 'page', 5: 'news' }
  return map[jumpType] || 'url'
}

export function normalizeOverviewBanner(raw = {}) {
  const jumpType = raw.jumpType || mapBannerJumpType(raw.jump_type ?? raw.jumpTypeNum)
  return {
    id: raw.id,
    name: raw.name || '',
    imageUrl: raw.imageUrl || raw.image || '',
    jumpType,
    jumpId: raw.jumpId,
    jumpUrl: raw.jumpUrl || raw.url || '',
  }
}

export function normalizeOverviewNotice(raw = {}) {
  return {
    id: raw.id,
    title: raw.title || '',
    publishTime: raw.publishTime || raw.publishDate || raw.createTime || '',
  }
}

export function normalizeOverviewNews(raw = {}) {
  return {
    id: raw.id,
    title: raw.title || '',
    cover: raw.cover || '',
    summary: raw.summary || '',
    publishDate: raw.publishDate || raw.publishTime || raw.createTime || '',
  }
}

/** 归一化 overview 接口整包响应 */
export function normalizeOverviewPayload(data = {}) {
    return {
    banners: (data.banners || []).map(normalizeOverviewBanner),
    notices: (data.notices || data.announcements || []).map(normalizeOverviewNotice),
    hotActivities: data.hotActivities || data.activities || [],
    neighborHighlights: normalizeNeighborPosts(data.neighborHighlights || data.neighbors || []).slice(0, 4),
    newsEntries: (data.newsEntries || data.news || []).map(normalizeOverviewNews).slice(0, 3),
    registeringActivityCount: Number(data.registeringActivityCount ?? 0),
    newsCount: Number(data.newsCount ?? 0),
    noticeCount: Number(data.noticeCount ?? 0),
    communityLogo: data.communityLogo || '',
    communityName: data.communityName || '',
    unreadCount: data.unreadCount,
    funcMenus: data.funcMenus || [],
  }
}

async function fetchCommunityBanners() {
  try {
    const res = await postJson('/app/base/banner/page', {
      classify: 3,
      page: 1,
      limit: 10,
      state: 1,
    })
    const records = res?.data?.records || res?.data?.list || []
    if (res?.code === 0 && records.length) {
      return records.map((b) =>
        normalizeOverviewBanner({
          id: b.id,
          name: b.name,
          imageUrl: b.imageUrl,
          jumpTypeNum: b.jumpType,
          jumpId: b.jumpId,
          url: b.url,
        })
      )
    }
  } catch (e) {
    /* 社区 Banner classify=3 未配置时忽略 */
  }
  try {
    const homeRes = await apiHomeConfig()
    if (homeRes?.code === 0) {
      return (homeRes.data?.banners || []).map(normalizeOverviewBanner)
    }
  } catch (e) {
    /* ignore */
  }
  return []
}

/** 多接口拼装社区 Tab 数据（overview 未上线时的兼容方案） */
export async function fetchCommunityOverviewAgg(options = {}) {
  const communityId = options.communityId

  // 未绑定：本地内容空，仅保留 Banner / 资讯等平台壳
  if (communityId == null || communityId === '') {
    const [bannerList, newsRes, homeRes] = await Promise.all([
      fetchCommunityBanners(),
      apiNewsList('recommend', 1).catch(() => null),
      apiHomeConfig().catch(() => null),
    ])
    let newsEntries = []
    let newsCount = 0
    if (newsRes?.code === 0) {
      newsEntries = (newsRes.data?.list || []).slice(0, 3).map(normalizeOverviewNews)
      newsCount = Number(newsRes.data?.total ?? newsEntries.length)
    }
    const unreadCount =
      homeRes?.code === 0 && homeRes.data?.unreadCount != null ? homeRes.data.unreadCount : undefined
    return {
      banners: bannerList,
      notices: [],
      hotActivities: [],
      neighborHighlights: [],
      newsEntries,
      registeringActivityCount: 0,
      newsCount,
      noticeCount: 0,
      communityLogo: '',
      communityName: '',
      unreadCount,
      funcMenus: [],
    }
  }

  const [bannerList, actRes, neighborRes, newsRes, newsAllRes, noticeRes, homeRes, communityRes] = await Promise.all([
    fetchCommunityBanners(),
    apiHotActivities(communityId).catch(() => null),
    apiNeighborList('', 1, communityId).catch(() => null),
    apiNewsList('recommend', 1, communityId).catch(() => null),
    apiNewsList('', 1, communityId).catch(() => null),
    apiNewsList('notice', 1, communityId, 5).catch(() => null),
    apiHomeConfig().catch(() => null),
    apiCommunityList().catch(() => null),
  ])

  let hotActivities = []
  if (actRes?.code === 0) {
    hotActivities = actRes.data || []
  }

  let neighborHighlights = []
  if (neighborRes?.code === 0) {
    const list = neighborRes.data?.list || neighborRes.data || []
    neighborHighlights = normalizeNeighborPosts(list).slice(0, 4)
  }

  let newsEntries = []
  if (newsRes?.code === 0) {
    newsEntries = (newsRes.data?.list || []).slice(0, 3).map(normalizeOverviewNews)
  }
  const newsCount = newsAllRes?.code === 0
    ? Number(newsAllRes.data?.total ?? 0)
    : (newsRes?.code === 0 ? Number(newsRes.data?.total ?? newsEntries.length) : 0)

  let notices = []
  let noticeCount = 0
  if (noticeRes?.code === 0) {
    notices = (noticeRes.data?.list || []).slice(0, 5).map(normalizeOverviewNotice)
    noticeCount = Number(noticeRes.data?.total ?? notices.length)
  }

  let communityLogo = ''
  let communityName = ''
  if (communityRes?.code === 0) {
    const matched = (communityRes.data || []).find((item) => String(item.id) === String(communityId))
    if (matched) {
      communityLogo = matched.logo || ''
      communityName = matched.communityName || ''
    }
  }

  const unreadCount =
    homeRes?.code === 0 && homeRes.data?.unreadCount != null ? homeRes.data.unreadCount : undefined

  return {
    banners: bannerList,
    notices,
    hotActivities,
    neighborHighlights,
    newsEntries,
    registeringActivityCount: hotActivities.filter((item) => item.status === 'registering').length,
    newsCount,
    noticeCount,
    communityLogo,
    communityName,
    unreadCount,
    funcMenus: [],
  }
}

/**
 * 加载社区 Tab 聚合数据
 * funcMenus 仅来自 GET /app/community/overview 成功响应，失败时不注入静态菜单
 * @param {{ communityId?: number|string }} options 绑定社区 ID（多社区切换时传入）
 * @returns {Promise<ReturnType<typeof normalizeOverviewPayload> & { overviewOk: boolean }>}
 */
export async function loadCommunityOverview(options = {}) {
  const params = {}
  if (options.communityId != null && options.communityId !== '') {
    params.communityId = options.communityId
  }

  try {
    const res = await get('/app/community/overview', params)
    if (res?.code === 0 && res.data) {
      return {
        ...normalizeOverviewPayload(res.data),
        overviewOk: true,
      }
    }
  } catch (e) {
    /* overview 不可用，走拼装（功能菜单不兜底） */
  }

  const agg = await fetchCommunityOverviewAgg(options)
  return {
    ...agg,
    funcMenus: [],
    overviewOk: false,
  }
}

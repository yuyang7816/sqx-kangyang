import { post, resolveBusinessResponse } from '@/api/http'

const silent = { silentError: true }

function emptyModule(module, moduleName) {
  return {
    module,
    moduleName,
    rangeType: 'last7days',
    startTime: '',
    endTime: '',
    kpis: [],
    lineChart: { categories: [], series: [] },
    pieChart: { title: '', items: [] },
    barChart: { categories: [], series: [] },
    list: [],
  }
}

async function fetchModule(path, range, fallbackModule, fallbackName) {
  try {
    return await post(`admin/base/dashboard/stats/${path}`, range || {}, silent).then(resolveBusinessResponse)
  } catch {
    return emptyModule(fallbackModule, fallbackName)
  }
}

/** 统一时间筛选：today / yesterday / last7days / month / year / custom */
export function buildRangePayload(rangeType, customRange) {
  const payload = { rangeType: rangeType || 'last7days' }
  if (payload.rangeType === 'custom' && Array.isArray(customRange) && customRange.length === 2) {
    payload.startTime = `${customRange[0]} 00:00:00`
    payload.endTime = `${customRange[1]} 23:59:59`
  }
  return payload
}

export async function getUserStats(range) {
  return fetchModule('user', range, 'user', '用户增长')
}

export async function getMallStats(range) {
  return fetchModule('mall', range, 'mall', '商城经营')
}

export async function getCanteenStats(range) {
  return fetchModule('canteen', range, 'canteen', '食堂订餐')
}

export async function getActivityStats(range) {
  return fetchModule('activity', range, 'activity', '社区活动')
}

export async function getCommunityStats(range) {
  return fetchModule('community', range, 'community', '社区治理')
}

export async function getHealthStats(range) {
  return fetchModule('health', range, 'health', '健康预警')
}

export async function getConsultationStats(range) {
  return fetchModule('consultation', range, 'consultation', '问诊服务')
}

export async function getServiceStats(range) {
  return fetchModule('service', range, 'service', '上门服务')
}

export async function getMarketingStats(range) {
  return fetchModule('marketing', range, 'marketing', '营销分销')
}

/** @deprecated 旧全量汇总，工作台已改为分模块 */
export async function getBusinessMetrics() {
  try {
    return await post('admin/base/dashboard/metrics', {}, silent).then(resolveBusinessResponse)
  } catch {
    return {
      registeredUserCount: 0,
      orderGmv: 0,
      activityRegistrationCount: 0,
      healthAlertCount: 0,
    }
  }
}

export async function getDashboardStats() {
  const biz = await getBusinessMetrics()
  return {
    adminTotal: 0,
    roleTotal: 0,
    menuTotal: 0,
    dictTotal: 0,
    logTotal: 0,
    registeredUserCount: Number(biz.registeredUserCount ?? 0),
    orderGmv: biz.orderGmv ?? 0,
    activityRegistrationCount: Number(biz.activityRegistrationCount ?? 0),
    healthAlertCount: Number(biz.healthAlertCount ?? 0),
  }
}

import { get, resolveBusinessResponse } from '@/api/http'

/** 管理端地图：地点搜索 / 附近 / 逆地理 */
export const mapApi = {
  placeSuggest(keyword, region) {
    return get('admin/base/map/placeSuggest', {
      keyword,
      region: region || undefined,
    }, { silentError: true }).then(resolveBusinessResponse)
  },
  placeNearby(lat, lng, keyword, radius = 1000) {
    return get('admin/base/map/placeNearby', {
      lat: String(lat),
      lng: String(lng),
      keyword: keyword || undefined,
      radius,
    }, { silentError: true }).then(resolveBusinessResponse)
  },
  reverseGeocode(lat, lng) {
    return get('admin/base/map/reverseGeocode', {
      lat: String(lat),
      lng: String(lng),
    }, { silentError: true }).then(resolveBusinessResponse)
  },
}

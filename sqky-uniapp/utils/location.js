/**
 * 定位 / 地图选点（GCJ-02，与腾讯/高德一致）
 */

/**
 * @returns {Promise<{ latitude: number, longitude: number } | null>}
 */
export function getCurrentLocation() {
  return new Promise((resolve) => {
    uni.getLocation({
      type: 'gcj02',
      isHighAccuracy: true,
      highAccuracyExpireTime: 5000,
      success: (res) => {
        if (res?.latitude == null || res?.longitude == null) {
          resolve(null)
          return
        }
        resolve({ latitude: Number(res.latitude), longitude: Number(res.longitude) })
      },
      fail: (err) => {
        console.warn('[location] getLocation fail', err)
        resolve(null)
      },
    })
  })
}

/**
 * 打开地图选点（可拖动/搜索调整）
 * @param {{ latitude?: number, longitude?: number }=} opts
 * @returns {Promise<{ name: string, address: string, latitude: number, longitude: number } | null>}
 */
export function chooseMapLocation(opts = {}) {
  return new Promise((resolve) => {
    const params = {}
    if (opts.latitude != null && opts.longitude != null) {
      params.latitude = Number(opts.latitude)
      params.longitude = Number(opts.longitude)
    }
    uni.chooseLocation({
      ...params,
      success: (res) => {
        resolve({
          name: res.name || '',
          address: res.address || '',
          latitude: res.latitude,
          longitude: res.longitude,
        })
      },
      fail: (err) => {
        const msg = String(err?.errMsg || '')
        if (/cancel|取消/i.test(msg)) {
          resolve(null)
          return
        }
        console.warn('[location] chooseLocation fail', err)
        resolve(null)
      },
    })
  })
}

/**
 * 先定位再打开地图选点。
 * @returns {Promise<{ point: object | null, located: boolean }>}
 */
export async function chooseMapLocationNearMe() {
  uni.showLoading({ title: '定位中...', mask: true })
  let cur = null
  try {
    cur = await getCurrentLocation()
  } finally {
    uni.hideLoading()
  }

  if (cur) {
    return { point: await chooseMapLocation(cur), located: true }
  }

  // 未拿到 GPS：仍打开选点，但中心点可能不是当前位置（H5 常见于非 HTTPS / 拒权）
  return { point: await chooseMapLocation(), located: false }
}

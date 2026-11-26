/** 按需加载 Leaflet（CDN），避免额外 npm 依赖 */

const LEAFLET_CSS = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'
const LEAFLET_JS = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'
const LEAFLET_IMG = 'https://unpkg.com/leaflet@1.9.4/dist/images'

let loadingPromise = null

function ensureCss() {
  if (document.querySelector(`link[href="${LEAFLET_CSS}"]`)) return
  const link = document.createElement('link')
  link.rel = 'stylesheet'
  link.href = LEAFLET_CSS
  document.head.appendChild(link)
}

function fixDefaultIcons(L) {
  // CDN 加载时默认图标路径常失效，改为绝对地址
  if (!L?.Icon?.Default) return
  delete L.Icon.Default.prototype._getIconUrl
  L.Icon.Default.mergeOptions({
    iconRetinaUrl: `${LEAFLET_IMG}/marker-icon-2x.png`,
    iconUrl: `${LEAFLET_IMG}/marker-icon.png`,
    shadowUrl: `${LEAFLET_IMG}/marker-shadow.png`,
  })
}

export function loadLeaflet() {
  if (window.L) {
    fixDefaultIcons(window.L)
    return Promise.resolve(window.L)
  }
  if (loadingPromise) return loadingPromise
  ensureCss()
  loadingPromise = new Promise((resolve, reject) => {
    const script = document.createElement('script')
    script.src = LEAFLET_JS
    script.async = true
    script.onload = () => {
      if (window.L) {
        fixDefaultIcons(window.L)
        resolve(window.L)
      } else {
        reject(new Error('Leaflet 加载失败'))
      }
    }
    script.onerror = () => {
      loadingPromise = null
      reject(new Error('Leaflet 脚本加载失败'))
    }
    document.head.appendChild(script)
  })
  return loadingPromise
}

/**
 * 国内可访问的瓦片（高德公开栅格）；失败时可再换备用源。
 * OSM 在国内常无法加载，会导致地图整片灰色。
 */
export function createChinaTileLayer(L) {
  return L.tileLayer(
    'https://webrd0{s}.is.autonavi.com/appmaptile?lang=zh_cn&size=1&style=8&x={x}&y={y}&z={z}',
    {
      subdomains: '1234',
      maxZoom: 18,
      attribution: 'Map',
    },
  )
}

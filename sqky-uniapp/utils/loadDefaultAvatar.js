import { apiGetSysConfig } from '@/api/index.js'
import { setDefaultAvatar } from '@/store/index.js'

/** 启动时拉取 sys_config.default_avatar 并缓存 */
export async function loadDefaultAvatar() {
  try {
    const res = await apiGetSysConfig('default_avatar')
    const url = res?.data?.value || res?.data
    if (res?.code === 0 && typeof url === 'string' && url) {
      setDefaultAvatar(url)
      return url
    }
  } catch (e) {
    /* 静默：使用本地回退图 */
  }
  return ''
}

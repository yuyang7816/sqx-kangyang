import { computed } from 'vue'
import { useStore } from '@/store/index.js'
import { FALLBACK_DEFAULT_AVATAR, getDefaultAvatar } from '@/common/assets.js'

/** 响应式默认头像（来自 sys_config.default_avatar） */
export function useDefaultAvatar() {
  const store = useStore()
  return computed(() => store.defaultAvatar || getDefaultAvatar() || FALLBACK_DEFAULT_AVATAR)
}

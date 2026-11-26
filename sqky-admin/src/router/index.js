import {
	createRouter,
	createWebHistory
} from 'vue-router'
import {
	useAuthStore
} from '@/stores/auth'
import {
	protectedRoutes,
	whiteRoutes
} from '@/router/routes'
import { BRAND_ADMIN_SUFFIX } from '@/constants/brand'

function normalizeRedirect(target) {
	if (!target || typeof target !== 'string' || target.startsWith('/login')) {
		return '/dashboard'
	}
	return target
}

const routes = [
	...whiteRoutes,
	{
		path: '/',
		component: () => import('@/layouts/AdminLayout.vue'),
		redirect: '/dashboard',
		children: protectedRoutes,
	},
	{
		path: '/:pathMatch(.*)*',
		redirect: '/404',
	},
]

const router = createRouter({
	history: createWebHistory(import.meta.env.BASE_URL),
	routes,
})

router.beforeEach(async (to) => {
	const authStore = useAuthStore()

	if (to.name === 'login') {
		if (authStore.token && !authStore.isLoggedIn) {
			authStore.clearSession()
		}
		if (authStore.isLoggedIn) {
			try {
				await authStore.restore()
			} catch {
				authStore.clearSession()
				return true
			}
			return normalizeRedirect(to.query.redirect)
		}
		return true
	}

	if (!authStore.isLoggedIn) {
		if (authStore.token) {
			authStore.clearSession()
		}
		return {
			path: '/login',
			query: {
				redirect: normalizeRedirect(to.fullPath)
			}
		}
	}

	try {
		const restored = await authStore.restore()
		if (!restored) {
			return {
				path: '/login',
				query: {
					redirect: normalizeRedirect(to.fullPath)
				}
			}
		}
	} catch {
		authStore.clearSession()
		return {
			path: '/login',
			query: {
				redirect: normalizeRedirect(to.fullPath)
			}
		}
	}

	// 侧边栏已展示的菜单允许进入；接口权限仍由后端校验。
	// 避免「一点菜单 → 无前端 permission → 踢回 /dashboard」造成反复跳动。
	if (to.meta?.permission && !authStore.hasPermission(to.meta.permission)) {
		const inMenu = menuTreeHasPath(authStore.menuList, to.path)
		if (!inMenu && to.path !== '/dashboard') {
			return '/dashboard'
		}
	}
})

function menuTreeHasPath(items = [], targetPath = '') {
	if (!targetPath) return false
	return items.some((item) => {
		if (item.path === targetPath) return true
		return menuTreeHasPath(item.children || [], targetPath)
	})
}

router.afterEach((to) => {
	document.title = `${to.meta?.title || '后台管理'} | ${BRAND_ADMIN_SUFFIX}`
})

export default router

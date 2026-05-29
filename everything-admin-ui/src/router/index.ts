import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'

// 使用 import.meta.glob 预加载所有视图组件（解决 Vite 动态导入不支持多级变量路径的问题）
const viewModules = import.meta.glob('@/views/**/*.vue')

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: 'common.login', requiresAuth: false }
  },
  {
    path: '/f/:formKey',
    name: 'PublicForm',
    component: () => import('@/views/public/FormSubmit.vue'),
    meta: { title: 'form.title', requiresAuth: false }
  },
  {
    path: '/',
    name: 'layout',
    component: () => import('@/components/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: 'route.dashboard', requiresAuth: true }
      },
      {
        path: 'system/user',
        name: 'SystemUser',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: 'route.system/user', requiresAuth: true }
      },
      {
        path: 'system/role',
        name: 'SystemRole',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: 'route.system/role', requiresAuth: true }
      },
      {
        path: 'system/menu',
        name: 'SystemMenu',
        component: () => import('@/views/system/menu/index.vue'),
        meta: { title: 'route.system/menu', requiresAuth: true }
      },
      {
        path: 'system/dept',
        name: 'SystemDept',
        component: () => import('@/views/system/dept/index.vue'),
        meta: { title: 'route.system/dept', requiresAuth: true }
      },
      {
        path: 'system/online',
        name: 'SystemOnline',
        component: () => import('@/views/system/online/index.vue'),
        meta: { title: 'route.system/online', requiresAuth: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: 'route.profile', requiresAuth: true }
      },
      {
        path: 'system/log-login',
        name: 'SystemLogLogin',
        component: () => import('@/views/system/logLogin/index.vue'),
        meta: { title: 'route.system/log-login', requiresAuth: true }
      },
      {
        path: 'system/log-operation',
        name: 'SystemLogOperation',
        component: () => import('@/views/system/logOperation/index.vue'),
        meta: { title: 'route.system/log-operation', requiresAuth: true }
      },
      {
        path: 'system/swagger',
        name: 'SystemSwagger',
        component: () => import('@/views/system/swagger/index.vue'),
        meta: { title: 'route.system/swagger', requiresAuth: true }
      },
      {
        path: 'system/dict',
        name: 'SystemDict',
        component: () => import('@/views/system/dict/index.vue'),
        meta: { title: 'route.system/dict', requiresAuth: true }
      },
      {
        path: 'system/config',
        name: 'SystemConfig',
        component: () => import('@/views/system/config/index.vue'),
        meta: { title: 'route.system/config', requiresAuth: true }
      },
      {
        path: 'system/gen',
        name: 'SystemGen',
        component: () => import('@/views/system/gen/index.vue'),
        meta: { title: 'route.system/gen', requiresAuth: true }
      },
      {
        path: 'system/job',
        name: 'SystemJob',
        component: () => import('@/views/system/job/index.vue'),
        meta: { title: 'route.system/job', requiresAuth: true }
      },
      {
        path: 'system/job-log',
        name: 'SystemJobLog',
        component: () => import('@/views/system/job/jobLog.vue'),
        meta: { title: 'route.system/job-log', requiresAuth: true }
      },
      {
        path: 'system/file',
        name: 'SystemFile',
        component: () => import('@/views/system/file/index.vue'),
        meta: { title: 'route.system/file', requiresAuth: true }
      },
      {
        path: 'system/monitor',
        name: 'SystemMonitor',
        component: () => import('@/views/system/monitor/index.vue'),
        meta: { title: 'route.system/monitor', requiresAuth: true }
      },
      {
        path: 'system/cache',
        name: 'SystemCache',
        component: () => import('@/views/system/cache/index.vue'),
        meta: { title: 'route.system/cache', requiresAuth: true }
      },
      {
        path: 'system/notification',
        name: 'SystemNotification',
        component: () => import('@/views/system/notification/index.vue'),
        meta: { title: 'route.system/notification', requiresAuth: true }
      },
      {
        path: 'system/export',
        name: 'SystemExport',
        component: () => import('@/views/system/export/index.vue'),
        meta: { title: 'route.system/export', requiresAuth: true }
      },
      {
        path: 'system/form',
        name: 'SystemForm',
        component: () => import('@/views/system/form/index.vue'),
        meta: { title: 'route.system/form', requiresAuth: true }
      },
      {
        path: 'system/form-data',
        name: 'SystemFormData',
        component: () => import('@/views/system/form/data.vue'),
        meta: { title: 'route.system/form-data', requiresAuth: true }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else {
    next()
  }
})

// 动态添加路由
export const generateDynamicRoutes = (menuTree: any[]) => {
  const routeMap = new Map<string, string>()

  // 构建 path -> title 映射
  const buildMap = (menus: any[]) => {
    menus.forEach(menu => {
      if (menu.path && menu.type === 'C') {
        routeMap.set(menu.path, menu.name)
      }
      if (menu.children) {
        buildMap(menu.children)
      }
    })
  }
  buildMap(menuTree)

  // 更新已有路由的 title（从后端菜单名称）
  router.getRoutes().forEach(route => {
    const path = route.path
    if (routeMap.has(path)) {
      route.meta.title = routeMap.get(path)
    }
  })

  // 添加后端返回但前端没有的菜单路由
  menuTree.forEach(menu => {
    if (menu.path && menu.component && !router.getRoutes().some(r => r.path === menu.path)) {
      const existsRoute = routes.find(r => r.path === menu.path)
      if (!existsRoute) {
        const componentPath = `/src/views/${menu.component}.vue`
        const dynamicRoute: RouteRecordRaw = {
          path: menu.path,
          name: menu.name.replace(/\s/g, ''),
          component: viewModules[componentPath],
          meta: { title: menu.name, requiresAuth: true }
        }
        router.addRoute('layout', dynamicRoute)
      }
    }
    // 处理子菜单
    if (menu.children) {
      menu.children.forEach((child: any) => {
        if (child.path && child.component && !router.getRoutes().some(r => r.path === child.path)) {
          const componentPath = `/src/views/${child.component}.vue`
          const dynamicRoute: RouteRecordRaw = {
            path: child.path,
            name: child.name.replace(/\s/g, ''),
            component: viewModules[componentPath],
            meta: { title: child.name, requiresAuth: true }
          }
          router.addRoute('layout', dynamicRoute)
        }
      })
    }
  })
}

export default router

import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { UserInfo } from '@/api/types'
import type { MenuTreeNode } from '@/api/types'
import { authApi } from '@/api/modules/auth'
import { menuApi } from '@/api/modules/menu'
import { permissionApi } from '@/api/modules/permission'
import { generateDynamicRoutes } from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(null)
  const menus = ref<MenuTreeNode[]>([])
  const buttonPermissions = ref<string[]>([])

  const setToken = (newToken: string) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUserInfo = (info: UserInfo) => {
    userInfo.value = info
  }

  const setMenus = (menuList: MenuTreeNode[]) => {
    menus.value = menuList
    // 生成动态路由
    generateDynamicRoutes(menuList)
  }

  const login = async (username: string, password: string, captchaKey?: string, captchaCode?: string) => {
    const res = await authApi.login({ username, password, captchaKey, captchaCode })
    setToken(res.data.token)
    setUserInfo(res.data.userInfo)
    // 登录后获取菜单和按钮权限
    await Promise.all([fetchMenus(), fetchButtonPermissions()])
    return res
  }

  const fetchMenus = async () => {
    try {
      const res = await menuApi.userMenus()
      if (res.data) {
        setMenus(res.data)
      }
    } catch (e) {
      console.error('获取菜单失败', e)
    }
  }

  const logout = async () => {
    await authApi.logout()
    token.value = ''
    userInfo.value = null
    menus.value = []
    buttonPermissions.value = []
    localStorage.removeItem('token')
  }

  const fetchButtonPermissions = async () => {
    try {
      const res = await permissionApi.getButtons()
      if (res.data) {
        buttonPermissions.value = res.data
      }
    } catch (e) {
      console.error('获取按钮权限失败', e)
    }
  }

  const getUserInfo = async () => {
    const res = await authApi.getUserInfo()
    setUserInfo(res.data)
    return res.data
  }

  return {
    token,
    userInfo,
    menus,
    buttonPermissions,
    setToken,
    setUserInfo,
    setMenus,
    login,
    logout,
    getUserInfo,
    fetchMenus,
    fetchButtonPermissions
  }
})

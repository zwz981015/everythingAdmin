import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { UserInfo } from '@/api/types'
import { authApi } from '@/api/modules/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(null)

  const setToken = (newToken: string) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUserInfo = (info: UserInfo) => {
    userInfo.value = info
  }

  const login = async (username: string, password: string) => {
    const res = await authApi.login({ username, password })
    setToken(res.data.token)
    setUserInfo(res.data.userInfo)
    return res
  }

  const logout = async () => {
    await authApi.logout()
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
  }

  const getUserInfo = async () => {
    const res = await authApi.getUserInfo()
    setUserInfo(res.data)
    return res.data
  }

  return {
    token,
    userInfo,
    setToken,
    setUserInfo,
    login,
    logout,
    getUserInfo
  }
})

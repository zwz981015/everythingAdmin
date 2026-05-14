import request from '../request'
import type { LoginRequest, LoginResponse, UserInfo } from '../types'

export const authApi = {
  login(data: LoginRequest) {
    return request.post<any, { data: LoginResponse }>('/auth/login', data)
  },

  logout() {
    return request.post('/auth/logout')
  },

  getUserInfo() {
    return request.get<any, { data: UserInfo }>('/auth/userinfo')
  },

  changePassword(data: { oldPassword: string; newPassword: string }) {
    return request.put('/auth/password', data)
  },

  updateProfile(data: { nickname: string; email: string; phone: string; avatar: string; gender?: string }) {
    return request.put('/auth/profile', data)
  }
}

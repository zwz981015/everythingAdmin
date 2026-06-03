import { describe, it, expect, vi, beforeEach } from 'vitest'
import { authApi } from '../modules/auth'
import request from '../request'

vi.mock('../request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}))

describe('Auth API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('login', () => {
    it('should POST login credentials', async () => {
      const mockResponse = {
        code: 200,
        data: { token: 'jwt-123', userInfo: { username: 'admin' } }
      }
      vi.mocked(request.post).mockResolvedValue(mockResponse)

      const result = await authApi.login({ username: 'admin', password: 'admin123' })

      expect(request.post).toHaveBeenCalledWith('/auth/login', { username: 'admin', password: 'admin123' })
      expect(result).toEqual(mockResponse)
    })
  })

  describe('logout', () => {
    it('should POST logout', async () => {
      vi.mocked(request.post).mockResolvedValue({ code: 200 })

      await authApi.logout()

      expect(request.post).toHaveBeenCalledWith('/auth/logout')
    })
  })

  describe('getUserInfo', () => {
    it('should GET current user info', async () => {
      const mockResponse = { data: { username: 'admin', nickname: '管理员' } }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await authApi.getUserInfo()

      expect(request.get).toHaveBeenCalledWith('/auth/userinfo')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('changePassword', () => {
    it('should PUT password change', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      await authApi.changePassword({ oldPassword: 'old', newPassword: 'new' })

      expect(request.put).toHaveBeenCalledWith('/auth/password', {
        oldPassword: 'old',
        newPassword: 'new'
      })
    })
  })

  describe('updateProfile', () => {
    it('should PUT profile update', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      const data = { nickname: '新昵称', email: 'test@test.com', phone: '13800138000', avatar: '' }
      await authApi.updateProfile(data)

      expect(request.put).toHaveBeenCalledWith('/auth/profile', data)
    })
  })
})

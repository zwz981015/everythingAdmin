import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useUserStore } from '../user'

// Mock API modules
vi.mock('@/api/modules/auth', () => ({
  authApi: {
    login: vi.fn(),
    logout: vi.fn(),
    getUserInfo: vi.fn()
  }
}))

vi.mock('@/api/modules/menu', () => ({
  menuApi: {
    userMenus: vi.fn()
  }
}))

vi.mock('@/api/modules/permission', () => ({
  permissionApi: {
    getButtons: vi.fn()
  }
}))

vi.mock('@/router', () => ({
  generateDynamicRoutes: vi.fn()
}))

import { authApi } from '@/api/modules/auth'
import { menuApi } from '@/api/modules/menu'
import { permissionApi } from '@/api/modules/permission'

const createMockUserInfo = (overrides = {}) => ({
  userId: 1,
  username: 'admin',
  nickname: '管理员',
  email: 'admin@example.com',
  phone: '13800138000',
  avatar: '',
  deptId: 1,
  menus: [],
  permissions: ['*:*:*'],
  ...overrides
})

const createMockLoginResponse = (overrides = {}) => ({
  data: {
    token: 'jwt-token-123',
    userInfo: createMockUserInfo(),
    ...overrides
  }
})

const createMockResult = <T>(data: T) => ({
  code: 200,
  message: '操作成功',
  data,
  timestamp: Date.now()
})

describe('User Store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
    vi.clearAllMocks()
  })

  describe('initial state', () => {
    it('should have empty token when localStorage is empty', () => {
      const store = useUserStore()
      expect(store.token).toBe('')
    })

    it('should load token from localStorage', () => {
      localStorage.setItem('token', 'test-token-123')
      const store = useUserStore()
      expect(store.token).toBe('test-token-123')
    })

    it('should have null userInfo initially', () => {
      const store = useUserStore()
      expect(store.userInfo).toBeNull()
    })

    it('should have empty menus initially', () => {
      const store = useUserStore()
      expect(store.menus).toEqual([])
    })

    it('should have empty buttonPermissions initially', () => {
      const store = useUserStore()
      expect(store.buttonPermissions).toEqual([])
    })
  })

  describe('setToken', () => {
    it('should update token state', () => {
      const store = useUserStore()
      store.setToken('new-token')
      expect(store.token).toBe('new-token')
    })

    it('should save token to localStorage', () => {
      const store = useUserStore()
      store.setToken('new-token')
      expect(localStorage.getItem('token')).toBe('new-token')
    })
  })

  describe('setUserInfo', () => {
    it('should update userInfo state', () => {
      const store = useUserStore()
      const userInfo = createMockUserInfo()
      store.setUserInfo(userInfo)
      expect(store.userInfo).toEqual(userInfo)
    })
  })

  describe('login', () => {
    it('should call authApi.login with credentials', async () => {
      vi.mocked(authApi.login).mockResolvedValue(createMockLoginResponse())
      vi.mocked(menuApi.userMenus).mockResolvedValue(createMockResult([]))
      vi.mocked(permissionApi.getButtons).mockResolvedValue(createMockResult([]))

      const store = useUserStore()
      await store.login('admin', 'admin123')

      expect(authApi.login).toHaveBeenCalledWith({
        username: 'admin',
        password: 'admin123',
        captchaKey: undefined,
        captchaCode: undefined
      })
    })

    it('should set token and userInfo after login', async () => {
      const mockResponse = createMockLoginResponse()
      vi.mocked(authApi.login).mockResolvedValue(mockResponse)
      vi.mocked(menuApi.userMenus).mockResolvedValue(createMockResult([]))
      vi.mocked(permissionApi.getButtons).mockResolvedValue(createMockResult([]))

      const store = useUserStore()
      await store.login('admin', 'admin123')

      expect(store.token).toBe('jwt-token-123')
      expect(store.userInfo).toEqual(mockResponse.data.userInfo)
    })

    it('should fetch menus and permissions after login', async () => {
      vi.mocked(authApi.login).mockResolvedValue(createMockLoginResponse())
      vi.mocked(menuApi.userMenus).mockResolvedValue(createMockResult([]))
      vi.mocked(permissionApi.getButtons).mockResolvedValue(createMockResult([]))

      const store = useUserStore()
      await store.login('admin', 'admin123')

      expect(menuApi.userMenus).toHaveBeenCalled()
      expect(permissionApi.getButtons).toHaveBeenCalled()
    })
  })

  describe('logout', () => {
    it('should call authApi.logout', async () => {
      vi.mocked(authApi.logout).mockResolvedValue(createMockResult(null) as any)

      const store = useUserStore()
      await store.logout()

      expect(authApi.logout).toHaveBeenCalled()
    })

    it('should clear token and userInfo', async () => {
      vi.mocked(authApi.logout).mockResolvedValue(createMockResult(null) as any)

      const store = useUserStore()
      store.setToken('test-token')
      store.setUserInfo(createMockUserInfo())

      await store.logout()

      expect(store.token).toBe('')
      expect(store.userInfo).toBeNull()
      expect(store.menus).toEqual([])
      expect(store.buttonPermissions).toEqual([])
    })

    it('should remove token from localStorage', async () => {
      vi.mocked(authApi.logout).mockResolvedValue(createMockResult(null) as any)

      const store = useUserStore()
      store.setToken('test-token')

      await store.logout()

      expect(localStorage.getItem('token')).toBeNull()
    })
  })

  describe('getUserInfo', () => {
    it('should fetch and set userInfo', async () => {
      const mockUserInfo = createMockUserInfo()
      vi.mocked(authApi.getUserInfo).mockResolvedValue({
        data: mockUserInfo
      } as any)

      const store = useUserStore()
      const result = await store.getUserInfo()

      expect(authApi.getUserInfo).toHaveBeenCalled()
      expect(store.userInfo).toEqual(mockUserInfo)
      expect(result).toEqual(mockUserInfo)
    })
  })

  describe('fetchMenus', () => {
    it('should fetch and set menus', async () => {
      const mockMenus = [
        {
          id: 1,
          parentId: 0,
          name: '系统管理',
          type: 'M',
          children: []
        }
      ]
      vi.mocked(menuApi.userMenus).mockResolvedValue(createMockResult(mockMenus))

      const store = useUserStore()
      await store.fetchMenus()

      expect(store.menus).toEqual(mockMenus)
    })

    it('should handle fetch menus error gracefully', async () => {
      vi.mocked(menuApi.userMenus).mockRejectedValue(new Error('Network error'))

      const store = useUserStore()
      await store.fetchMenus()

      expect(store.menus).toEqual([])
    })
  })

  describe('fetchButtonPermissions', () => {
    it('should fetch and set button permissions', async () => {
      const mockPermissions = ['system:user:add', 'system:user:edit']
      vi.mocked(permissionApi.getButtons).mockResolvedValue(createMockResult(mockPermissions))

      const store = useUserStore()
      await store.fetchButtonPermissions()

      expect(store.buttonPermissions).toEqual(mockPermissions)
    })

    it('should handle fetch permissions error gracefully', async () => {
      vi.mocked(permissionApi.getButtons).mockRejectedValue(new Error('Network error'))

      const store = useUserStore()
      await store.fetchButtonPermissions()

      expect(store.buttonPermissions).toEqual([])
    })
  })
})

import { describe, it, expect, vi, beforeEach } from 'vitest'
import { menuApi } from '../modules/menu'
import request from '../request'

vi.mock('../request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}))

describe('Menu API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('tree', () => {
    it('should fetch menu tree', async () => {
      const mockResponse = {
        code: 200,
        data: [{ id: 1, name: '系统管理', children: [{ id: 2, name: '用户管理' }] }]
      }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await menuApi.tree()

      expect(request.get).toHaveBeenCalledWith('/system/menu/tree')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('userMenus', () => {
    it('should fetch current user menus', async () => {
      const mockResponse = { code: 200, data: [{ id: 1, name: '仪表盘' }] }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await menuApi.userMenus()

      expect(request.get).toHaveBeenCalledWith('/system/menu/user')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('getById', () => {
    it('should fetch menu by id', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { id: 1 } })

      await menuApi.getById(1)

      expect(request.get).toHaveBeenCalledWith('/system/menu/1')
    })
  })

  describe('create', () => {
    it('should POST new menu', async () => {
      vi.mocked(request.post).mockResolvedValue({ code: 200 })

      const data = { name: '新菜单', type: 'M' }
      await menuApi.create(data as any)

      expect(request.post).toHaveBeenCalledWith('/system/menu', data)
    })
  })

  describe('update', () => {
    it('should PUT menu update', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      const data = { id: 1, name: '更新菜单' }
      await menuApi.update(data as any)

      expect(request.put).toHaveBeenCalledWith('/system/menu', data)
    })
  })

  describe('delete', () => {
    it('should DELETE menu by id', async () => {
      vi.mocked(request.delete).mockResolvedValue({ code: 200 })

      await menuApi.delete(1)

      expect(request.delete).toHaveBeenCalledWith('/system/menu/1')
    })
  })

  describe('getMenuIdsByRoleId', () => {
    it('should GET menu ids for role', async () => {
      const mockResponse = { code: 200, data: [1, 2, 3] }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await menuApi.getMenuIdsByRoleId(1)

      expect(request.get).toHaveBeenCalledWith('/system/menu/role/1')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('publishForm', () => {
    it('should POST publish form as menu', async () => {
      vi.mocked(request.post).mockResolvedValue({ code: 200 })

      const data = { parentId: 0, formKey: 'test_form', formName: '测试表单', icon: 'Form', sort: 0 }
      await menuApi.publishForm(data)

      expect(request.post).toHaveBeenCalledWith('/system/menu/publish-form', data)
    })

    it('should POST with minimal required fields', async () => {
      vi.mocked(request.post).mockResolvedValue({ code: 200 })

      const data = { parentId: 1, formKey: 'order_form', formName: '订单表单' }
      await menuApi.publishForm(data)

      expect(request.post).toHaveBeenCalledWith('/system/menu/publish-form', data)
    })
  })
})

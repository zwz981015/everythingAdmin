import { describe, it, expect, vi, beforeEach } from 'vitest'
import { roleApi } from '../modules/role'
import request from '../request'

vi.mock('../request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}))

describe('Role API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('page', () => {
    it('should fetch paginated role list', async () => {
      const mockResponse = {
        code: 200,
        data: { records: [{ id: 1, name: '管理员' }], total: 1 }
      }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await roleApi.page({ pageNum: 1, pageSize: 10 })

      expect(request.get).toHaveBeenCalledWith('/system/role/page', {
        params: { pageNum: 1, pageSize: 10 }
      })
      expect(result).toEqual(mockResponse)
    })
  })

  describe('getById', () => {
    it('should fetch role by id', async () => {
      const mockResponse = { code: 200, data: { id: 1, name: '管理员' } }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await roleApi.getById(1)

      expect(request.get).toHaveBeenCalledWith('/system/role/1')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('create', () => {
    it('should POST new role', async () => {
      vi.mocked(request.post).mockResolvedValue({ code: 200 })

      const data = { name: '测试角色', roleKey: 'test', status: 1 }
      await roleApi.create(data as any)

      expect(request.post).toHaveBeenCalledWith('/system/role', data)
    })
  })

  describe('update', () => {
    it('should PUT role update', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      const data = { id: 1, name: '更新角色' }
      await roleApi.update(data as any)

      expect(request.put).toHaveBeenCalledWith('/system/role', data)
    })
  })

  describe('delete', () => {
    it('should DELETE role by id', async () => {
      vi.mocked(request.delete).mockResolvedValue({ code: 200 })

      await roleApi.delete(1)

      expect(request.delete).toHaveBeenCalledWith('/system/role/1')
    })
  })

  describe('getMenuIds', () => {
    it('should GET menu ids for role', async () => {
      const mockResponse = { code: 200, data: [1, 2, 3] }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await roleApi.getMenuIds(1)

      expect(request.get).toHaveBeenCalledWith('/system/role/1/menus')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('assignMenus', () => {
    it('should PUT menu assignments for role', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      await roleApi.assignMenus(1, [1, 2, 3])

      expect(request.put).toHaveBeenCalledWith('/system/role/1/menus', [1, 2, 3])
    })
  })

  describe('toggleStatus', () => {
    it('should PUT status toggle', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      await roleApi.toggleStatus(1, { status: 0 })

      expect(request.put).toHaveBeenCalledWith('/system/role/1/status', { status: 0 })
    })
  })

  describe('batchDelete', () => {
    it('should DELETE multiple roles', async () => {
      vi.mocked(request.delete).mockResolvedValue({ code: 200 })

      await roleApi.batchDelete([1, 2, 3])

      expect(request.delete).toHaveBeenCalledWith('/system/role/batch', { data: [1, 2, 3] })
    })
  })
})

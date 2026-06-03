import { describe, it, expect, vi, beforeEach } from 'vitest'
import { userApi } from '../modules/user'
import request from '../request'

vi.mock('../request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}))

describe('User API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('page', () => {
    it('should fetch paginated user list', async () => {
      const mockResponse = {
        code: 200,
        data: { records: [{ id: 1, username: 'admin' }], total: 1 }
      }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await userApi.page({ pageNum: 1, pageSize: 10 })

      expect(request.get).toHaveBeenCalledWith('/system/user/page', {
        params: { pageNum: 1, pageSize: 10 }
      })
      expect(result).toEqual(mockResponse)
    })
  })

  describe('getById', () => {
    it('should fetch user by id', async () => {
      const mockResponse = { code: 200, data: { id: 1, username: 'admin' } }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await userApi.getById(1)

      expect(request.get).toHaveBeenCalledWith('/system/user/1')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('create', () => {
    it('should POST new user', async () => {
      vi.mocked(request.post).mockResolvedValue({ code: 200 })

      const data = { username: 'test', password: '123' }
      await userApi.create(data as any)

      expect(request.post).toHaveBeenCalledWith('/system/user', data)
    })
  })

  describe('update', () => {
    it('should PUT user update', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      const data = { id: 1, nickname: '更新' }
      await userApi.update(data as any)

      expect(request.put).toHaveBeenCalledWith('/system/user', data)
    })
  })

  describe('delete', () => {
    it('should DELETE user by id', async () => {
      vi.mocked(request.delete).mockResolvedValue({ code: 200 })

      await userApi.delete(1)

      expect(request.delete).toHaveBeenCalledWith('/system/user/1')
    })
  })

  describe('assignRoles', () => {
    it('should PUT role assignments for user', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      await userApi.assignRoles(1, [1, 2])

      expect(request.put).toHaveBeenCalledWith('/system/user/1/roles', [1, 2])
    })
  })

  describe('getRoleIds', () => {
    it('should GET role ids for user', async () => {
      const mockResponse = { code: 200, data: [1, 2] }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await userApi.getRoleIds(1)

      expect(request.get).toHaveBeenCalledWith('/system/user/1/roles')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('resetPassword', () => {
    it('should PUT password reset', async () => {
      const mockResponse = { code: 200, data: '新密码已重置' }
      vi.mocked(request.put).mockResolvedValue(mockResponse)

      const result = await userApi.resetPassword(1)

      expect(request.put).toHaveBeenCalledWith('/system/user/1/password')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('toggleStatus', () => {
    it('should PUT status toggle', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      await userApi.toggleStatus(1, { status: 0 })

      expect(request.put).toHaveBeenCalledWith('/system/user/1/status', { status: 0 })
    })
  })

  describe('batchDelete', () => {
    it('should DELETE multiple users', async () => {
      vi.mocked(request.delete).mockResolvedValue({ code: 200 })

      await userApi.batchDelete([1, 2, 3])

      expect(request.delete).toHaveBeenCalledWith('/system/user/batch', { data: [1, 2, 3] })
    })
  })

  describe('exportUsers', () => {
    it('should GET export with blob response', async () => {
      vi.mocked(request.get).mockResolvedValue(new Blob())

      await userApi.exportUsers()

      expect(request.get).toHaveBeenCalledWith('/system/user/export', { responseType: 'blob' })
    })
  })

  describe('importUsers', () => {
    it('should POST file import with FormData', async () => {
      const mockResponse = { code: 200, data: { successCount: 5, failCount: 0 } }
      vi.mocked(request.post).mockResolvedValue(mockResponse)

      const file = new File(['test'], 'users.xlsx', { type: 'application/vnd.ms-excel' })
      const result = await userApi.importUsers(file)

      expect(request.post).toHaveBeenCalledWith(
        '/system/user/import',
        expect.any(FormData),
        { headers: { 'Content-Type': 'multipart/form-data' } }
      )
      expect(result).toEqual(mockResponse)
    })
  })
})

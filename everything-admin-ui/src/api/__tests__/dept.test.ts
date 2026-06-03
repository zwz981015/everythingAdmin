import { describe, it, expect, vi, beforeEach } from 'vitest'
import { deptApi } from '../modules/dept'
import request from '../request'

vi.mock('../request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}))

describe('Dept API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('tree', () => {
    it('should fetch department tree', async () => {
      const mockResponse = {
        code: 200,
        data: [{ id: 1, name: '总公司', children: [{ id: 2, name: '研发部' }] }]
      }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await deptApi.tree()

      expect(request.get).toHaveBeenCalledWith('/system/dept/tree')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('page', () => {
    it('should fetch paginated dept list', async () => {
      const mockResponse = {
        code: 200,
        data: { records: [{ id: 1, name: '研发部' }], total: 1 }
      }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await deptApi.page({ pageNum: 1, pageSize: 10 })

      expect(request.get).toHaveBeenCalledWith('/system/dept/page', {
        params: { pageNum: 1, pageSize: 10 }
      })
      expect(result).toEqual(mockResponse)
    })
  })

  describe('getById', () => {
    it('should fetch dept by id', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { id: 1 } })

      await deptApi.getById(1)

      expect(request.get).toHaveBeenCalledWith('/system/dept/1')
    })
  })

  describe('create', () => {
    it('should POST new dept', async () => {
      vi.mocked(request.post).mockResolvedValue({ code: 200 })

      const data = { name: '新部门', parentId: 0 }
      await deptApi.create(data as any)

      expect(request.post).toHaveBeenCalledWith('/system/dept', data)
    })
  })

  describe('update', () => {
    it('should PUT dept update', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      const data = { id: 1, name: '更新部门' }
      await deptApi.update(data as any)

      expect(request.put).toHaveBeenCalledWith('/system/dept', data)
    })
  })

  describe('delete', () => {
    it('should DELETE dept by id', async () => {
      vi.mocked(request.delete).mockResolvedValue({ code: 200 })

      await deptApi.delete(1)

      expect(request.delete).toHaveBeenCalledWith('/system/dept/1')
    })
  })

  describe('exportDepts', () => {
    it('should GET export with blob response', async () => {
      vi.mocked(request.get).mockResolvedValue(new Blob())

      await deptApi.exportDepts()

      expect(request.get).toHaveBeenCalledWith('/system/dept/export', { responseType: 'blob' })
    })
  })

  describe('importDepts', () => {
    it('should POST file import', async () => {
      vi.mocked(request.post).mockResolvedValue({ code: 200 })

      const file = new File(['test'], 'depts.xlsx')
      await deptApi.importDepts(file)

      expect(request.post).toHaveBeenCalledWith(
        '/system/dept/import',
        expect.any(FormData),
        { headers: { 'Content-Type': 'multipart/form-data' } }
      )
    })
  })
})

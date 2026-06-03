import { describe, it, expect, vi, beforeEach } from 'vitest'
import { genApi } from '../modules/gen'
import request from '../request'

// Mock request module
vi.mock('../request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}))

describe('Gen API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('page', () => {
    it('should fetch paginated gen table list', async () => {
      const mockResponse = {
        code: 200,
        data: {
          records: [{ tableId: 1, tableName: 'sys_user' }],
          total: 1
        }
      }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await genApi.page({ pageNum: 1, pageSize: 10 })

      expect(request.get).toHaveBeenCalledWith('/system/gen/page', {
        params: { pageNum: 1, pageSize: 10 }
      })
      expect(result).toEqual(mockResponse)
    })

    it('should pass query parameters', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { records: [], total: 0 } })

      await genApi.page({ tableName: 'sys_user', pageNum: 1, pageSize: 10 })

      expect(request.get).toHaveBeenCalledWith('/system/gen/page', {
        params: { tableName: 'sys_user', pageNum: 1, pageSize: 10 }
      })
    })
  })

  describe('getById', () => {
    it('should fetch gen table by id', async () => {
      const mockResponse = {
        code: 200,
        data: { tableId: 1, tableName: 'sys_user' }
      }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await genApi.getById(1)

      expect(request.get).toHaveBeenCalledWith('/system/gen/1')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('listDbTables', () => {
    it('should fetch database tables', async () => {
      const mockResponse = {
        code: 200,
        data: [{ tableName: 'sys_user', tableComment: '用户表' }]
      }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await genApi.listDbTables({ tableName: 'sys' })

      expect(request.get).toHaveBeenCalledWith('/system/gen/db/list', {
        params: { tableName: 'sys' }
      })
      expect(result).toEqual(mockResponse)
    })
  })

  describe('importTables', () => {
    it('should import table structures', async () => {
      const mockResponse = { code: 200, message: '导入成功' }
      vi.mocked(request.post).mockResolvedValue(mockResponse)

      const tableList = [{ tableName: 'sys_user', tableComment: '用户表' }]
      const result = await genApi.importTables(tableList)

      expect(request.post).toHaveBeenCalledWith('/system/gen/import', tableList)
      expect(result).toEqual(mockResponse)
    })
  })

  describe('update', () => {
    it('should update gen table', async () => {
      const mockResponse = { code: 200, message: '更新成功' }
      vi.mocked(request.put).mockResolvedValue(mockResponse)

      const data = { tableId: 1, tableName: 'sys_user', functionAuthor: 'admin' }
      const result = await genApi.update(data)

      expect(request.put).toHaveBeenCalledWith('/system/gen', data)
      expect(result).toEqual(mockResponse)
    })
  })

  describe('delete', () => {
    it('should delete gen tables', async () => {
      const mockResponse = { code: 200, message: '删除成功' }
      vi.mocked(request.delete).mockResolvedValue(mockResponse)

      const result = await genApi.delete([1, 2, 3])

      expect(request.delete).toHaveBeenCalledWith('/system/gen/1,2,3')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('previewCode', () => {
    it('should preview generated code', async () => {
      const mockResponse = {
        code: 200,
        data: {
          'Entity.java': 'public class User {}',
          'Mapper.java': 'public interface UserMapper {}'
        }
      }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await genApi.previewCode(1)

      expect(request.get).toHaveBeenCalledWith('/system/gen/preview/1')
      expect(result).toEqual(mockResponse)
    })
  })
})

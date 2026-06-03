import { describe, it, expect, vi, beforeEach } from 'vitest'
import { logOperationApi } from '../modules/logOperation'
import request from '../request'

vi.mock('../request', () => ({
  default: { get: vi.fn() }
}))

describe('LogOperation API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('page', () => {
    it('should fetch paginated operation log list', async () => {
      const mockResponse = {
        code: 200,
        data: { records: [{ id: 1, username: 'admin', operation: '查询用户', status: 1 }], total: 1 }
      }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await logOperationApi.page({ pageNum: 1, pageSize: 10 })

      expect(request.get).toHaveBeenCalledWith('/system/log-operation/page', {
        params: { pageNum: 1, pageSize: 10 }
      })
      expect(result).toEqual(mockResponse)
    })

    it('should pass filter params', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { records: [], total: 0 } })

      await logOperationApi.page({ pageNum: 1, pageSize: 10, username: 'admin', operation: '查询', status: 0 })

      expect(request.get).toHaveBeenCalledWith('/system/log-operation/page', {
        params: { pageNum: 1, pageSize: 10, username: 'admin', operation: '查询', status: 0 }
      })
    })
  })
})

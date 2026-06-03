import { describe, it, expect, vi, beforeEach } from 'vitest'
import { logLoginApi } from '../modules/logLogin'
import request from '../request'

vi.mock('../request', () => ({
  default: { get: vi.fn() }
}))

describe('LogLogin API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('page', () => {
    it('should fetch paginated login log list', async () => {
      const mockResponse = {
        code: 200,
        data: { records: [{ id: 1, username: 'admin', ip: '127.0.0.1', status: 1 }], total: 1 }
      }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await logLoginApi.page({ pageNum: 1, pageSize: 10 })

      expect(request.get).toHaveBeenCalledWith('/system/log-login/page', {
        params: { pageNum: 1, pageSize: 10 }
      })
      expect(result).toEqual(mockResponse)
    })

    it('should pass filter params', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { records: [], total: 0 } })

      await logLoginApi.page({ pageNum: 1, pageSize: 10, username: 'admin', status: 1 })

      expect(request.get).toHaveBeenCalledWith('/system/log-login/page', {
        params: { pageNum: 1, pageSize: 10, username: 'admin', status: 1 }
      })
    })
  })
})

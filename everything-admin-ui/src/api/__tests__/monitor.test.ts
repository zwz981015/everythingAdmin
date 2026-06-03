import { describe, it, expect, vi, beforeEach } from 'vitest'
import { monitorApi } from '../modules/monitor'
import request from '../request'

vi.mock('../request', () => ({
  default: {
    get: vi.fn()
  }
}))

describe('Monitor API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('getServerInfo', () => {
    it('should fetch server info', async () => {
      const mockResponse = {
        data: {
          cpu: { coreCount: 8, usedRate: 25 },
          mem: { total: 16000, used: 8000, free: 8000 },
          jvm: { version: '17', maxMemory: 4096 },
          sys: { osName: 'Mac OS X', hostname: 'macbook' },
          disks: [{ mount: '/', total: 500000, used: 200000 }]
        }
      }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await monitorApi.getServerInfo()

      expect(request.get).toHaveBeenCalledWith('/monitor/server')
      expect(result).toEqual(mockResponse)
    })
  })
})

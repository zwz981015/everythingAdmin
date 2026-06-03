import { describe, it, expect, vi, beforeEach } from 'vitest'
import { cacheApi } from '../modules/cache'
import request from '../request'

vi.mock('../request', () => ({
  default: {
    get: vi.fn(),
    delete: vi.fn()
  }
}))

describe('Cache API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('getCacheInfo', () => {
    it('should fetch Redis cache info', async () => {
      const mockResponse = {
        data: { usedMemory: '1.5M', connectedClients: 5, uptimeInDays: 30, redisVersion: '7.0.0', dbSize: 100, hitRate: '95%' }
      }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await cacheApi.getCacheInfo()

      expect(request.get).toHaveBeenCalledWith('/system/cache/info')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('getCacheKeys', () => {
    it('should fetch with default pattern', async () => {
      vi.mocked(request.get).mockResolvedValue({ data: ['key1', 'key2'] })

      await cacheApi.getCacheKeys()

      expect(request.get).toHaveBeenCalledWith('/system/cache/keys', { params: { pattern: '*' } })
    })

    it('should fetch with custom pattern', async () => {
      vi.mocked(request.get).mockResolvedValue({ data: [] })

      await cacheApi.getCacheKeys('admin:*')

      expect(request.get).toHaveBeenCalledWith('/system/cache/keys', { params: { pattern: 'admin:*' } })
    })
  })

  describe('getCacheValue', () => {
    it('should GET cache value by encoded key', async () => {
      vi.mocked(request.get).mockResolvedValue({ data: { value: 'test' } })

      await cacheApi.getCacheValue('admin:token:123')

      expect(request.get).toHaveBeenCalledWith('/system/cache/value/admin%3Atoken%3A123')
    })
  })

  describe('deleteCacheKey', () => {
    it('should DELETE single cache key', async () => {
      vi.mocked(request.delete).mockResolvedValue({ code: 200 })

      await cacheApi.deleteCacheKey('admin:token:123')

      expect(request.delete).toHaveBeenCalledWith('/system/cache/admin%3Atoken%3A123')
    })
  })

  describe('clearCacheByPattern', () => {
    it('should DELETE cache by pattern', async () => {
      vi.mocked(request.delete).mockResolvedValue({ code: 200 })

      await cacheApi.clearCacheByPattern('admin:*')

      expect(request.delete).toHaveBeenCalledWith('/system/cache/clear', { params: { pattern: 'admin:*' } })
    })
  })
})

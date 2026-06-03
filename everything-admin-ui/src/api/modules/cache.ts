import request from '../request'

export interface CacheInfo {
  usedMemory: string
  connectedClients: number
  uptimeInDays: number
  redisVersion: string
  dbSize: number
  hitRate: string
}

export interface CacheKeyItem {
  key: string
}

export const cacheApi = {
  /** Get Redis server info */
  getCacheInfo() {
    return request.get<any, { data: CacheInfo }>('/system/cache/info')
  },

  /** Get cache keys by pattern */
  getCacheKeys(pattern: string = '*') {
    return request.get<any, { data: string[] }>('/system/cache/keys', {
      params: { pattern }
    })
  },

  /** Get cache value by key */
  getCacheValue(key: string) {
    return request.get<any, { data: any }>(`/system/cache/value/${encodeURIComponent(key)}`)
  },

  /** Delete a single cache key */
  deleteCacheKey(key: string) {
    return request.delete<any, { data: void }>(`/system/cache/${encodeURIComponent(key)}`)
  },

  /** Clear cache by pattern */
  clearCacheByPattern(pattern: string) {
    return request.delete<any, { data: void }>('/system/cache/clear', {
      params: { pattern }
    })
  }
}

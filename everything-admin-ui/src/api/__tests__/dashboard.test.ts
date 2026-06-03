import { describe, it, expect, vi, beforeEach } from 'vitest'
import { dashboardApi } from '../modules/dashboard'
import request from '../request'

vi.mock('../request', () => ({
  default: {
    get: vi.fn()
  }
}))

describe('Dashboard API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('getStats', () => {
    it('should fetch dashboard stats', async () => {
      const mockResponse = {
        data: { userCount: 10, deptCount: 5, roleCount: 3, menuCount: 20, todayLoginCount: 8, todayVisitCount: 100 }
      }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await dashboardApi.getStats()

      expect(request.get).toHaveBeenCalledWith('/dashboard/stats')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('getTrend', () => {
    it('should fetch trend with default days', async () => {
      vi.mocked(request.get).mockResolvedValue({ data: [{ date: '2026-01-01' }] })

      await dashboardApi.getTrend()

      expect(request.get).toHaveBeenCalledWith('/dashboard/trend?days=7')
    })

    it('should fetch trend with custom days', async () => {
      vi.mocked(request.get).mockResolvedValue({ data: [] })

      await dashboardApi.getTrend(30)

      expect(request.get).toHaveBeenCalledWith('/dashboard/trend?days=30')
    })
  })

  describe('getDeptStats', () => {
    it('should fetch department stats', async () => {
      const mockResponse = { data: [{ name: '研发部', count: 5, percent: 50, color: '#409EFF' }] }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await dashboardApi.getDeptStats()

      expect(request.get).toHaveBeenCalledWith('/dashboard/dept-stats')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('getRecentActivities', () => {
    it('should fetch recent activities with default limit', async () => {
      vi.mocked(request.get).mockResolvedValue({ data: [{ type: 'login', username: 'admin' }] })

      await dashboardApi.getRecentActivities()

      expect(request.get).toHaveBeenCalledWith('/dashboard/recent-activities?limit=10')
    })

    it('should fetch with custom limit', async () => {
      vi.mocked(request.get).mockResolvedValue({ data: [] })

      await dashboardApi.getRecentActivities(20)

      expect(request.get).toHaveBeenCalledWith('/dashboard/recent-activities?limit=20')
    })
  })
})

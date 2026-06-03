import request from '../request'

export interface DashboardStats {
  userCount: number
  deptCount: number
  roleCount: number
  menuCount: number
  todayLoginCount: number
  todayVisitCount: number
  version?: string
  dbStatus?: string
  redisStatus?: string
}

export interface TrendItem {
  date: string
  label: string
  count: number
  value: number
  color: string
}

export interface DeptStatItem {
  name: string
  count: number
  percent: number
  color: string
}

export interface RecentActivity {
  type: string
  username: string
  ip: string
  location: string
  status: number
  time: string
  description: string
}

export const dashboardApi = {
  getStats() {
    return request.get<any, { data: DashboardStats }>('/dashboard/stats')
  },
  getTrend(days: number = 7) {
    return request.get<any, { data: TrendItem[] }>(`/dashboard/trend?days=${days}`)
  },
  getDeptStats() {
    return request.get<any, { data: DeptStatItem[] }>('/dashboard/dept-stats')
  },
  getRecentActivities(limit: number = 10) {
    return request.get<any, { data: RecentActivity[] }>(`/dashboard/recent-activities?limit=${limit}`)
  }
}

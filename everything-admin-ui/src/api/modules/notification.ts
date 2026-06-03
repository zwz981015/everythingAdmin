import request from '../request'
import type { Result } from '../types'

export interface Notification {
  id: number
  userId: number
  title: string
  content: string
  type: number
  isRead: number
  createTime: string
}

export interface NotificationPageResult {
  records: Notification[]
  total: number
  pageNum: number
  pageSize: number
}

export interface UnreadCountResult {
  count: number
}

export const notificationApi = {
  list(params: {
    isRead?: number
    pageNum?: number
    pageSize?: number
  }) {
    return request.get<any, Result<NotificationPageResult>>('/system/notification/list', { params })
  },

  unreadCount() {
    return request.get<any, Result<UnreadCountResult>>('/system/notification/unread-count')
  },

  create(data: {
    userId: number
    title: string
    content?: string
    type?: number
  }) {
    return request.post<any, Result<void>>('/system/notification', data)
  },

  markAsRead(id: number) {
    return request.put<any, Result<void>>(`/system/notification/${id}/read`)
  },

  markAllAsRead() {
    return request.put<any, Result<void>>('/system/notification/read-all')
  },

  delete(id: number) {
    return request.delete<any, Result<void>>(`/system/notification/${id}`)
  }
}

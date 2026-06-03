import { describe, it, expect, vi, beforeEach } from 'vitest'
import { notificationApi } from '../modules/notification'
import request from '../request'

vi.mock('../request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}))

describe('Notification API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('list', () => {
    it('should fetch notification list with params', async () => {
      const mockResponse = {
        code: 200,
        data: { records: [{ id: 1, title: '测试通知' }], total: 1 }
      }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await notificationApi.list({ isRead: 0, pageNum: 1, pageSize: 10 })

      expect(request.get).toHaveBeenCalledWith('/system/notification/list', {
        params: { isRead: 0, pageNum: 1, pageSize: 10 }
      })
      expect(result).toEqual(mockResponse)
    })
  })

  describe('unreadCount', () => {
    it('should fetch unread count', async () => {
      const mockResponse = { code: 200, data: { count: 5 } }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await notificationApi.unreadCount()

      expect(request.get).toHaveBeenCalledWith('/system/notification/unread-count')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('create', () => {
    it('should POST new notification', async () => {
      vi.mocked(request.post).mockResolvedValue({ code: 200 })

      const data = { userId: 1, title: '新通知', content: '内容', type: 1 }
      await notificationApi.create(data)

      expect(request.post).toHaveBeenCalledWith('/system/notification', data)
    })
  })

  describe('markAsRead', () => {
    it('should PUT mark single as read', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      await notificationApi.markAsRead(1)

      expect(request.put).toHaveBeenCalledWith('/system/notification/1/read')
    })
  })

  describe('markAllAsRead', () => {
    it('should PUT mark all as read', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      await notificationApi.markAllAsRead()

      expect(request.put).toHaveBeenCalledWith('/system/notification/read-all')
    })
  })

  describe('delete', () => {
    it('should DELETE notification by id', async () => {
      vi.mocked(request.delete).mockResolvedValue({ code: 200 })

      await notificationApi.delete(1)

      expect(request.delete).toHaveBeenCalledWith('/system/notification/1')
    })
  })
})

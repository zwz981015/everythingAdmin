import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useNotificationStore } from '../notification'
import { notificationApi } from '@/api/modules/notification'

vi.mock('@/api/modules/notification', () => ({
  notificationApi: {
    unreadCount: vi.fn(),
    markAsRead: vi.fn(),
    markAllAsRead: vi.fn()
  }
}))

describe('Notification Store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  describe('initial state', () => {
    it('should have unreadCount of 0', () => {
      const store = useNotificationStore()
      expect(store.unreadCount).toBe(0)
    })
  })

  describe('fetchUnreadCount', () => {
    it('should fetch and set unread count', async () => {
      vi.mocked(notificationApi.unreadCount).mockResolvedValue({ code: 200, message: 'success', data: { count: 5 }, timestamp: Date.now() })
      const store = useNotificationStore()

      await store.fetchUnreadCount()

      expect(notificationApi.unreadCount).toHaveBeenCalled()
      expect(store.unreadCount).toBe(5)
    })

    it('should not update count on error', async () => {
      vi.mocked(notificationApi.unreadCount).mockRejectedValue(new Error('Network error'))
      const store = useNotificationStore()

      await store.fetchUnreadCount()

      expect(store.unreadCount).toBe(0)
    })
  })

  describe('markAsRead', () => {
    it('should mark notification as read and decrement count', async () => {
      vi.mocked(notificationApi.markAsRead).mockResolvedValue({ code: 200, message: 'success', data: undefined, timestamp: Date.now() })
      const store = useNotificationStore()
      store.unreadCount = 5

      await store.markAsRead(1)

      expect(notificationApi.markAsRead).toHaveBeenCalledWith(1)
      expect(store.unreadCount).toBe(4)
    })

    it('should not decrement below zero', async () => {
      vi.mocked(notificationApi.markAsRead).mockResolvedValue({ code: 200, message: 'success', data: undefined, timestamp: Date.now() })
      const store = useNotificationStore()
      store.unreadCount = 0

      await store.markAsRead(1)

      expect(store.unreadCount).toBe(0)
    })
  })

  describe('markAllAsRead', () => {
    it('should mark all as read and reset count to 0', async () => {
      vi.mocked(notificationApi.markAllAsRead).mockResolvedValue({ code: 200, message: 'success', data: undefined, timestamp: Date.now() })
      const store = useNotificationStore()
      store.unreadCount = 10

      await store.markAllAsRead()

      expect(notificationApi.markAllAsRead).toHaveBeenCalled()
      expect(store.unreadCount).toBe(0)
    })
  })
})

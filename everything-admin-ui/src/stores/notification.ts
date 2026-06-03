import { defineStore } from 'pinia'
import { ref } from 'vue'
import { notificationApi } from '@/api/modules/notification'

export const useNotificationStore = defineStore('notification', () => {
  const unreadCount = ref(0)

  const fetchUnreadCount = async () => {
    try {
      const res = await notificationApi.unreadCount()
      unreadCount.value = res.data.count
    } catch {
      // silently fail
    }
  }

  const markAsRead = async (id: number) => {
    await notificationApi.markAsRead(id)
    if (unreadCount.value > 0) {
      unreadCount.value -= 1
    }
  }

  const markAllAsRead = async () => {
    await notificationApi.markAllAsRead()
    unreadCount.value = 0
  }

  return {
    unreadCount,
    fetchUnreadCount,
    markAsRead,
    markAllAsRead
  }
})

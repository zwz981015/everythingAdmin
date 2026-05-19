<template>
  <el-popover
    placement="bottom-end"
    :width="360"
    trigger="click"
    :show-after="0"
    :hide-after="0"
    @show="loadNotifications"
  >
    <template #reference>
      <el-badge :value="notificationStore.unreadCount" :hidden="notificationStore.unreadCount === 0" :max="99">
        <el-icon class="bell-icon" :size="20" tabindex="0" role="button" :aria-label="$t('notification.title')" @keydown.enter="loadNotifications" @keydown.space.prevent="loadNotifications"><Bell /></el-icon>
      </el-badge>
    </template>

    <div class="notification-panel">
      <div class="panel-header">
        <span class="panel-title">{{ t('notification.title') }}</span>
        <el-button
          type="primary"
          link
          size="small"
          :disabled="notificationStore.unreadCount === 0"
          @click="handleMarkAllAsRead"
        >
          {{ t('notification.markAllRead') }}
        </el-button>
      </div>

      <div v-if="notifications.length === 0" class="empty-state">
        <el-empty :description="t('notification.noNotifications')" :image-size="60" />
      </div>

      <div v-else class="notification-list">
        <div
          v-for="item in notifications"
          :key="item.id"
          class="notification-item"
          :class="{ unread: item.isRead === 0 }"
          @click="handleRead(item)"
        >
          <div class="item-header">
            <el-tag :type="getTypeTag(item.type)" size="small" effect="plain">
              {{ getTypeLabel(item.type) }}
            </el-tag>
            <span class="item-time">{{ formatTime(item.createTime) }}</span>
          </div>
          <div class="item-title">{{ item.title }}</div>
          <div v-if="item.content" class="item-content">{{ item.content }}</div>
        </div>
      </div>

      <div class="panel-footer">
        <el-button type="primary" link @click="goToNotifications">
          {{ t('notification.viewAll') }}
        </el-button>
      </div>
    </div>
  </el-popover>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { Bell } from '@element-plus/icons-vue'
import { useNotificationStore } from '@/stores/notification'
import { notificationApi } from '@/api/modules/notification'
import type { Notification } from '@/api/modules/notification'
import { useWebSocket } from '@/composables/useWebSocket'

const router = useRouter()
const { t } = useI18n()
const notificationStore = useNotificationStore()

const notifications = ref<Notification[]>([])
const { connect } = useWebSocket()

const loadNotifications = async () => {
  try {
    const res = await notificationApi.list({ pageNum: 1, pageSize: 10 })
    notifications.value = res.data.records
  } catch {
    // silently fail
  }
}

const handleRead = async (item: Notification) => {
  if (item.isRead === 0) {
    await notificationStore.markAsRead(item.id)
    item.isRead = 1
  }
}

const handleMarkAllAsRead = async () => {
  await notificationStore.markAllAsRead()
  notifications.value.forEach(n => { n.isRead = 1 })
}

const goToNotifications = () => {
  router.push('/system/notification')
}

const getTypeTag = (type: number): '' | 'success' | 'warning' | 'info' | 'danger' => {
  const map: Record<number, '' | 'success' | 'warning' | 'info' | 'danger'> = {
    1: '',
    2: 'success',
    3: 'warning'
  }
  return map[type] ?? 'info'
}

const getTypeLabel = (type: number): string => {
  const map: Record<number, string> = {
    1: t('notification.typeSystem'),
    2: t('notification.typeMessage'),
    3: t('notification.typeTodo')
  }
  return map[type] ?? t('notification.typeUnknown')
}

const formatTime = (time: string): string => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const minutes = Math.floor(diff / 60000)
  if (minutes < 1) return t('notification.justNow')
  if (minutes < 60) return t('notification.minutesAgo', { n: minutes })
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return t('notification.hoursAgo', { n: hours })
  const days = Math.floor(hours / 24)
  return t('notification.daysAgo', { n: days })
}

onMounted(() => {
  notificationStore.fetchUnreadCount()
  connect((msg) => {
    try {
      const notification = JSON.parse(msg.body) as Notification
      notificationStore.unreadCount += 1
      notifications.value.unshift(notification)
      if (notifications.value.length > 10) {
        notifications.value.pop()
      }
    } catch {
      notificationStore.fetchUnreadCount()
    }
  })
})
</script>

<style scoped>
.bell-icon {
  cursor: pointer;
  color: var(--text-secondary);
  transition: color 0.2s;
  padding: 4px;
}

.bell-icon:hover {
  color: var(--el-color-primary);
}

.notification-panel {
  margin: -12px;
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.panel-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}

.notification-list {
  max-height: 360px;
  overflow-y: auto;
}

.notification-item {
  padding: 12px 16px;
  cursor: pointer;
  transition: background-color 0.15s;
  border-bottom: 1px solid var(--el-border-color-extra-light);
}

.notification-item:hover {
  background-color: var(--el-fill-color-light);
}

.notification-item.unread {
  background-color: var(--el-color-primary-light-9);
}

.notification-item.unread:hover {
  background-color: var(--el-color-primary-light-8);
}

.item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.item-time {
  font-size: 12px;
  color: var(--text-placeholder);
}

.item-title {
  font-size: 14px;
  color: var(--text-primary);
  font-weight: 500;
  margin-bottom: 4px;
  line-height: 1.4;
}

.item-content {
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.empty-state {
  padding: 24px 0;
}

.panel-footer {
  text-align: center;
  padding: 8px 16px;
  border-top: 1px solid var(--el-border-color-lighter);
}
</style>

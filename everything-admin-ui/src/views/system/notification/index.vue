<template>
  <div class="notification-page">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <span class="page-title">{{ t('notification.title') }}</span>
          <el-button
            type="primary"
            :disabled="unreadTotal === 0"
            @click="handleMarkAllAsRead"
          >
            {{ t('notification.markAllRead') }}
          </el-button>
        </div>
      </template>

      <!-- Filters -->
      <div class="filter-bar">
        <el-radio-group v-model="readFilter" @change="handleFilterChange">
          <el-radio-button :value="undefined">{{ t('notification.filterAll') }}</el-radio-button>
          <el-radio-button :value="0">{{ t('notification.filterUnread') }}</el-radio-button>
          <el-radio-button :value="1">{{ t('notification.filterRead') }}</el-radio-button>
        </el-radio-group>
      </div>

      <!-- Table -->
      <el-table :data="tableData" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="title" :label="t('notification.columnTitle')" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span :class="{ 'unread-title': row.isRead === 0 }">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="content" :label="t('notification.columnContent')" min-width="250" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="content-preview">{{ row.content || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="type" :label="t('notification.columnType')" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)" size="small" effect="plain">
              {{ getTypeLabel(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isRead" :label="t('notification.columnStatus')" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isRead === 0 ? 'danger' : 'success'" size="small">
              {{ row.isRead === 0 ? t('notification.unread') : t('notification.read') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" :label="t('notification.columnTime')" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column :label="t('common.action')" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.isRead === 0"
              type="primary"
              link
              size="small"
              @click="handleMarkAsRead(row)"
            >
              {{ t('notification.markRead') }}
            </el-button>
            <el-button
              type="danger"
              link
              size="small"
              @click="handleDelete(row)"
            >
              {{ t('common.delete') }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { notificationApi } from '@/api/modules/notification'
import { useNotificationStore } from '@/stores/notification'
import type { Notification } from '@/api/modules/notification'

const { t } = useI18n()
const notificationStore = useNotificationStore()

const loading = ref(false)
const tableData = ref<Notification[]>([])
const readFilter = ref<number | undefined>(undefined)
const unreadTotal = ref(0)

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await notificationApi.list({
      isRead: readFilter.value,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } catch {
    ElMessage.error(t('common.loadDataFail'))
  } finally {
    loading.value = false
  }
}

const loadUnreadCount = async () => {
  await notificationStore.fetchUnreadCount()
  unreadTotal.value = notificationStore.unreadCount
}

const handleFilterChange = () => {
  pagination.pageNum = 1
  loadData()
}

const handleMarkAsRead = async (row: Notification) => {
  try {
    await notificationStore.markAsRead(row.id)
    row.isRead = 1
    unreadTotal.value = notificationStore.unreadCount
    ElMessage.success(t('notification.markReadSuccess'))
  } catch {
    ElMessage.error(t('common.operationFail'))
  }
}

const handleMarkAllAsRead = async () => {
  try {
    await notificationStore.markAllAsRead()
    tableData.value.forEach(n => { n.isRead = 1 })
    unreadTotal.value = 0
    ElMessage.success(t('notification.markAllReadSuccess'))
  } catch {
    ElMessage.error(t('common.operationFail'))
  }
}

const handleDelete = async (row: Notification) => {
  try {
    await ElMessageBox.confirm(
      t('notification.confirmDelete', { title: row.title }),
      t('common.confirm'),
      { type: 'warning' }
    )
    await notificationApi.delete(row.id)
    ElMessage.success(t('common.deleteSuccess'))
    loadData()
    loadUnreadCount()
  } catch {
    // cancelled or error
  }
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

const formatDateTime = (time: string): string => {
  if (!time) return ''
  return new Date(time).toLocaleString()
}

onMounted(() => {
  loadData()
  loadUnreadCount()
})
</script>

<style scoped>
.notification-page {
  width: 100%;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.page-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.filter-bar {
  margin-bottom: 16px;
}

.unread-title {
  font-weight: 600;
  color: var(--el-color-primary);
}

.content-preview {
  color: var(--text-secondary);
  font-size: 13px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>

<template>
  <div class="monitor-container">
    <div v-loading="loading" class="monitor-grid">
      <!-- CPU Info -->
      <el-card class="monitor-card" shadow="never">
        <template #header>
          <div class="card-header">
            <el-icon class="card-icon cpu-icon"><Cpu /></el-icon>
            <span>{{ $t('monitor.cpu') }}</span>
          </div>
        </template>
        <div class="info-list">
          <div class="info-item">
            <span class="label">{{ $t('monitor.coreCount') }}</span>
            <span class="value">{{ serverInfo?.cpu?.coreCount ?? '-' }}</span>
          </div>
          <div class="info-item">
            <span class="label">{{ $t('monitor.usageRate') }}</span>
            <el-progress :percentage="serverInfo?.cpu?.usedRate ?? 0" :color="getProgressColor(serverInfo?.cpu?.usedRate ?? 0)" :stroke-width="18" :text-inside="true" />
          </div>
          <div class="info-item">
            <span class="label">{{ $t('monitor.userRate') }}</span>
            <span class="value">{{ serverInfo?.cpu?.userRate ?? '-' }}%</span>
          </div>
          <div class="info-item">
            <span class="label">{{ $t('monitor.sysRate') }}</span>
            <span class="value">{{ serverInfo?.cpu?.sysRate ?? '-' }}%</span>
          </div>
          <div class="info-item">
            <span class="label">{{ $t('monitor.idleRate') }}</span>
            <span class="value">{{ serverInfo?.cpu?.idleRate ?? '-' }}%</span>
          </div>
        </div>
      </el-card>

      <!-- Memory Info -->
      <el-card class="monitor-card" shadow="never">
        <template #header>
          <div class="card-header">
            <el-icon class="card-icon mem-icon"><Coin /></el-icon>
            <span>{{ $t('monitor.memory') }}</span>
          </div>
        </template>
        <div class="info-list">
          <div class="info-item">
            <span class="label">{{ $t('monitor.totalMemory') }}</span>
            <span class="value">{{ formatBytes(serverInfo?.mem?.total) }}</span>
          </div>
          <div class="info-item">
            <span class="label">{{ $t('monitor.usageRate') }}</span>
            <el-progress :percentage="serverInfo?.mem?.usageRate ?? 0" :color="getProgressColor(serverInfo?.mem?.usageRate ?? 0)" :stroke-width="18" :text-inside="true" />
          </div>
          <div class="info-item">
            <span class="label">{{ $t('monitor.usedMemory') }}</span>
            <span class="value">{{ formatBytes(serverInfo?.mem?.used) }}</span>
          </div>
          <div class="info-item">
            <span class="label">{{ $t('monitor.freeMemory') }}</span>
            <span class="value">{{ formatBytes(serverInfo?.mem?.free) }}</span>
          </div>
        </div>
      </el-card>

      <!-- JVM Info -->
      <el-card class="monitor-card" shadow="never">
        <template #header>
          <div class="card-header">
            <el-icon class="card-icon jvm-icon"><Coffee /></el-icon>
            <span>{{ $t('monitor.jvm') }}</span>
          </div>
        </template>
        <div class="info-list">
          <div class="info-item">
            <span class="label">{{ $t('monitor.jvmVersion') }}</span>
            <span class="value">{{ serverInfo?.jvm?.version ?? '-' }}</span>
          </div>
          <div class="info-item">
            <span class="label">{{ $t('monitor.jvmHome') }}</span>
            <span class="value text-ellipsis" :title="serverInfo?.jvm?.home">{{ serverInfo?.jvm?.home ?? '-' }}</span>
          </div>
          <div class="info-item">
            <span class="label">{{ $t('monitor.usageRate') }}</span>
            <el-progress :percentage="serverInfo?.jvm?.usageRate ?? 0" :color="getProgressColor(serverInfo?.jvm?.usageRate ?? 0)" :stroke-width="18" :text-inside="true" />
          </div>
          <div class="info-item">
            <span class="label">{{ $t('monitor.maxMemory') }}</span>
            <span class="value">{{ formatBytes(serverInfo?.jvm?.maxMemory) }}</span>
          </div>
          <div class="info-item">
            <span class="label">{{ $t('monitor.startTime') }}</span>
            <span class="value">{{ serverInfo?.jvm?.startTime ?? '-' }}</span>
          </div>
          <div class="info-item">
            <span class="label">{{ $t('monitor.runTime') }}</span>
            <span class="value">{{ serverInfo?.jvm?.runTime ?? '-' }}</span>
          </div>
        </div>
      </el-card>

      <!-- System Info -->
      <el-card class="monitor-card" shadow="never">
        <template #header>
          <div class="card-header">
            <el-icon class="card-icon sys-icon"><Monitor /></el-icon>
            <span>{{ $t('monitor.system') }}</span>
          </div>
        </template>
        <div class="info-list">
          <div class="info-item">
            <span class="label">{{ $t('monitor.osName') }}</span>
            <span class="value">{{ serverInfo?.sys?.osName ?? '-' }}</span>
          </div>
          <div class="info-item">
            <span class="label">{{ $t('monitor.osArch') }}</span>
            <span class="value">{{ serverInfo?.sys?.osArch ?? '-' }}</span>
          </div>
          <div class="info-item">
            <span class="label">{{ $t('monitor.hostname') }}</span>
            <span class="value">{{ serverInfo?.sys?.hostname ?? '-' }}</span>
          </div>
          <div class="info-item">
            <span class="label">{{ $t('monitor.serverIp') }}</span>
            <span class="value">{{ serverInfo?.sys?.serverIp ?? '-' }}</span>
          </div>
        </div>
      </el-card>

      <!-- Disk Info -->
      <el-card class="monitor-card disk-card" shadow="never">
        <template #header>
          <div class="card-header">
            <el-icon class="card-icon disk-icon"><Box /></el-icon>
            <span>{{ $t('monitor.disk') }}</span>
          </div>
        </template>
        <el-table :data="serverInfo?.disks ?? []" stripe size="small">
          <el-table-column prop="mount" :label="$t('monitor.mountPoint')" min-width="100" />
          <el-table-column prop="type" :label="$t('monitor.diskType')" width="100" />
          <el-table-column :label="$t('monitor.totalMemory')" min-width="120">
            <template #default="{ row }">{{ formatBytes(row.total) }}</template>
          </el-table-column>
          <el-table-column :label="$t('monitor.usedMemory')" min-width="120">
            <template #default="{ row }">{{ formatBytes(row.used) }}</template>
          </el-table-column>
          <el-table-column :label="$t('monitor.freeMemory')" min-width="120">
            <template #default="{ row }">{{ formatBytes(row.free) }}</template>
          </el-table-column>
          <el-table-column :label="$t('monitor.usageRate')" min-width="160">
            <template #default="{ row }">
              <el-progress :percentage="row.usageRate" :color="getProgressColor(row.usageRate)" :stroke-width="14" :text-inside="true" />
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Cpu, Coin, Coffee, Monitor, Box } from '@element-plus/icons-vue'
import { monitorApi, type ServerInfo } from '@/api/modules/monitor'

const { t } = useI18n()
const loading = ref(false)
const serverInfo = ref<ServerInfo | null>(null)

const loadServerInfo = async () => {
  loading.value = true
  try {
    const res = await monitorApi.getServerInfo()
    serverInfo.value = res.data
  } catch {
    ElMessage.error(t('monitor.loadDataFail'))
  } finally {
    loading.value = false
  }
}

const formatBytes = (bytes?: number): string => {
  if (bytes == null || bytes === 0) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(bytes) / Math.log(1024))
  return `${(bytes / Math.pow(1024, i)).toFixed(2)} ${units[i]}`
}

const getProgressColor = (percentage: number): string => {
  if (percentage < 60) return '#67c23a'
  if (percentage < 80) return '#e6a23c'
  return '#f56c6c'
}

onMounted(() => {
  loadServerInfo()
})
</script>

<style scoped>
.monitor-container {
  animation: fadeIn 0.3s ease-out;
}

.monitor-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.monitor-card {
  border-radius: 12px;
}

.disk-card {
  grid-column: 1 / -1;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.card-icon {
  font-size: 20px;
  padding: 6px;
  border-radius: 8px;
}

.cpu-icon { background: #ecf5ff; color: #409eff; }
.mem-icon { background: #fdf6ec; color: #e6a23c; }
.jvm-icon { background: #f0f9eb; color: #67c23a; }
.sys-icon { background: #f4f4f5; color: #909399; }
.disk-icon { background: #fef0f0; color: #f56c6c; }
html.dark .cpu-icon { background: rgba(64, 158, 255, 0.15); }
html.dark .mem-icon { background: rgba(230, 162, 60, 0.15); }
html.dark .jvm-icon { background: rgba(103, 194, 58, 0.15); }
html.dark .sys-icon { background: rgba(144, 147, 153, 0.15); }
html.dark .disk-icon { background: rgba(245, 108, 108, 0.15); }

.info-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.info-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.info-item .label {
  font-size: 14px;
  color: var(--text-regular);
  white-space: nowrap;
  min-width: 80px;
}

.info-item .value {
  font-size: 14px;
  color: var(--text-primary);
  font-weight: 500;
  text-align: right;
  flex: 1;
}

.text-ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

:deep(.el-progress) {
  flex: 1;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>

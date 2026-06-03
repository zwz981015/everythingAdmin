<template>
  <div class="job-log-container">
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="queryForm" class="search-form">
        <el-form-item :label="t('jobLog.jobName')">
          <el-input v-model="queryForm.jobName" :placeholder="t('jobLog.jobNamePlaceholder')" clearable />
        </el-form-item>
        <el-form-item :label="t('jobLog.jobGroup')">
          <el-select v-model="queryForm.jobGroup" :placeholder="t('jobLog.jobGroupPlaceholder')" clearable>
            <el-option :label="t('jobLog.default')" value="DEFAULT" />
            <el-option :label="t('jobLog.system')" value="SYSTEM" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('jobLog.status')">
          <el-select v-model="queryForm.status" :placeholder="t('jobLog.statusPlaceholder')" clearable>
            <el-option :label="t('jobLog.fail')" :value="0" />
            <el-option :label="t('jobLog.normal')" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon> {{ t('common.search') }}
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon> {{ t('common.reset') }}
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="table-header">
          <span class="table-title">{{ t('jobLog.title') }}</span>
          <div>
            <el-button type="danger" :disabled="!selectedIds.length" @click="handleBatchDelete">
              <el-icon><Delete /></el-icon> {{ t('jobLog.delete') }}
            </el-button>
            <el-button type="danger" @click="handleCleanAll">
              <el-icon><Delete /></el-icon> {{ t('jobLog.clear') }}
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="jobLogId" :label="t('jobLog.jobLogId')" width="100" align="center" />
        <el-table-column prop="jobName" :label="t('jobLog.jobName')" min-width="150" show-overflow-tooltip />
        <el-table-column prop="jobGroup" :label="t('jobLog.jobGroup')" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.jobGroup === 'SYSTEM' ? 'warning' : 'primary'" size="small">
              {{ row.jobGroup === 'SYSTEM' ? t('jobLog.system') : t('jobLog.default') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="invokeTarget" :label="t('jobLog.invokeTarget')" min-width="200" show-overflow-tooltip />
        <el-table-column prop="jobMessage" :label="t('jobLog.jobMessage')" min-width="150" show-overflow-tooltip />
        <el-table-column prop="status" :label="t('jobLog.status')" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? t('jobLog.normal') : t('jobLog.fail') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" :label="t('jobLog.startTime')" width="170">
          <template #default="{ row }">{{ formatDate(row.startTime) }}</template>
        </el-table-column>
        <el-table-column prop="stopTime" :label="t('jobLog.stopTime')" width="170">
          <template #default="{ row }">{{ formatDate(row.stopTime) }}</template>
        </el-table-column>
        <el-table-column :label="t('jobLog.action')" width="80" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewDetail(row)">{{ t('jobLog.detail') }}</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="detailDialogVisible" :title="t('jobLog.detailTitle')" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item :label="t('jobLog.jobLogId')">{{ currentLog?.jobLogId }}</el-descriptions-item>
        <el-descriptions-item :label="t('jobLog.jobName')">{{ currentLog?.jobName }}</el-descriptions-item>
        <el-descriptions-item :label="t('jobLog.jobGroup')">
          <el-tag :type="currentLog?.jobGroup === 'SYSTEM' ? 'warning' : 'primary'" size="small">
            {{ currentLog?.jobGroup === 'SYSTEM' ? t('jobLog.system') : t('jobLog.default') }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item :label="t('jobLog.status')">
          <el-tag :type="currentLog?.status === 1 ? 'success' : 'danger'" size="small">
            {{ currentLog?.status === 1 ? t('jobLog.normal') : t('jobLog.fail') }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item :label="t('jobLog.invokeTarget')" :span="2">{{ currentLog?.invokeTarget }}</el-descriptions-item>
        <el-descriptions-item :label="t('jobLog.jobMessage')" :span="2">{{ currentLog?.jobMessage || '-' }}</el-descriptions-item>
        <el-descriptions-item :label="t('jobLog.startTime')">{{ formatDate(currentLog?.startTime) }}</el-descriptions-item>
        <el-descriptions-item :label="t('jobLog.stopTime')">{{ formatDate(currentLog?.stopTime) }}</el-descriptions-item>
        <el-descriptions-item v-if="currentLog?.exceptionInfo" :label="t('jobLog.exceptionInfo')" :span="2">
          <pre class="exception-content">{{ currentLog?.exceptionInfo }}</pre>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Delete } from '@element-plus/icons-vue'
import { jobApi } from '@/api/modules/job'
import type { JobLog, JobLogQuery } from '@/api/types'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()

const loading = ref(false)
const tableData = ref<JobLog[]>([])
const selectedIds = ref<number[]>([])
const detailDialogVisible = ref(false)
const currentLog = ref<JobLog | null>(null)

const queryForm = reactive<JobLogQuery>({
  jobName: '',
  jobGroup: undefined,
  status: undefined
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const formatDate = (date: string | undefined) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await jobApi.logPage({
      ...queryForm,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    })
    tableData.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } catch {
    ElMessage.error(t('jobLog.loadDataFail'))
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  queryForm.jobName = ''
  queryForm.jobGroup = undefined
  queryForm.status = undefined
  handleQuery()
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  loadData()
}

const handlePageChange = (page: number) => {
  pagination.pageNum = page
  loadData()
}

const handleSelectionChange = (rows: JobLog[]) => {
  selectedIds.value = rows.map(r => r.jobLogId!).filter(Boolean)
}

const handleViewDetail = (row: JobLog) => {
  currentLog.value = row
  detailDialogVisible.value = true
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(t('jobLog.confirmBatchDelete', { count: selectedIds.value.length }), t('common.confirm'))
    await jobApi.deleteLog(selectedIds.value)
    ElMessage.success(t('jobLog.deleteSuccess'))
    loadData()
  } catch (error: unknown) {
    if (error !== 'cancel') {
      ElMessage.error(t('jobLog.deleteFail'))
    }
  }
}

const handleCleanAll = async () => {
  try {
    await ElMessageBox.confirm(t('jobLog.confirmClearAll'), t('common.confirm'))
    await jobApi.cleanLog()
    ElMessage.success(t('jobLog.clearSuccess'))
    loadData()
  } catch (error: unknown) {
    if (error !== 'cancel') {
      ElMessage.error(t('jobLog.clearFail'))
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.job-log-container {
  animation: fadeIn 0.3s ease-out;
}

.search-card {
  margin-bottom: 16px;
  border-radius: 12px;
}

.search-form :deep(.el-form-item) {
  margin-bottom: 12px;
}

.search-form :deep(.el-input) {
  width: 150px;
}

.search-form :deep(.el-select) {
  width: 120px;
}

.table-card {
  border-radius: 12px;
  overflow: hidden;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.table-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.exception-content {
  background: #f5f7fa;
  padding: 8px;
  border-radius: 4px;
  font-size: 12px;
  max-height: 200px;
  overflow: auto;
  white-space: pre-wrap;
  word-break: break-all;
  margin: 0;
  color: #f56c6c;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>

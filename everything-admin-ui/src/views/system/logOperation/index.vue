<template>
  <div class="log-operation-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="queryForm" class="search-form">
        <el-form-item :label="$t('logOperation.username')">
          <el-input v-model="queryForm.username" :placeholder="$t('logOperation.usernamePlaceholder')" clearable />
        </el-form-item>
        <el-form-item :label="$t('logOperation.operation')">
          <el-input v-model="queryForm.operation" :placeholder="$t('logOperation.operationPlaceholder')" clearable />
        </el-form-item>
        <el-form-item :label="$t('logOperation.status')">
          <el-select v-model="queryForm.status" :placeholder="$t('logOperation.statusPlaceholder')" clearable>
            <el-option :label="$t('logOperation.success')" :value="1" />
            <el-option :label="$t('logOperation.fail')" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon> {{ $t('common.search') }}
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon> {{ $t('common.reset') }}
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="table-header">
          <span class="table-title">{{ $t('logOperation.title') }}</span>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="username" :label="$t('logOperation.username')" min-width="100" />
        <el-table-column prop="operation" :label="$t('logOperation.operation')" min-width="120" show-overflow-tooltip />
        <el-table-column prop="method" :label="$t('logOperation.method')" min-width="150" show-overflow-tooltip />
        <el-table-column prop="requestUrl" :label="$t('logOperation.requestUrl')" min-width="180" show-overflow-tooltip />
        <el-table-column prop="requestMethod" :label="$t('logOperation.requestMethod')" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small">{{ row.requestMethod }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ip" :label="$t('logOperation.ip')" min-width="130" />
        <el-table-column prop="status" :label="$t('logOperation.status')" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? $t('logOperation.success') : $t('logOperation.fail') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="errorMsg" :label="$t('logOperation.errorMsg')" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.errorMsg">{{ row.errorMsg }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="operationTime" :label="$t('logOperation.operationTime')" min-width="180">
          <template #default="{ row }">{{ formatDate(row.operationTime) }}</template>
        </el-table-column>
        <el-table-column :label="$t('common.action')" width="80" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewDetail(row)">{{ $t('common.detail') }}</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        class="pagination"
        :current-page="pagination.pageNum"
        :page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" :title="$t('logOperation.detailTitle')" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item :label="$t('logOperation.username')">{{ currentLog?.username }}</el-descriptions-item>
        <el-descriptions-item :label="$t('logOperation.operation')">{{ currentLog?.operation }}</el-descriptions-item>
        <el-descriptions-item :label="$t('logOperation.method')">{{ currentLog?.method }}</el-descriptions-item>
        <el-descriptions-item :label="$t('logOperation.requestMethod')">
          <el-tag size="small">{{ currentLog?.requestMethod }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item :label="$t('logOperation.requestUrl')" :span="2">{{ currentLog?.requestUrl }}</el-descriptions-item>
        <el-descriptions-item :label="$t('logOperation.ip')">{{ currentLog?.ip }}</el-descriptions-item>
        <el-descriptions-item :label="$t('logOperation.location')">{{ currentLog?.location || '-' }}</el-descriptions-item>
        <el-descriptions-item :label="$t('logOperation.status')">
          <el-tag :type="currentLog?.status === 1 ? 'success' : 'danger'" size="small">
            {{ currentLog?.status === 1 ? $t('logOperation.success') : $t('logOperation.fail') }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item :label="$t('logOperation.operationTime')">{{ formatDate(currentLog?.operationTime) }}</el-descriptions-item>
        <el-descriptions-item :label="$t('logOperation.requestParams')" :span="2">
          <pre class="json-content">{{ formatJson(currentLog?.requestParams) }}</pre>
        </el-descriptions-item>
        <el-descriptions-item :label="$t('logOperation.responseData')" :span="2">
          <pre class="json-content">{{ formatJson(currentLog?.responseData) }}</pre>
        </el-descriptions-item>
        <el-descriptions-item v-if="currentLog?.errorMsg" :label="$t('logOperation.errorMsg')" :span="2">
          <span class="error-msg">{{ currentLog?.errorMsg }}</span>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { logOperationApi, type LogOperation } from '@/api/modules/logOperation'
import { Search, Refresh } from '@element-plus/icons-vue'

const { t } = useI18n()
const loading = ref(false)
const tableData = ref<LogOperation[]>([])
const detailDialogVisible = ref(false)
const currentLog = ref<LogOperation | null>(null)
const queryForm = reactive({
  username: '',
  operation: '',
  status: undefined as number | undefined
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
    const res = await logOperationApi.page({
      ...queryForm,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    })
    if (res.data) {
      tableData.value = res.data.records
      pagination.total = res.data.total
    }
  } catch (error) {
    console.error(t('online.loadDataFail'), error)
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  queryForm.username = ''
  queryForm.operation = ''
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

const handleViewDetail = (row: LogOperation) => {
  currentLog.value = row
  detailDialogVisible.value = true
}

const formatJson = (str: string | undefined) => {
  if (!str) return '-'
  try {
    return JSON.stringify(JSON.parse(str), null, 2)
  } catch {
    return str
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.log-operation-container {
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

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.json-content {
  background: #f5f7fa;
  padding: 8px;
  border-radius: 4px;
  font-size: 12px;
  max-height: 200px;
  overflow: auto;
  white-space: pre-wrap;
  word-break: break-all;
  margin: 0;
}

.error-msg {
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

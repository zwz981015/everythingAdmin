<template>
  <div class="log-login-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="queryForm" class="search-form">
        <el-form-item :label="$t('logLogin.username')">
          <el-input v-model="queryForm.username" :placeholder="$t('logLogin.usernamePlaceholder')" clearable />
        </el-form-item>
        <el-form-item :label="$t('logLogin.status')">
          <el-select v-model="queryForm.status" :placeholder="$t('logLogin.statusPlaceholder')" clearable>
            <el-option :label="$t('logLogin.success')" value="1" />
            <el-option :label="$t('logLogin.fail')" value="0" />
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
          <span class="table-title">{{ $t('logLogin.title') }}</span>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="username" :label="$t('logLogin.username')" min-width="120" />
        <el-table-column prop="ip" :label="$t('logLogin.loginIp')" min-width="130" />
        <el-table-column prop="location" :label="$t('logLogin.loginLocation')" min-width="130" show-overflow-tooltip />
        <el-table-column prop="device" :label="$t('logLogin.device')" width="100" />
        <el-table-column prop="status" :label="$t('logLogin.status')" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? $t('logLogin.success') : $t('logLogin.fail') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="errorMsg" :label="$t('logLogin.errorMsg')" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.errorMsg">{{ row.errorMsg }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="loginTime" :label="$t('logLogin.loginTime')" min-width="180">
          <template #default="{ row }">{{ formatDate(row.loginTime) }}</template>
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

    <el-dialog v-model="detailDialogVisible" :title="$t('logLogin.detailTitle')" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item :label="$t('logLogin.username')">{{ currentLog?.username }}</el-descriptions-item>
        <el-descriptions-item :label="$t('logLogin.status')">
          <el-tag :type="currentLog?.status === 1 ? 'success' : 'danger'" size="small">
            {{ currentLog?.status === 1 ? $t('logLogin.success') : $t('logLogin.fail') }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item :label="$t('logLogin.loginIp')">{{ currentLog?.ip }}</el-descriptions-item>
        <el-descriptions-item :label="$t('logLogin.loginLocation')">{{ currentLog?.location || '-' }}</el-descriptions-item>
        <el-descriptions-item :label="$t('logLogin.device')">{{ currentLog?.device || '-' }}</el-descriptions-item>
        <el-descriptions-item :label="$t('logLogin.loginTime')">{{ formatDate(currentLog?.loginTime) }}</el-descriptions-item>
        <el-descriptions-item v-if="currentLog?.errorMsg" :label="$t('logLogin.errorMsg')" :span="2">
          <span style="color:#f56c6c">{{ currentLog?.errorMsg }}</span>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { logLoginApi, type LogLogin } from '@/api/modules/logLogin'
import { Search, Refresh } from '@element-plus/icons-vue'

const { t } = useI18n()
const loading = ref(false)
const tableData = ref<LogLogin[]>([])
const detailDialogVisible = ref(false)
const currentLog = ref<LogLogin | null>(null)
const queryForm = reactive({
  username: '',
  status: null as number | null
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
    const res = await logLoginApi.page({
      username: queryForm.username || undefined,
      status: queryForm.status ?? undefined,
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
  queryForm.status = null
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

const handleViewDetail = (row: LogLogin) => {
  currentLog.value = row
  detailDialogVisible.value = true
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.log-login-container {
  animation: fadeIn 0.3s ease-out;
}

.search-card {
  margin-bottom: 16px;
  border-radius: 12px;
}

.search-form :deep(.el-form-item) {
  margin-bottom: 12px;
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

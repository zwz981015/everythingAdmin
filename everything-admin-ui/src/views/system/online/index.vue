<template>
  <div class="online-container">
    <el-card class="search-card" shadow="never">
      <el-form :inline="true">
        <el-form-item :label="$t('online.username')">
          <el-input v-model="username" :placeholder="$t('online.usernamePlaceholder')" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> {{ $t('online.search') }}
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon> {{ $t('online.reset') }}
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="table-header">
          <span class="table-title">{{ $t('online.title') }}</span>
          <span class="online-count">{{ $t('online.onlineCount') }}: {{ pagination.total }} {{ $t('online.person') }}</span>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="username" :label="$t('online.username')" min-width="120" />
        <el-table-column prop="nickname" :label="$t('online.nickname')" min-width="120" />
        <el-table-column prop="deptId" :label="$t('online.dept')" min-width="120">
          <template #default="{ row }">{{ row.deptName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="ip" :label="$t('online.ip')" min-width="140" />
        <el-table-column prop="loginTime" :label="$t('online.loginTime')" min-width="180">
          <template #default="{ row }">{{ formatDate(row.loginTime) }}</template>
        </el-table-column>
        <el-table-column :label="$t('online.action')" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="danger" link @click="handleForceLogout(row)" :loading="row.loading">
              <el-icon><SwitchButton /></el-icon> {{ $t('online.forceLogout') }}
            </el-button>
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, SwitchButton } from '@element-plus/icons-vue'
import request from '@/api/request'

const { t } = useI18n()
const loading = ref(false)
const tableData = ref<any[]>([])
const username = ref('')
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const loadData = async () => {
  loading.value = true
  try {
    const params: any = {}
    if (username.value) params.username = username.value
    const res = await request.get('/system/online/list', { params })
    tableData.value = res.data || []
    // 获取准确的在线人数
    const countRes = await request.get('/system/online/count')
    pagination.total = countRes.data || 0
  } catch (error) {
    ElMessage.error(t('online.loadDataFail'))
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  username.value = ''
  handleSearch()
}

const handleForceLogout = async (row: any) => {
  try {
    await ElMessageBox.confirm(t('online.confirmForceLogout').replace('{username}', row.username), t('common.confirm'), { type: 'warning' })
    row.loading = true
    await request.delete(`/system/online/${row.token}`)
    ElMessage.success(t('online.forceLogoutSuccess'))
    loadData()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(t('online.forceLogoutFail'))
    }
  } finally {
    row.loading = false
  }
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  loadData()
}

const handlePageChange = (page: number) => {
  pagination.pageNum = page
  loadData()
}

const formatDate = (date: string) => {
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

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.online-container {
  animation: fadeIn 0.3s ease-out;
}

.search-card {
  margin-bottom: 16px;
  border-radius: 12px;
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

.online-count {
  font-size: 14px;
  color: #67c23a;
  font-weight: 500;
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

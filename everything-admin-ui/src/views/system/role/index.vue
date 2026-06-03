<template>
  <div class="role-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="queryForm" class="search-form">
        <el-form-item :label="$t('role.name')">
          <el-input v-model="queryForm.name" :placeholder="$t('role.name')" clearable />
        </el-form-item>
        <el-form-item :label="$t('role.code')">
          <el-input v-model="queryForm.code" :placeholder="$t('role.code')" clearable />
        </el-form-item>
        <el-form-item :label="$t('common.status')">
          <el-select v-model="queryForm.status" :placeholder="$t('common.status')" clearable>
            <el-option :label="$t('common.normal')" :value="1" />
            <el-option :label="$t('common.disable')" :value="0" />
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
          <span class="table-title">{{ $t('role.title') }}</span>
          <div class="header-actions">
            <ExportButton api-url="/export/roles" filename="角色列表" :label="$t('common.export')" />
            <el-button type="danger" v-permission="'system:role:delete'" :disabled="!selectedIds.length" @click="handleBatchDelete">
              <el-icon><Delete /></el-icon> {{ $t('common.delete') }}
            </el-button>
            <el-button type="primary" v-permission="'system:role:add'" @click="handleAdd">
              <el-icon><Plus /></el-icon> {{ $t('common.add') }}
            </el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" :label="$t('role.name')" min-width="120" />
        <el-table-column prop="code" :label="$t('role.code')" min-width="120" />
        <el-table-column prop="description" :label="$t('role.description')" show-overflow-tooltip min-width="200" />
        <el-table-column prop="sort" :label="$t('menu.sort')" width="80" align="center" />
        <el-table-column prop="status" :label="$t('common.status')" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" :label="$t('common.createTime')" min-width="180">
	          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
	        </el-table-column>
        <el-table-column :label="$t('common.action')" width="200" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button link type="primary" v-permission="'system:role:edit'" @click="handleEdit(row)">
                <el-icon><Edit /></el-icon> {{ $t('common.edit') }}
              </el-button>
              <el-button link type="warning" v-permission="'system:role:edit'" @click="handlePermission(row)">
                <el-icon><Key /></el-icon> {{ $t('role.permissions') }}
              </el-button>
              <el-button link type="danger" v-permission="'system:role:delete'" @click="handleDelete(row)">
                <el-icon><Delete /></el-icon> {{ $t('common.delete') }}
              </el-button>
            </div>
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

    <!-- 角色表单弹窗 -->
    <RoleModal ref="roleModalRef" @refresh="loadData" />
    <!-- 权限分配弹窗 -->
    <PermissionModal ref="permissionModalRef" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { roleApi } from '@/api/modules'
import type { Role } from '@/api/types'
import RoleModal from './components/RoleModal.vue'
import PermissionModal from './components/PermissionModal.vue'
import { Search, Refresh, Plus, Edit, Key, Delete } from '@element-plus/icons-vue'
import ExportButton from '@/components/ExportButton.vue'

const loading = ref(false)
const tableData = ref<Role[]>([])
const queryForm = reactive({
  name: '',
  code: '',
  status: undefined
})
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})
const { t } = useI18n()
const roleModalRef = ref()
const permissionModalRef = ref()
const selectedIds = ref<number[]>([])

const loadData = async () => {
  loading.value = true
  try {
    const res = await roleApi.page({
      ...queryForm,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error(t('common.loadDataFail'))
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  queryForm.name = ''
  queryForm.code = ''
  queryForm.status = undefined
  handleQuery()
}

const handleAdd = () => {
  roleModalRef.value.open()
}

const handleEdit = (row: Role) => {
  roleModalRef.value.open(row.id)
}

const handleDelete = async (row: Role) => {
  try {
    await ElMessageBox.confirm(t('role.confirmDelete'), t('role.confirmTitle'), { type: 'warning' })
    await roleApi.delete(row.id!)
    ElMessage.success(t('common.deleteSuccess'))
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(t('common.deleteFail'))
    }
  }
}

const handlePermission = (row: Role) => {
  permissionModalRef.value.open(row.id, row.name)
}

const handleSelectionChange = (selection: Role[]) => {
  selectedIds.value = selection.map(item => item.id!).filter(Boolean)
}

const handleStatusChange = async (row: Role) => {
  try {
    await roleApi.toggleStatus(row.id!, { status: row.status })
    ElMessage.success(row.status === 1 ? t('role.enabled') : t('role.disabled'))
  } catch (err: any) {
    row.status = row.status === 1 ? 0 : 1
    ElMessage.error(t('role.toggleStatusFailed'))
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(t('role.confirmBatchDelete', { count: selectedIds.value.length }), t('role.confirmTitle'), { type: 'warning' })
    await roleApi.batchDelete(selectedIds.value)
    ElMessage.success(t('role.batchDeleteSuccess'))
    selectedIds.value = []
    loadData()
  } catch (err: any) {
    if (err !== 'cancel') {
      ElMessage.error(t('role.batchDeleteFailed'))
    }
  }
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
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

const handlePageChange = (page: number) => {
  pagination.pageNum = page
  loadData()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.role-container {
  animation: fadeIn 0.3s ease-out;
}

.search-card {
  margin-bottom: 16px;
  border-radius: 12px;
}

.search-form :deep(.el-form-item) {
  margin-bottom: 0;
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

.header-actions {
  display: flex;
  gap: 8px;
}

.action-buttons {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}

.action-buttons .el-button {
  padding: 4px 8px;
  font-size: 13px;
}

.action-buttons .el-button .el-icon {
  margin-right: 2px;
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

<template>
  <div class="user-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="queryForm" class="search-form">
        <el-form-item :label="$t('user.username')">
          <el-input v-model="queryForm.username" :placeholder="$t('user.username')" clearable />
        </el-form-item>
        <el-form-item :label="$t('user.nickname')">
          <el-input v-model="queryForm.nickname" :placeholder="$t('user.nickname')" clearable />
        </el-form-item>
        <el-form-item :label="$t('user.status')">
          <el-select v-model="queryForm.status" :placeholder="$t('user.status')" clearable>
            <el-option :label="$t('common.normal')" :value="1" />
            <el-option :label="$t('common.disable')" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('user.gender')">
          <el-select v-model="queryForm.gender" :placeholder="$t('user.gender')" clearable>
            <el-option v-for="item in genderOptions" :key="item.value" :label="item.label" :value="item.value" />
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
          <span class="table-title">{{ $t('user.title') }}</span>
          <div class="header-actions">
            <el-button type="success" @click="handleImport">
              <el-icon><Upload /></el-icon> {{ $t('common.import') }}
            </el-button>
            <el-button type="warning" @click="handleExport">
              <el-icon><Download /></el-icon> {{ $t('common.export') }}
            </el-button>
            <el-button type="danger" v-permission="'user:delete'" :disabled="!selectedIds.length" @click="handleBatchDelete">
              <el-icon><Delete /></el-icon> {{ $t('common.delete') }}
            </el-button>
            <el-button type="primary" v-permission="'user:add'" @click="handleAdd">
              <el-icon><Plus /></el-icon> {{ $t('common.add') }}
            </el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" :label="$t('user.username')" min-width="120" />
        <el-table-column prop="nickname" :label="$t('user.nickname')" min-width="120" />
        <el-table-column prop="deptName" :label="$t('user.dept')" min-width="120" />
        <el-table-column prop="email" :label="$t('user.email')" min-width="180" />
        <el-table-column prop="phone" :label="$t('user.phone')" min-width="130" />
        <el-table-column prop="gender" :label="$t('user.gender')" width="80" align="center">
          <template #default="{ row }">
            <span>{{ row.gender || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" :label="$t('user.status')" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" :label="$t('user.createTime')" min-width="180">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column :label="$t('common.action')" width="260" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button link type="primary" @click="handleEdit(row)">
                <el-icon><Edit /></el-icon> {{ $t('common.edit') }}
              </el-button>
              <el-button link type="warning" @click="handleRoles(row)">
                <el-icon><Key /></el-icon> {{ $t('role.permissions') }}
              </el-button>
              <el-button link type="info" @click="handleResetPwd(row)">
                <el-icon><Lock /></el-icon> {{ $t('common.reset') }}
              </el-button>
              <el-button link type="danger" v-permission="'user:delete'" @click="handleDelete(row)">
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

    <!-- 用户表单弹窗 -->
    <UserModal ref="userModalRef" @refresh="loadData" />
    <!-- 导入弹窗 -->
    <el-dialog v-model="importDialogVisible" :title="$t('common.import') + ' ' + $t('user.title')" width="500px" destroy-on-close>
      <el-upload
        ref="uploadRef"
        :auto-upload="false"
        :limit="1"
        accept=".xlsx,.xls"
        :on-change="handleFileChange"
        drag
      >
        <el-icon><Upload /></el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip">只能上传xlsx/xls文件</div>
        </template>
      </el-upload>
      <template #footer>
        <el-button @click="importDialogVisible = false">{{ $t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="importLoading" @click="handleImportSubmit">{{ $t('common.confirm') }}</el-button>
      </template>
    </el-dialog>
    <!-- 角色分配弹窗 -->
    <el-dialog v-model="rolesDialogVisible" :title="$t('role.permissions')" width="500px" destroy-on-close>
      <el-checkbox-group v-model="selectedRoleIds" class="role-checkboxes">
        <el-checkbox v-for="role in allRoles" :key="role.id" :label="role.id">
          {{ role.name }}
        </el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="rolesDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAssignRoles">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { userApi, roleApi } from '@/api/modules'
import request from '@/api/request'
import type { User, Role } from '@/api/types'
import UserModal from './components/UserModal.vue'
import { Search, Refresh, Plus, Edit, Key, Lock, Delete, Upload, Download } from '@element-plus/icons-vue'

const loading = ref(false)
const tableData = ref<User[]>([])
const genderOptions = ref<{ label: string; value: string }[]>([])
const queryForm = reactive({
  username: '',
  nickname: '',
  status: undefined,
  gender: undefined
})
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})
const userModalRef = ref()
const rolesDialogVisible = ref(false)
const currentUserId = ref<number>()
const allRoles = ref<Role[]>([])
const selectedRoleIds = ref<number[]>([])
const selectedIds = ref<number[]>([])
const importDialogVisible = ref(false)
const importLoading = ref(false)
const uploadRef = ref()
const importFile = ref<File | null>(null)

const loadData = async () => {
  loading.value = true
  try {
    const params: any = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    if (queryForm.username) params.username = queryForm.username
    if (queryForm.nickname) params.nickname = queryForm.nickname
    if (queryForm.status !== undefined) params.status = queryForm.status
    if (queryForm.gender) params.gender = queryForm.gender
    const res = await userApi.page(params)
    tableData.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

const loadRoles = async () => {
  try {
    const res = await roleApi.page({ pageNum: 1, pageSize: 100 })
    allRoles.value = res.data.records
  } catch (error) {
    console.error('加载角色失败:', error)
  }
}

const loadGenderOptions = async () => {
  try {
    const res = await request.get('/system/dict/items/sys_gender')
    genderOptions.value = (res.data || []).map((item: any) => ({
      label: item.label,
      value: item.value
    }))
  } catch (error) {
    console.error('加载性别选项失败:', error)
  }
}

const handleQuery = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  queryForm.username = ''
  queryForm.nickname = ''
  queryForm.status = undefined
  queryForm.gender = undefined
  handleQuery()
}

const handleAdd = () => {
  userModalRef.value.open()
}

const handleEdit = (row: User) => {
  userModalRef.value.open(row.id)
}

const handleDelete = async (row: User) => {
  try {
    await ElMessageBox.confirm('确认删除该用户吗？', '提示', { type: 'warning' })
    await userApi.delete(row.id!)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleRoles = async (row: User) => {
  currentUserId.value = row.id
  selectedRoleIds.value = []
  await loadRoles()
  try {
    selectedRoleIds.value = (await userApi.getRoleIds(row.id!)).data
  } catch (error) {
    console.error('获取用户角色失败:', error)
  }
  rolesDialogVisible.value = true
}

const handleAssignRoles = async () => {
  try {
    await userApi.assignRoles(currentUserId.value!, selectedRoleIds.value)
    ElMessage.success('角色分配成功')
    rolesDialogVisible.value = false
  } catch (error) {
    console.error('角色分配失败:', error)
  }
}

const handleResetPwd = async (row: User) => {
  try {
    await ElMessageBox.confirm('确认重置该用户密码吗？', '提示', { type: 'warning' })
    const res = await userApi.resetPassword(row.id!)
    ElMessage.success(`密码已重置为: ${res.data}`)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('重置密码失败:', error)
    }
  }
}

const handleSelectionChange = (selection: User[]) => {
  selectedIds.value = selection.map(item => item.id!).filter(Boolean)
}

const handleStatusChange = async (row: User) => {
  try {
    await userApi.toggleStatus(row.id!, { status: row.status })
    ElMessage.success(row.status === 1 ? '已启用' : '已禁用')
  } catch (error) {
    // 回滚状态
    row.status = row.status === 1 ? 0 : 1
    console.error('状态切换失败:', error)
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确认删除选中的 ${selectedIds.value.length} 个用户吗？`, '提示', { type: 'warning' })
    await userApi.batchDelete(selectedIds.value)
    ElMessage.success('批量删除成功')
    selectedIds.value = []
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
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

const handleExport = async () => {
  try {
    const res = await userApi.exportUsers()
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `用户列表_${Date.now()}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error: any) {
    if (error.message !== '请求失败') {
      console.error('导出失败:', error)
      ElMessage.error('导出失败')
    }
  }
}

const handleImport = () => {
  importFile.value = null
  importDialogVisible.value = true
}

const handleFileChange = (file: any) => {
  importFile.value = file.raw
}

const handleImportSubmit = async () => {
  if (!importFile.value) {
    ElMessage.warning('请选择文件')
    return
  }
  importLoading.value = true
  try {
    const result = await userApi.importUsers(importFile.value)
    if (result.data.success) {
      ElMessage.success(result.data.message)
    } else {
      ElMessage.warning(result.data.message)
      if (result.data.errors && result.data.errors.length > 0) {
        console.error('导入错误:', result.data.errors)
      }
    }
    importDialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('导入失败:', error)
    ElMessage.error('导入失败')
  } finally {
    importLoading.value = false
  }
}

onMounted(() => {
  loadData()
  loadRoles()
  loadGenderOptions()
})
</script>

<style scoped>
.user-container {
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

.header-actions {
  display: flex;
  gap: 8px;
}

.table-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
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

.role-checkboxes {
  display: flex;
  flex-direction: column;
  gap: 12px;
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

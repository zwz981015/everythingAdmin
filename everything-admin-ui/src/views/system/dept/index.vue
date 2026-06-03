<template>
  <div class="dept-container">
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="table-header">
          <span class="table-title">{{ $t('dept.title') }}</span>
          <div class="header-actions">
            <ExportButton api-url="/export/depts" filename="部门列表" :label="$t('common.export')" />
            <el-button type="primary" v-permission="'system:dept:add'" @click="handleAdd(null)">
              <el-icon><Plus /></el-icon> {{ $t('common.add') }}
            </el-button>
          </div>
        </div>
      </template>
      <el-table v-loading="loading" :data="tableData" row-key="id" default-expand-all :tree-props="{ children: 'children' }" stripe>
        <el-table-column prop="name" :label="$t('dept.name')" min-width="150" />
        <el-table-column prop="code" :label="$t('dept.code')" min-width="150" />
        <el-table-column prop="leaderName" :label="$t('dept.leader')" min-width="120" align="center" />
        <el-table-column prop="phone" :label="$t('dept.phone')" min-width="150" />
        <el-table-column prop="email" :label="$t('dept.email')" min-width="200" show-overflow-tooltip />
        <el-table-column prop="sort" :label="$t('dept.sort')" width="80" align="center" />
        <el-table-column prop="status" :label="$t('common.status')" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? $t('common.normal') : $t('common.disable') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="$t('common.action')" width="220" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button link type="primary" v-permission="'system:dept:add'" @click="handleAdd(row)">
                <el-icon><Plus /></el-icon> {{ $t('common.add') }}
              </el-button>
              <el-button link type="primary" v-permission="'system:dept:edit'" @click="handleEdit(row)">
                <el-icon><Edit /></el-icon> {{ $t('common.edit') }}
              </el-button>
              <el-button link type="danger" v-permission="'system:dept:delete'" @click="handleDelete(row)">
                <el-icon><Delete /></el-icon> {{ $t('common.delete') }}
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

        <DeptModal ref="deptModalRef" @refresh="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { Dept } from '@/api/types'
import { deptApi } from '@/api/modules'
import DeptModal from './components/DeptModal.vue'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import ExportButton from '@/components/ExportButton.vue'

const tableData = ref<Dept[]>([])
const deptModalRef = ref()
const loading = ref(false)

const loadData = async () => {
  loading.value = true
  try {
    const res = await deptApi.tree()
    tableData.value = res.data || []
  } catch (e) {
    console.error('加载部门数据失败', e)
  } finally {
    loading.value = false
  }
}

const handleAdd = (parent: Dept | null) => {
  deptModalRef.value.open(null, parent?.id)
}

const handleEdit = (row: Dept) => {
  deptModalRef.value.open(row.id)
}

const handleDelete = async (row: Dept) => {
  if (!row.id) return
  try {
    await ElMessageBox.confirm(`确认删除部门"${row.name}"吗？`, '提示', { type: 'warning' })
    await deptApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dept-container {
  animation: fadeIn 0.3s ease-out;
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
}

.action-buttons .el-button {
  padding: 4px 8px;
  font-size: 13px;
}

.action-buttons .el-button .el-icon {
  margin-right: 2px;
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

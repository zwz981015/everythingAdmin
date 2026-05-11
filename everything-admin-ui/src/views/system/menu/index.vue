<template>
  <div class="menu-container">
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="table-header">
          <span class="table-title">{{ $t('menu.title') }}</span>
          <el-button type="primary" @click="handleAdd(null)">
            <el-icon><Plus /></el-icon> {{ $t('common.add') }}
          </el-button>
        </div>
      </template>
      <el-table :data="tableData" row-key="id" default-expand-all :tree-props="{ children: 'children' }" stripe class="menu-table">
        <el-table-column prop="name" :label="$t('menu.name')" min-width="150" />
        <el-table-column prop="code" :label="$t('menu.code')" min-width="150" />
        <el-table-column prop="type" :label="$t('menu.type')" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.type === 'M'" type="success" size="small">{{ $t('menu.directory') }}</el-tag>
            <el-tag v-else-if="row.type === 'C'" type="primary" size="small">{{ $t('menu.menu') }}</el-tag>
            <el-tag v-else type="warning" size="small">{{ $t('menu.button') }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" :label="$t('menu.path')" min-width="150" />
        <el-table-column prop="component" :label="$t('menu.component')" min-width="200" show-overflow-tooltip />
        <el-table-column prop="icon" :label="$t('menu.icon')" width="80" align="center">
          <template #default="{ row }">
            <el-icon size="18" v-if="row.icon"><component :is="getIconComponent(row.icon)" /></el-icon>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="sort" :label="$t('menu.sort')" width="80" align="center" />
        <el-table-column prop="status" :label="$t('common.status')" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? $t('common.normal') : $t('common.disable') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="$t('common.action')" width="120" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button link type="primary" size="small" @click="handleAdd(row)" :title="$t('common.add')">
                <el-icon><Plus /></el-icon>
              </el-button>
              <el-button link type="primary" size="small" @click="handleEdit(row)" :title="$t('common.edit')">
                <el-icon><Edit /></el-icon>
              </el-button>
              <el-button link type="danger" size="small" @click="handleDelete(row)" :title="$t('common.delete')">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 菜单表单弹窗 -->
    <MenuModal ref="menuModalRef" @refresh="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { menuApi } from '@/api/modules'
import type { MenuTreeNode } from '@/api/types'
import MenuModal from './components/MenuModal.vue'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

const loading = ref(false)
const tableData = ref<MenuTreeNode[]>([])
const menuModalRef = ref()

const getIconComponent = (iconName: string) => {
  if (!iconName) return ElementPlusIconsVue.Setting
  return (ElementPlusIconsVue as any)[iconName] || ElementPlusIconsVue.Setting
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await menuApi.tree()
    tableData.value = res.data
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

const handleAdd = (parent: MenuTreeNode | null) => {
  menuModalRef.value.open(null, parent?.id)
}

const handleEdit = (row: MenuTreeNode) => {
  menuModalRef.value.open(row.id)
}

const handleDelete = async (row: MenuTreeNode) => {
  try {
    await ElMessageBox.confirm('确认删除该菜单吗？', '提示', { type: 'warning' })
    await menuApi.delete(row.id)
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
.menu-container {
  animation: fadeIn 0.3s ease-out;
}

.table-card {
  border-radius: 12px;
  overflow: hidden;
}

.menu-table {
  width: 100%;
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

.icon-text {
  font-size: 12px;
  color: #666;
}

.action-buttons {
  display: flex;
  gap: 4px;
  align-items: center;
}

.action-buttons .el-button {
  padding: 4px;
  min-height: auto;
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

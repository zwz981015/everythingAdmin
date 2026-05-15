<template>
  <div class="config-container">
    <el-card class="search-card" shadow="never">
      <el-form :inline="true">
        <el-form-item :label="$t('config.name')">
          <el-input v-model="queryParams.name" :placeholder="$t('config.namePlaceholder')" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item :label="$t('config.key')">
          <el-input v-model="queryParams.configKey" :placeholder="$t('config.configKeyPlaceholder')" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item :label="$t('config.type')">
          <el-select v-model="queryParams.type" :placeholder="$t('common.pleaseSelect')" clearable style="width: 120px">
            <el-option :label="$t('config.system')" value="system" />
            <el-option :label="$t('config.custom')" value="custom" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> {{ $t('common.search') }}
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon> {{ $t('common.reset') }}
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="table-header">
          <span class="table-title">{{ $t('config.listTitle') }}</span>
          <div class="header-actions">
            <ExportButton api-url="/export/configs" filename="系统配置" :label="$t('common.export')" />
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon> {{ $t('common.add') }}
            </el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="description" :label="$t('config.description')" min-width="150" />
        <el-table-column prop="configKey" :label="$t('config.key')" min-width="180" show-overflow-tooltip />
        <el-table-column prop="configValue" :label="$t('config.value')" min-width="200" show-overflow-tooltip />
        <el-table-column prop="configGroup" :label="$t('config.group')" width="100" align="center">
          <template #default="{ row }">
            <el-tag type="primary" size="small">{{ row.configGroup }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="configType" :label="$t('config.typeLabel')" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.configType === 'string' ? 'success' : row.configType === 'number' ? 'warning' : 'info'" size="small">
              {{ row.configType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" :label="$t('common.status')" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? $t('common.normal') : $t('common.disable') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" :label="$t('common.updateTime')" width="170">
          <template #default="{ row }">{{ formatDate(row.update_time) }}</template>
        </el-table-column>
        <el-table-column :label="$t('common.action')" width="120" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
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

    <ConfigModal ref="configModalRef" @refresh="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import { configApi } from '@/api/modules'
import ConfigModal from './components/ConfigModal.vue'
import ExportButton from '@/components/ExportButton.vue'

const { t } = useI18n()
const loading = ref(false)
const tableData = ref<any[]>([])
const configModalRef = ref()
const queryParams = reactive({
  name: '',
  configKey: '',
  type: ''
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await configApi.list(queryParams)
    tableData.value = res.data || []
  } catch (error) {
    ElMessage.error(t('online.loadDataFail'))
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  loadData()
}

const handleReset = () => {
  queryParams.name = ''
  queryParams.configKey = ''
  queryParams.type = ''
  loadData()
}

const handleAdd = () => {
  configModalRef.value.open()
}

const handleEdit = (row: any) => {
  configModalRef.value.open(row.id)
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm(t('config.confirmDelete').replace('{name}', row.name), t('common.confirm'))
    await configApi.delete(row.id)
    ElMessage.success(t('common.deleteSuccess'))
    loadData()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(t('common.deleteFail'))
    }
  }
}

const formatDate = (date: string) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.config-container {
  animation: fadeIn 0.3s ease-out;
}

.search-card {
  margin-bottom: 16px;
  border-radius: 12px;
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

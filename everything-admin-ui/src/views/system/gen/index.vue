<template>
  <div class="gen-container">
    <el-card class="search-card" shadow="never">
      <el-form :inline="true">
        <el-form-item :label="t('gen.tableName')">
          <el-input v-model="queryParams.tableName" :placeholder="t('gen.tableNamePlaceholder')" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item :label="t('gen.tableComment')">
          <el-input v-model="queryParams.tableComment" :placeholder="t('gen.tableCommentPlaceholder')" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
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
          <span class="table-title">{{ t('gen.title') }}</span>
          <div>
            <el-button type="primary" @click="handleImport">
              <el-icon><Download /></el-icon> {{ t('gen.importTable') }}
            </el-button>
            <el-button type="danger" :disabled="!selectedIds.length" @click="handleBatchDelete">
              <el-icon><Delete /></el-icon> {{ t('gen.batchDelete') }}
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="tableId" :label="t('gen.tableId')" width="80" align="center" />
        <el-table-column prop="tableName" :label="t('gen.tableName')" min-width="150" show-overflow-tooltip />
        <el-table-column prop="tableComment" :label="t('gen.tableComment')" min-width="150" show-overflow-tooltip />
        <el-table-column prop="className" :label="t('gen.className')" min-width="150" show-overflow-tooltip />
        <el-table-column prop="createTime" :label="t('gen.createTime')" width="170" :formatter="formatTime" />
        <el-table-column prop="updateTime" :label="t('gen.updateTime')" width="170" :formatter="formatTime" />
        <el-table-column :label="t('gen.action')" width="200" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-tooltip :content="t('gen.preview')" placement="top">
                <el-button link type="primary" size="small" @click="handlePreview(row)">
                  <el-icon><View /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip :content="t('gen.edit')" placement="top">
                <el-button link type="primary" size="small" @click="handleEdit(row)">
                  <el-icon><Edit /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip :content="t('gen.sync')" placement="top">
                <el-button link type="primary" size="small" @click="handleSync(row)">
                  <el-icon><Refresh /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip :content="t('gen.generate')" placement="top">
                <el-button link type="success" size="small" @click="handleGenerate(row)">
                  <el-icon><Download /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip :content="t('gen.delete')" placement="top">
                <el-button link type="danger" size="small" @click="handleDelete(row)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <el-dialog v-model="importVisible" :title="t('gen.importTitle')" width="800px" destroy-on-close>
      <el-form :inline="true" style="margin-bottom: 16px">
        <el-form-item :label="t('gen.tableName')">
          <el-input v-model="importQuery.tableName" :placeholder="t('gen.tableNamePlaceholder')" clearable />
        </el-form-item>
        <el-form-item :label="t('gen.tableComment')">
          <el-input v-model="importQuery.tableComment" :placeholder="t('gen.tableCommentPlaceholder')" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadDbTables">{{ t('common.search') }}</el-button>
          <el-button @click="importQuery.tableName = ''; importQuery.tableComment = ''; loadDbTables()">{{ t('common.reset') }}</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="dbTableData" v-loading="importLoading" stripe @selection-change="handleImportSelectionChange" max-height="400">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="tableName" :label="t('gen.tableName')" min-width="200" show-overflow-tooltip />
        <el-table-column prop="tableComment" :label="t('gen.tableComment')" min-width="200" show-overflow-tooltip />
      </el-table>
      <template #footer>
        <el-button @click="importVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" :disabled="!importSelected.length" @click="handleImportConfirm">{{ t('gen.confirmImport') }}</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="previewVisible" :title="t('gen.codePreview')" width="80%" destroy-on-close>
      <el-tabs v-model="previewActiveTab">
        <el-tab-pane v-for="(_, key) in previewData" :key="key" :label="key" :name="key">
          <div class="code-preview">
            <el-button class="copy-btn" type="primary" size="small" @click="handleCopy(previewData[key])">
              {{ t('gen.copy') }}
            </el-button>
            <pre><code>{{ previewData[key] }}</code></pre>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>

    <GenModal ref="genModalRef" @refresh="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Edit, Delete, View, Download } from '@element-plus/icons-vue'
import { genApi } from '@/api/modules'
import type { GenTable } from '@/api/types'
import GenModal from './components/GenModal.vue'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()

const loading = ref(false)
const tableData = ref<GenTable[]>([])
const total = ref(0)
const selectedIds = ref<number[]>([])

const formatTime = (_row: GenTable, _col: unknown, cellValue: string | null) => {
  if (!cellValue) return '-'
  return cellValue.replace('T', ' ').replace(/\.\d+([+-]\d{2}:\d{2}|Z)?$/, '')
}

const queryParams = reactive({
  tableName: '',
  tableComment: '',
  pageNum: 1,
  pageSize: 10
})

const importVisible = ref(false)
const importLoading = ref(false)
const dbTableData = ref<GenTable[]>([])
const importSelected = ref<GenTable[]>([])
const importQuery = reactive({
  tableName: '',
  tableComment: ''
})

const previewVisible = ref(false)
const previewActiveTab = ref('')
const previewData = ref<Record<string, string>>({})

const genModalRef = ref<InstanceType<typeof GenModal> | null>(null)

const loadData = async () => {
  loading.value = true
  try {
    const res = await genApi.page(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error(t('gen.loadDataFail'))
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

const handleReset = () => {
  queryParams.tableName = ''
  queryParams.tableComment = ''
  queryParams.pageNum = 1
  loadData()
}

const handleSelectionChange = (rows: GenTable[]) => {
  selectedIds.value = rows.map(r => r.tableId!).filter(Boolean)
}

const handleImport = () => {
  importVisible.value = true
  importSelected.value = []
  loadDbTables()
}

const loadDbTables = async () => {
  importLoading.value = true
  try {
    const res = await genApi.listDbTables(importQuery)
    dbTableData.value = res.data || []
  } catch (error) {
    ElMessage.error(t('gen.loadDbTablesFail'))
  } finally {
    importLoading.value = false
  }
}

const handleImportSelectionChange = (rows: GenTable[]) => {
  importSelected.value = rows
}

const handleImportConfirm = async () => {
  try {
    await genApi.importTables(importSelected.value)
    ElMessage.success(t('gen.importSuccess'))
    importVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error(t('gen.importFail'))
  }
}

const handlePreview = async (row: GenTable) => {
  try {
    const res = await genApi.previewCode(row.tableId!)
    previewData.value = res.data || {}
    const keys = Object.keys(previewData.value)
    previewActiveTab.value = keys.length > 0 ? keys[0] : ''
    previewVisible.value = true
  } catch (error) {
    ElMessage.error(t('gen.previewFail'))
  }
}

const handleEdit = (row: GenTable) => {
  genModalRef.value?.open(row.tableId!)
}

const handleSync = async (row: GenTable) => {
  try {
    await ElMessageBox.confirm(t('gen.confirmSync', { name: row.tableName }), t('common.confirm'))
    await genApi.synchDb(row.tableName!)
    ElMessage.success(t('gen.syncSuccess'))
    loadData()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(t('gen.syncFail'))
    }
  }
}

const handleGenerate = async (row: GenTable) => {
  try {
    const res = await genApi.downloadCode(row.tableName!)
    const blob = res instanceof Blob ? res : new Blob([res], { type: 'application/zip' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `${row.tableName}.zip`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success(t('gen.generateSuccess'))
  } catch (error) {
    ElMessage.error(t('gen.generateFail'))
  }
}

const handleDelete = async (row: GenTable) => {
  try {
    await ElMessageBox.confirm(t('gen.confirmDelete', { name: row.tableName }), t('common.confirm'))
    await genApi.delete([row.tableId!])
    ElMessage.success(t('gen.deleteSuccess'))
    loadData()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(t('gen.deleteFail'))
    }
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(t('gen.confirmBatchDelete', { count: selectedIds.value.length }), t('common.confirm'))
    await genApi.delete(selectedIds.value)
    ElMessage.success(t('gen.deleteSuccess'))
    loadData()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(t('gen.deleteFail'))
    }
  }
}

const handleCopy = (text: string) => {
  navigator.clipboard.writeText(text).then(() => {
    ElMessage.success(t('gen.copySuccess'))
  }).catch(() => {
    ElMessage.error(t('gen.copyFail'))
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.gen-container {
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

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.code-preview {
  position: relative;
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  max-height: 500px;
  overflow: auto;
}

.code-preview .copy-btn {
  position: absolute;
  top: 8px;
  right: 8px;
}

.code-preview pre {
  margin: 0;
  white-space: pre-wrap;
  word-wrap: break-word;
  font-size: 13px;
  line-height: 1.6;
}

.code-preview code {
  font-family: 'Monaco', 'Menlo', 'Consolas', monospace;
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

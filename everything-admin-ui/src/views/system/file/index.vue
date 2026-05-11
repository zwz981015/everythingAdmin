<template>
  <div class="file-container">
    <el-card class="search-card" shadow="never">
      <el-form :inline="true">
        <el-form-item :label="t('file.fileName')">
          <el-input v-model="queryParams.originalName" :placeholder="t('file.fileNamePlaceholder')" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item :label="t('file.fileType')">
          <el-select v-model="queryParams.fileType" :placeholder="t('file.selectFileTypes')" clearable style="width: 140px">
            <el-option :label="t('file.image')" value="jpg" />
            <el-option :label="t('file.png')" value="png" />
            <el-option :label="t('file.pdf')" value="pdf" />
            <el-option :label="t('file.doc')" value="doc" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon> {{ t('common.search') }}</el-button>
          <el-button @click="handleReset"><el-icon><Refresh /></el-icon> {{ t('common.reset') }}</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="table-header">
          <span class="table-title">{{ t('file.title') }}</span>
          <div class="table-actions">
            <el-button type="danger" :disabled="selectedRows.length === 0" @click="handleBatchDelete">
              <el-icon><Delete /></el-icon> {{ t('file.batchDelete') }}{{ selectedRows.length > 0 ? ` (${selectedRows.length})` : '' }}
            </el-button>
            <el-upload :show-file-list="false" :before-upload="handleUpload" accept="*">
              <el-button type="primary"><el-icon><Upload /></el-icon> {{ t('file.uploadFile') }}</el-button>
            </el-upload>
          </div>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column prop="fileId" :label="t('file.id')" width="80" align="center" />
        <el-table-column prop="originalName" :label="t('file.fileName')" min-width="200" show-overflow-tooltip />
        <el-table-column prop="fileType" :label="t('file.type')" width="80" align="center">
          <template #default="{ row }">
            <el-tag size="small">{{ row.fileType?.toUpperCase() || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="t('file.size')" width="100" align="center">
          <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
        </el-table-column>
        <el-table-column prop="mimeType" label="MIME" width="140" show-overflow-tooltip />
        <el-table-column prop="storageType" :label="t('file.storage')" width="80" align="center" />
        <el-table-column prop="createBy" :label="t('file.uploader')" width="100" />
        <el-table-column prop="createTime" :label="t('file.uploadTime')" width="170" :formatter="formatTime" />
        <el-table-column :label="t('common.action')" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handlePreview(row)">{{ t('file.preview') }}</el-button>
            <el-button link type="primary" size="small" @click="handleDownload(row)">{{ t('file.download') }}</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">{{ t('common.delete') }}</el-button>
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

    <el-dialog v-model="previewVisible" :title="t('file.filePreview')" width="800px">
      <img v-if="previewType === 'image' && previewUrl" :src="previewUrl" style="max-width: 100%; max-height: 600px" />
      <iframe v-else-if="previewType === 'pdf' && previewUrl" :src="previewUrl" style="width: 100%; height: 600px; border: none" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Upload, Delete } from '@element-plus/icons-vue'
import { fileApi } from '@/api/modules/file'
import type { SysFile, FileQuery } from '@/api/modules/file'

const { t } = useI18n()

const loading = ref(false)
const tableData = ref<SysFile[]>([])
const total = ref(0)
const previewVisible = ref(false)
const previewUrl = ref('')
const previewType = ref<'image' | 'pdf' | 'other'>('other')
const selectedRows = ref<SysFile[]>([])

const formatTime = (_row: SysFile, _col: unknown, cellValue: string | null) => {
  if (!cellValue) return '-'
  return cellValue.replace('T', ' ').replace(/\.\d+([+-]\d{2}:\d{2}|Z)?$/, '')
}

const formatSize = (bytes: number) => {
  if (!bytes) return '-'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  if (bytes < 1024 * 1024 * 1024) return (bytes / 1024 / 1024).toFixed(1) + ' MB'
  return (bytes / 1024 / 1024 / 1024).toFixed(1) + ' GB'
}

const queryParams = reactive<FileQuery & { pageNum: number; pageSize: number }>({
  originalName: '',
  fileType: '',
  pageNum: 1,
  pageSize: 10
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await fileApi.list(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {
    ElMessage.error(t('file.loadDataFail'))
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { queryParams.pageNum = 1; loadData() }
const handleReset = () => { queryParams.originalName = ''; queryParams.fileType = ''; queryParams.pageNum = 1; loadData() }

const handleSelectionChange = (rows: SysFile[]) => {
  selectedRows.value = rows
}

const handleUpload = async (file: File) => {
  try {
    await fileApi.upload(file)
    ElMessage.success(t('file.uploadSuccess'))
    loadData()
  } catch {
    ElMessage.error(t('file.uploadFail'))
  }
  return false
}

const handlePreview = (row: SysFile) => {
  const imageTypes = ['jpg', 'jpeg', 'png', 'gif', 'webp', 'bmp']
  const fileType = row.fileType?.toLowerCase()
  if (imageTypes.includes(fileType)) {
    previewType.value = 'image'
    previewUrl.value = row.filePath
    previewVisible.value = true
  } else if (fileType === 'pdf') {
    previewType.value = 'pdf'
    previewUrl.value = row.filePath
    previewVisible.value = true
  } else {
    window.open(row.filePath, '_blank')
  }
}

const handleDownload = (row: SysFile) => {
  const link = document.createElement('a')
  link.href = row.filePath
  link.download = row.originalName
  link.click()
}

const handleDelete = async (row: SysFile) => {
  try {
    await ElMessageBox.confirm(t('file.confirmDelete', { name: row.originalName }), t('common.confirm'))
    await fileApi.delete(row.fileId)
    ElMessage.success(t('file.deleteSuccess'))
    loadData()
  } catch (error: unknown) {
    if (error !== 'cancel') ElMessage.error(t('file.deleteFail'))
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(t('file.confirmBatchDelete', { count: selectedRows.value.length }), t('common.confirm'))
    await Promise.all(selectedRows.value.map(row => fileApi.delete(row.fileId)))
    ElMessage.success(t('file.deleteSuccess'))
    loadData()
  } catch (error: unknown) {
    if (error !== 'cancel') ElMessage.error(t('file.deleteFail'))
  }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.file-container { animation: fadeIn 0.3s ease-out; }
.search-card { margin-bottom: 16px; border-radius: 12px; }
.table-card { border-radius: 12px; overflow: hidden; }
.table-header { display: flex; justify-content: space-between; align-items: center; }
.table-title { font-size: 16px; font-weight: 600; color: #1a1a1a; }
.table-actions { display: flex; gap: 8px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
</style>

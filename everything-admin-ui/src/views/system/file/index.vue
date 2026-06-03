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
      <div
        class="drop-zone"
        :class="{ 'drop-zone-active': dragOver }"
        @dragenter.prevent="onDragEnter"
        @dragover.prevent="dragOver = true"
        @dragleave="onDragLeave"
        @drop.prevent="onDrop"
      >
        <div class="drop-zone-content">
          <el-icon class="drop-icon" :size="40"><UploadFilled /></el-icon>
          <p class="drop-text">{{ t('file.dragDropText') }}</p>
          <p class="drop-hint">{{ t('file.dragDropHint') }}</p>
        </div>
      </div>

      <template #header>
        <div class="table-header">
          <span class="table-title">{{ t('file.title') }}</span>
          <div class="table-actions">
            <el-radio-group v-model="viewMode" size="small">
              <el-radio-button value="table">{{ t('file.tableView') }}</el-radio-button>
              <el-radio-button value="grid">{{ t('file.gridView') }}</el-radio-button>
            </el-radio-group>
            <el-select v-model="sortBy" :placeholder="t('file.sortByName')" size="small" style="width: 100px">
              <el-option :label="t('file.sortByName')" value="name" />
              <el-option :label="t('file.sortBySize')" value="size" />
              <el-option :label="t('file.sortByTime')" value="time" />
            </el-select>
            <el-button size="small" @click="sortOrder = sortOrder === 'asc' ? 'desc' : 'asc'">
              <el-icon><SortUp v-if="sortOrder === 'asc'" /><SortDown v-else /></el-icon>
              {{ sortOrder === 'asc' ? t('file.sortAsc') : t('file.sortDesc') }}
            </el-button>
            <el-button type="danger" :disabled="selectedRows.length === 0" @click="handleBatchDelete">
              <el-icon><Delete /></el-icon> {{ t('file.batchDelete') }}{{ selectedRows.length > 0 ? ` (${selectedRows.length})` : '' }}
            </el-button>
            <el-upload
              ref="uploadRef"
              :show-file-list="false"
              :before-upload="handleUpload"
              :multiple="true"
              accept="*"
            >
              <el-button type="primary"><el-icon><Upload /></el-icon> {{ t('file.uploadFile') }}</el-button>
            </el-upload>
          </div>
        </div>
      </template>

      <div v-if="uploadQueue.length > 0" class="upload-progress-area">
        <div v-for="item in uploadQueue" :key="item.name" class="upload-progress-item">
          <div class="upload-progress-header">
            <el-icon :size="16"><Document /></el-icon>
            <span class="upload-progress-name">{{ item.name }}</span>
            <el-tag v-if="item.status === 'done'" type="success" size="small">{{ t('file.uploadDone') }}</el-tag>
            <el-tag v-else-if="item.status === 'error'" type="danger" size="small">{{ t('file.uploadFail') }}</el-tag>
            <span v-else class="upload-progress-percent">{{ item.percent }}%</span>
            <el-button v-if="item.status !== 'uploading'" link size="small" @click="removeFromQueue(item.name)">
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
          <el-progress :percentage="item.percent" :status="item.status === 'error' ? 'exception' : item.status === 'done' ? 'success' : undefined" :stroke-width="6" />
        </div>
      </div>

      <div v-if="viewMode === 'grid' && loading" class="file-grid">
        <div v-for="n in 8" :key="'skeleton-' + n" class="skeleton-card">
          <div class="skeleton-thumbnail" />
          <div class="skeleton-line skeleton-line-name" />
          <div class="skeleton-line skeleton-line-size" />
        </div>
      </div>

      <div v-else-if="viewMode === 'grid'" class="file-grid">
        <FileGridCard
          v-for="file in sortedTableData"
          :key="file.fileId"
          :file="file"
          @preview="handlePreview"
          @copy-url="handleCopyUrl"
        />
      </div>

      <el-empty v-if="!loading && sortedTableData.length === 0" :description="t('file.emptyHint')" />

      <el-table v-if="viewMode === 'table'" :data="sortedTableData" v-loading="loading" stripe @selection-change="handleSelectionChange">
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
        <el-table-column :label="t('common.action')" width="240" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handlePreview(row)">{{ t('file.preview') }}</el-button>
            <el-button link type="primary" size="small" @click="handleDownload(row)">{{ t('file.download') }}</el-button>
            <el-button link type="primary" size="small" @click="handleCopyUrl(getFileUrl(row))">
              <el-icon><Link /></el-icon>
            </el-button>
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

    <FilePreviewDialog
      v-if="previewFile"
      v-model="previewVisible"
      :file="previewFile"
      :file-url="previewUrl"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Upload, Delete, UploadFilled, Document, Close, SortUp, SortDown, Link } from '@element-plus/icons-vue'
import { fileApi } from '@/api/modules/file'
import type { SysFile, FileQuery } from '@/api/modules/file'
import { formatSize, sortFiles, copyFileUrl } from '@/utils/file'
import type { SortBy, SortOrder } from '@/utils/file'
import FileGridCard from './FileGridCard.vue'
import FilePreviewDialog from './FilePreviewDialog.vue'

const { t } = useI18n()

const ALLOWED_TYPES = [
  'jpg', 'jpeg', 'png', 'gif', 'webp', 'bmp', 'svg',
  'mp4', 'webm', 'mov', 'avi', 'mkv',
  'mp3', 'wav', 'flac', 'aac',
  'pdf', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx', 'txt', 'csv',
  'zip', 'rar', '7z', 'gz', 'tar',
  'js', 'ts', 'py', 'java', 'go', 'html', 'css', 'json', 'xml', 'md', 'log'
]
const MAX_SIZE_MB = 100
const MAX_SIZE_BYTES = MAX_SIZE_MB * 1024 * 1024

const loading = ref(false)
const tableData = ref<SysFile[]>([])
const total = ref(0)
const previewVisible = ref(false)
const previewUrl = ref('')
const previewFile = ref<SysFile | null>(null)
const selectedRows = ref<SysFile[]>([])
const dragOver = ref(false)
const uploadRef = ref()
const viewMode = ref<'table' | 'grid'>('table')
const sortBy = ref<SortBy>('name')
const sortOrder = ref<SortOrder>('asc')

interface UploadQueueItem {
  name: string
  percent: number
  status: 'uploading' | 'done' | 'error'
}

const uploadQueue = ref<UploadQueueItem[]>([])

const sortedTableData = computed(() => sortFiles(tableData.value, sortBy.value, sortOrder.value))

const formatTime = (_row: SysFile, _col: unknown, cellValue: string | null) => {
  if (!cellValue) return '-'
  return cellValue.replace('T', ' ').replace(/\.\d+([+-]\d{2}:\d{2}|Z)?$/, '')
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

const getFileExt = (name: string) => name.split('.').pop()?.toLowerCase() || ''

const validateFile = (file: File): string | null => {
  const ext = getFileExt(file.name)
  if (!ALLOWED_TYPES.includes(ext)) {
    return t('file.invalidType', { type: ext || 'unknown' })
  }
  if (file.size > MAX_SIZE_BYTES) {
    return t('file.fileTooLarge', { max: MAX_SIZE_MB, size: (file.size / 1024 / 1024).toFixed(1) })
  }
  return null
}

const uploadSingleFile = (file: File) => {
  const item: UploadQueueItem = { name: file.name, percent: 0, status: 'uploading' }
  uploadQueue.value = [...uploadQueue.value, item]

  fileApi.uploadWithProgress(file, (percent) => {
    uploadQueue.value = uploadQueue.value.map(q =>
      q.name === item.name ? { ...q, percent } : q
    )
  }).then(() => {
    uploadQueue.value = uploadQueue.value.map(q =>
      q.name === item.name ? { ...q, percent: 100, status: 'done' as const } : q
    )
    loadData()
  }).catch(() => {
    uploadQueue.value = uploadQueue.value.map(q =>
      q.name === item.name ? { ...q, status: 'error' as const } : q
    )
  })
}

const handleUpload = (file: File) => {
  const error = validateFile(file)
  if (error) {
    ElMessage.error(error)
    return false
  }
  uploadSingleFile(file)
  return false
}

const removeFromQueue = (name: string) => {
  uploadQueue.value = uploadQueue.value.filter(q => q.name !== name)
}

const onDragEnter = () => {
  dragOver.value = true
}

const onDragLeave = (e: DragEvent) => {
  if (e.relatedTarget === null) {
    dragOver.value = false
  }
}

const onDrop = (e: DragEvent) => {
  dragOver.value = false
  const files = e.dataTransfer?.files
  if (!files || files.length === 0) return

  const fileList = Array.from(files)
  let hasError = false
  for (const file of fileList) {
    const error = validateFile(file)
    if (error) {
      ElMessage.error(`${file.name}: ${error}`)
      hasError = true
    }
  }
  if (hasError) return

  for (const file of fileList) {
    uploadSingleFile(file)
  }
}

const getFileUrl = (row: SysFile) => {
  if (row.storageType === 'local') {
    return `/api/system/file/stream/${row.fileName}`
  }
  return row.filePath
}

const handlePreview = (row: SysFile) => {
  previewFile.value = row
  previewUrl.value = getFileUrl(row)
  previewVisible.value = true
}

const handleDownload = (row: SysFile) => {
  const link = document.createElement('a')
  link.href = getFileUrl(row)
  link.download = row.originalName
  link.click()
}

const handleCopyUrl = async (url: string) => {
  try {
    await copyFileUrl(url)
    ElMessage.success(t('file.copyUrlSuccess'))
  } catch {
    ElMessage.error(t('file.copyUrlFail'))
  }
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

.drop-zone {
  border: 2px dashed var(--el-border-color);
  border-radius: 10px;
  padding: 28px 16px;
  margin-bottom: 16px;
  text-align: center;
  cursor: pointer;
  transition: border-color 0.25s ease, background 0.25s ease;
  background: var(--el-fill-color-blank);
}
.drop-zone-active {
  border-color: var(--el-color-primary);
  background: var(--el-color-primary-light-9);
}
.drop-icon { color: var(--el-color-primary); opacity: 0.7; }
.drop-text { margin: 8px 0 4px; font-size: 15px; font-weight: 500; color: var(--el-text-color-primary); }
.drop-hint { margin: 0; font-size: 12px; color: var(--el-text-color-secondary); }

.table-header { display: flex; justify-content: space-between; align-items: center; }
.table-title { font-size: 16px; font-weight: 600; color: #1a1a1a; }
.table-actions { display: flex; gap: 8px; }

.upload-progress-area {
  margin-bottom: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.upload-progress-item {
  background: var(--el-fill-color-light);
  border-radius: 8px;
  padding: 10px 14px;
}
.upload-progress-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}
.upload-progress-name {
  flex: 1;
  font-size: 13px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.upload-progress-percent {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  min-width: 36px;
  text-align: right;
}

.file-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 12px;
}

.skeleton-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 10px;
  background: var(--el-fill-color-blank);
}
.skeleton-thumbnail {
  width: 100%;
  aspect-ratio: 4 / 3;
  border-radius: 6px;
  background: linear-gradient(90deg, var(--el-fill-color-light) 25%, var(--el-fill-color) 50%, var(--el-fill-color-light) 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}
.skeleton-line {
  height: 12px;
  border-radius: 4px;
  background: linear-gradient(90deg, var(--el-fill-color-light) 25%, var(--el-fill-color) 50%, var(--el-fill-color-light) 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  margin-top: 8px;
}
.skeleton-line-name { width: 70%; }
.skeleton-line-size { width: 40%; }

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
</style>

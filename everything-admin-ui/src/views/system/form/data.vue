<template>
  <div class="form-data-container">
    <el-card class="search-card" shadow="never">
      <el-form :inline="true">
        <el-form-item :label="$t('form.selectForm')">
          <el-select v-model="selectedFormId" :placeholder="$t('form.selectForm')" clearable style="width: 240px" @change="handleFormChange">
            <el-option v-for="form in formOptions" :key="form.id" :label="form.formName" :value="form.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :disabled="!selectedFormId">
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
          <span class="table-title">{{ $t('form.dataListTitle') }}</span>
          <div class="header-actions">
            <el-input v-model="searchKeyword" :placeholder="$t('form.searchPlaceholder')" clearable size="small" style="width: 240px" :prefix-icon="Search" />
            <el-button type="primary" size="small" :disabled="!selectedFormId" @click="handleAdd">
              <el-icon><Plus /></el-icon> {{ $t('form.addData') }}
            </el-button>
            <el-button size="small" type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
              <el-icon><Delete /></el-icon> {{ $t('form.batchDelete') }}
            </el-button>
            <el-button size="small" :disabled="!selectedFormId" @click="handleExport">
              <el-icon><Download /></el-icon> {{ $t('form.exportData') }}
            </el-button>
          </div>
        </div>
      </template>
      <el-table :data="filteredTableData" v-loading="loading" stripe @sort-change="handleSortChange" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column type="index" :label="$t('common.index')" width="60" align="center" />
        <el-table-column v-for="field in displayFields" :key="field.id" :prop="field.fieldName" :label="field.fieldLabel" min-width="140" show-overflow-tooltip sortable="custom">
          <template #default="{ row }">
            <template v-if="field.fieldType === 'file' && row[field.fieldName]">
              <template v-if="isImageUrl(String(row[field.fieldName]))">
                <el-image
                  :src="String(row[field.fieldName])"
                  :preview-src-list="[String(row[field.fieldName])]"
                  fit="cover"
                  style="width: 40px; height: 40px; border-radius: 4px; cursor: pointer; vertical-align: middle;"
                  :preview-teleported="true"
                />
              </template>
              <template v-else>
                <el-link :href="String(row[field.fieldName])" target="_blank" type="primary" :underline="false">
                  {{ extractFileName(String(row[field.fieldName])) }}
                </el-link>
              </template>
            </template>
            <template v-else>
              {{ row[field.fieldName] ?? '-' }}
            </template>
          </template>
        </el-table-column>
        <el-table-column prop="submitTime" :label="$t('form.submitTime')" width="170">
          <template #default="{ row }">{{ formatDate(row.submitTime) }}</template>
        </el-table-column>
        <el-table-column :label="$t('common.action')" width="150" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button link type="primary" size="small" @click="handleDetail(row)" :title="$t('common.detail')">
                <el-icon><View /></el-icon>
              </el-button>
              <el-button link type="warning" size="small" @click="handleEdit(row)" :title="$t('common.edit')">
                <el-icon><Edit /></el-icon>
              </el-button>
              <el-button link type="danger" size="small" @click="handleDelete(row)" :title="$t('common.delete')">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        class="pagination"
      />
    </el-card>

    <el-dialog v-model="detailVisible" :title="$t('form.dataDetail')" width="560px" destroy-on-close>
      <el-descriptions :column="1" border>
        <el-descriptions-item v-for="field in displayFields" :key="field.id" :label="field.fieldLabel">
          <template v-if="field.fieldType === 'file' && currentRow?.[field.fieldName]">
            <template v-if="isImageUrl(String(currentRow[field.fieldName]))">
              <el-image
                :src="String(currentRow[field.fieldName])"
                :preview-src-list="[String(currentRow[field.fieldName])]"
                fit="cover"
                style="width: 120px; height: 120px; border-radius: 6px; cursor: pointer;"
                :preview-teleported="true"
              />
            </template>
            <template v-else>
              <el-link :href="String(currentRow[field.fieldName])" target="_blank" type="primary">
                {{ extractFileName(String(currentRow[field.fieldName])) }}
              </el-link>
            </template>
          </template>
          <template v-else>
            {{ currentRow?.[field.fieldName] ?? '-' }}
          </template>
        </el-descriptions-item>
        <el-descriptions-item :label="$t('form.submitter')">{{ currentRow?.submitterId ?? '-' }}</el-descriptions-item>
        <el-descriptions-item :label="$t('form.submitTime')">{{ formatDate(currentRow?.submitTime ?? '') }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog v-model="formVisible" :title="formMode === 'edit' ? $t('form.editData') : $t('form.addData')" width="560px" destroy-on-close @closed="handleFormClosed">
      <DynamicForm ref="dynamicFormRef" v-if="formVisible" :fields="displayFields" :model-value="formData" :disabled="submitting" @update:model-value="(val) => formData = val" />
      <template #footer>
        <el-button @click="formVisible = false" :disabled="submitting">{{ $t('common.cancel') }}</el-button>
        <el-button @click="handleResetForm" :disabled="submitting">{{ $t('form.resetForm') }}</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">{{ $t('common.submit') }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, type ComponentPublicInstance } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, View, Delete, Plus, Edit, Download } from '@element-plus/icons-vue'
import type { FormDefinitionRecord, FormFieldDefinition, FlattenedFormDataRecord } from '@/types/form'
import { formDefinitionApi, formDataApi } from '@/api/modules'
import { flattenFormDataRows, initFormData, parseDataJson, sortFormDataRows, filterFormDataRows } from '@/utils/form'
import { isImageUrl } from '@/utils/file'
import DynamicForm from '@/components/DynamicForm/index.vue'

const { t } = useI18n()

const loading = ref(false)
const tableData = ref<FlattenedFormDataRecord[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const selectedFormId = ref<number | undefined>(undefined)
const formOptions = ref<FormDefinitionRecord[]>([])
const displayFields = ref<FormFieldDefinition[]>([])
const detailVisible = ref(false)
const currentRow = ref<FlattenedFormDataRecord | null>(null)
const formVisible = ref(false)
const formMode = ref<'add' | 'edit'>('add')
const formData = ref<Record<string, unknown>>({})
const editingId = ref<number | null>(null)
const submitting = ref(false)
const searchKeyword = ref('')
const selectedIds = ref<number[]>([])
const sortKey = ref('')
const sortOrder = ref<'asc' | 'desc'>('asc')
const dynamicFormRef = ref<ComponentPublicInstance<{ validate: () => { valid: boolean; errors: Record<string, string> } }> | null>(null)

const filteredTableData = computed(() => {
  const filtered = searchKeyword.value ? filterFormDataRows(tableData.value, searchKeyword.value) : tableData.value
  return sortKey.value ? sortFormDataRows(filtered, sortKey.value, sortOrder.value) : filtered
})

const loadFormOptions = async () => {
  try {
    const res = await formDefinitionApi.page({ status: 1, pageSize: 999 })
    formOptions.value = res.data?.records || []
  } catch {
    ElMessage.error(t('form.loadFail'))
  }
}

const handleFormChange = async (formId: number) => {
  displayFields.value = []
  tableData.value = []
  total.value = 0
  if (!formId) return
  try {
    const res = await formDefinitionApi.getDetail(formId)
    displayFields.value = res.data?.fields || []
  } catch {
    ElMessage.error(t('form.loadFail'))
  }
  pageNum.value = 1
  searchKeyword.value = ''
  sortKey.value = ''
  await loadData()
}

const loadData = async () => {
  if (!selectedFormId.value) return
  loading.value = true
  try {
    const res = await formDataApi.page({
      formId: selectedFormId.value,
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: searchKeyword.value || undefined,
      orderBy: sortKey.value || undefined,
      orderDir: sortKey.value ? sortOrder.value : undefined
    })
    if (res.data) {
      tableData.value = flattenFormDataRows(res.data.records || [])
      total.value = res.data.total || 0
    }
  } catch {
    ElMessage.error(t('form.loadFail'))
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

const handleReset = () => {
  selectedFormId.value = undefined
  displayFields.value = []
  tableData.value = []
  total.value = 0
  pageNum.value = 1
  searchKeyword.value = ''
  selectedIds.value = []
}

const handleSortChange = ({ prop, order }: { prop: string; order: string | null }) => {
  sortKey.value = order ? prop : ''
  sortOrder.value = order === 'descending' ? 'desc' : 'asc'
  loadData()
}

const handleSelectionChange = (rows: FlattenedFormDataRecord[]) => {
  selectedIds.value = rows.map(r => r.id)
}

const handleBatchDelete = async () => {
  if (selectedIds.value.length === 0) return
  try {
    await ElMessageBox.confirm(
      t('form.confirmBatchDelete', { count: selectedIds.value.length }),
      t('common.confirm')
    )
    await formDataApi.batchDelete(selectedIds.value)
    ElMessage.success(t('common.deleteSuccess'))
    selectedIds.value = []
    loadData()
  } catch (error: unknown) {
    if (error !== 'cancel') {
      ElMessage.error(t('common.deleteFail'))
    }
  }
}

const handleSizeChange = (val: number) => {
  pageSize.value = val
  loadData()
}

const handleCurrentChange = (val: number) => {
  pageNum.value = val
  loadData()
}

const handleDetail = (row: FlattenedFormDataRecord) => {
  currentRow.value = row
  detailVisible.value = true
}

const handleDelete = async (row: FlattenedFormDataRecord) => {
  try {
    await ElMessageBox.confirm(t('form.confirmDelete'), t('common.confirm'))
    await formDataApi.delete(row.id)
    ElMessage.success(t('common.deleteSuccess'))
    loadData()
  } catch (error: unknown) {
    if (error !== 'cancel') {
      ElMessage.error(t('common.deleteFail'))
    }
  }
}

const handleAdd = () => {
  formMode.value = 'add'
  editingId.value = null
  formData.value = initFormData(displayFields.value)
  formVisible.value = true
}

const handleEdit = async (row: FlattenedFormDataRecord) => {
  formMode.value = 'edit'
  editingId.value = row.id
  try {
    const res = await formDataApi.getById(row.id)
    const parsedData = parseDataJson(res.data?.dataJson)
    formData.value = initFormData(displayFields.value, parsedData)
    formVisible.value = true
  } catch {
    ElMessage.error(t('form.loadFail'))
  }
}

const handleFormClosed = () => {
  formData.value = {}
  editingId.value = null
}

const handleResetForm = () => {
  if (formMode.value === 'edit' && editingId.value) {
    // Reset to original data from server
    formDataApi.getById(editingId.value).then(res => {
      const parsedData = parseDataJson(res.data?.dataJson)
      formData.value = initFormData(displayFields.value, parsedData)
    })
  } else {
    formData.value = initFormData(displayFields.value)
  }
}

const handleSubmit = async () => {
  const validation = dynamicFormRef.value?.validate()
  if (validation && !validation.valid) {
    const firstError = Object.values(validation.errors)[0]
    ElMessage.warning(firstError)
    return
  }

  submitting.value = true
  try {
    const dataJson = JSON.stringify(formData.value)
    const formId = selectedFormId.value!
    if (formMode.value === 'edit') {
      await formDataApi.update({ id: editingId.value!, formId, dataJson })
      ElMessage.success(t('form.updateSuccess'))
    } else {
      await formDataApi.create({ formId, dataJson })
      ElMessage.success(t('form.addSuccess'))
    }
    formVisible.value = false
    loadData()
  } catch {
    ElMessage.error(formMode.value === 'edit' ? t('form.updateFail') : t('form.addFail'))
  } finally {
    submitting.value = false
  }
}

const handleExport = async () => {
  if (!selectedFormId.value) return
  try {
    const blob = await formDataApi.export(selectedFormId.value)
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    const formName = formOptions.value.find(f => f.id === selectedFormId.value)?.formName || 'form-data'
    link.download = `${formName}-export.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    URL.revokeObjectURL(url)
    ElMessage.success(t('form.exportSuccess'))
  } catch {
    ElMessage.error(t('form.loadFail'))
  }
}

const extractFileName = (urlOrPath: string): string => {
  const parts = urlOrPath.split('/')
  const raw = parts[parts.length - 1] || urlOrPath
  return decodeURIComponent(raw)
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
  loadFormOptions()
})
</script>

<style scoped>
.form-data-container {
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

.pagination {
  margin-top: 16px;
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

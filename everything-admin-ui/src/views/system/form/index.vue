<template>
  <div class="form-container">
    <el-card class="search-card" shadow="never">
      <el-form :inline="true">
        <el-form-item :label="$t('form.formName')">
          <el-input v-model="queryParams.formName" :placeholder="$t('form.formNamePlaceholder')" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item :label="$t('form.formKey')">
          <el-input v-model="queryParams.formKey" :placeholder="$t('form.formKeyPlaceholder')" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item :label="$t('common.status')">
          <el-select v-model="queryParams.status" :placeholder="$t('form.selectStatus')" clearable style="width: 120px">
            <el-option :label="$t('form.normalStatus')" :value="1" />
            <el-option :label="$t('form.disabledStatus')" :value="0" />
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
          <span class="table-title">{{ $t('form.title') }}</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon> {{ $t('form.addForm') }}
            </el-button>
            <el-button @click="handleFromTemplate">
              <el-icon><Document /></el-icon> {{ $t('form.fromTemplate') }}
            </el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="formName" :label="$t('form.formName')" min-width="150" />
        <el-table-column prop="formKey" :label="$t('form.formKey')" min-width="150" show-overflow-tooltip />
        <el-table-column prop="description" :label="$t('form.description')" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" :label="$t('common.status')" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 1"
              @update:model-value="(val: boolean) => handleStatusToggle(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" :label="$t('common.createTime')" width="170">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column :label="$t('common.action')" width="200" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button link type="primary" size="small" @click="handleEdit(row)" :title="$t('common.edit')">
                <el-icon><Edit /></el-icon>
              </el-button>
              <el-button link type="primary" size="small" @click="handleCopy(row)" :title="$t('form.duplicateForm')">
                <el-icon><CopyDocument /></el-icon>
              </el-button>
              <el-button link type="primary" size="small" @click="handleDesign(row)" :title="$t('form.design')">
                <el-icon><Setting /></el-icon> {{ $t('form.design') }}
              </el-button>
              <el-button link type="primary" size="small" @click="handlePublishMenu(row)" :title="$t('form.publishMenu')">
                <el-icon><Promotion /></el-icon>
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

    <FormModal ref="formModalRef" @refresh="loadData" />
    <FormDesigner ref="formDesignerRef" @refresh="loadData" />
    <TemplatePicker ref="templatePickerRef" @created="handleTemplateCreated" />
    <PublishMenuDialog ref="publishMenuRef" @refresh="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, Setting, CopyDocument, Document, Promotion } from '@element-plus/icons-vue'
import type { FormDefinitionRecord } from '@/types/form'
import { formDefinitionApi } from '@/api/modules'
import FormModal from './components/FormModal.vue'
import FormDesigner from './components/FormDesigner.vue'
import TemplatePicker from './components/TemplatePicker.vue'
import PublishMenuDialog from './components/PublishMenuDialog.vue'

const { t } = useI18n()
const router = useRouter()

const loading = ref(false)
const tableData = ref<FormDefinitionRecord[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const formModalRef = ref()
const formDesignerRef = ref()
const templatePickerRef = ref()
const publishMenuRef = ref()

const queryParams = reactive({
  formName: '',
  formKey: '',
  status: undefined as number | undefined
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await formDefinitionApi.page({
      ...queryParams,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    if (res.data) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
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
  queryParams.formName = ''
  queryParams.formKey = ''
  queryParams.status = undefined
  pageNum.value = 1
  loadData()
}

const handleSizeChange = (val: number) => {
  pageSize.value = val
  loadData()
}

const handleCurrentChange = (val: number) => {
  pageNum.value = val
  loadData()
}

const handleAdd = () => {
  formModalRef.value.open()
}

const handleFromTemplate = () => {
  templatePickerRef.value.open()
}

const handleTemplateCreated = (formId: number) => {
  loadData()
  formDesignerRef.value.open(formId)
}

const handleEdit = (row: FormDefinitionRecord) => {
  formModalRef.value.open(row.id)
}

const handleDesign = (row: FormDefinitionRecord) => {
  formDesignerRef.value.open(row.id)
}

const handlePublishMenu = async (row: FormDefinitionRecord) => {
  try {
    const res = await formDefinitionApi.getMenuByFormId(row.id)
    if (res.data) {
      router.push('/' + res.data.path)
      return
    }
  } catch {
    // Menu not found, proceed to open dialog
  }
  publishMenuRef.value.open(row.formKey, row.formName)
}

const handleStatusToggle = async (row: FormDefinitionRecord, val: boolean) => {
  const newStatus = val ? 1 : 0
  try {
    await formDefinitionApi.update({ id: row.id, status: newStatus })
    row.status = newStatus
    ElMessage.success(t('common.updateSuccess'))
  } catch {
    ElMessage.error(t('common.updateFail'))
  }
}

const handleCopy = async (row: FormDefinitionRecord) => {
  try {
    const res = await formDefinitionApi.getDetail(row.id)
    if (res.data) {
      formModalRef.value.open(undefined, {
        formName: `${res.data.formName}_副本`,
        formKey: `${res.data.formKey}_copy`,
        description: res.data.description || '',
        status: 1
      })
    }
  } catch {
    ElMessage.error(t('form.loadFail'))
  }
}

const handleDelete = async (row: FormDefinitionRecord) => {
  try {
    await ElMessageBox.confirm(t('form.confirmDeleteForm', { name: row.formName }), t('common.confirm'))
    await formDefinitionApi.delete(row.id)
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
.form-container {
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

<template>
  <div class="form-data-container">
    <el-card class="search-card" shadow="never">
      <el-form :inline="true">
        <el-form-item label="选择表单">
          <el-select v-model="selectedFormId" placeholder="请选择表单" clearable style="width: 240px" @change="handleFormChange">
            <el-option v-for="form in formOptions" :key="form.id" :label="form.formName" :value="form.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :disabled="!selectedFormId">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon> 重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="table-header">
          <span class="table-title">表单数据列表</span>
          <el-button type="primary" size="small" :disabled="!selectedFormId" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增数据
          </el-button>
          <el-button size="small" :disabled="!selectedFormId" @click="handleExport">
            <el-icon><Download /></el-icon> 导出
          </el-button>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column v-for="field in displayFields" :key="field.id" :prop="field.fieldName" :label="field.fieldLabel" min-width="140" show-overflow-tooltip />
        <el-table-column prop="createTime" label="提交时间" width="170">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button link type="primary" size="small" @click="handleDetail(row)" title="查看详情">
                <el-icon><View /></el-icon>
              </el-button>
              <el-button link type="warning" size="small" @click="handleEdit(row)" title="编辑">
                <el-icon><Edit /></el-icon>
              </el-button>
              <el-button link type="danger" size="small" @click="handleDelete(row)" title="删除">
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

    <el-dialog v-model="detailVisible" title="数据详情" width="560px" destroy-on-close>
      <el-descriptions :column="1" border>
        <el-descriptions-item v-for="field in displayFields" :key="field.id" :label="field.fieldLabel">
          {{ currentRow?.[field.fieldName] ?? '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatDate(currentRow?.createTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog v-model="formVisible" :title="formMode === 'edit' ? '编辑数据' : '新增数据'" width="560px" destroy-on-close @closed="handleFormClosed">
      <DynamicForm v-if="formVisible" :fields="displayFields" :model-value="formData" :disabled="submitting" @update:model-value="(val) => formData = val" />
      <template #footer>
        <el-button @click="formVisible = false" :disabled="submitting">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, View, Delete, Plus, Edit, Download } from '@element-plus/icons-vue'
import { formDefinitionApi, formDataApi } from '@/api/modules'
import { flattenFormDataRows, initFormData, parseDataJson } from '@/utils/form'
import DynamicForm from '@/components/DynamicForm/index.vue'

const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const selectedFormId = ref<number | undefined>(undefined)
const formOptions = ref<any[]>([])
const displayFields = ref<any[]>([])
const detailVisible = ref(false)
const currentRow = ref<any>(null)
const formVisible = ref(false)
const formMode = ref<'add' | 'edit'>('add')
const formData = ref<Record<string, unknown>>({})
const editingId = ref<number | null>(null)
const submitting = ref(false)

const loadFormOptions = async () => {
  try {
    const res = await formDefinitionApi.page({ status: 1, pageSize: 999 })
    formOptions.value = res.data?.records || []
  } catch {
    ElMessage.error('加载表单列表失败')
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
    ElMessage.error('加载表单字段失败')
  }
}

const loadData = async () => {
  if (!selectedFormId.value) return
  loading.value = true
  try {
    const res = await formDataApi.page({
      formId: selectedFormId.value,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    if (res.data) {
      tableData.value = flattenFormDataRows(res.data.records || [])
      total.value = res.data.total || 0
    }
  } catch {
    ElMessage.error('加载数据失败')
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
}

const handleSizeChange = (val: number) => {
  pageSize.value = val
  loadData()
}

const handleCurrentChange = (val: number) => {
  pageNum.value = val
  loadData()
}

const handleDetail = (row: any) => {
  currentRow.value = row
  detailVisible.value = true
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm('确认删除该条数据吗？', '确认删除')
    await formDataApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleAdd = () => {
  formMode.value = 'add'
  editingId.value = null
  formData.value = initFormData(displayFields.value)
  formVisible.value = true
}

const handleEdit = async (row: any) => {
  formMode.value = 'edit'
  editingId.value = row.id
  try {
    const res = await formDataApi.getById(row.id)
    const parsedData = parseDataJson(res.data?.dataJson)
    formData.value = initFormData(displayFields.value, parsedData)
    formVisible.value = true
  } catch {
    ElMessage.error('加载数据失败')
  }
}

const handleFormClosed = () => {
  formData.value = {}
  editingId.value = null
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    const dataJson = JSON.stringify(formData.value)
    if (formMode.value === 'edit') {
      await formDataApi.update({ id: editingId.value, formId: selectedFormId.value, dataJson })
      ElMessage.success('更新成功')
    } else {
      await formDataApi.create({ formId: selectedFormId.value, dataJson })
      ElMessage.success('添加成功')
    }
    formVisible.value = false
    loadData()
  } catch {
    ElMessage.error(formMode.value === 'edit' ? '更新失败' : '添加失败')
  } finally {
    submitting.value = false
  }
}

const handleExport = () => {
  if (tableData.value.length === 0) {
    ElMessage.warning('无数据可导出')
    return
  }
  const headers = displayFields.value.map(f => f.fieldLabel)
  const keys = displayFields.value.map(f => f.fieldName)
  const rows = tableData.value.map(row =>
    keys.map(k => {
      const val = row[k]
      if (val === null || val === undefined) return ''
      const str = String(val)
      return str.includes(',') || str.includes('"') || str.includes('\n')
        ? `"${str.replace(/"/g, '""')}"`
        : str
    }).join(',')
  )
  const bom = '﻿'
  const csv = bom + [headers.join(','), ...rows].join('\n')
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  const formName = formOptions.value.find(f => f.id === selectedFormId.value)?.formName || 'form-data'
  link.download = `${formName}-export.csv`
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)
  ElMessage.success('导出成功')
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

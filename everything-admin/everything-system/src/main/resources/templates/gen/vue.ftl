<template>
  <div class="${camelClassName}-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="queryForm" class="search-form">
<#if columns??>
<#list columns as column>
<#if column.isQuery?? && column.isQuery == "1">
        <el-form-item label="${column.columnComment!}">
<#if column.htmlType?? && column.htmlType == "select">
          <el-select v-model="queryForm.${column.javaField}" placeholder="请选择${column.columnComment!}" clearable>
            <!-- TODO: 添加字典选项 -->
          </el-select>
<#elseif column.htmlType?? && column.htmlType == "date">
          <el-date-picker v-model="queryForm.${column.javaField}" type="date" placeholder="选择日期" clearable />
<#else>
          <el-input v-model="queryForm.${column.javaField}" placeholder="请输入${column.columnComment!}" clearable />
</#if>
        </el-form-item>
</#if>
</#list>
</#if>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon> 重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="table-header">
          <span class="table-title">${tableComment!}</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon> 新增
            </el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" stripe>
<#if columns??>
<#list columns as column>
<#if column.isList?? && column.isList == "1">
        <el-table-column prop="${column.javaField}" label="${column.columnComment!}" min-width="120" />
</#if>
</#list>
</#if>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon> 编辑
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon> 删除
            </el-button>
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

    <!-- 弹窗 -->
    <${className}Modal ref="modalRef" @refresh="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ${camelClassName}Api } from '@/api/modules'
import type { ${className} } from '@/api/types'
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import ${className}Modal from './components/${className}Modal.vue'

const loading = ref(false)
const tableData = ref<${className}[]>([])
const queryForm = reactive({
<#assign first = true>
<#if columns??>
<#list columns as column>
<#if column.isQuery?? && column.isQuery == "1">
<#if first>
  ${column.javaField}: ''<#assign first = false>
<#else>,
  ${column.javaField}: ''
</#if>
</#if>
</#list>
</#if>

})
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const modalRef = ref()

const loadData = async () => {
  loading.value = true
  try {
    const res = await ${camelClassName}Api.page({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...queryForm
    })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  Object.keys(queryForm).forEach(key => queryForm[key] = '')
  handleQuery()
}

const handleAdd = () => modalRef.value.open()
const handleEdit = (row: ${className}) => modalRef.value.open(row<#if pkColumn??>.${pkColumn.javaField}</#if>)

const handleDelete = async (row: ${className}) => {
  try {
    await ElMessageBox.confirm('确认删除吗？', '提示', { type: 'warning' })
    await ${camelClassName}Api.delete(row<#if pkColumn??>.${pkColumn.javaField}</#if>!)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') console.error('删除失败:', error)
  }
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  loadData()
}

const handlePageChange = (page: number) => {
  pagination.pageNum = page
  loadData()
}

onMounted(() => loadData())
</script>

<style scoped>
.${camelClassName}-container {
  animation: fadeIn 0.3s ease-out;
}

.search-card {
  margin-bottom: 16px;
  border-radius: 12px;
}

.search-form :deep(.el-form-item) {
  margin-bottom: 12px;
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

<template>
  <el-dialog v-model="visible" title="编辑表信息" width="900px" destroy-on-close @close="handleClose">
    <el-form v-if="form" :model="form" label-width="100px">
      <el-tabs v-model="activeTab">
        <!-- 基本信息 -->
        <el-tab-pane label="基本信息" name="basic">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="表描述">
                <el-input v-model="form.tableComment" placeholder="请输入表描述" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="实体类名称">
                <el-input v-model="form.className" placeholder="请输入实体类名称" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="包名">
                <el-input v-model="form.packageName" placeholder="请输入包名" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="模块名">
                <el-input v-model="form.moduleName" placeholder="请输入模块名" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="业务名">
                <el-input v-model="form.businessName" placeholder="请输入业务名" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="功能名">
                <el-input v-model="form.functionName" placeholder="请输入功能名" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="作者">
                <el-input v-model="form.functionAuthor" placeholder="请输入作者" />
              </el-form-item>
            </el-col>
          </el-row>
        </el-tab-pane>

        <!-- 字段信息 -->
        <el-tab-pane label="字段信息" name="columns">
          <el-table :data="form.columns" border stripe max-height="450" size="small">
            <el-table-column prop="columnName" label="字段名" width="150" show-overflow-tooltip />
            <el-table-column prop="columnComment" label="字段描述" width="150">
              <template #default="{ row }">
                <el-input v-model="row.columnComment" size="small" />
              </template>
            </el-table-column>
            <el-table-column prop="columnType" label="数据库类型" width="120" show-overflow-tooltip />
            <el-table-column prop="javaType" label="Java类型" width="110">
              <template #default="{ row }">
                <el-select v-model="row.javaType" size="small" style="width: 100%">
                  <el-option label="Long" value="Long" />
                  <el-option label="String" value="String" />
                  <el-option label="Integer" value="Integer" />
                  <el-option label="Double" value="Double" />
                  <el-option label="Float" value="Float" />
                  <el-option label="BigDecimal" value="BigDecimal" />
                  <el-option label="Boolean" value="Boolean" />
                  <el-option label="Date" value="Date" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column prop="javaField" label="Java属性" width="130">
              <template #default="{ row }">
                <el-input v-model="row.javaField" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="主键" width="60" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.isPk === '1'" type="success" size="small">是</el-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column label="插入" width="60" align="center">
              <template #default="{ row }">
                <el-switch v-model="row.isInsert" active-value="1" inactive-value="0" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="编辑" width="60" align="center">
              <template #default="{ row }">
                <el-switch v-model="row.isEdit" active-value="1" inactive-value="0" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="列表" width="60" align="center">
              <template #default="{ row }">
                <el-switch v-model="row.isList" active-value="1" inactive-value="0" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="查询" width="60" align="center">
              <template #default="{ row }">
                <el-switch v-model="row.isQuery" active-value="1" inactive-value="0" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="显示类型" width="120">
              <template #default="{ row }">
                <el-select v-model="row.htmlType" size="small" style="width: 100%">
                  <el-option label="文本框" value="input" />
                  <el-option label="文本域" value="textarea" />
                  <el-option label="下拉框" value="select" />
                  <el-option label="单选框" value="radio" />
                  <el-option label="复选框" value="checkbox" />
                  <el-option label="日期" value="date" />
                  <el-option label="时间" value="datetime" />
                  <el-option label="图片上传" value="imageUpload" />
                  <el-option label="文件上传" value="fileUpload" />
                  <el-option label="富文本" value="editor" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="查询方式" width="110">
              <template #default="{ row }">
                <el-select v-model="row.queryType" size="small" style="width: 100%" :disabled="row.isQuery !== '1'">
                  <el-option label="=" value="EQ" />
                  <el-option label="!=" value="NE" />
                  <el-option label=">" value="GT" />
                  <el-option label=">=" value="GTE" />
                  <el-option label="<" value="LT" />
                  <el-option label="<=" value="LTE" />
                  <el-option label="LIKE" value="LIKE" />
                  <el-option label="BETWEEN" value="BETWEEN" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="字典类型" width="150">
              <template #default="{ row }">
                <el-input v-model="row.dictType" size="small" placeholder="字典类型" :disabled="row.htmlType !== 'select' && row.htmlType !== 'radio' && row.htmlType !== 'checkbox'" />
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="handleSave">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { genApi } from '@/api/modules'
import type { GenTable, GenTableColumn } from '@/api/types'

const emit = defineEmits<{
  refresh: []
}>()

const visible = ref(false)
const activeTab = ref('basic')
const saving = ref(false)
const form = ref<(GenTable & { columns?: GenTableColumn[] }) | null>(null)

const open = async (tableId: number) => {
  activeTab.value = 'basic'
  try {
    const res = await genApi.getById(tableId)
    form.value = res.data ? structuredClone(res.data) : null
    if (form.value && !form.value.columns) {
      form.value.columns = []
    }
    visible.value = true
  } catch (error) {
    ElMessage.error('获取表详情失败')
  }
}

const handleClose = () => {
  form.value = null
}

const handleSave = async () => {
  if (!form.value) return
  saving.value = true
  try {
    await genApi.update(form.value)
    ElMessage.success('保存成功')
    visible.value = false
    emit('refresh')
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

defineExpose({ open })
</script>

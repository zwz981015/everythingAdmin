<template>
  <div class="job-container">
    <el-card class="search-card" shadow="never">
      <el-form :inline="true">
        <el-form-item label="任务名称">
          <el-input v-model="queryParams.jobName" placeholder="请输入任务名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="任务分组">
          <el-select v-model="queryParams.jobGroup" placeholder="请选择任务分组" clearable style="width: 180px">
            <el-option label="默认" value="DEFAULT" />
            <el-option label="系统" value="SYSTEM" />
          </el-select>
        </el-form-item>
        <el-form-item label="任务状态">
          <el-select v-model="queryParams.status" placeholder="请选择任务状态" clearable style="width: 140px">
            <el-option label="正常" :value="1" />
            <el-option label="暂停" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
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
          <span class="table-title">定时任务</span>
          <div>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon> 新增
            </el-button>
            <el-button type="danger" :disabled="!selectedIds.length" @click="handleBatchDelete">
              <el-icon><Delete /></el-icon> 批量删除
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="jobId" label="任务编号" width="100" align="center" />
        <el-table-column prop="jobName" label="任务名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="jobGroup" label="任务分组" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.jobGroup === 'SYSTEM' ? 'warning' : 'primary'" size="small">
              {{ row.jobGroup === 'SYSTEM' ? '系统' : '默认' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="invokeTarget" label="调用目标" min-width="200" show-overflow-tooltip />
        <el-table-column prop="cronExpression" label="cron表达式" width="170" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '暂停' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="concurrent" label="并发" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.concurrent === 0 ? 'success' : 'danger'" size="small">
              {{ row.concurrent === 0 ? '允许' : '禁止' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" :formatter="formatTime" />
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-tooltip content="编辑" placement="top">
                <el-button link type="primary" size="small" @click="handleEdit(row)">
                  <el-icon><Edit /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="删除" placement="top">
                <el-button link type="danger" size="small" @click="handleDelete(row)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip :content="row.status === 1 ? '暂停' : '恢复'" placement="top">
                <el-button
                  link
                  :type="row.status === 1 ? 'warning' : 'success'"
                  size="small"
                  @click="handleToggleStatus(row)"
                >
                  <el-icon><component :is="row.status === 1 ? VideoPause : VideoPlay" /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="执行一次" placement="top">
                <el-button link type="info" size="small" @click="handleRunOnce(row)">
                  <el-icon><CaretRight /></el-icon>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑定时任务' : '新增定时任务'"
      width="600px"
      destroy-on-close
      @close="handleDialogClose"
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="任务名称" prop="jobName">
          <el-input v-model="form.jobName" placeholder="请输入任务名称" />
        </el-form-item>
        <el-form-item label="任务分组" prop="jobGroup">
          <el-select v-model="form.jobGroup" placeholder="请选择任务分组" style="width: 100%">
            <el-option label="默认" value="DEFAULT" />
            <el-option label="系统" value="SYSTEM" />
          </el-select>
        </el-form-item>
        <el-form-item label="调用目标" prop="invokeTarget">
          <el-input v-model="form.invokeTarget" placeholder="请输入调用目标字符串" />
        </el-form-item>
        <el-form-item label="cron表达式" prop="cronExpression">
          <el-input v-model="form.cronExpression" placeholder="请输入cron表达式" />
        </el-form-item>
        <el-form-item label="执行策略" prop="misfirePolicy">
          <el-radio-group v-model="form.misfirePolicy">
            <el-radio label="1">立即执行</el-radio>
            <el-radio label="2">执行一次</el-radio>
            <el-radio label="3">放弃执行</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="是否并发" prop="concurrent">
          <el-radio-group v-model="form.concurrent">
            <el-radio :label="0">允许</el-radio>
            <el-radio :label="1">禁止</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">暂停</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogClose">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, CaretRight, VideoPause, VideoPlay } from '@element-plus/icons-vue'
import { jobApi } from '@/api/modules/job'
import type { Job, JobQuery } from '@/api/types'

const loading = ref(false)
const tableData = ref<Job[]>([])
const total = ref(0)
const selectedIds = ref<number[]>([])

const formatTime = (_row: Job, _col: unknown, cellValue: string | null) => {
  if (!cellValue) return '-'
  return cellValue.replace('T', ' ').replace(/\.\d+([+-]\d{2}:\d{2}|Z)?$/, '')
}

const queryParams = reactive<JobQuery & { pageNum: number; pageSize: number }>({
  jobName: '',
  jobGroup: undefined,
  status: undefined,
  pageNum: 1,
  pageSize: 10
})

// --- Dialog state ---
const dialogVisible = ref(false)
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const editJobId = ref<number | undefined>(undefined)
const isEdit = computed(() => !!editJobId.value)

const defaultForm = (): Job => ({
  jobName: '',
  jobGroup: 'DEFAULT',
  invokeTarget: '',
  cronExpression: '',
  misfirePolicy: '3',
  concurrent: 0,
  status: 1,
  remark: ''
})

const form = reactive<Job>(defaultForm())

const formRules = {
  jobName: [
    { required: true, message: '请输入任务名称', trigger: 'blur' }
  ],
  jobGroup: [
    { required: true, message: '请选择任务分组', trigger: 'change' }
  ],
  invokeTarget: [
    { required: true, message: '请输入调用目标字符串', trigger: 'blur' }
  ],
  cronExpression: [
    { required: true, message: '请输入cron表达式', trigger: 'blur' }
  ],
  misfirePolicy: [
    { required: true, message: '请选择执行策略', trigger: 'change' }
  ]
}

// --- Data loading ---
const loadData = async () => {
  loading.value = true
  try {
    const res = await jobApi.page(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

const handleReset = () => {
  queryParams.jobName = ''
  queryParams.jobGroup = undefined
  queryParams.status = undefined
  queryParams.pageNum = 1
  loadData()
}

const handleSelectionChange = (rows: Job[]) => {
  selectedIds.value = rows.map(r => r.jobId!).filter(Boolean)
}

// --- Add / Edit ---
const resetForm = () => {
  Object.assign(form, defaultForm())
  editJobId.value = undefined
}

const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

const handleEdit = async (row: Job) => {
  resetForm()
  editJobId.value = row.jobId
  try {
    const res = await jobApi.getById(row.jobId!)
    Object.assign(form, res.data)
  } catch (error) {
    ElMessage.error('获取任务信息失败')
  }
  dialogVisible.value = true
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
  resetForm()
  dialogVisible.value = false
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      if (isEdit.value) {
        await jobApi.update({ ...form, jobId: editJobId.value })
        ElMessage.success('更新成功')
      } else {
        await jobApi.add(form)
        ElMessage.success('创建成功')
      }
      handleDialogClose()
      loadData()
    } catch (error) {
      ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
    } finally {
      submitLoading.value = false
    }
  })
}

// --- Delete ---
const handleDelete = async (row: Job) => {
  try {
    await ElMessageBox.confirm(`确认要删除任务"${row.jobName}"吗？`, '确认')
    await jobApi.delete([row.jobId!])
    ElMessage.success('删除成功')
    loadData()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确认要删除选中的${selectedIds.value.length}条记录吗？`, '确认')
    await jobApi.delete(selectedIds.value)
    ElMessage.success('删除成功')
    loadData()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// --- Status toggle ---
const handleToggleStatus = async (row: Job) => {
  const isPause = row.status === 1
  const actionLabel = isPause ? '暂停' : '恢复'
  try {
    await ElMessageBox.confirm(`确认要${actionLabel}任务"${row.jobName}"吗？`, '确认')
    if (isPause) {
      await jobApi.pause(row.jobId!)
    } else {
      await jobApi.resume(row.jobId!)
    }
    ElMessage.success(`${actionLabel}成功`)
    loadData()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(`${actionLabel}失败`)
    }
  }
}

// --- Run once ---
const handleRunOnce = async (row: Job) => {
  try {
    await ElMessageBox.confirm(`确认要立即执行一次任务"${row.jobName}"吗？`, '确认')
    await jobApi.run(row.jobId!)
    ElMessage.success('执行成功')
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('执行失败')
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.job-container {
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

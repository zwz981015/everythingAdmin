<template>
  <div class="job-container">
    <el-card class="search-card" shadow="never">
      <el-form :inline="true">
        <el-form-item :label="t('job.jobName')">
          <el-input v-model="queryParams.jobName" :placeholder="t('job.jobNamePlaceholder')" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item :label="t('job.jobGroup')">
          <el-select v-model="queryParams.jobGroup" :placeholder="t('job.jobGroupPlaceholder')" clearable style="width: 180px">
            <el-option :label="t('job.default')" value="DEFAULT" />
            <el-option :label="t('job.system')" value="SYSTEM" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('job.status')">
          <el-select v-model="queryParams.status" :placeholder="t('job.statusPlaceholder')" clearable style="width: 140px">
            <el-option :label="t('job.normal')" :value="1" />
            <el-option :label="t('job.pause')" :value="0" />
          </el-select>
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
          <span class="table-title">{{ t('job.title') }}</span>
          <div>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon> {{ t('job.add') }}
            </el-button>
            <el-button type="danger" :disabled="!selectedIds.length" @click="handleBatchDelete">
              <el-icon><Delete /></el-icon> {{ t('job.batchDelete') }}
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="jobId" :label="t('job.jobId')" width="100" align="center" />
        <el-table-column prop="jobName" :label="t('job.jobName')" min-width="150" show-overflow-tooltip />
        <el-table-column prop="jobGroup" :label="t('job.jobGroup')" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.jobGroup === 'SYSTEM' ? 'warning' : 'primary'" size="small">
              {{ row.jobGroup === 'SYSTEM' ? t('job.system') : t('job.default') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="invokeTarget" :label="t('job.invokeTarget')" min-width="200" show-overflow-tooltip />
        <el-table-column prop="cronExpression" :label="t('job.cronExpression')" width="170" align="center" />
        <el-table-column prop="status" :label="t('job.status')" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? t('job.normal') : t('job.pause') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="concurrent" :label="t('job.concurrent')" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.concurrent === 0 ? 'success' : 'danger'" size="small">
              {{ row.concurrent === 0 ? t('job.allow') : t('job.forbid') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" :label="t('job.createTime')" width="170" :formatter="formatTime" />
        <el-table-column :label="t('job.action')" width="260" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-tooltip :content="t('job.edit')" placement="top">
                <el-button link type="primary" size="small" @click="handleEdit(row)">
                  <el-icon><Edit /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip :content="t('job.delete')" placement="top">
                <el-button link type="danger" size="small" @click="handleDelete(row)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip :content="row.status === 1 ? t('job.pause') : t('job.resume')" placement="top">
                <el-button
                  link
                  :type="row.status === 1 ? 'warning' : 'success'"
                  size="small"
                  @click="handleToggleStatus(row)"
                >
                  <el-icon><component :is="row.status === 1 ? VideoPause : VideoPlay" /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip :content="t('job.runOnce')" placement="top">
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

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? t('job.editTitle') : t('job.addTitle')"
      width="600px"
      destroy-on-close
      @close="handleDialogClose"
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item :label="t('job.jobName')" prop="jobName">
          <el-input v-model="form.jobName" :placeholder="t('job.jobNamePlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('job.jobGroup')" prop="jobGroup">
          <el-select v-model="form.jobGroup" :placeholder="t('job.jobGroupPlaceholder')" style="width: 100%">
            <el-option :label="t('job.default')" value="DEFAULT" />
            <el-option :label="t('job.system')" value="SYSTEM" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('job.invokeTarget')" prop="invokeTarget">
          <el-input v-model="form.invokeTarget" :placeholder="t('job.invokeTargetPlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('job.cronExpression')" prop="cronExpression">
          <el-input v-model="form.cronExpression" :placeholder="t('job.cronExpressionPlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('job.misfirePolicy')" prop="misfirePolicy">
          <el-radio-group v-model="form.misfirePolicy">
            <el-radio label="1">{{ t('job.executeNow') }}</el-radio>
            <el-radio label="2">{{ t('job.executeOnce') }}</el-radio>
            <el-radio label="3">{{ t('job.giveUp') }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="t('job.concurrent')" prop="concurrent">
          <el-radio-group v-model="form.concurrent">
            <el-radio :label="0">{{ t('job.allow') }}</el-radio>
            <el-radio :label="1">{{ t('job.forbid') }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="t('job.status')" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">{{ t('job.normal') }}</el-radio>
            <el-radio :label="0">{{ t('job.pause') }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="t('job.remark')" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="3" :placeholder="t('job.remarkPlaceholder')" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogClose">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">{{ t('common.confirm') }}</el-button>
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
import { useI18n } from 'vue-i18n'

const { t } = useI18n()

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

const formRules = computed(() => ({
  jobName: [{ required: true, message: t('job.jobNameRequired'), trigger: 'blur' }],
  jobGroup: [{ required: true, message: t('job.jobGroupRequired'), trigger: 'change' }],
  invokeTarget: [{ required: true, message: t('job.invokeTargetRequired'), trigger: 'blur' }],
  cronExpression: [{ required: true, message: t('job.cronRequired'), trigger: 'blur' }],
  misfirePolicy: [{ required: true, message: t('job.misfirePolicyRequired'), trigger: 'change' }]
}))

const loadData = async () => {
  loading.value = true
  try {
    const res = await jobApi.page(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error(t('job.loadDataFail'))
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
    ElMessage.error(t('job.getInfoFail'))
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
        ElMessage.success(t('job.updateSuccess'))
      } else {
        await jobApi.add(form)
        ElMessage.success(t('job.createSuccess'))
      }
      handleDialogClose()
      loadData()
    } catch (error) {
      ElMessage.error(isEdit.value ? t('job.updateFail') : t('job.createFail'))
    } finally {
      submitLoading.value = false
    }
  })
}

const handleDelete = async (row: Job) => {
  try {
    await ElMessageBox.confirm(t('job.confirmDelete', { name: row.jobName }), t('common.confirm'))
    await jobApi.delete([row.jobId!])
    ElMessage.success(t('job.deleteSuccess'))
    loadData()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(t('job.deleteFail'))
    }
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(t('job.confirmBatchDelete', { count: selectedIds.value.length }), t('common.confirm'))
    await jobApi.delete(selectedIds.value)
    ElMessage.success(t('job.deleteSuccess'))
    loadData()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(t('job.deleteFail'))
    }
  }
}

const handleToggleStatus = async (row: Job) => {
  const isPause = row.status === 1
  const confirmMsg = isPause ? t('job.confirmPause', { name: row.jobName }) : t('job.confirmResume', { name: row.jobName })
  try {
    await ElMessageBox.confirm(confirmMsg, t('common.confirm'))
    if (isPause) {
      await jobApi.pause(row.jobId!)
      ElMessage.success(t('job.pauseSuccess'))
    } else {
      await jobApi.resume(row.jobId!)
      ElMessage.success(t('job.resumeSuccess'))
    }
    loadData()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(isPause ? t('job.pauseFail') : t('job.resumeFail'))
    }
  }
}

const handleRunOnce = async (row: Job) => {
  try {
    await ElMessageBox.confirm(t('job.confirmRun', { name: row.jobName }), t('common.confirm'))
    await jobApi.run(row.jobId!)
    ElMessage.success(t('job.runSuccess'))
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(t('job.runFail'))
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

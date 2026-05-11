<template>
  <div class="dict-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ $t('dict.title') }}</span>
          <el-button type="primary" @click="handleAdd">{{ $t('dict.addDict') }}</el-button>
        </div>
      </template>

      <el-table :data="dictList" v-loading="loading" stripe>
        <el-table-column prop="id" :label="$t('dict.id')" width="80" />
        <el-table-column prop="name" :label="$t('dict.name')" />
        <el-table-column prop="code" :label="$t('dict.code')" />
        <el-table-column prop="type" :label="$t('dict.type')" width="100">
          <template #default="{ row }">
            <el-tag>{{ row.type === 'C' ? $t('dict.category') : $t('dict.dataItem') }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sort" :label="$t('dict.sort')" width="80" />
        <el-table-column prop="status" :label="$t('dict.status')" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? $t('common.normal') : $t('common.disable') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" :label="$t('dict.remark')" show-overflow-tooltip />
        <el-table-column :label="$t('dict.action')" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewItems(row)">{{ $t('dict.items') }}</el-button>
            <el-button type="primary" link @click="handleEdit(row)">{{ $t('common.edit') }}</el-button>
            <el-button type="danger" link @click="handleDelete(row)">{{ $t('common.delete') }}</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 字典项弹窗 -->
    <el-dialog v-model="itemsDialogVisible" :title="currentDict?.name + ' - ' + $t('dict.items')" width="700px">
      <div class="items-header">
        <el-button type="primary" size="small" @click="handleAddItem">{{ $t('dict.addDictItem') }}</el-button>
      </div>
      <el-table :data="dictItems" border style="margin-top: 10px;">
        <el-table-column prop="id" :label="$t('dict.id')" width="80" />
        <el-table-column prop="label" :label="$t('dict.label')">
          <template #default="{ row }">
            <span v-if="!row.editing">{{ row.label }}</span>
            <el-input v-else v-model="row.editLabel" size="small" />
          </template>
        </el-table-column>
        <el-table-column prop="value" :label="$t('dict.value')">
          <template #default="{ row }">
            <span v-if="!row.editing">{{ row.value }}</span>
            <el-input v-else v-model="row.editValue" size="small" />
          </template>
        </el-table-column>
        <el-table-column prop="sort" :label="$t('dict.sort')" width="100">
          <template #default="{ row }">
            <span v-if="!row.editing">{{ row.sort }}</span>
            <el-input-number v-else v-model="row.editSort" :min="0" size="small" />
          </template>
        </el-table-column>
        <el-table-column prop="status" :label="$t('dict.status')" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? $t('common.normal') : $t('common.disable') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="$t('dict.action')" width="150" fixed="right">
          <template #default="{ row, $index }">
            <template v-if="!row.editing">
              <el-button type="primary" link @click="handleEditItem(row)">{{ $t('common.edit') }}</el-button>
              <el-button type="danger" link @click="handleDeleteItem(row, $index)">{{ $t('common.delete') }}</el-button>
            </template>
            <template v-else>
              <el-button type="success" link @click="saveEditItem(row)">{{ $t('common.save') }}</el-button>
              <el-button type="info" link @click="cancelEditItem(row, $index)">{{ $t('common.cancel') }}</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? $t('dict.editDict') : $t('dict.addDict')" width="500px">
      <el-form :model="dictForm" label-width="100px" :rules="dictFormRules" ref="dictFormRef">
        <el-form-item :label="$t('dict.name')" prop="name">
          <el-input v-model="dictForm.name" />
        </el-form-item>
        <el-form-item :label="$t('dict.code')" prop="code">
          <el-input v-model="dictForm.code" :disabled="isEdit" />
        </el-form-item>
        <el-form-item :label="$t('dict.type')">
          <el-select v-model="dictForm.type">
            <el-option :label="$t('dict.category')" value="C" />
            <el-option :label="$t('dict.dataItem')" value="D" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('dict.sort')">
          <el-input-number v-model="dictForm.sort" :min="0" />
        </el-form-item>
        <el-form-item :label="$t('dict.status')">
          <el-switch v-model="dictForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item :label="$t('dict.remark')">
          <el-input v-model="dictForm.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">{{ $t('common.cancel') }}</el-button>
        <el-button type="primary" @click="submitForm">{{ $t('common.confirm') }}</el-button>
      </template>
    </el-dialog>

    <!-- 新增/编辑字典项弹窗 -->
    <el-dialog v-model="itemDialogVisible" :title="isItemEdit ? $t('dict.editDictItem') : $t('dict.addDictItem')" width="400px">
      <el-form :model="itemForm" label-width="80px">
        <el-form-item :label="$t('dict.label')">
          <el-input v-model="itemForm.label" />
        </el-form-item>
        <el-form-item :label="$t('dict.value')">
          <el-input v-model="itemForm.value" />
        </el-form-item>
        <el-form-item :label="$t('dict.sort')">
          <el-input-number v-model="itemForm.sort" :min="0" />
        </el-form-item>
        <el-form-item :label="$t('dict.status')">
          <el-switch v-model="itemForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="itemDialogVisible = false">{{ $t('common.cancel') }}</el-button>
        <el-button type="primary" @click="submitItemForm">{{ $t('common.confirm') }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance } from 'element-plus'
import request from '@/api/request'

const { t } = useI18n()
const loading = ref(false)
const dictList = ref([])
const dictItems = ref<any[]>([])
const itemsDialogVisible = ref(false)
const dialogVisible = ref(false)
const itemDialogVisible = ref(false)
const isEdit = ref(false)
const isItemEdit = ref(false)
const currentDict = ref<any>(null)
const dictFormRef = ref<FormInstance>()

const dictForm = reactive({
  id: null as number | null,
  name: '',
  code: '',
  type: 'C',
  sort: 0,
  status: 1,
  remark: ''
})

const dictFormRules = {
  name: [{ required: true, message: '请输入字典名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入字典编码', trigger: 'blur' }]
}

const itemForm = reactive({
  id: null as number | null,
  label: '',
  value: '',
  sort: 0,
  status: 1
})

onMounted(() => {
  loadDictList()
})

async function loadDictList() {
  loading.value = true
  try {
    const res = await request.get('/system/dict/list')
    dictList.value = res.data || []
  } catch (e) {
    ElMessage.error(t('common.loadDataFail'))
  } finally {
    loading.value = false
  }
}

async function handleViewItems(row: any) {
  currentDict.value = row
  try {
    const res = await request.get(`/system/dict/items/${row.code}`)
    dictItems.value = (res.data || []).map((item: any) => ({ ...item, editing: false }))
    itemsDialogVisible.value = true
  } catch (e) {
    ElMessage.error(t('common.loadDataFail'))
  }
}

function handleAdd() {
  isEdit.value = false
  Object.assign(dictForm, { id: null, name: '', code: '', type: 'C', sort: 0, status: 1, remark: '' })
  dialogVisible.value = true
}

function handleEdit(row: any) {
  isEdit.value = true
  Object.assign(dictForm, row)
  dialogVisible.value = true
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm(t('dict.confirmDelete').replace('{name}', row.name), t('common.confirm'))
    await request.delete(`/system/dict/${row.id}`)
    ElMessage.success(t('common.deleteSuccess'))
    loadDictList()
  } catch (e: any) {
    if (e !== 'cancel') ElMessage.error(t('common.deleteFail'))
  }
}

async function submitForm() {
  try {
    if (isEdit.value) {
      await request.put('/system/dict', dictForm)
      ElMessage.success(t('common.updateSuccess'))
    } else {
      await request.post('/system/dict', dictForm)
      ElMessage.success(t('common.saveSuccess'))
    }
    dialogVisible.value = false
    loadDictList()
  } catch (e) {
    ElMessage.error(t('common.operationFail'))
  }
}

function handleAddItem() {
  isItemEdit.value = false
  Object.assign(itemForm, { id: null, label: '', value: '', sort: 0, status: 1 })
  itemDialogVisible.value = true
}

function cancelEditItem(row: any, index: number) {
  if (!row.id) {
    dictItems.value.splice(index, 1)
  }
  row.editing = false
}

async function saveEditItem(row: any) {
  try {
    await request.put('/system/dict/item', {
      id: row.id,
      label: row.editLabel,
      value: row.editValue,
      sort: row.editSort,
      status: row.status,
      dictId: row.dictId
    })
    ElMessage.success(t('common.updateSuccess'))
    row.editing = false
    row.label = row.editLabel
    row.value = row.editValue
    row.sort = row.editSort
  } catch (e) {
    ElMessage.error(t('common.updateFail'))
  }
}

async function handleDeleteItem(row: any, index: number) {
  try {
    await ElMessageBox.confirm(t('dict.confirmDeleteItem').replace('{label}', row.label), t('common.confirm'))
    await request.delete(`/system/dict/item/${row.id}`)
    ElMessage.success(t('common.deleteSuccess'))
    dictItems.value.splice(index, 1)
  } catch (e: any) {
    if (e !== 'cancel') ElMessage.error(t('common.deleteFail'))
  }
}

async function submitItemForm() {
  try {
    const data = { ...itemForm, dictId: currentDict.value.id }
    if (isItemEdit.value) {
      await request.put('/system/dict/item', data)
      ElMessage.success(t('common.updateSuccess'))
    } else {
      await request.post('/system/dict/item', data)
      ElMessage.success(t('common.saveSuccess'))
    }
    itemDialogVisible.value = false
    handleViewItems(currentDict.value)
  } catch (e) {
    ElMessage.error(t('common.operationFail'))
  }
}

function handleEditItem(row: any) {
  isItemEdit.value = true
  Object.assign(itemForm, {
    id: row.id,
    label: row.label,
    value: row.value,
    sort: row.sort,
    status: row.status
  })
  itemDialogVisible.value = true
}
</script>

<style scoped>
.dict-container {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.items-header {
  margin-bottom: 10px;
}
</style>

<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? '编辑配置' : '新增配置'"
    width="500px"
    @close="handleClose"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="配置名称" prop="description">
        <el-input v-model="form.description" placeholder="请输入配置名称" />
      </el-form-item>
      <el-form-item label="配置键名" prop="configKey">
        <el-input v-model="form.configKey" placeholder="请输入配置键名" :disabled="isEdit" />
      </el-form-item>
      <el-form-item label="配置值" prop="configValue">
        <el-input v-model="form.configValue" placeholder="请输入配置值" />
      </el-form-item>
      <el-form-item label="配置分组" prop="configGroup">
        <el-select v-model="form.configGroup" placeholder="请选择配置分组">
          <el-option label="system" value="system" />
          <el-option label="upload" value="upload" />
          <el-option label="token" value="token" />
          <el-option label="log" value="log" />
          <el-option label="rustfs" value="rustfs" />
          <el-option label="other" value="other" />
        </el-select>
      </el-form-item>
      <el-form-item label="配置类型" prop="configType">
        <el-select v-model="form.configType" placeholder="请选择配置类型">
          <el-option label="字符串" value="string" />
          <el-option label="数字" value="number" />
          <el-option label="布尔值" value="boolean" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio :label="1">正常</el-radio>
          <el-radio :label="0">禁用</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="描述">
        <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入描述" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="loading" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { configApi } from '@/api/modules'

const emit = defineEmits(['refresh'])

const visible = ref(false)
const loading = ref(false)
const formRef = ref<FormInstance>()
const isEdit = computed(() => !!form.id)

const form = reactive({
  id: null as number | null,
  configKey: '',
  configValue: '',
  configType: 'string',
  configGroup: 'other',
  description: '',
  status: 1
})

const rules = {
  description: [{ required: true, message: '请输入配置名称', trigger: 'blur' }],
  configKey: [{ required: true, message: '请输入配置键名', trigger: 'blur' }],
  configValue: [{ required: true, message: '请输入配置值', trigger: 'blur' }]
}

const open = async (id?: number) => {
  if (id) {
    try {
      const res = await configApi.getById(id)
      Object.assign(form, res.data)
    } catch (error) {
      console.error('获取配置信息失败:', error)
    }
  }
  visible.value = true
}

const handleClose = () => {
  formRef.value?.resetFields()
  Object.assign(form, {
    id: null,
    configKey: '',
    configValue: '',
    configType: 'string',
    configGroup: 'other',
    description: '',
    status: 1
  })
  visible.value = false
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        if (isEdit.value) {
          await configApi.update(form)
          ElMessage.success('更新成功')
        } else {
          await configApi.create(form)
          ElMessage.success('创建成功')
        }
        emit('refresh')
        handleClose()
      } catch (error) {
        console.error('保存失败:', error)
      } finally {
        loading.value = false
      }
    }
  })
}

defineExpose({ open })
</script>

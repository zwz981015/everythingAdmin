<template>
  <el-dialog v-model="visible" :title="dialogTitle" width="600px" destroy-on-close>
    <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
      <el-form-item :label="$t('form.formName')" prop="formName">
        <el-input v-model="form.formName" :placeholder="$t('form.formNamePlaceholder')" />
      </el-form-item>
      <el-form-item :label="$t('form.formKey')" prop="formKey">
        <el-input v-model="form.formKey" :placeholder="$t('form.formKeyPlaceholder')" :disabled="isEdit" />
      </el-form-item>
      <el-form-item :label="$t('form.description')" prop="description">
        <el-input v-model="form.description" type="textarea" :rows="3" :placeholder="$t('form.descriptionPlaceholder')" />
      </el-form-item>
      <el-form-item :label="$t('common.status')" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio :value="1">{{ $t('form.normalStatus') }}</el-radio>
          <el-radio :value="0">{{ $t('form.disabledStatus') }}</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="handleClose">{{ $t('common.cancel') }}</el-button>
      <el-button type="primary" :loading="loading" @click="handleSubmit">{{ $t('common.submit') }}</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed, nextTick } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { formDefinitionApi } from '@/api/modules'

const { t } = useI18n()

const emit = defineEmits<{
  refresh: []
}>()

const visible = ref(false)
const loading = ref(false)
const isEdit = ref(false)
const isCopy = ref(false)
const formRef = ref()

const dialogTitle = computed(() => {
  if (isEdit.value) return t('form.editForm')
  if (isCopy.value) return t('form.duplicateForm')
  return t('form.addForm')
})

const form = reactive({
  id: undefined as number | undefined,
  formName: '',
  formKey: '',
  description: '',
  status: 1
})

const rules = {
  formName: [{ required: true, message: t('form.formNameRule'), trigger: 'blur' }],
  formKey: [
    { required: true, message: t('form.formKeyRule'), trigger: 'blur' },
    { pattern: /^[a-zA-Z][a-zA-Z0-9_]*$/, message: t('form.fieldNameRule'), trigger: 'blur' }
  ]
}

interface FormPreset {
  formName: string
  formKey: string
  description: string
  status: number
}

const open = async (id?: number, preset?: FormPreset) => {
  visible.value = true
  isEdit.value = !!id
  isCopy.value = !!preset

  await nextTick()
  formRef.value?.resetFields()

  if (id) {
    try {
      const res = await formDefinitionApi.getById(id)
      if (res.data) {
        form.id = res.data.id
        form.formName = res.data.formName ?? ''
        form.formKey = res.data.formKey ?? ''
        form.description = res.data.description ?? ''
        form.status = res.data.status ?? 1
      }
    } catch (error) {
      ElMessage.error(t('form.getDetailFail'))
    }
  } else {
    form.id = undefined
    form.formName = preset?.formName ?? ''
    form.formKey = preset?.formKey ?? ''
    form.description = preset?.description ?? ''
    form.status = preset?.status ?? 1
  }
}

const handleClose = () => {
  visible.value = false
}

const handleSubmit = () => {
  formRef.value?.validate(async (valid: boolean) => {
    if (!valid) return

    loading.value = true
    try {
      if (isEdit.value) {
        await formDefinitionApi.update({
          id: form.id!,
          formName: form.formName,
          formKey: form.formKey,
          description: form.description,
          status: form.status
        })
        ElMessage.success(t('form.updateSuccess'))
      } else {
        await formDefinitionApi.create({
          formName: form.formName,
          formKey: form.formKey,
          description: form.description,
          status: form.status
        })
        ElMessage.success(t('form.addSuccess'))
      }
      visible.value = false
      emit('refresh')
    } catch (error) {
      ElMessage.error(isEdit.value ? t('form.updateFail') : t('form.addFail'))
    } finally {
      loading.value = false
    }
  })
}

defineExpose({
  open
})
</script>

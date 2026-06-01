<template>
  <div class="form-render-page">
    <el-card v-if="loading" class="form-card" shadow="always">
      <div class="loading-state">
        <el-icon class="is-loading" :size="32"><Loading /></el-icon>
        <p>{{ $t('common.loading') }}</p>
      </div>
    </el-card>

    <el-card v-else-if="errorMsg" class="form-card" shadow="always">
      <el-result icon="error" :title="errorMsg" />
    </el-card>

    <el-card v-else-if="submitted" class="form-card" shadow="always">
      <el-result icon="success" :title="$t('form.submitSuccess')" />
    </el-card>

    <el-card v-else-if="formDef" class="form-card" shadow="always">
      <template #header>
        <h2 class="form-title">{{ formDef.definition.formName }}</h2>
        <p v-if="formDef.definition.description" class="form-desc">{{ formDef.definition.description }}</p>
      </template>
      <DynamicForm
        ref="dynamicFormRef"
        :fields="formDef.fields"
        :model-value="formData"
        :disabled="submitting"
        @update:model-value="(val: Record<string, unknown>) => formData = val"
      />
      <div class="form-actions">
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          {{ $t('form.submit') }}
        </el-button>
        <el-button @click="resetForm">{{ $t('form.resetForm') }}</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import DynamicForm from '@/components/DynamicForm/index.vue'
import { publicFormApi } from '@/api/modules/publicForm'
import { formDataApi } from '@/api/modules/formData'
import { initFormData } from '@/utils/form'
import { useUserStore } from '@/stores/user'
import type { FormFieldDefinition } from '@/types/form'
import type { MenuTreeNode } from '@/api/types'
import { useI18n } from 'vue-i18n'

interface FormDefinitionDetail {
  definition: { id: number; formName: string; formKey: string; description?: string; status: number }
  fields: FormFieldDefinition[]
}

const { t } = useI18n()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(true)
const submitting = ref(false)
const submitted = ref(false)
const errorMsg = ref('')
const formDef = ref<FormDefinitionDetail | null>(null)
const formData = ref<Record<string, unknown>>({})
const dynamicFormRef = ref<InstanceType<typeof DynamicForm> | null>(null)

function findFormKeyInMenus(menus: MenuTreeNode[], currentPath: string): string | undefined {
  for (const menu of menus) {
    if (menu.path && '/' + menu.path === currentPath && menu.formKey) {
      return menu.formKey
    }
    if (menu.children) {
      const found = findFormKeyInMenus(menu.children, currentPath)
      if (found) return found
    }
  }
  return undefined
}

const loadForm = async () => {
  const currentPath = route.path
  const formKey = findFormKeyInMenus(userStore.menus, currentPath)
  if (!formKey) {
    errorMsg.value = t('form.formNotFound')
    loading.value = false
    return
  }
  try {
    const res = await publicFormApi.getByKey(formKey)
    formDef.value = res.data
    formData.value = initFormData(res.data.fields)
  } catch (err: unknown) {
    const msg = err instanceof Error ? err.message : ''
    if (msg.includes('停用') || msg.includes('disabled')) {
      errorMsg.value = t('form.formDisabled')
    } else {
      errorMsg.value = t('form.formNotFound')
    }
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (!formDef.value) return
  const validation = dynamicFormRef.value?.validate()
  if (validation && !validation.valid) {
    const firstError = Object.values(validation.errors)[0]
    if (firstError) ElMessage.warning(firstError)
    return
  }
  submitting.value = true
  try {
    await formDataApi.create({
      formId: formDef.value.definition.id,
      dataJson: JSON.stringify(formData.value)
    })
    submitted.value = true
  } catch (err: unknown) {
    ElMessage.error(err instanceof Error ? err.message : t('form.submitFailed'))
  } finally {
    submitting.value = false
  }
}

const resetForm = () => {
  if (formDef.value) {
    formData.value = initFormData(formDef.value.fields)
  }
}

onMounted(loadForm)
</script>

<style scoped>
.form-render-page {
  padding: 24px;
}

.form-card {
  width: 100%;
  max-width: 800px;
  margin: 0 auto;
}

.form-title {
  margin: 0 0 8px;
  font-size: 20px;
  font-weight: 600;
}

.form-desc {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.loading-state {
  text-align: center;
  padding: 40px 0;
  color: #909399;
}

.loading-state .el-icon {
  margin-bottom: 12px;
}

.form-actions {
  margin-top: 24px;
  text-align: center;
}
</style>

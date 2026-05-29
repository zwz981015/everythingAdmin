<template>
  <el-dialog v-model="visible" :title="$t('form.templatePicker')" width="700px" destroy-on-close>
    <div v-if="loading" class="template-loading">
      <el-icon class="is-loading" :size="24"><Loading /></el-icon>
    </div>
    <el-empty v-else-if="templates.length === 0" :description="$t('form.noTemplates')" />
    <div v-else class="template-grid">
      <div
        v-for="tpl in templates"
        :key="tpl.id"
        class="template-card"
        @click="handleSelect(tpl)"
      >
        <div class="template-icon">
          <el-icon :size="28"><Document /></el-icon>
        </div>
        <div class="template-info">
          <div class="template-name">{{ tpl.formName }}</div>
          <div class="template-desc">{{ tpl.description }}</div>
        </div>
        <el-button type="primary" size="small" :loading="creating === tpl.id" @click.stop="handleSelect(tpl)">
          {{ $t('form.useTemplate') }}
        </el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Document, Loading } from '@element-plus/icons-vue'
import type { FormDefinitionRecord } from '@/types/form'
import { formDefinitionApi } from '@/api/modules'

const { t } = useI18n()

const emit = defineEmits<{
  created: [formId: number]
}>()

const visible = ref(false)
const loading = ref(false)
const creating = ref<number | null>(null)
const templates = ref<FormDefinitionRecord[]>([])

const open = async () => {
  visible.value = true
  loading.value = true
  try {
    const res = await formDefinitionApi.listTemplates()
    templates.value = res.data || []
  } catch {
    ElMessage.error(t('form.loadFail'))
  } finally {
    loading.value = false
  }
}

const handleSelect = async (tpl: FormDefinitionRecord) => {
  creating.value = tpl.id
  try {
    const res = await formDefinitionApi.duplicate(tpl.id)
    if (res.data) {
      ElMessage.success(t('form.templateCreateSuccess'))
      visible.value = false
      emit('created', res.data.id)
    }
  } catch {
    ElMessage.error(t('form.addFail'))
  } finally {
    creating.value = null
  }
}

defineExpose({ open })
</script>

<style scoped>
.template-loading {
  display: flex;
  justify-content: center;
  padding: 40px 0;
}

.template-grid {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.template-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.template-card:hover {
  border-color: #409eff;
  background-color: #f0f9ff;
}

.template-icon {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  background-color: #ecf5ff;
  color: #409eff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.template-info {
  flex: 1;
  min-width: 0;
}

.template-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.template-desc {
  font-size: 13px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
